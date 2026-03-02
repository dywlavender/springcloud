package com.baidu.cloudsecurity.service;


import org.springframework.core.io.ClassPathResource;
import spoon.Launcher;
import spoon.reflect.CtModel;
import spoon.reflect.code.*;
import spoon.reflect.declaration.*;
import spoon.reflect.reference.*;
import spoon.reflect.visitor.filter.TypeFilter;

import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

//支持lambad
public class SqlFieldUsageScanner4 {
    private static final Set<String> selectMethodPrefixes = Set.of("select");
    public static void main(String[] args) throws Exception{

        String srcPath = "/Users/dongyangwei/IdeaProjects/springcloud/cloud-security/src/main/java/com/baidu/cloudsecurity/test";

        SqlFieldChecker sqlFieldChecker = new SqlFieldChecker();
        sqlFieldChecker.loadFieldMapping(Paths.get(new ClassPathResource("mapper/mapper-select-fields.json").getURI()).toString());

        Launcher launcher = new Launcher();
        launcher.addInputResource(srcPath);
        launcher.getEnvironment().setNoClasspath(true);
        CtModel model = launcher.buildModel();

//        SqlFieldChecker sqlFieldChecker = new SqlFieldChecker(); // 你需要实现这个类

        Map<String, Set<String>> methodToUsedFields = new HashMap<>();
        Map<String, String> methodToReturnClass = new HashMap<>();

        for (CtMethod<?> method : model.getElements(new TypeFilter<>(CtMethod.class))) {
            String methodName = method.getSimpleName();

            // 判断是否是select方法
            if (selectMethodPrefixes.stream().anyMatch(methodName::startsWith)) {
                CtType<?> declaringType = method.getDeclaringType();
                if (declaringType == null) continue;

                String methodKey = declaringType.getQualifiedName() + "#" + methodName;
                CtTypeReference<?> returnType = method.getType();

                if (returnType != null) {
                    // 若是泛型类型（如 List<User>）
                    if (returnType instanceof CtActualTypeContainer) {
                        List<CtTypeReference<?>> actualTypes = returnType.getActualTypeArguments();
                        if (!actualTypes.isEmpty()) {
                            // 尝试拿到第一个泛型参数（如 List<User> -> User）
                            CtTypeReference<?> firstGeneric = actualTypes.get(0);
                            methodToReturnClass.put(methodKey, firstGeneric.getQualifiedName());
                            continue;
                        }
                    }

                    // 否则直接使用返回类型的类名
                    methodToReturnClass.put(methodKey, returnType.getQualifiedName());
                }
            }
        }

        for (CtInvocation<?> invocation : model.getElements(new TypeFilter<>(CtInvocation.class))) {
            String methodKey = getEnclosingMethodKey(invocation);
            if (methodKey == null || !methodToReturnClass.containsKey(methodKey)) continue;

            String returnType = methodToReturnClass.get(methodKey);

            if (invocation.getExecutable().getSimpleName().startsWith("get")) {
                String field = extractFieldFromGetter(invocation.getExecutable().getSimpleName());
                methodToUsedFields.computeIfAbsent(methodKey, k -> new HashSet<>()).add(field);
            } else if (invocation.getTarget() instanceof CtInvocation) {
                CtInvocation<?> inner = (CtInvocation<?>) invocation.getTarget();
                if (inner.getExecutable().getSimpleName().startsWith("get")) {
                    String field = extractFieldFromGetter(inner.getExecutable().getSimpleName());
                    methodToUsedFields.computeIfAbsent(methodKey, k -> new HashSet<>()).add(field);
                }
            }
        }

        // Lambda表达式
        for (CtLambda<?> lambda : model.getElements(new TypeFilter<>(CtLambda.class))) {
            for (CtInvocation<?> lambdaInvocation : lambda.getElements(new TypeFilter<>(CtInvocation.class))) {
                String lambdaMethod = getEnclosingMethodKey(lambdaInvocation);
                if (lambdaMethod == null || !methodToReturnClass.containsKey(lambdaMethod)) continue;

                if (lambdaInvocation.getExecutable().getSimpleName().startsWith("get")) {
                    String field = extractFieldFromGetter(lambdaInvocation.getExecutable().getSimpleName());
                    methodToUsedFields.computeIfAbsent(lambdaMethod, k -> new HashSet<>()).add(field);
                }
            }
        }

        // 输出分析结果
        for (Map.Entry<String, Set<String>> entry : methodToUsedFields.entrySet()) {
            String mapperMethod = entry.getKey();
            String pojoClass = methodToReturnClass.get(mapperMethod);
            for (String field : entry.getValue()) {
                if (sqlFieldChecker.isFieldMissing(mapperMethod, field)) {
                    System.out.println("[WARNING] 字段未在 SQL 中声明，但在代码中被访问：");
                    System.out.println("  - Mapper方法: " + mapperMethod);
                    System.out.println("  - 返回对象: " + pojoClass);
                    System.out.println("  - 字段: " + field);
                }
            }
        }
    }

    private static String extractFieldFromGetter(String methodName) {
        if (methodName.startsWith("get") && methodName.length() > 3) {
            return Character.toLowerCase(methodName.charAt(3)) + methodName.substring(4);
        }
        return methodName;
    }

    private static String getEnclosingMethodKey(CtElement element) {
        CtMethod<?> enclosing = element.getParent(CtMethod.class);
        if (enclosing == null || enclosing.getDeclaringType() == null) return null;
        return enclosing.getDeclaringType().getQualifiedName() + "#" + enclosing.getSimpleName();
    }
}

