package com.baidu.cloudsecurity.service;

import org.springframework.core.io.ClassPathResource;
import spoon.Launcher;
import spoon.reflect.CtModel;
import spoon.reflect.code.*;
import spoon.reflect.declaration.*;

import java.nio.file.Paths;
import java.util.*;

public class SpoonMapperFieldUsageAnalyzer {
    private final SqlFieldChecker fieldChecker = new SqlFieldChecker();
    // Mapper变量名 -> Mapper全限定类型
    private final Map<String, String> mapperVars = new HashMap<>();
    // 方法返回对象名 -> Mapper方法全名（支持return传递）
    private final Map<String, String> methodReturnToMapperMethod = new HashMap<>();

    public void analyze(String javaSourceDir, String jsonPath) throws Exception {
        fieldChecker.loadFieldMapping(jsonPath);

        Launcher launcher = new Launcher();
        launcher.addInputResource(javaSourceDir);
        launcher.getEnvironment().setNoClasspath(true);
        launcher.buildModel();
        CtModel model = launcher.getModel();

        // 1. 遍历所有类，定位@Resource/@Autowired的Mapper字段
        for (CtType<?> ctType : model.getAllTypes()) {
            for (CtField<?> field : ctType.getFields()) {
                boolean isMapper = false;
                for (CtAnnotation<?> ann : field.getAnnotations()) {
                    String annName = ann.getAnnotationType().getSimpleName();
                    if ("Resource".equals(annName) || "Autowired".equals(annName)) {
                        isMapper = true;
                        break;
                    }
                }
                if (isMapper && field.getType().getSimpleName().endsWith("Mapper")) {
                    String varName = field.getSimpleName();
                    String fullType = field.getType().getQualifiedName();
                    mapperVars.put(varName, fullType);
//                    System.out.printf("[日志][Mapper识别] 变量: %s, 类型: %s\n", varName, fullType);
                }
            }
        }

        // 2. 遍历所有方法，查找select/query/get方法调用，记录返回对象
        for (CtType<?> ctType : model.getAllTypes()) {
            for (CtMethod<?> method : ctType.getMethods()) {
                analyzeMethod(method, new HashMap<>(), new HashSet<>());
            }
        }
    }

    // 递归分析方法体，支持lambda、return、对象名变化
    private void analyzeMethod(CtMethod<?> method, Map<String, String> paramAlias, Set<String> visited) {
        if (visited.contains(method.getSignature())) return; // 防止递归死循环
        visited.add(method.getSignature());

        Map<String, String> localObjectToMapperMethod = new HashMap<>(paramAlias);

        method.getBody().getElements(e -> e instanceof CtInvocation).forEach(e -> {
            CtInvocation<?> inv = (CtInvocation<?>) e;
            String methodName = inv.getExecutable().getSimpleName();

            // 1.1 识别select/query/get方法调用
            if (inv.getTarget() != null && inv.getTarget() instanceof CtVariableRead) {
                String targetVar = ((CtVariableRead<?>) inv.getTarget()).getVariable().getSimpleName();
                if (mapperVars.containsKey(targetVar) &&
                        (methodName.startsWith("select") || methodName.startsWith("query") || methodName.startsWith("get"))) {
                    String fullMethod = mapperVars.get(targetVar) + "." + methodName;
                    if (inv.getParent() instanceof CtLocalVariable) {
                        String objVar = ((CtLocalVariable<?>) inv.getParent()).getSimpleName();
                        localObjectToMapperMethod.put(objVar, fullMethod);
//                        System.out.printf("[日志][方法调用] %s = %s.%s -> %s (位置: %s)\n", objVar, targetVar, methodName, fullMethod, inv.getPosition());
                    }
                    if (inv.getParent() instanceof CtInvocation) {
                        CtInvocation<?> parentInv = (CtInvocation<?>) inv.getParent();
                        if (parentInv.getTarget() == inv) {
                            String tempVar = "__chain_" + parentInv.getPosition();
                            localObjectToMapperMethod.put(tempVar, fullMethod);
//                            System.out.printf("[日志][链式调用] %s (链式变量: %s) -> %s (位置: %s)\n", methodName, tempVar, fullMethod, parentInv.getPosition());
                        }
                    }
                }
            }
            // 1.2 变量赋值（对象名变化）
            if (inv.getParent() instanceof CtAssignment) {
                CtAssignment<?, ?> assign = (CtAssignment<?, ?>) inv.getParent();
                if (assign.getAssignment() == inv && assign.getAssigned() instanceof CtVariableWrite) {
                    String leftVar = ((CtVariableWrite<?>) assign.getAssigned()).getVariable().getSimpleName();
                    String rightVar = null;
                    if (inv.getTarget() instanceof CtVariableRead) {
                        rightVar = ((CtVariableRead<?>) inv.getTarget()).getVariable().getSimpleName();
                    }
                    if (rightVar != null && localObjectToMapperMethod.containsKey(rightVar)) {
                        localObjectToMapperMethod.put(leftVar, localObjectToMapperMethod.get(rightVar));
                        System.out.printf("[日志][变量赋值] %s = %s (跟踪Mapper方法: %s)\n", leftVar, rightVar, localObjectToMapperMethod.get(rightVar));
                    }
                }
            }
            // 2. 追踪getXxx()方法调用
            String objVar = null;
            if (inv.getTarget() instanceof CtVariableRead) {
                objVar = ((CtVariableRead<?>) inv.getTarget()).getVariable().getSimpleName();
            } else if (inv.getTarget() instanceof CtInvocation) {
                objVar = "__chain_" + inv.getTarget().getPosition();
            }
            if (methodName.startsWith("get") && objVar != null && localObjectToMapperMethod.containsKey(objVar)) {
                String field = methodName.substring(3,4).toLowerCase() + methodName.substring(4);
                String mapperMethod = localObjectToMapperMethod.get(objVar);
//                System.out.printf("[日志][get方法] %s.%s (字段: %s, Mapper方法: %s, 位置: %s)\n", objVar, methodName, field, mapperMethod, inv.getPosition());
                if (fieldChecker.containsMapper(mapperMethod) && fieldChecker.isFieldMissing(mapperMethod, field)) {
                    System.out.printf("[字段缺失] %s.%s 缺少字段: %s (代码位置: %s, Mapper: %s)%n",
                            objVar, methodName, field, inv.getPosition(), mapperMethod);
                }
            }
            // 3. 支持lambda表达式（增强：递归传递变量映射）
            for (CtExpression<?> arg : inv.getArguments()) {
                if (arg instanceof CtLambda) {
                    CtLambda<?> lambda = (CtLambda<?>) arg;
                    if (lambda.getBody() != null) {
                        System.out.printf("[日志][lambda分析] (位置: %s)\n", lambda.getPosition());
                        // lambda参数名 -> 外部变量名
                        Map<String, String> lambdaParamAlias = new HashMap<>();
                        List<CtParameter<?>> params = lambda.getParameters();
                        for (CtParameter<?> param : params) {
                            if (localObjectToMapperMethod.containsKey(param.getSimpleName())) {
                                lambdaParamAlias.put(param.getSimpleName(), localObjectToMapperMethod.get(param.getSimpleName()));
                            }
                        }
                        // 递归分析lambda体
                        analyzeLambdaBody(lambda.getBody(), new HashMap<>(localObjectToMapperMethod), lambdaParamAlias);
                    }
                }
            }
        });

        // 4. 递归分析本方法内调用的其他本类方法（参数传递，增强：参数名与实参变量名一一映射）
        method.getBody().getElements(e -> e instanceof CtInvocation).forEach(e -> {
            CtInvocation<?> inv = (CtInvocation<?>) e;
            if (inv.getTarget() == null && inv.getExecutable().getDeclaringType() == null) { // 本类方法
                String calledMethodName = inv.getExecutable().getSimpleName();
                List<CtExpression<?>> args = inv.getArguments();
                CtType<?> parentType = (CtType<?>) method.getParent();
                Optional<CtMethod<?>> called = parentType.getMethods().stream()
                        .filter(m -> m.getSimpleName().equals(calledMethodName)).findFirst();
                if (called.isPresent()) {
                    Map<String, String> nextParamAlias = new HashMap<>();
                    List<CtParameter<?>> params = called.get().getParameters();
                    for (int i = 0; i < args.size() && i < params.size(); i++) {
                        if (args.get(i) instanceof CtVariableRead) {
                            String argVar = ((CtVariableRead<?>) args.get(i)).getVariable().getSimpleName();
                            if (localObjectToMapperMethod.containsKey(argVar)) {
                                String paramName = params.get(i).getSimpleName();
                                nextParamAlias.put(paramName, localObjectToMapperMethod.get(argVar));
                            }
                        }
                    }
                    analyzeMethod(called.get(), nextParamAlias, visited);
                }
            }
        });

        // 5. 支持return传递
        method.getBody().getElements(e -> e instanceof CtReturn).forEach(e -> {
            CtReturn<?> ret = (CtReturn<?>) e;
            if (ret.getReturnedExpression() instanceof CtVariableRead) {
                String retVar = ((CtVariableRead<?>) ret.getReturnedExpression()).getVariable().getSimpleName();
                if (localObjectToMapperMethod.containsKey(retVar)) {
                    methodReturnToMapperMethod.put(method.getSimpleName(), localObjectToMapperMethod.get(retVar));
                    System.out.printf("[日志][return传递] %s 返回 %s (Mapper方法: %s)\n", method.getSimpleName(), retVar, localObjectToMapperMethod.get(retVar));
                }
            }
        });
    }

    // 新增递归分析lambda体的方法
    private void analyzeLambdaBody(CtBlock<?> body, Map<String, String> outerMapperMap, Map<String, String> lambdaParamAlias) {
        // 合并外部变量映射和lambda参数映射
        Map<String, String> lambdaMapperMap = new HashMap<>(outerMapperMap);
        lambdaMapperMap.putAll(lambdaParamAlias);

        body.getElements(e2 -> e2 instanceof CtInvocation).forEach(e2 -> {
            CtInvocation<?> lambdaInv = (CtInvocation<?>) e2;
            String lambdaMethodName = lambdaInv.getExecutable().getSimpleName();
            String lambdaObjVar = null;
            if (lambdaInv.getTarget() instanceof CtVariableRead) {
                lambdaObjVar = ((CtVariableRead<?>) lambdaInv.getTarget()).getVariable().getSimpleName();
            }
            if (lambdaMethodName.startsWith("get") && lambdaObjVar != null && lambdaMapperMap.containsKey(lambdaObjVar)) {
                String field = lambdaMethodName.substring(3,4).toLowerCase() + lambdaMethodName.substring(4);
                String mapperMethod = lambdaMapperMap.get(lambdaObjVar);
                System.out.printf("[日志][lambda内get] %s.%s (字段: %s, Mapper方法: %s, 位置: %s)\n", lambdaObjVar, lambdaMethodName, field, mapperMethod, lambdaInv.getPosition());
                if (fieldChecker.containsMapper(mapperMethod) && fieldChecker.isFieldMissing(mapperMethod, field)) {
                    System.out.printf("[字段缺失] (lambda) %s.%s 缺少字段: %s (代码位置: %s, Mapper: %s)%n",
                            lambdaObjVar, lambdaMethodName, field, lambdaInv.getPosition(), mapperMethod);
                }
            }
        });
    }

    public static void main(String[] args) throws Exception {
        String srcPath = "/Users/dongyangwei/IdeaProjects/springcloud/cloud-security/src/main/java/com/baidu/cloudsecurity/test";
        String jsonPath = Paths.get(new ClassPathResource("mapper/mapper-select-fields.json").getURI()).toString();

        new SpoonMapperFieldUsageAnalyzer().analyze(srcPath, jsonPath);
    }
}