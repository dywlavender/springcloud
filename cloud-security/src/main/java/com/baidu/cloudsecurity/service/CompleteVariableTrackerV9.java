package com.baidu.cloudsecurity.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.springframework.core.io.ClassPathResource;
import spoon.Launcher;
import spoon.reflect.code.*;
import spoon.reflect.declaration.*;
import spoon.reflect.factory.Factory;
import spoon.reflect.reference.CtExecutableReference;
import spoon.reflect.reference.CtFieldReference;
import spoon.reflect.reference.CtTypeReference;
import spoon.reflect.reference.CtVariableReference;
import spoon.reflect.visitor.filter.TypeFilter;

import java.io.File;
import java.io.FileReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/** 完全版
 * 变量追踪与数据源关联分析器
 * 功能：追踪从fetch调用（selectXXX、getXXX等）获取的数据在代码中的传递路径，
 * 即使变量名在方法间传递时发生变化也能保持追踪，并避免重复记录和警告
 */
public class CompleteVariableTrackerV9 {

    // 方法名前缀集合，用于判断是否为数据获取方法
    private static final Set<String> FETCH_METHOD_PREFIXES = new HashSet<>(Arrays.asList("select", "get", "query"));
    // 用于判断是否为需要追踪的getter方法
    private static final String GET_METHOD_PREFIX = "get";

    // 存储分析结果的映射：获取数据的方法路径 -> 关联的字段列表
    private static Map<String, Set<String>> analysisResults = new HashMap<>();

    // 存储JSON配置中的映射信息（方法与字段的对应关系）
    private static Map<String, MapperConfig> jsonConfigMap = new HashMap<>();

    // 存储方法返回值与数据获取方法的映射
    private static Map<String, String> methodReturnFetchPaths = new HashMap<>();

    // 存储所有数据源信息
    private static List<DataSource> allDataSources = new ArrayList<>();

    // 线程局部变量：存储当前上下文中的变量与数据源绑定关系
    private static ThreadLocal<List<VariableBinding>> variableBindings = ThreadLocal.withInitial(ArrayList::new);

    // 线程局部变量：存储Lambda参数与数据源的映射关系
    private static ThreadLocal<List<LambdaParamMapping>> lambdaParamMappings = ThreadLocal.withInitial(ArrayList::new);

    // 线程局部变量：存储方法参数与数据源的映射关系（用于跨方法追踪）
    private static ThreadLocal<List<MethodParamMapping>> methodParamMappings = ThreadLocal.withInitial(ArrayList::new);

    // 线程局部变量：用于防止递归分析时的元素重复处理
    private static final ThreadLocal<Set<CtElement>> processingElements = ThreadLocal.withInitial(HashSet::new);

    // 线程局部变量：记录已处理的get调用位置，防止重复警告
    private static ThreadLocal<Set<String>> processedGetCalls = ThreadLocal.withInitial(HashSet::new);

    // 新增：用于缓存已分析的方法，避免重复处理
    private static ThreadLocal<Set<CtElement>> analyzedMethods = ThreadLocal.withInitial(HashSet::new);

    // 扫描统计：记录扫描的元素类型和数量
    private static final Map<String, Integer> scanStatistics = new HashMap<>();
    
    // get调用处理统计
    private static int getCallProcessCount = 0;
    
    // 方法调用扫描统计
    private static int methodCallScanCount = 0;
    
    // 性能优化配置：是否启用预检查过滤（在性能和准确性之间平衡）
    private static final boolean ENABLE_PRECHECK_FILTER = true; // 临时禁用，确保功能完整性

    // 目标方法解析缓存与层级缓存
    private static final Map<String, CtMethod<?>> RESOLVED_METHOD_CACHE = new HashMap<>();
    private static final Set<String> RESOLVE_NEGATIVE_CACHE = new HashSet<>();
    private static final Map<String, List<CtType<?>>> TYPE_HIERARCHY_CACHE = new HashMap<>();

    // 分析范围控制：允许的源码路径前缀（为空表示不限制）
    private static final Set<String> ALLOWED_SOURCE_PATH_PREFIXES = new HashSet<>();

    /**
     * JSON配置映射类
     * 存储方法与返回对象字段的对应关系
     */
    private static class MapperConfig {
        private String poClass;      // 持久化对象类名
        private List<String> fields; // 该方法返回的字段列表

        public String getPoClass() { return poClass; }
        public void setPoClass(String poClass) { this.poClass = poClass; }
        public List<String> getFields() { return fields; }
        public void setFields(List<String> fields) { this.fields = fields; }
    }

    /**
     * 数据源类
     * 代表一个数据获取操作的源头，独立于变量名存在
     */
    private static class DataSource {
        String uniqueId;                // 数据源全局唯一标识
        CtInvocation<?> originInvocation; // 起源的fetch调用
        CtTypeReference<?> dataType;    // 数据类型
        String fetchMethodFullPath;     // 对应的fetch方法完整路径

        DataSource(String uniqueId, CtInvocation<?> originInvocation,
                   CtTypeReference<?> dataType, String fetchMethodFullPath) {
            this.uniqueId = uniqueId;
            this.originInvocation = originInvocation;
            this.dataType = dataType;
            this.fetchMethodFullPath = fetchMethodFullPath;
        }

        /**
         * 判断是否为同一数据源
         * 基于调用位置和方法路径判断，确保同一行的同一调用不会被重复创建
         */
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            DataSource that = (DataSource) o;
            return Objects.equals(originInvocation.getPosition(), that.originInvocation.getPosition()) &&
                    Objects.equals(fetchMethodFullPath, that.fetchMethodFullPath);
        }

        @Override
        public int hashCode() {
            return Objects.hash(originInvocation.getPosition(), fetchMethodFullPath);
        }
    }

    /**
     * 变量绑定类
     * 建立变量与数据源之间的关联关系
     */
    private static class VariableBinding {
        CtVariableReference<?> varRef;  // 变量引用（用于精确匹配）
        String dataSourceId;            // 关联的数据源ID
        CtMethod<?> currentMethod;      // 变量所在的方法（用于作用域区分）

        VariableBinding(CtVariableReference<?> varRef, String dataSourceId, CtMethod<?> currentMethod) {
            this.varRef = varRef;
            this.dataSourceId = dataSourceId;
            this.currentMethod = currentMethod;
        }
    }

    /**
     * Lambda参数映射类
     * 记录Lambda表达式参数与数据源的关联
     */
    private static class LambdaParamMapping {
        CtParameter<?> param;       // Lambda参数
        String dataSourceId;        // 关联的数据源ID

        LambdaParamMapping(CtParameter<?> param, String dataSourceId) {
            this.param = param;
            this.dataSourceId = dataSourceId;
        }
    }

    /**
     * 方法参数映射类
     * 记录方法调用时参数与数据源的映射关系（用于跨方法追踪）
     */
    private static class MethodParamMapping {
        CtMethod<?> targetMethod;   // 目标方法
        int paramIndex;             // 参数索引
        String dataSourceId;        // 关联的数据源ID

        MethodParamMapping(CtMethod<?> targetMethod, int paramIndex, String dataSourceId) {
            this.targetMethod = targetMethod;
            this.paramIndex = paramIndex;
            this.dataSourceId = dataSourceId;
        }
    }

    public static void main(String[] args) throws Exception{
        String srcPath = "/Users/dongyangwei/IdeaProjects/springcloud/cloud-security/src/main/java/com/baidu/cloudsecurity/test";
        String jsonPath = Paths.get(new ClassPathResource("mapper/mapper-select-fields.json").getURI()).toString();
        loadJsonConfig(jsonPath);

        // 配置分析范围白名单：将源码根路径加入，避免扫描JDK/三方依赖
        ALLOWED_SOURCE_PATH_PREFIXES.clear();
        ALLOWED_SOURCE_PATH_PREFIXES.add("/Users/dongyangwei/IdeaProjects/springcloud/cloud-security/src/main/java/");

        // 初始化Spoon启动器（用于代码分析）
        Launcher launcher = new Launcher();
        // 在多模块/依赖不完整的情况下，开启 noClasspath 以提升在通配导入（import xx.*）下的解析鲁棒性
        launcher.getEnvironment().setNoClasspath(true);
        launcher.addInputResource(srcPath); // 扫描整个模块源码
        launcher.buildModel();
        Factory factory = launcher.getFactory();

        // 收集方法返回的fetch路径映射
        collectMethodReturnFetchPaths(factory);

        // 性能优化说明：
        // 1. 将get调用分析集成到第一次扫描中，避免重复扫描
        // 2. 只扫描与变量追踪相关的必要元素，减少递归深度
        // 3. 使用智能递归控制，避免遍历无关代码结构
        // 4. 添加扫描统计和进度监控

        // 分析所有类
        for (CtType<?> ctType : factory.Class().getAll()) {
            if (ctType instanceof CtClass<?>) {
                CtClass<?> ctClass = (CtClass<?>) ctType;
                System.out.println("===== 分析类: " + ctClass.getQualifiedName() + " =====");

                // 处理注入字段（如@Autowired或@Resource注解的字段）
                List<CtField<?>> injectedFields = findInjectedFields(ctClass);
                for (CtField<?> field : injectedFields) {
                    System.out.println("\n【注入字段】: " + field.getSimpleName() + " (" + safeTypeName(field.getType()) + ")");
                    System.out.println("\n【位置】: " + field.getPosition());
                    String injectedTypeName = safeTypeName(field.getType());
                    if (injectedTypeName == null || !injectedTypeName.contains("Mapper")){
                        continue;
                    }

                    // 重置追踪状态
                    resetTrackingState();

                    // 收集数据源和变量绑定关系
                    collectDataSourcesAndBindings(ctClass, field,factory);

                    System.out.println("    数据源收集完成，共 " + allDataSources.size() + " 个数据源");
                    System.out.println("    变量绑定建立完成，共 " + variableBindings.get().size() + " 个变量绑定");

                    // 分析所有方法中的get调用（确保功能完整性）
                    analyzeGetMethodCallsInAllMethods(ctClass);

                    if (allDataSources.isEmpty()) {
                        System.out.println("  未发现该字段调用select/get/query开头的方法");
                    }
                }
            }
        }

        // 输出分析结果并验证
        printAnalysisResults();
        validateAgainstJsonConfig();

        // 输出扫描统计信息
        printScanStatistics();

        // 清理ThreadLocal资源
        cleanupThreadLocalResources();
    }

    /**
     * 重置追踪状态
     * 清空所有与当前分析字段相关的追踪数据
     */
    private static void resetTrackingState() {
        allDataSources.clear();
        variableBindings.get().clear();
        lambdaParamMappings.get().clear();
        methodParamMappings.get().clear();
        processingElements.get().clear();
        processedGetCalls.get().clear(); // 清理get调用记录
        analyzedMethods.get().clear();
    }

    /**
     * 清理ThreadLocal资源
     * 防止线程池环境下的内存泄漏
     */
    private static void cleanupThreadLocalResources() {
        variableBindings.remove();
        lambdaParamMappings.remove();
        methodParamMappings.remove();
        processingElements.remove();
        processedGetCalls.remove(); // 清理get调用记录的ThreadLocal资源
    }

    /**
     * 收集方法返回的fetch路径
     * 记录哪些方法返回了fetch调用的结果
     */
    private static void collectMethodReturnFetchPaths(Factory factory) {
        for (CtType<?> ctType : factory.Class().getAll()) {
            if (ctType instanceof CtClass<?>) {
                CtClass<?> ctClass = (CtClass<?>) ctType;
                for (CtMethod<?> method : ctClass.getMethods()) {
                    if (method.hasModifier(ModifierKind.STATIC) || method.getBody() == null) continue;

                    // 查找所有return语句
                    List<CtReturn<?>> returnStmts = method.getBody().getElements(new TypeFilter<>(CtReturn.class));
                    for (CtReturn<?> returnStmt : returnStmts) {
                        CtExpression<?> returnedExpr = returnStmt.getReturnedExpression();
                        if (returnedExpr instanceof CtInvocation) {
                            CtInvocation<?> invocation = (CtInvocation<?>) returnedExpr;
                            String fetchPath = getFetchMethodPath(invocation);
                            if (fetchPath != null) {
                                String methodKey = ctClass.getQualifiedName() + "." + method.getSimpleName();
                                methodReturnFetchPaths.put(methodKey, fetchPath);
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 获取fetch方法路径
     * @return 方法的完整路径（包名.类名.方法名）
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
                    return safeTypeName(fieldRef.getType()) + "." + methodName;
                }
            }
        }
        return null;
    }

    /**
     * 加载JSON配置
     * 配置文件中定义了方法与返回字段的对应关系
     */
    private static void loadJsonConfig(String jsonFilePath) {
        try (Reader reader = new FileReader(jsonFilePath)) {
            Gson gson = new Gson();
            Type type = new TypeToken<Map<String, MapperConfig>>(){}.getType();
            jsonConfigMap = gson.fromJson(reader, type);
            System.out.println("成功加载JSON配置，共 " + jsonConfigMap.size() + " 个映射");
        } catch (Exception e) {
            System.err.println("加载JSON配置失败: " + e.getMessage());
        }
    }

    /**
     * 验证分析结果
     * 检查代码中访问的字段是否在JSON配置中声明
     */
    private static void validateAgainstJsonConfig() {
//        System.out.println("\n\n===== 字段使用验证结果 =====");
        for (Map.Entry<String, Set<String>> entry : analysisResults.entrySet()) {
            String fullMethod = entry.getKey();
            Set<String> usedFields = entry.getValue();

            if (jsonConfigMap.containsKey(fullMethod)) {
                MapperConfig config = jsonConfigMap.get(fullMethod);
                Set<String> declaredFields = new HashSet<>(config.getFields() != null ? config.getFields() : Collections.emptyList());

                for (String field : usedFields) {
                    if (!declaredFields.contains(field)) {
//                        System.out.println("[WARNING] 字段未在SQL中声明但被访问：");
//                        System.out.println("  - Mapper方法: " + fullMethod);
//                        System.out.println("  - 返回对象: " + config.getPoClass());
//                        System.out.println("  - 字段: " + field);
                    }
                }
            } else {
                System.out.println("[WARNING] Mapper方法在JSON中未找到：" + fullMethod);
            }
        }
    }

    /**
     * 打印分析结果
     * 以JSON格式输出每个fetch方法对应的字段访问列表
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
     * 打印扫描统计信息
     */
    private static void printScanStatistics() {
        System.out.println("\n\n===== 扫描统计信息 =====");
        System.out.println("扫描的元素类型及数量:");
        scanStatistics.forEach((type, count) -> System.out.println("  - " + type + ": " + count));
        System.out.println("总扫描元素数: " + scanStatistics.values().stream().mapToInt(Integer::intValue).sum());
        System.out.println("扫描的方法调用数: " + methodCallScanCount);
        System.out.println("处理的get调用数: " + getCallProcessCount);
        System.out.println("数据源数量: " + allDataSources.size());
        System.out.println("变量绑定数量: " + variableBindings.get().size());
        System.out.println("预检查过滤状态: " + (ENABLE_PRECHECK_FILTER ? "启用" : "禁用"));
        if (ENABLE_PRECHECK_FILTER) {
            System.out.println("预检查过滤说明: 通过快速扫描方法体，智能跳过不包含get调用的方法，提升扫描效率");
        }
    }

    /**
     * 查找注入字段
     * 识别带有@Autowired或@Resource注解的非静态字段
     */
    private static List<CtField<?>> findInjectedFields(CtClass<?> ctClass) {
        List<CtField<?>> result = new ArrayList<>();
        for (CtField<?> field : ctClass.getFields()) {
            if ((hasAnnotation(field, "jakarta.annotation.Resource") ||
                    hasAnnotation(field, "javax.annotation.Resource") ||
                    hasAnnotation(field, "org.springframework.beans.factory.annotation.Autowired")) &&
                    !field.hasModifier(ModifierKind.STATIC)) {
                result.add(field);
            }
        }
        return result;
    }

    /**
     * 检查字段是否有指定注解
     */
    private static boolean hasAnnotation(CtField<?> field, String annotationClassName) {
        for (CtAnnotation<?> annotation : field.getAnnotations()) {
            String qn = safeQualifiedName(annotation.getType());
            if (annotationClassName.equals(qn)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 收集数据源和变量绑定关系
     * 遍历类中所有方法，识别fetch调用并建立变量与数据源的关联
     */
    private static void collectDataSourcesAndBindings(CtClass<?> ctClass, CtField<?> targetField, Factory factory) {
        CtFieldReference<?> fieldRef = targetField.getReference();
        String fieldTypeQualifiedName = safeTypeName(targetField.getType());

        List<CtMethod<?>> methods = ctClass.getMethods().stream()
                .filter(m -> !m.hasModifier(ModifierKind.STATIC) && m.getBody() != null)
                .collect(Collectors.toList());

        System.out.println("    开始扫描 " + methods.size() + " 个非静态方法...");
        int processedCount = 0;

        for (CtMethod<?> method : methods) {
            processedCount++;
            if (processedCount % 10 == 0) {
                System.out.println("    已处理 " + processedCount + "/" + methods.size() + " 个方法");
            }

            // 重置当前方法的追踪状态
            resetMethodTrackingState();

            // 收集当前方法中的数据源和变量绑定
            collectFromMethodElement(method.getBody(), fieldRef, targetField,
                    fieldTypeQualifiedName, method, factory, new HashMap<>());
        }
        
        System.out.println("    方法扫描完成，共处理 " + processedCount + " 个方法");
    }

    /**
     * 重置当前方法的追踪状态
     */
    private static void resetMethodTrackingState() {
        processingElements.get().clear();
        lambdaParamMappings.get().clear();
        methodParamMappings.get().clear();
        processedGetCalls.get().clear(); // 清理当前方法的get调用记录
    }

    /**
     * 从方法元素中收集数据源和变量绑定
     * 递归处理代码元素，识别fetch调用、变量赋值和方法调用
     */
    private static void collectFromMethodElement(CtElement element, CtFieldReference<?> fieldRef,
                                                 CtField<?> targetField, String fieldTypeQualifiedName,
                                                 CtMethod<?> currentMethod, Factory factory,
                                                 Map<CtParameter<?>, DataSource> paramBindings) {
        if (element == null || processingElements.get().contains(element)) return;
        if (!isInAllowedSource(element)) return;
        processingElements.get().add(element);

        // 性能优化：只处理与变量追踪相关的关键元素类型
        if (isRelevantForVariableTracking(element)) {
            processRelevantElement(element, fieldRef, targetField, fieldTypeQualifiedName, currentMethod, factory, paramBindings);
        }

        // 优化递归：只递归处理必要的子元素，避免遍历无关结构
        processRelevantChildren(element, fieldRef, targetField, fieldTypeQualifiedName, currentMethod, factory, paramBindings);

        processingElements.get().remove(element);
    }

    /**
     * 判断元素是否与变量追踪相关
     * 只处理可能影响变量绑定的关键元素类型
     */
    private static boolean isRelevantForVariableTracking(CtElement element) {
        return element instanceof CtInvocation ||
               element instanceof CtLambda ||
               element instanceof CtAssignment ||
               element instanceof CtLocalVariable ||
               element instanceof CtReturn;
    }

    /**
     * 处理与变量追踪相关的元素
     */
    private static void processRelevantElement(CtElement element, CtFieldReference<?> fieldRef,
                                              CtField<?> targetField, String fieldTypeQualifiedName,
                                              CtMethod<?> currentMethod, Factory factory,
                                              Map<CtParameter<?>, DataSource> paramBindings) {
        // 统计扫描的元素类型
        String elementType = element.getClass().getSimpleName();
        scanStatistics.merge(elementType, 1, Integer::sum);

        try {
            // 处理方法调用（含fetch调用和普通方法调用）
            if (element instanceof CtInvocation) {
                CtInvocation<?> invocation = (CtInvocation<?>) element;

                // 检查是否是fetch调用
                if (isFetchInvocation(invocation, fieldRef)) {
                    handleFetchInvocation(invocation, targetField, fieldTypeQualifiedName, currentMethod);
                }
                // 处理普通方法调用，追踪参数传递
                else {
                    handleMethodInvocation(invocation, currentMethod, fieldRef, targetField, fieldTypeQualifiedName, factory, paramBindings);
                }

                // 注意：get调用分析在第二次专门扫描中进行，确保变量绑定完整
            }

            // 处理Lambda表达式
            if (element instanceof CtLambda) {
                CtLambda<?> lambda = (CtLambda<?>) element;
                // 分析Lambda参数与数据源的关联
                analyzeLambdaParamSources(lambda, currentMethod);
                // 分析Lambda体
                if (lambda.getBody() instanceof CtExpression) {
                    collectFromMethodElement((CtExpression<?>) lambda.getBody(), fieldRef, targetField,
                            fieldTypeQualifiedName, currentMethod, factory, paramBindings);
                } else if (lambda.getBody() instanceof CtBlock) {
                    collectFromMethodElement((CtBlock<?>) lambda.getBody(), fieldRef, targetField,
                            fieldTypeQualifiedName, currentMethod, factory, paramBindings);
                }
            }

            // 处理赋值语句 - 建立变量与数据源的绑定
            if (element instanceof CtAssignment) {
                CtAssignment<?, ?> assignment = (CtAssignment<?, ?>) element;
                handleAssignment(assignment, currentMethod, fieldRef, targetField, fieldTypeQualifiedName);
            }

            // 处理局部变量声明
            if (element instanceof CtLocalVariable) {
                CtLocalVariable<?> localVar = (CtLocalVariable<?>) element;
                // 新增：当局部变量以另一个已绑定变量初始化时，建立同数据源绑定
                if (localVar.getAssignment() instanceof CtVariableAccess) {
                    CtVariableAccess<?> sourceVarAccess = (CtVariableAccess<?>) localVar.getAssignment();
                    CtVariableReference<?> sourceVarRef = sourceVarAccess.getVariable();

                    Optional<VariableBinding> sourceBinding = variableBindings.get().stream()
                            .filter(b -> sameVariableRef(b.varRef, sourceVarRef) &&
                                    (b.currentMethod == null || b.currentMethod.equals(currentMethod)))
                            .findFirst();

                    if (sourceBinding.isPresent()) {
                        String targetDataSourceId = sourceBinding.get().dataSourceId;

                        boolean bindingExists = variableBindings.get().stream()
                                .anyMatch(b -> sameVariableRef(b.varRef, localVar.getReference()) &&
                                        b.dataSourceId.equals(targetDataSourceId) &&
                                        (b.currentMethod == null ? currentMethod == null :
                                                b.currentMethod.equals(currentMethod)));

                        if (!bindingExists) {
                            variableBindings.get().add(new VariableBinding(
                                    localVar.getReference(),
                                    targetDataSourceId,
                                    currentMethod
                            ));
                            System.out.println("    局部变量初始化追踪: " + sourceVarRef.getSimpleName() + " -> " +
                                    localVar.getSimpleName() + "（同一数据源）");
                        }
                    }
                }
                if (localVar.getAssignment() != null) {
                    collectFromMethodElement(localVar.getAssignment(), fieldRef, targetField,
                            fieldTypeQualifiedName, currentMethod, factory, paramBindings);
                }
            }

            // 处理return语句
            if (element instanceof CtReturn) {
                CtReturn<?> returnStmt = (CtReturn<?>) element;
                collectFromMethodElement(returnStmt.getReturnedExpression(), fieldRef, targetField,
                        fieldTypeQualifiedName, currentMethod, factory, paramBindings);
            }
        } catch (Exception e) {
            // 容错处理，避免单个元素处理失败影响整体扫描
            System.err.println("处理元素时出错: " + e.getMessage() + " 在 " + element.getClass().getSimpleName());
        }
    }

    /**
     * 优化递归：只处理必要的子元素，避免遍历无关结构
     */
    private static void processRelevantChildren(CtElement element, CtFieldReference<?> fieldRef,
                                               CtField<?> targetField, String fieldTypeQualifiedName,
                                               CtMethod<?> currentMethod, Factory factory,
                                               Map<CtParameter<?>, DataSource> paramBindings) {
        // 只递归处理可能包含变量追踪相关内容的容器元素
        if (element instanceof CtBlock || element instanceof CtIf || element instanceof CtLoop ||
            element instanceof CtTry || element instanceof CtSwitch || element instanceof CtSynchronized) {
            for (CtElement child : element.getDirectChildren()) {
                if (child instanceof CtComment || isWhitespaceElement(child)) continue;
                if (!isInAllowedSource(child)) continue;
                collectFromMethodElement(child, fieldRef, targetField,
                        fieldTypeQualifiedName, currentMethod, factory, paramBindings);
            }
        }
        // 对于表达式元素，只递归处理必要的子表达式
        else if (element instanceof CtInvocation) {
            CtInvocation<?> invocation = (CtInvocation<?>) element;
            // 只处理调用目标，避免遍历所有参数
            if (invocation.getTarget() != null) {
                collectFromMethodElement(invocation.getTarget(), fieldRef, targetField,
                        fieldTypeQualifiedName, currentMethod, factory, paramBindings);
            }
        }
        // 对于其他元素，不进行递归处理，避免过度扫描
    }


    /**
     * 辅助方法：判断是否为空白元素
     */
    private static boolean isWhitespaceElement(CtElement element) {
        // Spoon中空白元素通常是CtLiteral且值为空白，或特定的空白节点
        if (element instanceof CtLiteral) {
            Object value = ((CtLiteral<?>) element).getValue();
            return value instanceof String && ((String) value).trim().isEmpty();
        }
        // 不同Spoon版本可能有差异，可根据实际情况扩展
        return element.getClass().getSimpleName().contains("Whitespace");
    }

    private static boolean isInAllowedSource(CtElement element) {
        if (ALLOWED_SOURCE_PATH_PREFIXES.isEmpty()) return true;
        if (element == null || element.getPosition() == null) return true;
        try {
            File file = element.getPosition().getFile();
            if (file == null) return true;
            String absPath = file.getAbsolutePath();
            for (String prefix : ALLOWED_SOURCE_PATH_PREFIXES) {
                if (absPath.startsWith(prefix)) return true;
            }
            return false;
        } catch (Exception e) {
            return true;
        }
    }
    /**
     * 处理赋值语句，建立变量与数据源的绑定关系
     * 核心功能：当一个追踪变量被赋值给新变量时，建立新变量与原数据源的关联
     * 防止重复绑定：同一变量在同一方法中绑定到同一数据源仅记录一次
     */
    private static void handleAssignment(CtAssignment<?, ?> assignment, CtMethod<?> currentMethod,
                                         CtFieldReference<?> fieldRef, CtField<?> targetField,
                                         String fieldTypeQualifiedName) {
        // 左侧：被赋值的变量（新变量）
        if (assignment.getAssigned() instanceof CtVariableAccess) {
            CtVariableAccess<?> varAccess = (CtVariableAccess<?>) assignment.getAssigned();
            CtVariableReference<?> varRef = varAccess.getVariable();

            // 右侧：赋值表达式（可能是已追踪的变量）
            CtExpression<?> assignedExpr = assignment.getAssignment();

            // 情况1：右侧是已被追踪的变量（源变量）
            if (assignedExpr instanceof CtVariableAccess) {
                CtVariableAccess<?> sourceVarAccess = (CtVariableAccess<?>) assignedExpr;
                CtVariableReference<?> sourceVarRef = sourceVarAccess.getVariable();

                // 查找源变量关联的数据源绑定
                Optional<VariableBinding> sourceBinding = variableBindings.get().stream()
                        .filter(b -> sameVariableRef(b.varRef, sourceVarRef) &&
                                // 确保是当前方法或无特定方法上下文的绑定
                                (b.currentMethod == null || b.currentMethod.equals(currentMethod)))
                        .findFirst();

                if (sourceBinding.isPresent()) {
                    String targetDataSourceId = sourceBinding.get().dataSourceId;

                    // 核心优化：检查变量绑定是否已存在
                    // 唯一标识组合：变量引用 + 数据源ID + 所在方法
                    boolean bindingExists = variableBindings.get().stream()
                            .anyMatch(b -> sameVariableRef(b.varRef, varRef) &&
                                    b.dataSourceId.equals(targetDataSourceId) &&
                                    // 处理方法上下文的空值情况
                                    (b.currentMethod == null ? currentMethod == null :
                                            b.currentMethod.equals(currentMethod)));

                    // 仅当绑定不存在时才添加新绑定
                    if (!bindingExists) {
                        // 建立新变量与同一数据源的绑定（变量名可能已改变但数据源不变）
                        variableBindings.get().add(new VariableBinding(
                                varRef,
                                targetDataSourceId,
                                currentMethod
                        ));
                        System.out.println("    变量赋值追踪: " + sourceVarRef.getSimpleName() + " -> " +
                                varRef.getSimpleName() + "（同一数据源）");
                    }
                    return;
                }
            }
        }
    }



    /**
     * 处理方法调用，追踪参数传递过程中的数据源关联
     * 核心功能：当追踪变量作为参数传递时，在目标方法中建立形参与原数据源的关联
     * 防止重复记录：同一参数位置传递同一数据源仅记录一次
     */
    private static void handleMethodInvocation(CtInvocation<?> invocation, CtMethod<?> currentMethod,
                                               CtFieldReference<?> fieldRef, CtField<?> targetField,
                                               String fieldTypeQualifiedName,Factory factory,
                                               Map<CtParameter<?>, DataSource> paramBindings) {
        Optional<CtMethod<?>> targetMethodOpt = resolveTargetMethod(factory, invocation);

        if (targetMethodOpt.isPresent()) {
            CtMethod<?> targetMethod = targetMethodOpt.get();
            List<CtExpression<?>> arguments = invocation.getArguments();

            for (int i = 0; i < arguments.size(); i++) {
                final int paramIndex = i;
                CtExpression<?> arg = arguments.get(i);

                if (arg instanceof CtVariableAccess) {
                    CtVariableAccess<?> argVarAccess = (CtVariableAccess<?>) arg;
                    CtVariableReference<?> argVarRef = argVarAccess.getVariable();

                    Optional<VariableBinding> argBinding = variableBindings.get().stream()
                            .filter(b -> sameVariableRef(b.varRef, argVarRef) &&
                                    (b.currentMethod == null || b.currentMethod.equals(currentMethod)))
                            .findFirst();

                    if (argBinding.isPresent()) {
                        String dataSourceId = argBinding.get().dataSourceId;

                        boolean mappingExists = methodParamMappings.get().stream()
                                .anyMatch(m -> m.targetMethod.equals(targetMethod) &&
                                        m.paramIndex == paramIndex &&
                                        m.dataSourceId.equals(dataSourceId));

                        if (!mappingExists) {
                            methodParamMappings.get().add(new MethodParamMapping(
                                    targetMethod,
                                    paramIndex,
                                    dataSourceId
                            ));
                            System.out.println("    方法参数传递追踪: " + argVarRef.getSimpleName() +
                                    " -> " + targetMethod.getParameters().get(paramIndex).getSimpleName() +
                                    "（方法：" + targetMethod.getSimpleName() + "）");

                            analyzeCalledMethod(targetMethod, fieldRef, targetField, fieldTypeQualifiedName,factory,paramBindings);
                        }
                    }
                }
            }
        }
    }

    /**
     * 跨类方法解析：基于声明类型、目标对象类型层级与全局回退搜索定位被调方法
     */
    private static Optional<CtMethod<?>> resolveTargetMethod(Factory factory, CtInvocation<?> invocation) {
        CtExecutableReference<?> executable = invocation.getExecutable();
        String methodName = executable.getSimpleName();
        List<CtTypeReference<?>> execParamTypes = executable.getParameters();

        String targetTypeName = invocation.getTarget() != null && invocation.getTarget().getType() != null
                ? safeTypeName(invocation.getTarget().getType()) : "?";
        String cacheKey = buildResolveCacheKey(executable.getDeclaringType(), methodName, execParamTypes, targetTypeName);
        if (RESOLVED_METHOD_CACHE.containsKey(cacheKey)) {
            return Optional.ofNullable(RESOLVED_METHOD_CACHE.get(cacheKey));
        }
        if (RESOLVE_NEGATIVE_CACHE.contains(cacheKey)) {
            return Optional.empty();
        }

        // 1) 优先通过可解析的声明类型
        CtTypeReference<?> declaringTypeRef = executable.getDeclaringType();
        CtType<?> declaringType = getTypeDeclarationSafe(factory, declaringTypeRef);
        if (declaringType != null) {
            Optional<CtMethod<?>> found = declaringType.getMethods().stream()
                    .filter(m -> m.getSimpleName().equals(methodName)
                            && m.getParameters().size() == execParamTypes.size()
                            && parameterTypesMatch(m, execParamTypes))
                    .findFirst();
            if (found.isPresent()) {
                RESOLVED_METHOD_CACHE.put(cacheKey, found.get());
                return found;
            }
        }

        // 2) 使用目标表达式的实际类型，沿类型层级（父类/接口）搜索
        CtExpression<?> targetExpr = invocation.getTarget();
        if (targetExpr != null && targetExpr.getType() != null) {
            List<CtType<?>> hierarchy = collectTypeHierarchy(factory, targetExpr.getType());
            for (CtType<?> type : hierarchy) {
                Optional<CtMethod<?>> found = type.getMethods().stream()
                        .filter(m -> m.getSimpleName().equals(methodName)
                                && m.getParameters().size() == execParamTypes.size()
                                && parameterTypesMatch(m, execParamTypes))
                        .findFirst();
                if (found.isPresent()) {
                    RESOLVED_METHOD_CACHE.put(cacheKey, found.get());
                    return found;
                }
            }
        }

        // 3) 全局回退：在所有已构建类中搜索
        for (CtType<?> type : factory.Class().getAll()) {
            Optional<CtMethod<?>> found = type.getMethods().stream()
                    .filter(m -> m.getSimpleName().equals(methodName)
                            && m.getParameters().size() == execParamTypes.size()
                            && parameterTypesMatch(m, execParamTypes))
                    .findFirst();
            if (found.isPresent()) {
                RESOLVED_METHOD_CACHE.put(cacheKey, found.get());
                return found;
            }
        }

        RESOLVE_NEGATIVE_CACHE.add(cacheKey);
        return Optional.empty();
    }

    private static String buildResolveCacheKey(CtTypeReference<?> declaringType, String methodName, List<CtTypeReference<?>> params, String targetTypeName) {
        StringBuilder sb = new StringBuilder();
        sb.append(targetTypeName).append("->").append(safeTypeName(declaringType)).append("#").append(methodName).append("(");
        for (int i = 0; i < params.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(safeTypeName(params.get(i)));
        }
        sb.append(")");
        return sb.toString();
    }

    private static String safeTypeName(CtTypeReference<?> ref) {
        if (ref == null) return "?";
        String qn = safeQualifiedName(ref);
        return qn != null ? qn : ref.getSimpleName();
    }

    private static CtType<?> getTypeDeclarationSafe(Factory factory, CtTypeReference<?> typeRef) {
        if (typeRef == null) return null;
        CtType<?> decl = typeRef.getTypeDeclaration();
        if (decl != null) return decl;
        try {
            return factory.Type().get(typeRef.getQualifiedName());
        } catch (Exception ignored) {
            return null;
        }
    }

    private static boolean parameterTypesMatch(CtMethod<?> method, List<CtTypeReference<?>> execParamTypes) {
        if (method.getParameters().size() != execParamTypes.size()) return false;
        for (int i = 0; i < execParamTypes.size(); i++) {
            CtTypeReference<?> callType = execParamTypes.get(i);
            CtTypeReference<?> declType = method.getParameters().get(i).getType();

            if (callType == null || declType == null) continue; // 视为可兼容

            String callQ = safeQualifiedName(callType);
            String declQ = safeQualifiedName(declType);
            String callS = callType.getSimpleName();
            String declS = declType.getSimpleName();

            if (!(Objects.equals(callQ, declQ) || Objects.equals(callS, declS))) {
                return false;
            }
        }
        return true;
    }

    private static String safeQualifiedName(CtTypeReference<?> ref) {
        try { return ref.getQualifiedName(); } catch (Exception e) { return null; }
    }

    /**
     * 判断两个变量引用是否指向同一语义变量
     * 兼容 Spoon 在不同遍历上下文下产生的不同 CtVariableReference 实例
     */
    private static boolean sameVariableRef(CtVariableReference<?> a, CtVariableReference<?> b) {
        if (a == b) return true;
        if (a == null || b == null) return false;
        if (a.equals(b)) return true;

        // 调试信息
//        System.out.println("      比较变量引用: " + a.getSimpleName() + " vs " + b.getSimpleName());

        // 通过声明节点判断（优先级最高）
        CtElement aDecl = safeVarDeclaration(a);
        CtElement bDecl = safeVarDeclaration(b);
        if (aDecl != null && bDecl != null) {
            if (aDecl.equals(bDecl)) {
//                System.out.println("        通过声明节点匹配成功");
                return true;
            }
            if (aDecl.getPosition() != null && bDecl.getPosition() != null) {
                try {
                    File af = aDecl.getPosition().getFile();
                    File bf = bDecl.getPosition().getFile();
                    if (Objects.equals(af, bf) &&
                            aDecl.getPosition().getLine() == bDecl.getPosition().getLine()) {
//                        System.out.println("        通过位置匹配成功");
                        return true;
                    }
                } catch (Exception ignored) { }
            }
        }

        // 名称与字段持有者匹配（用于字段引用）
        if (a instanceof CtFieldReference && b instanceof CtFieldReference) {
            CtFieldReference<?> fa = (CtFieldReference<?>) a;
            CtFieldReference<?> fb = (CtFieldReference<?>) b;
            if (Objects.equals(fa.getSimpleName(), fb.getSimpleName())) {
                String da = safeTypeName(fa.getDeclaringType());
                String db = safeTypeName(fb.getDeclaringType());
                if (Objects.equals(da, db)) {
//                    System.out.println("        通过字段引用匹配成功");
                    return true;
                }
            }
        }

        // 退化：在同一方法上下文下，变量名一致时视为同一（由调用处配合 currentMethod 再做方法级限定）
        boolean nameMatch = Objects.equals(a.getSimpleName(), b.getSimpleName());
        if (nameMatch) {
//            System.out.println("        通过名称匹配成功");
        } else {
//            System.out.println("        所有匹配方式都失败");
        }
        return nameMatch;
    }

    private static CtElement safeVarDeclaration(CtVariableReference<?> ref) {
        try { return (CtElement) ref.getDeclaration(); } catch (Exception e) { return null; }
    }

    private static List<CtType<?>> collectTypeHierarchy(Factory factory, CtTypeReference<?> startTypeRef) {
        String cacheKey = safeTypeName(startTypeRef);
        if (TYPE_HIERARCHY_CACHE.containsKey(cacheKey)) {
            return TYPE_HIERARCHY_CACHE.get(cacheKey);
        }
        List<CtType<?>> result = new ArrayList<>();
        Deque<CtTypeReference<?>> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        if (startTypeRef != null) queue.add(startTypeRef);

        while (!queue.isEmpty()) {
            CtTypeReference<?> ref = queue.poll();
            if (ref == null) continue;
            String qn = null;
            try { qn = ref.getQualifiedName(); } catch (Exception ignored) {}
            if (qn != null && !visited.add(qn)) continue;

            CtType<?> decl = getTypeDeclarationSafe(factory, ref);
            if (decl != null) {
                result.add(decl);
                try {
                    CtTypeReference<?> superRef = decl.getSuperclass();
                    if (superRef != null) queue.add(superRef);
                } catch (Exception ignored) {}
                try {
                    for (CtTypeReference<?> inf : decl.getSuperInterfaces()) {
                        if (inf != null) queue.add(inf);
                    }
                } catch (Exception ignored) {}
            }
        }
        TYPE_HIERARCHY_CACHE.put(cacheKey, result);
        return result;
    }

    /**
     * 分析被调用方法，追踪传递过来的参数
     * 在目标方法中建立形参与数据源的关联，并继续分析方法体
     */
    private static void analyzeCalledMethod(CtMethod<?> calledMethod, CtFieldReference<?> fieldRef,
                                            CtField<?> targetField, String fieldTypeQualifiedName,Factory factory,
                                            Map<CtParameter<?>, DataSource> paramBindings) {
        if (calledMethod.getBody() == null) return;

        // 防止重复/递归分析
        if (analyzedMethods.get().contains(calledMethod)) return;
        analyzedMethods.get().add(calledMethod);

        // 保存当前方法的变量绑定，用于恢复（入栈）
        List<VariableBinding> originalBindings = new ArrayList<>(variableBindings.get());

        try {
            // 为被调用方法的参数建立与数据源的绑定
            for (MethodParamMapping mapping : methodParamMappings.get()) {
                if (mapping.targetMethod.equals(calledMethod) &&
                        mapping.paramIndex < calledMethod.getParameters().size()) {

                    CtParameter<?> param = calledMethod.getParameters().get(mapping.paramIndex);
                    variableBindings.get().add(new VariableBinding(
                            param.getReference(),
                            mapping.dataSourceId,
                            calledMethod
                    ));
                }
            }

            // 分析被调用方法体
            collectFromMethodElement(calledMethod.getBody(), fieldRef, targetField,
                    fieldTypeQualifiedName, calledMethod, factory, paramBindings);

            // 同步分析被调方法体中的 getter 调用，确保跨类字段访问被记录
            analyzeGetCallsInElementOptimized(calledMethod.getBody(), calledMethod);
        } finally {
            // 恢复变量绑定到调用前的状态（出栈）
            variableBindings.get().clear();
            variableBindings.get().addAll(originalBindings);
        }
    }

    /**
     * 判断是否为fetch调用
     * 检查调用的目标是否为当前分析的注入字段，且方法名符合fetch方法前缀
     */
    private static boolean isFetchInvocation(CtInvocation<?> invocation, CtFieldReference<?> fieldRef) {
        if (invocation.getTarget() instanceof CtVariableAccess) {
            CtVariableAccess<?> varAccess = (CtVariableAccess<?>) invocation.getTarget();
            if (varAccess.getVariable().equals(fieldRef)) {
                CtExecutableReference<?> executable = invocation.getExecutable();
                return isFetchMethod(executable.getSimpleName());
            }
        }
        return false;
    }

    /**
     * 处理fetch调用，创建并管理数据源
     * 核心功能：为每个fetch调用创建唯一数据源，并绑定到接收结果的变量
     * 防止重复创建：同一行的同一fetch调用仅创建一次数据源
     */
    private static void handleFetchInvocation(CtInvocation<?> invocation, CtField<?> targetField,
                                              String fieldTypeQualifiedName, CtMethod<?> currentMethod) {
        CtExecutableReference<?> executable = invocation.getExecutable();
        String methodName = executable.getSimpleName();
        String safeOwner = fieldTypeQualifiedName != null ? fieldTypeQualifiedName : "?";
        String fetchMethodFullPath = safeOwner + "." + methodName;

        // 核心优化：检查该fetch调用是否已创建过数据源
        // 唯一标识组合：调用位置（行号） + fetch方法路径
        Optional<DataSource> existingDataSource = allDataSources.stream()
                .filter(ds -> Objects.equals(ds.originInvocation.getPosition(), invocation.getPosition()) &&
                        ds.fetchMethodFullPath.equals(fetchMethodFullPath))
                .findFirst();

        // 如果数据源已存在，直接绑定变量而不创建新数据源
        if (existingDataSource.isPresent()) {
            bindInvocationResultToVariable(invocation, existingDataSource.get().uniqueId, currentMethod);
            return;
        }

        // 不存在则创建新数据源
        String dataSourceId = "ds_" + System.identityHashCode(invocation) + "_" +
                invocation.getPosition().getLine();
        DataSource dataSource = new DataSource(
                dataSourceId,
                invocation,
                invocation.getType(),
                fetchMethodFullPath
        );
        allDataSources.add(dataSource);

        // 输出日志记录新数据源的创建
//        System.out.println("\n  发现fetch调用: " + targetField.getSimpleName() + "." + methodName +
//                "() 在方法 " + currentMethod.getSimpleName() + "() 第 " +
//                invocation.getPosition().getLine() + " 行");
//        System.out.println("    数据源ID: " + dataSourceId + "，fetch路径: " + fetchMethodFullPath);

        // 初始化分析结果集合
        analysisResults.putIfAbsent(fetchMethodFullPath, new HashSet<>());
        // 将结果绑定到接收变量
        bindInvocationResultToVariable(invocation, dataSourceId, currentMethod);
    }

    /**
     * 将调用结果绑定到变量
     * 为接收fetch调用结果的变量建立与数据源的关联
     */
    private static void bindInvocationResultToVariable(CtInvocation<?> invocation, String dataSourceId,
                                                       CtMethod<?> currentMethod) {
        CtElement parent = invocation.getParent();

        // 情况1: 赋值给局部变量（如User user = userMapper.selectById(1);）
        if (parent instanceof CtLocalVariable) {
            CtLocalVariable<?> localVar = (CtLocalVariable<?>) parent;
            variableBindings.get().add(new VariableBinding(
                    localVar.getReference(),
                    dataSourceId,
                    currentMethod
            ));
            System.out.println("    变量绑定: " + localVar.getSimpleName() + " -> 数据源 " + dataSourceId);
        }
        // 情况2: 赋值给已有变量（如user = userMapper.selectById(1);）
        else if (parent instanceof CtAssignment && ((CtAssignment<?, ?>) parent).getAssignment() == invocation) {
            CtAssignment<?, ?> assignment = (CtAssignment<?, ?>) parent;
            if (assignment.getAssigned() instanceof CtVariableAccess) {
                CtVariableAccess<?> varAccess = (CtVariableAccess<?>) assignment.getAssigned();
                CtVariableReference<?> varRef = varAccess.getVariable();

                variableBindings.get().add(new VariableBinding(
                        varRef,
                        dataSourceId,
                        currentMethod
                ));
                System.out.println("    变量绑定: " + varRef.getSimpleName() + " -> 数据源 " + dataSourceId);
            }
        }
    }

    /**
     * 分析Lambda表达式参数与数据源的关联
     * 核心功能：为Stream操作中的Lambda参数建立与原始数据源的关联
     * 防止重复绑定：同一Lambda参数绑定到同一数据源仅记录一次
     */
    private static void analyzeLambdaParamSources(CtLambda<?> lambda, CtMethod<?> currentMethod) {
        CtElement lambdaParent = lambda.getParent();
//        System.out.println("      分析Lambda表达式: " + lambda.getParameters().stream()
//                .map(p -> p.getSimpleName()).collect(Collectors.joining(", ")));

        // 处理作为方法参数的Lambda表达式（通常是Stream操作）
        if (lambdaParent instanceof CtInvocation) {
            CtInvocation<?> streamOpInvocation = (CtInvocation<?>) lambdaParent;
            String opName = streamOpInvocation.getExecutable().getSimpleName();
//            System.out.println("        Lambda在Stream操作中: " + opName);

            // 处理常见的Stream中间操作和终端操作
            if (Arrays.asList("filter", "map", "forEach", "anyMatch", "allMatch").contains(opName)) {
                // 获取Stream的原始数据源（如从users.stream()中提取users）
                CtExpression<?> streamSourceExpr = getStreamSource(streamOpInvocation.getTarget());
//                System.out.println("        Stream源表达式: " + streamSourceExpr.getClass().getSimpleName());
                
                if (streamSourceExpr instanceof CtVariableAccess) {
                    CtVariableAccess<?> streamSourceAccess = (CtVariableAccess<?>) streamSourceExpr;
                    CtVariableReference<?> streamSourceRef = streamSourceAccess.getVariable();
//                    System.out.println("        Stream源变量: " + streamSourceRef.getSimpleName());

                    // 查找数据源关联
                    Optional<VariableBinding> sourceBinding = variableBindings.get().stream()
                            .filter(b -> sameVariableRef(b.varRef, streamSourceRef) &&
                                    (b.currentMethod == null || b.currentMethod.equals(currentMethod)))
                            .findFirst();

                    if (sourceBinding.isPresent()) {
                        String dataSourceId = sourceBinding.get().dataSourceId;
//                        System.out.println("        ✓ 找到Stream源数据源: " + dataSourceId);
                        
                        // 为每个Lambda参数建立与数据源的关联
                        for (CtParameter<?> param : lambda.getParameters()) {
//                            System.out.println("          绑定Lambda参数: " + param.getSimpleName() + " -> 数据源 " + dataSourceId);
                            
                            // 核心优化1：检查Lambda参数映射是否已存在
                            boolean mappingExists = lambdaParamMappings.get().stream()
                                    .anyMatch(m -> m.param.equals(param) && m.dataSourceId.equals(dataSourceId));

                            // 核心优化2：检查变量绑定是否已存在
                            boolean bindingExists = variableBindings.get().stream()
                                    .anyMatch(b -> sameVariableRef(b.varRef, param.getReference()) &&
                                            b.dataSourceId.equals(dataSourceId) &&
                                            (b.currentMethod == null ? currentMethod == null :
                                                    b.currentMethod.equals(currentMethod)));

                            // 仅当两种绑定都不存在时才添加新绑定
                            if (!mappingExists && !bindingExists) {
                                lambdaParamMappings.get().add(new LambdaParamMapping(param, dataSourceId));
                                variableBindings.get().add(new VariableBinding(
                                        param.getReference(),
                                        dataSourceId,
                                        currentMethod
                                ));
//                                System.out.println("        ✓ Lambda参数绑定成功: " + param.getSimpleName() +
//                                        " -> 数据源 " + dataSourceId);
                            } else {
//                                System.out.println("        - Lambda参数已绑定: " + param.getSimpleName());
                            }
                        }
                    } else {
//                        System.out.println("        ✗ 未找到Stream源数据源，变量: " + streamSourceRef.getSimpleName());
//                        System.out.println("        当前变量绑定数量: " + variableBindings.get().size());
                        // 调试：打印所有变量绑定
//                        variableBindings.get().forEach(b ->
//                            System.out.println("          绑定: " + b.varRef.getSimpleName() + " -> " + b.dataSourceId + " 在方法 " +
//                                (b.currentMethod != null ? b.currentMethod.getSimpleName() : "null")));
                    }
                } else {
//                    System.out.println("        ✗ Stream源不是变量访问: " + streamSourceExpr.getClass().getSimpleName());
                }
            } else {
//                System.out.println("        - 非Stream操作: " + opName);
            }
        } else {
//            System.out.println("        - Lambda不在方法调用中");
        }
    }

    /**
     * 获取Stream的原始数据源
     * 从Stream操作链中追溯到最初的集合变量（如从users.stream().filter()中提取users）
     */
    private static CtExpression<?> getStreamSource(CtExpression<?> streamExpr) {
        if (streamExpr instanceof CtInvocation) {
            CtInvocation<?> invocation = (CtInvocation<?>) streamExpr;
            String methodName = invocation.getExecutable().getSimpleName();
            
            if ("stream".equals(methodName) || "parallelStream".equals(methodName)) {
                System.out.println("        Stream方法: " + methodName + "，目标: " + 
                    (invocation.getTarget() instanceof CtVariableAccess ? 
                     ((CtVariableAccess<?>) invocation.getTarget()).getVariable().getSimpleName() : 
                     invocation.getTarget().getClass().getSimpleName()));
                return invocation.getTarget();
            }
//            System.out.println("        递归查找Stream源: " + methodName);
            return getStreamSource(invocation.getTarget());
        }
//        System.out.println("        Stream源表达式类型: " + streamExpr.getClass().getSimpleName());
        return streamExpr;
    }

    /**
     * 分析所有方法中的get调用
     * 遍历类中所有方法，识别与追踪数据源相关的getter方法调用
     * 优化：智能跳过已处理的方法，提升扫描效率
     */
    private static void analyzeGetMethodCallsInAllMethods(CtClass<?> ctClass) {
        if (allDataSources.isEmpty()) return;

        System.out.println("    开始扫描get调用...");
        
        // 智能过滤：只处理可能有get调用的方法
        List<CtMethod<?>> relevantMethods;
        if (ENABLE_PRECHECK_FILTER) {
            relevantMethods = ctClass.getMethods().stream()
                    .filter(m -> !m.hasModifier(ModifierKind.STATIC) && m.getBody() != null)
                    .filter(m -> hasPotentialGetCalls(m)) // 预检查方法是否可能包含get调用
                    .collect(Collectors.toList());
            System.out.println("    启用预检查过滤，筛选出 " + relevantMethods.size() + " 个可能包含get调用的方法");
        } else {
            relevantMethods = ctClass.getMethods().stream()
                    .filter(m -> !m.hasModifier(ModifierKind.STATIC) && m.getBody() != null)
                    .collect(Collectors.toList());
            System.out.println("    禁用预检查过滤，将扫描所有 " + relevantMethods.size() + " 个非静态方法");
        }

        int processedCount = 0;
        int getCallFoundCount = 0;

        for (CtMethod<?> method : relevantMethods) {
            processedCount++;
            if (processedCount % 5 == 0) {
                System.out.println("    已处理 " + processedCount + "/" + relevantMethods.size() + " 个方法");
            }

            // 重置当前方法的追踪状态
            resetMethodTrackingState();

            // 分析方法体中的get调用
            int methodGetCalls = analyzeGetCallsInElementOptimized(method.getBody(), method);
            if (methodGetCalls > 0) {
                getCallFoundCount++;
            }
        }
        
        System.out.println("    get调用扫描完成，处理了 " + processedCount + " 个方法，发现 " + getCallFoundCount + " 个包含get调用的方法");
    }

    /**
     * 预检查方法是否可能包含get调用
     * 通过快速扫描方法体，判断是否需要深入分析
     */
    private static boolean hasPotentialGetCalls(CtMethod<?> method) {
        try {
            // 快速检查：只查看方法签名和简单的get调用模式
            String methodBody = method.getBody().toString();
            
            // 检查是否包含getter方法调用模式
            if (methodBody.contains(".get") || methodBody.contains("get(")) {
                return true;
            }
            
            // 检查是否包含变量访问（可能后续会调用getter）
            if (methodBody.contains("CtVariableAccess") || methodBody.contains("variable")) {
                return true;
            }
            
            // 检查是否包含Lambda表达式（可能包含get调用）
            if (methodBody.contains("->") || methodBody.contains("lambda")) {
                return true;
            }
            
            // 检查是否包含Stream操作（可能包含get调用）
            if (methodBody.contains(".stream") || methodBody.contains(".filter") || 
                methodBody.contains(".map") || methodBody.contains(".forEach")) {
                return true;
            }
            
            // 检查是否包含return语句（可能返回需要get的对象）
            if (methodBody.contains("return")) {
                return true;
            }
            
            // 如果方法体很小（少于100字符），保守地认为可能包含get调用
            if (methodBody.length() < 100) {
                return true;
            }
            
            return false;
        } catch (Exception e) {
            // 如果预检查失败，保守地返回true，确保不遗漏
            System.err.println("预检查方法 " + method.getSimpleName() + " 时出错: " + e.getMessage());
            return true;
        }
    }

    /**
     * 优化的get调用分析 - 确保遍历所有子元素，不遗漏get调用
     */
    private static int analyzeGetCallsInElementOptimized(CtElement element, CtMethod<?> currentMethod) {
        if (element == null || processingElements.get().contains(element)) return 0;
        if (!isInAllowedSource(element)) return 0;
        processingElements.get().add(element);

        int getCallCount = 0;
        try {
            // 处理当前元素
            if (element instanceof CtInvocation) {
                CtInvocation<?> invocation = (CtInvocation<?>) element;
                getCallCount += checkForTrackedDataSourceGetCall(invocation, currentMethod);
            }
            // 特殊处理Lambda表达式，确保不遗漏其中的get调用
            else if (element instanceof CtLambda) {
                CtLambda<?> lambda = (CtLambda<?>) element;
                System.out.println("      发现Lambda表达式，分析其中的get调用...");
                
                // 分析Lambda体
                if (lambda.getBody() instanceof CtExpression) {
                    getCallCount += analyzeGetCallsInElementOptimized((CtExpression<?>) lambda.getBody(), currentMethod);
                } else if (lambda.getBody() instanceof CtBlock) {
                    getCallCount += analyzeGetCallsInElementOptimized((CtBlock<?>) lambda.getBody(), currentMethod);
                }
                
                // 分析Lambda参数与数据源的关联（如果参数来自追踪的变量）
                analyzeLambdaParamSources(lambda, currentMethod);
            }
            
            // 递归处理所有子元素，确保不遗漏
            for (CtElement child : element.getDirectChildren()) {
                if (child instanceof CtComment || isWhitespaceElement(child)) continue;
                if (!isInAllowedSource(child)) continue;
                getCallCount += analyzeGetCallsInElementOptimized(child, currentMethod);
            }
        } catch (Exception e) {
            // 容错处理，避免单个元素处理失败影响整体扫描
            System.err.println("分析元素时出错: " + e.getMessage() + " 在 " + element.getClass().getSimpleName());
        } finally {
            processingElements.get().remove(element);
        }
        return getCallCount;
    }

    /**
     * 检查并处理与追踪数据源关联的get调用
     * 识别与追踪数据源相关的getter方法调用，并记录访问的字段
     */
    private static int checkForTrackedDataSourceGetCall(CtInvocation<?> invocation, CtMethod<?> currentMethod) {
        CtExpression<?> targetExpr = invocation.getTarget();
        if (targetExpr == null) return 0;

        // 调试信息：检查所有方法调用
        CtExecutableReference<?> executable = invocation.getExecutable();
        String methodName = executable.getSimpleName();
        
//        System.out.println("      检查方法调用: " + methodName + " 在方法 " + currentMethod.getSimpleName());
        methodCallScanCount++; // 统计扫描的方法调用数量
        
        if (methodName.startsWith(GET_METHOD_PREFIX) && methodName.length() > GET_METHOD_PREFIX.length()) {
//            System.out.println("    ✓ 发现getter方法调用: " + methodName + " 在方法 " + currentMethod.getSimpleName());
            
            // 查找目标表达式关联的数据源ID
            String dataSourceId = findDataSourceIdForExpression(targetExpr, currentMethod);
            if (dataSourceId == null) {
//                System.out.println("      ✗ 无法找到关联的数据源，目标表达式: " + targetExpr.getClass().getSimpleName());
                return 0;
            }

            // 查找对应的数据源
            Optional<DataSource> dataSourceOpt = allDataSources.stream()
                    .filter(ds -> ds.uniqueId.equals(dataSourceId))
                    .findFirst();

            if (dataSourceOpt.isPresent()) {
//                System.out.println("      ✓ 找到数据源: " + dataSourceId);
                processGetCall(invocation, dataSourceOpt.get(), currentMethod);
                return 1; // 返回1表示发现了一个get调用
            } else {
//                System.out.println("      ✗ 数据源 " + dataSourceId + " 不存在");
                return 0;
            }
        } else {
//            System.out.println("      - 非getter方法: " + methodName);
        }
        return 0; // 返回0表示没有发现get调用
    }

    /**
     * 查找表达式关联的数据源ID
     * 递归查找表达式（变量或方法调用链）所关联的数据源
     */
    private static String findDataSourceIdForExpression(CtExpression<?> expr, CtMethod<?> currentMethod) {
        // 情况1: 表达式是变量访问
        if (expr instanceof CtVariableAccess) {
            CtVariableAccess<?> varAccess = (CtVariableAccess<?>) expr;
            CtVariableReference<?> varRef = varAccess.getVariable();

//            System.out.println("      查找变量 " + varRef.getSimpleName() + " 的数据源绑定");

            // 查找变量绑定
            Optional<VariableBinding> binding = variableBindings.get().stream()
                    .filter(b -> sameVariableRef(b.varRef, varRef) &&
                            (b.currentMethod == null || b.currentMethod.equals(currentMethod)))
                    .findFirst();

            if (binding.isPresent()) {
//                System.out.println("      找到变量绑定，数据源ID: " + binding.get().dataSourceId);
                return binding.get().dataSourceId;
            } else {
//                System.out.println("      未找到变量绑定，当前变量绑定数量: " + variableBindings.get().size());
                // 调试：打印所有变量绑定
//                variableBindings.get().forEach(b ->
//                    System.out.println("        绑定: " + b.varRef.getSimpleName() + " -> " + b.dataSourceId + " 在方法 " +
//                        (b.currentMethod != null ? b.currentMethod.getSimpleName() : "null")));
            }
        }

        // 情况2: 表达式是方法调用（如链式调用）
        if (expr instanceof CtInvocation) {
            CtInvocation<?> invocation = (CtInvocation<?>) expr;
//            System.out.println("      递归查找方法调用 " + invocation.getExecutable().getSimpleName() + " 的目标");
            return findDataSourceIdForExpression(invocation.getTarget(), currentMethod);
        }

//        System.out.println("      表达式类型不支持: " + expr.getClass().getSimpleName());
        return null;
    }

    /**
     * 处理get方法调用
     * 从getter方法名提取字段名，并记录到分析结果中
     * 添加调用位置去重检查，避免重复警告
     */
    private static void processGetCall(CtInvocation<?> invocation, DataSource dataSource,
                                       CtMethod<?> currentMethod) {
        CtExecutableReference<?> executable = invocation.getExecutable();
        String methodName = executable.getSimpleName();

        if (methodName.startsWith(GET_METHOD_PREFIX) && methodName.length() > GET_METHOD_PREFIX.length()) {
            String fieldName = extractFieldNameFromGetMethod(methodName);
            analysisResults.get(dataSource.fetchMethodFullPath).add(fieldName);

            // 生成唯一标识：数据源ID + 方法路径 + 字段名 + 行号
            String callSignature = dataSource.uniqueId + "_" +
                    dataSource.fetchMethodFullPath + "_" +
                    fieldName + "_" +
                    invocation.getPosition().getLine();

            // 检查是否已处理过该位置的调用
            if (!processedGetCalls.get().contains(callSignature)) {
                // 仅在首次处理时检查配置并输出警告
                checkFieldInJsonConfig(dataSource.fetchMethodFullPath, fieldName, invocation);

                System.out.println("    检测到get调用: 数据源 " + dataSource.uniqueId +
                        " 中的对象." + methodName + "() -> 字段: " + fieldName +
                        " 行号: " + invocation.getPosition().getLine());

                // 标记为已处理
                processedGetCalls.get().add(callSignature);
                
                // 统计get调用处理数量
                getCallProcessCount++;
            }
        }
    }

    /**
     * 检查字段是否在JSON配置中
     * 验证代码中访问的字段是否在配置文件中声明，未声明则输出警告
     */
    private static void checkFieldInJsonConfig(String fullMethod, String fieldName, CtInvocation<?> invocation) {
        if (jsonConfigMap.containsKey(fullMethod)) {
            MapperConfig config = jsonConfigMap.get(fullMethod);
            if (config.getFields() == null || !config.getFields().contains(fieldName)) {
                System.out.println("[WARNING] 字段未在SQL中声明但被访问：");
                System.out.println("  - Mapper方法: " + fullMethod);
                System.out.println("  - 返回对象: " + config.getPoClass());
                System.out.println("  - 字段: " + fieldName);
                System.out.println("  - 位置:  " + invocation.getPosition());
            }
        }
    }

    /**
     * 从get方法名提取字段名
     * 如从getId()提取id，从getUserName()提取userName
     */
    private static String extractFieldNameFromGetMethod(String methodName) {
        if (methodName.startsWith(GET_METHOD_PREFIX) && methodName.length() > GET_METHOD_PREFIX.length()) {
            String field = methodName.substring(GET_METHOD_PREFIX.length());
            return field.substring(0, 1).toLowerCase() + field.substring(1);
        }
        return methodName;
    }

    /**
     * 判断是否为fetch方法
     * 检查方法名是否以select、get或query开头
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

