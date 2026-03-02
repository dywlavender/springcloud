package com.baidu.cloudspoon.service;

import org.springframework.stereotype.Service;
import spoon.Launcher;
import spoon.reflect.CtModel;
import spoon.reflect.code.CtInvocation;
import spoon.reflect.declaration.CtConstructor;
import spoon.reflect.declaration.CtExecutable;
import spoon.reflect.declaration.CtMethod;
import spoon.reflect.declaration.CtNamedElement;
import spoon.reflect.declaration.CtType;
import spoon.reflect.reference.CtExecutableReference;
import spoon.reflect.reference.CtTypeReference;
import spoon.support.sniper.SniperJavaPrettyPrinter;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CallGraphService {

    public MethodGraph buildMethodGraph(String sourceRoot, String focusClassOrNull) {
        return buildMethodGraph(sourceRoot, focusClassOrNull, FilterOptions.defaultCalleeInProject());
    }

    public MethodGraph buildMethodGraph(String sourceRoot, String focusClassOrNull, FilterOptions options) {
        Launcher launcher = new Launcher();
        // 使用 noClasspath 模式，避免缺失依赖/多模块下的类路径问题导致构建失败
        launcher.getEnvironment().setNoClasspath(true);
        launcher.addInputResource(sourceRoot);
        launcher.getEnvironment().setPrettyPrinterCreator(() -> new SniperJavaPrettyPrinter(launcher.getEnvironment()));
        launcher.buildModel();

        CtModel model = launcher.getModel();

        // 项目内可见类集合，用于过滤第三方调用
        Set<String> projectClasses = model.getAllTypes().stream()
                .map(CtType::getQualifiedName)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        List<CtExecutable<?>> executables = new ArrayList<>();
        executables.addAll(model.getElements(e -> e instanceof CtMethod).stream().map(e -> (CtExecutable<?>) e).collect(Collectors.toList()));
        executables.addAll(model.getElements(e -> e instanceof CtConstructor).stream().map(e -> (CtExecutable<?>) e).collect(Collectors.toList()));

        Map<String, CtExecutable<?>> signatureToExecutable = new HashMap<>();
        for (CtExecutable<?> ex : executables) {
            signatureToExecutable.put(executableSignature(ex), ex);
        }

        Map<String, Set<String>> callGraph = new HashMap<>();
        for (CtExecutable<?> ex : executables) {
            String callerSig = executableSignature(ex);
            List<CtInvocation<?>> invs = ex.getElements(e -> e instanceof CtInvocation).stream().map(e -> (CtInvocation<?>) e).collect(Collectors.toList());
            for (CtInvocation<?> inv : invs) {
                CtExecutableReference<?> execRef = inv.getExecutable();
                String calleeSig = execRefSignature(execRef);
                try {
                    if (inv.getExecutable().getDeclaration() != null) {
                        CtNamedElement decl = (CtNamedElement) inv.getExecutable().getDeclaration();
                        CtType<?> declType = decl.getParent(CtType.class);
                        if (declType != null) {
                            calleeSig = declType.getQualifiedName() + "." + decl.getSimpleName() + "()";
                        } else {
                            calleeSig = decl.getSimpleName() + "()";
                        }
                    } else {
                        // noClasspath 模式可能拿不到声明，回退到目标静态类型
                        if (inv.getTarget() != null && inv.getTarget().getType() != null && inv.getTarget().getType().getQualifiedName() != null) {
                            String recvType = inv.getTarget().getType().getQualifiedName();
                            calleeSig = recvType + "." + execRef.getSimpleName() + "()";
                        }
                    }
                } catch (Throwable ignore) {
                }
                if (!callerSig.equals(calleeSig)) {
                    String callerClass = classFromSignature(callerSig);
                    String calleeClass = classFromSignature(calleeSig);

                    boolean callerInProject = callerClass != null && projectClasses.contains(callerClass);
                    boolean calleeInProject = calleeClass != null && projectClasses.contains(calleeClass);

                    // 过滤模式
                    boolean passProjectFilter;
                    switch (options.filterMode) {
                        case NONE:
                            passProjectFilter = true;
                            break;
                        case CALLEE_IN_PROJECT:
                            passProjectFilter = calleeInProject;
                            break;
                        case BOTH_IN_PROJECT:
                            passProjectFilter = callerInProject && calleeInProject;
                            break;
                        default:
                            passProjectFilter = calleeInProject;
                    }

                    // 包含/排除包前缀（若设置，两个端点均需满足 include，且均不得命中 exclude）
                    boolean passInclude = options.includePrefixes.isEmpty() ||
                            (startsWithAny(callerClass, options.includePrefixes) && startsWithAny(calleeClass, options.includePrefixes));
                    boolean passExclude = !(startsWithAny(callerClass, options.excludePrefixes) || startsWithAny(calleeClass, options.excludePrefixes));

                    if (passProjectFilter && passInclude && passExclude) {
                        callGraph.computeIfAbsent(callerSig, k -> new HashSet<>()).add(calleeSig);
                    }
                }
            }
        }

        Set<String> allowed;
        if (focusClassOrNull != null && !focusClassOrNull.isBlank()) {
            allowed = computeReachableFromClassBidirectional(signatureToExecutable.keySet(), callGraph, focusClassOrNull);
            callGraph.keySet().removeIf(k -> !allowed.contains(k));
            callGraph.values().forEach(set -> set.retainAll(allowed));
        } else {
            allowed = null;
        }

        Map<String, Integer> idMap = new LinkedHashMap<>();
        int idx = 0;
        for (String k : callGraph.keySet()) {
            if (!idMap.containsKey(k)) idMap.put(k, idx++);
            for (String v : callGraph.get(k)) {
                if (!idMap.containsKey(v)) idMap.put(v, idx++);
            }
        }
        if (allowed == null) {
            for (String s : signatureToExecutable.keySet()) {
                if (!idMap.containsKey(s)) idMap.put(s, idx++);
            }
        } else {
            for (String s : allowed) {
                if (!idMap.containsKey(s)) idMap.put(s, idx++);
            }
        }

        List<Node> nodes = new ArrayList<>();
        for (Map.Entry<String, Integer> e : idMap.entrySet()) {
            String sig = e.getKey();
            String className;
            int lastDot = sig.lastIndexOf('.');
            if (lastDot > 0) {
                className = sig.substring(0, lastDot);
            } else {
                className = sig;
            }
            nodes.add(new Node(e.getValue(), sig, className));
        }

        List<Link> links = new ArrayList<>();
        for (Map.Entry<String, Set<String>> e : callGraph.entrySet()) {
            Integer from = idMap.get(e.getKey());
            if (from == null) continue;
            for (String toSig : e.getValue()) {
                Integer to = idMap.get(toSig);
                if (to == null) continue;
                links.add(new Link(from, to));
            }
        }

        return new MethodGraph(nodes, links);
    }

    public ClassGraph buildClassGraphFrom(MethodGraph methodGraph) {
        Map<String, Integer> classId = new LinkedHashMap<>();
        int idx = 0;
        for (Node n : methodGraph.nodes) {
            if (!classId.containsKey(n.className)) classId.put(n.className, idx++);
        }

        Map<Long, Integer> pairWeight = new HashMap<>();
        for (Link l : methodGraph.links) {
            Node s = methodGraph.nodesById().get(l.source);
            Node t = methodGraph.nodesById().get(l.target);
            if (s == null || t == null) continue;
            int cs = classId.get(s.className);
            int ct = classId.get(t.className);
            if (cs == ct) continue; // 忽略类内调用
            long key = (((long) cs) << 32) | (ct & 0xffffffffL);
            pairWeight.put(key, pairWeight.getOrDefault(key, 0) + 1);
        }

        List<ClassNode> nodes = classId.entrySet().stream()
                .map(e -> new ClassNode(e.getValue(), e.getKey()))
                .collect(Collectors.toList());
        List<ClassLink> links = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : pairWeight.entrySet()) {
            int cs = (int) (e.getKey() >> 32);
            int ct = (int) (long) (e.getKey() & 0xffffffffL);
            links.add(new ClassLink(cs, ct, e.getValue()));
        }
        return new ClassGraph(nodes, links);
    }

    private static Set<String> computeReachableFromClassBidirectional(Set<String> allMethods, Map<String, Set<String>> forward, String focusClass) {
        Set<String> starts = allMethods.stream().filter(s -> s.startsWith(focusClass + ".") || s.contains("." + focusClass + ".")).collect(Collectors.toSet());
        // 构建反向图 callee -> callers
        Map<String, Set<String>> reverse = new HashMap<>();
        for (Map.Entry<String, Set<String>> e : forward.entrySet()) {
            String caller = e.getKey();
            for (String callee : e.getValue()) {
                reverse.computeIfAbsent(callee, k -> new HashSet<>()).add(caller);
            }
        }
        Set<String> visited = new HashSet<>();
        Deque<String> dq = new ArrayDeque<>(starts);
        while (!dq.isEmpty()) {
            String cur = dq.pop();
            if (!visited.add(cur)) continue;
            // 下游
            for (String o : forward.getOrDefault(cur, Collections.emptySet())) {
                if (!visited.contains(o)) dq.push(o);
            }
            // 上游
            for (String p : reverse.getOrDefault(cur, Collections.emptySet())) {
                if (!visited.contains(p)) dq.push(p);
            }
        }
        return visited;
    }

    private static String executableSignature(CtExecutable<?> ex) {
        CtType<?> parentType = ex.getParent(CtType.class);
        String typeName = parentType != null ? parentType.getQualifiedName() : "<anon>";
        String name = ex.getSimpleName();
        return typeName + "." + name + "()";
    }

    private static String execRefSignature(CtExecutableReference<?> execRef) {
        try {
            CtTypeReference<?> declTypeRef = execRef.getDeclaringType();
            String type = declTypeRef != null ? declTypeRef.getQualifiedName() : "<unknown_type>";
            return type + "." + execRef.getSimpleName() + "()";
        } catch (Throwable t) {
            return execRef.getSimpleName() + "()";
        }
    }

    private static String classFromSignature(String sig) {
        if (sig == null) return null;
        int idx = sig.lastIndexOf('.');
        if (idx <= 0) return null;
        return sig.substring(0, idx);
    }

    private static boolean startsWithAny(String fqcn, List<String> prefixes) {
        if (fqcn == null) return false;
        for (String p : prefixes) {
            if (p == null || p.isBlank()) continue;
            if (fqcn.startsWith(p)) return true;
        }
        return false;
    }

    public enum FilterMode {
        NONE,              // 不按项目内外过滤
        CALLEE_IN_PROJECT, // 仅要求被调方在项目内（默认）
        BOTH_IN_PROJECT    // 要求调用方与被调方都在项目内
    }

    public static class FilterOptions {
        public final FilterMode filterMode;
        public final List<String> includePrefixes;
        public final List<String> excludePrefixes;

        public FilterOptions(FilterMode filterMode, List<String> includePrefixes, List<String> excludePrefixes) {
            this.filterMode = filterMode == null ? FilterMode.CALLEE_IN_PROJECT : filterMode;
            this.includePrefixes = includePrefixes == null ? Collections.emptyList() : includePrefixes;
            this.excludePrefixes = excludePrefixes == null ? Collections.emptyList() : excludePrefixes;
        }

        public static FilterOptions defaultCalleeInProject() {
            return new FilterOptions(FilterMode.CALLEE_IN_PROJECT, Collections.emptyList(), Collections.emptyList());
        }
    }

    public static class MethodGraph {
        public final List<Node> nodes;
        public final List<Link> links;

        public MethodGraph(List<Node> nodes, List<Link> links) {
            this.nodes = nodes;
            this.links = links;
        }

        public Map<Integer, Node> nodesById() {
            Map<Integer, Node> m = new HashMap<>();
            for (Node n : nodes) m.put(n.id, n);
            return m;
        }
    }

    public static class Node {
        public final int id;
        public final String name;
        public final String className;

        public Node(int id, String name, String className) {
            this.id = id;
            this.name = name;
            this.className = className;
        }
    }

    public static class Link {
        public final int source;
        public final int target;

        public Link(int source, int target) {
            this.source = source;
            this.target = target;
        }
    }

    public static class ClassGraph {
        public final List<ClassNode> nodes;
        public final List<ClassLink> links;

        public ClassGraph(List<ClassNode> nodes, List<ClassLink> links) {
            this.nodes = nodes;
            this.links = links;
        }
    }

    public static class ClassNode {
        public final int id;
        public final String name;

        public ClassNode(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public static class ClassLink {
        public final int source;
        public final int target;
        public final int weight;

        public ClassLink(int source, int target, int weight) {
            this.source = source;
            this.target = target;
            this.weight = weight;
        }
    }
}


