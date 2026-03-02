package com.baidu.cloudsecurity.service;

import org.springframework.core.io.ClassPathResource;
import spoon.Launcher;
import spoon.reflect.CtModel;
import spoon.reflect.code.*;
import spoon.reflect.declaration.*;
import spoon.reflect.factory.Factory;
import spoon.reflect.reference.CtExecutableReference;
import spoon.reflect.reference.CtFieldReference;
import spoon.reflect.reference.CtTypeReference;
import spoon.reflect.reference.CtVariableReference;
import spoon.reflect.visitor.filter.TypeFilter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class ResourceTrackerFinal {

    // 方法名前缀集合，用于判断是否为对象获取方法
    private static final Set<String> FETCH_METHOD_PREFIXES = new HashSet<>(Arrays.asList("select", "get", "query"));
    // 用于判断是否为后续需要追踪的get方法
    private static final String GET_METHOD_PREFIX = "get";

    // 存储分析结果的映射：获取对象的完整路径 -> 关联的get字段列表
    private static Map<String, Set<String>> analysisResults = new HashMap<>();

    // 存储JSON配置中的映射信息
    private static Map<String, MapperConfig> jsonConfigMap = new HashMap<>();

    // 存储方法返回值与获取方法的映射
    private static Map<String, String> methodReturnFetchPaths = new HashMap<>();

    // 存储当前类中所有需要追踪的变量
    private static List<TrackedVariable> currentTrackedVariables = new ArrayList<>();

    // 用于防止递归分析时的栈溢出
    private static final ThreadLocal<Set<CtElement>> processingElements = ThreadLocal.withInitial(HashSet::new);

    // JSON配置映射类
    private static class MapperConfig {
        private String poClass;
        private List<String> fields;

        public String getPoClass() {
            return poClass;
        }

        public void setPoClass(String poClass) {
            this.poClass = poClass;
        }

        public List<String> getFields() {
            return fields;
        }

        public void setFields(List<String> fields) {
            this.fields = fields;
        }
    }

    // 存储所有需要追踪的变量信息，使用唯一ID替代变量名进行追踪
    private static class TrackedVariable {
        String uniqueId; // 使用唯一ID替代变量名
        CtInvocation<?> originInvocation;
        CtMethod<?> originMethod;
        CtTypeReference<?> varType;
        String fetchMethodFullPath;

        TrackedVariable(String uniqueId, CtInvocation<?> originInvocation,
                        CtMethod<?> originMethod, CtTypeReference<?> varType,
                        String fetchMethodFullPath) {
            this.uniqueId = uniqueId;
            this.originInvocation = originInvocation;
            this.originMethod = originMethod;
            this.varType = varType;
            this.fetchMethodFullPath = fetchMethodFullPath;
        }
    }

    public static void main(String[] args) throws Exception{
        String srcPath = "/Users/dongyangwei/IdeaProjects/springcloud/cloud-security/src/main/java/com/baidu/cloudsecurity/test";
        String jsonPath = Paths.get(new ClassPathResource("mapper/mapper-select-fields.json").getURI()).toString();

//        SqlFieldChecker sqlFieldChecker = new SqlFieldChecker();
//        sqlFieldChecker.loadFieldMapping(Paths.get(new ClassPathResource("mapper/mapper-select-fields.json").getURI()).toString());

        loadJsonConfig(jsonPath);
        Launcher launcher = new Launcher();
        launcher.addInputResource(srcPath);
        launcher.getEnvironment().setNoClasspath(true);
        CtModel model = launcher.buildModel();
        // 获取Spoon工厂
        Factory factory = launcher.getFactory();

        // 第一步：收集所有方法返回的fetch调用路径
        collectMethodReturnFetchPaths(factory);

        // 第二步：分析所有类
        for (CtType<?> ctType : factory.Class().getAll()) {
            if (ctType instanceof CtClass<?>) {
                CtClass<?> ctClass = (CtClass<?>) ctType;
                System.out.println("===== 分析类: " + ctClass.getQualifiedName() + " =====");

                // 查找所有被@Resource或@Autowired注解的字段
                List<CtField<?>> injectedFields = findInjectedFields(ctClass);

                for (CtField<?> field : injectedFields) {
                    System.out.println("\n【注入字段】: " + field.getSimpleName() +
                            " (" + field.getType().getSimpleName() + ")");

                    // 重置当前类的追踪变量列表
                    currentTrackedVariables.clear();

                    // 收集所有通过注入字段获取的变量
                    collectTrackedVariables(ctClass, field);

                    // 分析这些变量在所有方法中的get方法调用
                    analyzeGetMethodCallsInAllMethods(ctClass);

                    if (currentTrackedVariables.isEmpty()) {
                        System.out.println("  未发现该字段调用select/get/query开头的方法");
                    }
                }
            }
        }

        // 输出最终的结构化分析结果
        printAnalysisResults();

        // 验证分析结果与JSON配置的一致性
        validateAgainstJsonConfig();

        // 清理ThreadLocal资源
        processingElements.remove();
    }

    /**
     * 收集方法返回值对应的fetch调用路径
     */
    private static void collectMethodReturnFetchPaths(Factory factory) {
        for (CtType<?> ctType : factory.Class().getAll()) {
            if (ctType instanceof CtClass<?>) {
                CtClass<?> ctClass = (CtClass<?>) ctType;
                for (CtMethod<?> method : ctClass.getMethods()) {
                    if (method.hasModifier(ModifierKind.STATIC) || method.getBody() == null) {
                        continue;
                    }

                    // 查找方法中的return语句
                    List<CtReturn<?>> returnStmts = method.getBody().getElements(new TypeFilter<>(CtReturn.class));
                    for (CtReturn<?> returnStmt : returnStmts) {
                        CtExpression<?> returnedExpr = returnStmt.getReturnedExpression();
                        if (returnedExpr instanceof CtInvocation) {
                            CtInvocation<?> invocation = (CtInvocation<?>) returnedExpr;
                            String fetchPath = getFetchMethodPath(invocation);
                            if (fetchPath != null) {
                                String methodKey = ctClass.getQualifiedName() + "." + method.getSimpleName();
                                methodReturnFetchPaths.put(methodKey, fetchPath);
                                System.out.println("记录方法返回的fetch路径: " + methodKey + " -> " + fetchPath);
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 获取调用表达式的fetch方法路径
     */
    private static String getFetchMethodPath(CtInvocation<?> invocation) {
        if (invocation.getTarget() instanceof CtVariableAccess) {
            CtVariableAccess<?> varAccess = (CtVariableAccess<?>) invocation.getTarget();
            CtVariableReference<?> varRef = varAccess.getVariable();

            if (varRef instanceof CtFieldReference) {
                CtFieldReference<?> fieldRef = (CtFieldReference<?>) varRef;
                CtExecutableReference<?> executable = invocation.getExecutable();
                String methodName = executable.getSimpleName();

                if (isFetchMethod(methodName)) {
                    return fieldRef.getType().getQualifiedName() + "." + methodName;
                }
            }
        }
        return null;
    }

    /**
     * 加载JSON配置文件
     */
    private static void loadJsonConfig(String jsonFilePath) {
        try (Reader reader = new FileReader(jsonFilePath)) {
            Gson gson = new Gson();
            Type type = new TypeToken<Map<String, MapperConfig>>(){}.getType();
            jsonConfigMap = gson.fromJson(reader, type);
            System.out.println("成功加载JSON配置，共 " + jsonConfigMap.size() + " 个映射配置");
        } catch (Exception e) {
            System.err.println("加载JSON配置文件失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 验证分析结果与JSON配置的一致性
     */
    private static void validateAgainstJsonConfig() {
        System.out.println("\n\n===== 字段使用验证结果 =====");

        for (Map.Entry<String, Set<String>> entry : analysisResults.entrySet()) {
            String fullMethod = entry.getKey();
            Set<String> usedFields = entry.getValue();

            if (jsonConfigMap.containsKey(fullMethod)) {
                MapperConfig config = jsonConfigMap.get(fullMethod);
                Set<String> declaredFields = new HashSet<>(config.getFields() != null ? config.getFields() : Collections.emptyList());

                // 找出在代码中使用但未在JSON中声明的字段
                for (String field : usedFields) {
                    if (!declaredFields.contains(field)) {
                        System.out.println("[WARNING] 字段未在 SQL 中声明，但在代码中被访问：");
                        System.out.println("  - Mapper方法: " + fullMethod);
                        System.out.println("  - 返回对象: " + config.getPoClass());
                        System.out.println("  - 字段: " + field);
                    }
                }
            } else {
                System.out.println("[WARNING] Mapper方法在JSON配置中未找到：" + fullMethod);
            }
        }
    }

    /**
     * 打印结构化的分析结果
     */
    private static void printAnalysisResults() {
        System.out.println("\n\n===== 最终分析结果 =====");
        System.out.println("{");
        for (Map.Entry<String, Set<String>> entry : analysisResults.entrySet()) {
            String fields = entry.getValue().stream()
                    .map(field -> "\"" + field + "\"")
                    .collect(Collectors.joining(", "));
            System.out.printf("  \"%s\": [%s]%n", entry.getKey(), fields);
        }
        System.out.println("}");
    }

    /**
     * 查找类中所有被@Resource或@Autowired注解的字段，适配JDK8
     */
    private static List<CtField<?>> findInjectedFields(CtClass<?> ctClass) {
        List<CtField<?>> result = new ArrayList<>();

        for (CtField<?> field : ctClass.getFields()) {
            // 适配JDK8的注解，只检查javax包下的注解
            if (hasAnnotation(field, "javax.annotation.Resource") ||
                    hasAnnotation(field, "jakarta.annotation.Resource") ||
                    hasAnnotation(field, "org.springframework.beans.factory.annotation.Autowired")) {
                if (!field.hasModifier(ModifierKind.STATIC)) {
                    result.add(field);
                }
            }
        }

        return result;
    }

    /**
     * 检查元素是否有指定的注解
     */
    private static boolean hasAnnotation(CtField<?> field, String annotationClassName) {
        for (CtAnnotation<?> annotation : field.getAnnotations()) {
            if (annotation.getType().getQualifiedName().equals(annotationClassName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 收集所有通过注入字段获取的需要追踪的变量
     */
    private static void collectTrackedVariables(CtClass<?> ctClass, CtField<?> targetField) {
        CtFieldReference<?> fieldRef = targetField.getReference();
        String fieldTypeQualifiedName = targetField.getType().getQualifiedName();

        for (CtMethod<?> method : ctClass.getMethods()) {
            if (method.hasModifier(ModifierKind.STATIC) || method.getBody() == null) {
                continue;
            }

            // 重置处理元素集合，防止跨方法污染
            processingElements.get().clear();
            collectVariablesFromElement(method.getBody(), fieldRef, targetField,
                    fieldTypeQualifiedName, method, false);
        }
    }

    /**
     * 从元素中递归收集需要追踪的变量，增加循环检测防止栈溢出
     */
    private static void collectVariablesFromElement(CtElement element, CtFieldReference<?> fieldRef,
                                                    CtField<?> targetField, String fieldTypeQualifiedName,
                                                    CtMethod<?> currentMethod, boolean isInLambda) {
        // 检查是否已处理过该元素，防止循环引用导致栈溢出
        if (element == null || processingElements.get().contains(element)) {
            return;
        }

        // 标记当前元素为正在处理
        processingElements.get().add(element);

        try {
            // 处理方法调用 - 包括链式调用
            if (element instanceof CtInvocation) {
                CtInvocation<?> invocation = (CtInvocation<?>) element;
                checkAndCollectFetchInvocation(invocation, fieldRef, targetField,
                        fieldTypeQualifiedName, currentMethod, isInLambda);

                // 递归处理链式调用的目标
                collectVariablesFromElement(invocation.getTarget(), fieldRef, targetField,
                        fieldTypeQualifiedName, currentMethod, isInLambda);
            }

            // 增强lambda表达式处理
            if (element instanceof CtLambda) {
                CtLambda<?> lambda = (CtLambda<?>) element;
                // 处理lambda参数
                for (CtParameter<?> param : lambda.getParameters()) {
                    determineParameterOrigin(param, currentMethod);
                }

                // 处理lambda体
                if (lambda.getBody() instanceof CtExpression) {
                    collectVariablesFromElement((CtExpression<?>) lambda.getBody(), fieldRef, targetField,
                            fieldTypeQualifiedName, currentMethod, true);
                } else if (lambda.getBody() instanceof CtBlock) {
                    collectVariablesFromElement((CtBlock<?>) lambda.getBody(), fieldRef, targetField,
                            fieldTypeQualifiedName, currentMethod, true);
                }
            }

            // 处理return语句
            if (element instanceof CtReturn) {
                CtReturn<?> returnStmt = (CtReturn<?>) element;
                collectVariablesFromElement(returnStmt.getReturnedExpression(), fieldRef, targetField,
                        fieldTypeQualifiedName, currentMethod, isInLambda);
            }

            // 处理赋值语句
            if (element instanceof CtAssignment) {
                CtAssignment<?, ?> assignment = (CtAssignment<?, ?>) element;
                collectVariablesFromElement(assignment.getAssignment(), fieldRef, targetField,
                        fieldTypeQualifiedName, currentMethod, isInLambda);
            }

            // 处理局部变量声明
            if (element instanceof CtLocalVariable) {
                CtLocalVariable<?> localVar = (CtLocalVariable<?>) element;
                if (localVar.getAssignment() != null) {
                    collectVariablesFromElement(localVar.getAssignment(), fieldRef, targetField,
                            fieldTypeQualifiedName, currentMethod, isInLambda);
                }
            }

            // 递归分析所有子元素
            for (CtElement child : element.getDirectChildren()) {
                collectVariablesFromElement(child, fieldRef, targetField,
                        fieldTypeQualifiedName, currentMethod, isInLambda);
            }
        } finally {
            // 移除处理标记
            processingElements.get().remove(element);
        }
    }

    /**
     * 确定lambda参数的来源是否为fetch调用
     */
    private static void determineParameterOrigin(CtParameter<?> param, CtMethod<?> currentMethod) {
        CtElement parent = param.getParent();
        if (parent instanceof CtLambda) {
            CtLambda<?> lambda = (CtLambda<?>) parent;
            CtElement lambdaParent = lambda.getParent();

            // 处理stream操作中的lambda，如filter、map等
            if (lambdaParent instanceof CtInvocation) {
                CtInvocation<?> streamInvocation = (CtInvocation<?>) lambdaParent;
                CtExpression<?> targetExpr = streamInvocation.getTarget();

                // 分析stream的来源
                if (targetExpr instanceof CtInvocation) {
                    CtInvocation<?> targetInvocation = (CtInvocation<?>) targetExpr;
                    // 处理如list.stream()的调用
                    if ("stream".equals(targetInvocation.getExecutable().getSimpleName())) {
                        CtExpression<?> streamSource = targetInvocation.getTarget();
                        if (streamSource instanceof CtVariableAccess) {
                            CtVariableAccess<?> varAccess = (CtVariableAccess<?>) streamSource;
                            CtVariableReference<?> varRef = varAccess.getVariable();

                            // 通过变量引用而非变量名查找，解决变量名重复问题
                            Optional<TrackedVariable> trackedVarOpt = currentTrackedVariables.stream()
                                    .filter(var -> isSameVariable(var.originInvocation, varRef))
                                    .findFirst();

                            if (trackedVarOpt.isPresent()) {
                                TrackedVariable trackedVar = trackedVarOpt.get();
                                // 使用唯一ID创建追踪变量
                                String uniqueId = "lambda_param_" + System.identityHashCode(param);
                                currentTrackedVariables.add(new TrackedVariable(
                                        uniqueId,
                                        trackedVar.originInvocation,
                                        currentMethod,
                                        param.getType(),
                                        trackedVar.fetchMethodFullPath
                                ));
                                System.out.println("    关联lambda参数: " + param.getSimpleName() +
                                        " 到 fetch方法: " + trackedVar.fetchMethodFullPath);
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 检查两个变量是否为同一个引用，而非仅名称相同
     */
    private static boolean isSameVariable(CtInvocation<?> originInvocation, CtVariableReference<?> varRef) {
        // 检查变量是否来自原始调用的赋值
        CtElement parent = originInvocation.getParent();

        // 情况1: 原始调用赋值给局部变量
        if (parent instanceof CtLocalVariable) {
            CtLocalVariable<?> localVar = (CtLocalVariable<?>) parent;
            return localVar.getReference().equals(varRef);
        }
        // 情况2: 原始调用赋值给已有变量
        else if (parent instanceof CtAssignment && ((CtAssignment<?, ?>) parent).getAssignment() == originInvocation) {
            CtAssignment<?, ?> assignment = (CtAssignment<?, ?>) parent;
            if (assignment.getAssigned() instanceof CtVariableAccess) {
                CtVariableAccess<?> varAccess = (CtVariableAccess<?>) assignment.getAssigned();
                return varAccess.getVariable().equals(varRef);
            }
        }

        return false;
    }

    /**
     * 检查并收集获取对象的方法调用
     */
    private static void checkAndCollectFetchInvocation(CtInvocation<?> invocation, CtFieldReference<?> fieldRef,
                                                       CtField<?> targetField, String fieldTypeQualifiedName,
                                                       CtMethod<?> currentMethod, boolean isInLambda) {
        // 检查调用目标是否是注入字段
        if (invocation.getTarget() instanceof CtVariableAccess) {
            CtVariableAccess<?> varAccess = (CtVariableAccess<?>) invocation.getTarget();
            if (varAccess.getVariable().equals(fieldRef)) {

                CtExecutableReference<?> executable = invocation.getExecutable();
                String methodName = executable.getSimpleName();

                if (isFetchMethod(methodName)) {
                    String fetchMethodFullPath = fieldTypeQualifiedName + "." + methodName;

                    String context = isInLambda ? " (在lambda表达式中)" : "";
                    String invocationInfo = String.format(
                            "在方法 %s() 第 %d 行: %s.%s()%s",
                            currentMethod.getSimpleName(),
                            invocation.getPosition().getLine(),
                            targetField.getSimpleName(),
                            methodName,
                            context
                    );
                    System.out.println("\n  发现获取对象的方法调用: " + invocationInfo);
                    System.out.println("    获取路径: " + fetchMethodFullPath);

                    analysisResults.putIfAbsent(fetchMethodFullPath, new HashSet<>());
                    collectVariableFromInvocation(invocation, methodName, currentMethod, fetchMethodFullPath);
                }
            }
        }
    }

    /**
     * 从方法调用中收集变量信息，使用唯一ID标识变量
     */
    private static void collectVariableFromInvocation(CtInvocation<?> invocation, String methodName,
                                                      CtMethod<?> originMethod, String fetchMethodFullPath) {
        CtElement parent = invocation.getParent();
        CtTypeReference<?> varType = invocation.getType();
        // 使用调用的哈希码和位置生成唯一ID，不依赖变量名
        String uniqueId = "var_" + System.identityHashCode(invocation) + "_" +
                invocation.getPosition().getLine() + "_" +
                invocation.getPosition().getColumn();

        // 处理赋值给局部变量
        if (parent instanceof CtLocalVariable) {
            CtLocalVariable<?> localVar = (CtLocalVariable<?>) parent;
            currentTrackedVariables.add(new TrackedVariable(uniqueId, invocation, originMethod, varType, fetchMethodFullPath));
            System.out.println("    结果赋值给局部变量: " + localVar.getSimpleName() + "，开始追踪该变量");
        }
        // 处理赋值给已有变量
        else if (parent instanceof CtAssignment && ((CtAssignment<?, ?>) parent).getAssignment() == invocation) {
            CtAssignment<?, ?> assignment = (CtAssignment<?, ?>) parent;
            if (assignment.getAssigned() instanceof CtVariableAccess) {
                CtVariableAccess<?> varAccess = (CtVariableAccess<?>) assignment.getAssigned();
                currentTrackedVariables.add(new TrackedVariable(uniqueId, invocation, originMethod, varType, fetchMethodFullPath));
                System.out.println("    结果赋值给变量: " + varAccess.getVariable().getSimpleName() + "，开始追踪该变量");
            }
        }
        // 处理作为return语句的返回值
        else if (parent instanceof CtReturn) {
            System.out.println("    结果作为返回值返回");
        }
        // 处理作为其他方法的参数
        else if (parent instanceof CtExpression && parent.getParent() instanceof CtInvocation) {
            CtInvocation<?> parentInvocation = (CtInvocation<?>) parent.getParent();
            System.out.println("    结果作为参数传递给: " + parentInvocation.getExecutable().getSimpleName() + "()");
        }
        // 处理链式调用中的中间结果
        else if (parent instanceof CtInvocation) {
            System.out.println("    结果用于链式调用，开始追踪");
            currentTrackedVariables.add(new TrackedVariable(uniqueId, invocation, originMethod, varType, fetchMethodFullPath));
        }
    }

    /**
     * 分析所有方法中追踪变量的get方法调用
     */
    private static void analyzeGetMethodCallsInAllMethods(CtClass<?> ctClass) {
        if (currentTrackedVariables.isEmpty()) {
            return;
        }

        for (CtMethod<?> method : ctClass.getMethods()) {
            if (method.hasModifier(ModifierKind.STATIC) || method.getBody() == null) {
                continue;
            }

            // 重置处理元素集合
            processingElements.get().clear();
            analyzeGetCallsInElement(method.getBody(), method, false);
        }
    }

    /**
     * 在元素中分析追踪变量的get方法调用，增加循环检测防止栈溢出
     */
    private static void analyzeGetCallsInElement(CtElement element,
                                                 CtMethod<?> currentMethod, boolean isInLambda) {
        // 检查是否已处理过该元素，防止循环引用导致栈溢出
        if (element == null || processingElements.get().contains(element)) {
            return;
        }

        // 标记当前元素为正在处理
        processingElements.get().add(element);

        try {
            // 处理方法调用
            if (element instanceof CtInvocation) {
                CtInvocation<?> invocation = (CtInvocation<?>) element;
                checkForTrackedVariableGetCall(invocation, currentMethod, isInLambda);
            }

            // 增强lambda处理
            if (element instanceof CtLambda) {
                CtLambda<?> lambda = (CtLambda<?>) element;
                if (lambda.getBody() instanceof CtExpression) {
                    analyzeGetCallsInElement((CtExpression<?>) lambda.getBody(), currentMethod, true);
                } else if (lambda.getBody() instanceof CtBlock) {
                    analyzeGetCallsInElement((CtBlock<?>) lambda.getBody(), currentMethod, true);
                }
            }

            // 处理方法调用作为表达式的情况（如链式调用）
            if (element instanceof CtExpression && element.getParent() instanceof CtInvocation) {
                CtInvocation<?> parentInvocation = (CtInvocation<?>) element.getParent();
                analyzeGetCallsInElement(parentInvocation, currentMethod, isInLambda);
            }

            // 处理方法调用作为返回值
            if (element instanceof CtReturn) {
                CtReturn<?> returnStmt = (CtReturn<?>) element;
                analyzeGetCallsInElement(returnStmt.getReturnedExpression(), currentMethod, isInLambda);
            }

            // 递归分析所有子元素
            for (CtElement child : element.getDirectChildren()) {
                analyzeGetCallsInElement(child, currentMethod, isInLambda);
            }
        } finally {
            // 移除处理标记
            processingElements.get().remove(element);
        }
    }

    /**
     * 检查是否为追踪变量的get方法调用，并提取字段名
     */
    private static void checkForTrackedVariableGetCall(CtInvocation<?> invocation,
                                                       CtMethod<?> currentMethod, boolean isInLambda) {
        // 检查调用目标是否是变量
        if (invocation.getTarget() instanceof CtVariableAccess) {
            CtVariableAccess<?> varAccess = (CtVariableAccess<?>) invocation.getTarget();
            CtVariableReference<?> varRef = varAccess.getVariable();

            // 通过变量引用而非变量名查找，解决变量名重复问题
            Optional<TrackedVariable> trackedVarOpt = currentTrackedVariables.stream()
                    .filter(var -> isSameVariable(var.originInvocation, varRef))
                    .findFirst();

            if (trackedVarOpt.isPresent()) {
                processTrackedVariableGetCall(invocation, trackedVarOpt.get(), currentMethod, isInLambda);
                return;
            }
        }

        // 检查调用目标是否是方法调用（处理通过方法返回的对象）
        if (invocation.getTarget() instanceof CtInvocation) {
            CtInvocation<?> targetInvocation = (CtInvocation<?>) invocation.getTarget();
            CtExecutableReference<?> targetExecutable = targetInvocation.getExecutable();
            String methodKey = targetExecutable.getDeclaringType().getQualifiedName() + "." + targetExecutable.getSimpleName();

            // 检查是否是返回fetch对象的方法
            if (methodReturnFetchPaths.containsKey(methodKey)) {
                String fetchPath = methodReturnFetchPaths.get(methodKey);
                CtExecutableReference<?> executable = invocation.getExecutable();
                String methodName = executable.getSimpleName();

                if (methodName.startsWith(GET_METHOD_PREFIX) && methodName.length() > GET_METHOD_PREFIX.length()) {
                    String fieldName = extractFieldNameFromGetMethod(methodName);
                    analysisResults.computeIfAbsent(fetchPath, k -> new HashSet<>()).add(fieldName);

                    checkFieldInJsonConfig(fetchPath, fieldName, invocation);

                    String usageInfo = String.format(
                            "    检测到get方法调用: %s()返回对象.%s() -> 字段: %s %s",
                            targetExecutable.getSimpleName(),
                            methodName,
                            fieldName,
                            isInLambda ? " (在lambda表达式中)" : ""
                    );
                    System.out.println(usageInfo);
                }
            }
        }
    }

    /**
     * 处理追踪变量的get方法调用
     */
    private static void processTrackedVariableGetCall(CtInvocation<?> invocation, TrackedVariable trackedVar,
                                                      CtMethod<?> currentMethod, boolean isInLambda) {
        CtExecutableReference<?> executable = invocation.getExecutable();
        String methodName = executable.getSimpleName();

        if (methodName.startsWith(GET_METHOD_PREFIX) && methodName.length() > GET_METHOD_PREFIX.length()) {
            String fieldName = extractFieldNameFromGetMethod(methodName);
            analysisResults.get(trackedVar.fetchMethodFullPath).add(fieldName);

            checkFieldInJsonConfig(trackedVar.fetchMethodFullPath, fieldName, invocation);

            String originMethodName = trackedVar.originMethod.getSimpleName();
            String context = isInLambda ? " (在lambda表达式中)" : "";

            String usageInfo = String.format(
                    "    检测到get方法调用: 追踪对象.%s() -> 字段: %s %s",
                    methodName,
                    fieldName,
                    context
            );
            System.out.println(usageInfo);
        }
    }

    /**
     * 检查字段是否在JSON配置中存在
     */
    private static void checkFieldInJsonConfig(String fullMethod, String fieldName, CtInvocation<?> invocation) {
        if (jsonConfigMap.containsKey(fullMethod)) {
            MapperConfig config = jsonConfigMap.get(fullMethod);
            if (config.getFields() == null || !config.getFields().contains(fieldName)) {
                System.out.println("[WARNING] 字段未在 SQL 中声明，但在代码中被访问：");
                System.out.println("  - Mapper方法: " + fullMethod);
                System.out.println("  - 返回对象: " + config.getPoClass());
                System.out.println("  - 字段: " + fieldName);
                System.out.println("  - 位置信息: 行 " + invocation.getPosition().getLine());
            }
        }
    }

    /**
     * 从get方法名中提取字段名
     */
    private static String extractFieldNameFromGetMethod(String methodName) {
        if (methodName.startsWith(GET_METHOD_PREFIX) && methodName.length() > GET_METHOD_PREFIX.length()) {
            String field = methodName.substring(GET_METHOD_PREFIX.length());
            return field.substring(0, 1).toLowerCase() + field.substring(1);
        }
        return methodName;
    }

    /**
     * 判断是否为对象获取方法
     */
    private static boolean isFetchMethod(String methodName) {
        for (String prefix : FETCH_METHOD_PREFIXES) {
            if (methodName.startsWith(prefix) && methodName.length() > prefix.length()) {
                return true;
            }
        }
        return false;
    }
}



