package com.baidu.cloudsecurity.service;



import org.springframework.core.io.ClassPathResource;
import spoon.Launcher;
import spoon.reflect.code.*;
import spoon.reflect.declaration.*;
import spoon.reflect.factory.Factory;
import spoon.reflect.reference.CtExecutableReference;
import spoon.reflect.reference.CtFieldReference;
import spoon.reflect.reference.CtTypeReference;
import spoon.reflect.reference.CtVariableReference;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class ResourceTrackerWithJsonValidation {

    // 方法名前缀集合，用于判断是否为对象获取方法
    private static final Set<String> FETCH_METHOD_PREFIXES = new HashSet<>(Arrays.asList("select", "get", "query"));
    // 用于判断是否为后续需要追踪的get方法
    private static final String GET_METHOD_PREFIX = "get";

    // 存储分析结果的映射：获取对象的完整路径 -> 关联的get字段列表
    private static Map<String, Set<String>> analysisResults = new HashMap<>();

    // 存储JSON配置中的映射信息
    private static Map<String, MapperConfig> jsonConfigMap = new HashMap<>();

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

    // 存储所有需要追踪的变量信息
    private static class TrackedVariable {
        String varName;
        CtInvocation<?> originInvocation;
        CtMethod<?> originMethod;
        CtTypeReference<?> varType;
        String fetchMethodFullPath; // 获取对象的完整路径

        TrackedVariable(String varName, CtInvocation<?> originInvocation,
                        CtMethod<?> originMethod, CtTypeReference<?> varType,
                        String fetchMethodFullPath) {
            this.varName = varName;
            this.originInvocation = originInvocation;
            this.originMethod = originMethod;
            this.varType = varType;
            this.fetchMethodFullPath = fetchMethodFullPath;
        }
    }

    public static void main(String[] args) throws Exception {
        // 加载JSON配置文件

        loadJsonConfig(Paths.get(new ClassPathResource("mapper/mapper-select-fields.json").getURI()).toString());

        // 初始化Spoon启动器
        Launcher launcher = new Launcher();

        // 添加要分析的Java文件或目录
        String path = "/Users/dongyangwei/IdeaProjects/springcloud/cloud-security/src/main/java/com/baidu/cloudsecurity/test";
        launcher.addInputResource(path);

        // 构建抽象语法树
        launcher.buildModel();

        // 获取Spoon工厂
        Factory factory = launcher.getFactory();

        // 遍历所有类
        for (CtType<?> ctType : factory.Class().getAll()) {
            // 只处理类类型，跳过接口、枚举等
            if (ctType instanceof CtClass<?>) {
                CtClass<?> ctClass = (CtClass<?>) ctType;
                System.out.println("===== 分析类: " + ctClass.getQualifiedName() + " =====");

                // 查找所有被@Resource或@Autowired注解的字段
                List<CtField<?>> injectedFields = findInjectedFields(ctClass);

                for (CtField<?> field : injectedFields) {
                    System.out.println("\n【注入字段】: " + field.getSimpleName() +
                            " (" + field.getType().getSimpleName() + ")");

                    // 收集所有需要追踪的变量
                    List<TrackedVariable> trackedVariables = new ArrayList<>();

                    // 第一步：收集所有通过注入字段获取的变量
                    collectTrackedVariables(ctClass, field, trackedVariables);

                    // 第二步：分析这些变量在所有方法中的get方法调用
                    analyzeGetMethodCallsInAllMethods(ctClass, trackedVariables);

                    if (trackedVariables.isEmpty()) {
                        System.out.println("  未发现该字段调用select/get/query开头的方法");
                    }
                }
            }
        }

        // 输出最终的结构化分析结果
        printAnalysisResults();

        // 验证分析结果与JSON配置的一致性
        validateAgainstJsonConfig();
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

            // 检查该方法是否在JSON配置中存在
            if (jsonConfigMap.containsKey(fullMethod)) {
                MapperConfig config = jsonConfigMap.get(fullMethod);
                Set<String> declaredFields = new HashSet<>(config.getFields());

                // 找出在代码中使用但未在JSON中声明的字段
                for (String field : usedFields) {
                    if (!declaredFields.contains(field)) {
                        System.out.println("[WARNING] 字段未在 SQL 中声明，但在代码中被访问：");
                        System.out.println("  - Mapper方法: " + fullMethod);
                        System.out.println("  - 返回对象: " + config.getPoClass());
                        System.out.println("  - 字段: " + field);
                    }
                }

                // 可选：检查在JSON中声明但代码中未使用的字段
//                for (String field : declaredFields) {
//                    if (!usedFields.contains(field)) {
//                        System.out.println("[INFO] 字段在 SQL 中声明，但未在代码中被使用：");
//                        System.out.println("  - Mapper方法: " + fullMethod);
//                        System.out.println("  - 返回对象: " + config.getPoClass());
//                        System.out.println("  - 字段: " + field);
//                    }
//                }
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
     * 查找类中所有被@Resource或@Autowired注解的字段
     */
    private static List<CtField<?>> findInjectedFields(CtClass<?> ctClass) {
        List<CtField<?>> result = new ArrayList<>();

        for (CtField<?> field : ctClass.getFields()) {
            // 检查字段是否有@Resource或@Autowired注解
            if (hasAnnotation(field, "javax.annotation.Resource") ||
                    hasAnnotation(field, "org.springframework.beans.factory.annotation.Autowired") ||
                    hasAnnotation(field, "jakarta.annotation.Resource")) {
                // 排除静态字段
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
    private static void collectTrackedVariables(CtClass<?> ctClass, CtField<?> targetField,
                                                List<TrackedVariable> trackedVariables) {
        CtFieldReference<?> fieldRef = targetField.getReference();
        String fieldTypeQualifiedName = targetField.getType().getQualifiedName();

        // 遍历类中的所有方法
        for (CtMethod<?> method : ctClass.getMethods()) {
            // 跳过静态方法
            if (method.hasModifier(ModifierKind.STATIC)) {
                continue;
            }

            // 分析方法中的所有元素，收集需要追踪的变量
            collectVariablesFromElement(method.getBody(), fieldRef, targetField,
                    fieldTypeQualifiedName, method, trackedVariables, false);
        }
    }

    /**
     * 从元素中递归收集需要追踪的变量
     */
    private static void collectVariablesFromElement(CtElement element, CtFieldReference<?> fieldRef,
                                                    CtField<?> targetField, String fieldTypeQualifiedName,
                                                    CtMethod<?> currentMethod, List<TrackedVariable> trackedVariables,
                                                    boolean isInLambda) {
        if (element == null) {
            return;
        }

        // 检查是否为对象获取方法调用 (select/get/query开头)
        if (element instanceof CtInvocation) {
            CtInvocation<?> invocation = (CtInvocation<?>) element;
            checkAndCollectFetchInvocation(invocation, fieldRef, targetField,
                    fieldTypeQualifiedName, currentMethod,
                    trackedVariables, isInLambda);
        }

        // 处理lambda表达式
        if (element instanceof CtLambda) {
            CtLambda<?> lambda = (CtLambda<?>) element;
            if (lambda.getBody() instanceof CtExpression) {
                collectVariablesFromElement((CtExpression<?>) lambda.getBody(), fieldRef, targetField,
                        fieldTypeQualifiedName, currentMethod,
                        trackedVariables, true);
            } else if (lambda.getBody() instanceof CtBlock) {
                collectVariablesFromElement((CtBlock<?>) lambda.getBody(), fieldRef, targetField,
                        fieldTypeQualifiedName, currentMethod,
                        trackedVariables, true);
            }
        }

        // 处理return语句
        if (element instanceof CtReturn) {
            CtReturn<?> returnStmt = (CtReturn<?>) element;
            collectVariablesFromElement(returnStmt.getReturnedExpression(), fieldRef, targetField,
                    fieldTypeQualifiedName, currentMethod,
                    trackedVariables, isInLambda);
        }

        // 递归分析所有子元素
        for (CtElement child : element.getDirectChildren()) {
            collectVariablesFromElement(child, fieldRef, targetField,
                    fieldTypeQualifiedName, currentMethod,
                    trackedVariables, isInLambda);
        }
    }

    /**
     * 检查并收集获取对象的方法调用
     */
    private static void checkAndCollectFetchInvocation(CtInvocation<?> invocation, CtFieldReference<?> fieldRef,
                                                       CtField<?> targetField, String fieldTypeQualifiedName,
                                                       CtMethod<?> currentMethod, List<TrackedVariable> trackedVariables,
                                                       boolean isInLambda) {
        // 检查调用目标是否是注入字段
        if (invocation.getTarget() instanceof CtVariableAccess) {
            CtVariableAccess<?> varAccess = (CtVariableAccess<?>) invocation.getTarget();
            if (varAccess.getVariable().equals(fieldRef)) {

                CtExecutableReference<?> executable = invocation.getExecutable();
                String methodName = executable.getSimpleName();

                // 检查方法名是否为对象获取方法
                if (isFetchMethod(methodName)) {
                    String fetchMethodFullPath = fieldTypeQualifiedName + "." + methodName;
                    if (!analysisResults.containsKey(fetchMethodFullPath)) return;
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
                    collectVariableFromInvocation(invocation, methodName, currentMethod,
                            trackedVariables, fetchMethodFullPath);
                }
            }
        }
    }

    /**
     * 从方法调用中收集变量信息
     */
    private static void collectVariableFromInvocation(CtInvocation<?> invocation, String methodName,
                                                      CtMethod<?> originMethod, List<TrackedVariable> trackedVariables,
                                                      String fetchMethodFullPath) {
        CtElement parent = invocation.getParent();
        CtTypeReference<?> varType = invocation.getType();

        if (parent instanceof CtLocalVariable) {
            CtLocalVariable<?> localVar = (CtLocalVariable<?>) parent;
            String varName = localVar.getSimpleName();
            trackedVariables.add(new TrackedVariable(varName, invocation, originMethod, varType, fetchMethodFullPath));
            System.out.println("    结果赋值给局部变量: " + varName);
        } else if (parent instanceof CtAssignment && ((CtAssignment<?, ?>) parent).getAssignment() == invocation) {
            CtAssignment<?, ?> assignment = (CtAssignment<?, ?>) parent;
            if (assignment.getAssigned() instanceof CtVariableAccess) {
                CtVariableAccess<?> varAccess = (CtVariableAccess<?>) assignment.getAssigned();
                String varName = varAccess.getVariable().getSimpleName();
                trackedVariables.add(new TrackedVariable(varName, invocation, originMethod, varType, fetchMethodFullPath));
                System.out.println("    结果赋值给变量: " + varName);
            }
        } else if (parent instanceof CtReturn) {
            System.out.println("    结果作为返回值返回");
        } else if (parent instanceof CtExpression && parent.getParent() instanceof CtInvocation) {
            CtInvocation<?> parentInvocation = (CtInvocation<?>) parent.getParent();
            System.out.println("    结果作为参数传递给: " + parentInvocation.getExecutable().getSimpleName() + "()");
        }
    }

    /**
     * 分析所有方法中追踪变量的get方法调用
     */
    private static void analyzeGetMethodCallsInAllMethods(CtClass<?> ctClass,
                                                          List<TrackedVariable> trackedVariables) {
        if (trackedVariables.isEmpty()) {
            return;
        }

        for (CtMethod<?> method : ctClass.getMethods()) {
            if (method.hasModifier(ModifierKind.STATIC)) {
                continue;
            }

            analyzeGetCallsInElement(method.getBody(), trackedVariables, method, false);
        }
    }

    /**
     * 在元素中分析追踪变量的get方法调用，包括lambda表达式
     */
    private static void analyzeGetCallsInElement(CtElement element,
                                                 List<TrackedVariable> trackedVariables,
                                                 CtMethod<?> currentMethod, boolean isInLambda) {
        if (element == null) {
            return;
        }

        if (element instanceof CtInvocation) {
            CtInvocation<?> invocation = (CtInvocation<?>) element;
            checkForTrackedVariableGetCall(invocation, trackedVariables, currentMethod, isInLambda);
        }

        if (element instanceof CtLambda) {
            CtLambda<?> lambda = (CtLambda<?>) element;
            if (lambda.getBody() instanceof CtExpression) {
                analyzeGetCallsInElement((CtExpression<?>) lambda.getBody(), trackedVariables, currentMethod, true);
            } else if (lambda.getBody() instanceof CtBlock) {
                analyzeGetCallsInElement((CtBlock<?>) lambda.getBody(), trackedVariables, currentMethod, true);
            }
        }

        for (CtElement child : element.getDirectChildren()) {
            analyzeGetCallsInElement(child, trackedVariables, currentMethod, isInLambda);
        }
    }

    /**
     * 检查是否为追踪变量的get方法调用，并提取字段名
     */
    private static void checkForTrackedVariableGetCall(CtInvocation<?> invocation,
                                                       List<TrackedVariable> trackedVariables,
                                                       CtMethod<?> currentMethod, boolean isInLambda) {
        if (invocation.getTarget() instanceof CtVariableAccess) {
            CtVariableAccess<?> varAccess = (CtVariableAccess<?>) invocation.getTarget();
            CtVariableReference<?> varRef = varAccess.getVariable();
            String varName = varRef.getSimpleName();

            Optional<TrackedVariable> trackedVarOpt = trackedVariables.stream()
                    .filter(var -> var.varName.equals(varName))
                    .findFirst();

            if (trackedVarOpt.isPresent()) {
                TrackedVariable trackedVar = trackedVarOpt.get();
                CtExecutableReference<?> executable = invocation.getExecutable();
                String methodName = executable.getSimpleName();

                if (methodName.startsWith(GET_METHOD_PREFIX) && methodName.length() > GET_METHOD_PREFIX.length()) {
                    String fieldName = extractFieldNameFromGetMethod(methodName);
                    analysisResults.get(trackedVar.fetchMethodFullPath).add(fieldName);

                    // 检查该字段是否在JSON配置中存在
                    checkFieldInJsonConfig(trackedVar.fetchMethodFullPath, fieldName, invocation);

                    String originMethodName = trackedVar.originMethod.getSimpleName();
                    String context = isInLambda ? " (在lambda表达式中)" : "";
                    String locationInfo = currentMethod.getSimpleName().equals(originMethodName)
                            ? "同一方法中"
                            : "方法 " + currentMethod.getSimpleName() + "() 中";

                    String usageInfo = String.format(
                            "    检测到get方法调用: %s.%s() -> 字段: %s %s",
                            varName,
                            methodName,
                            fieldName,
                            context
                    );
                    System.out.println(usageInfo);
                }
            }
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

