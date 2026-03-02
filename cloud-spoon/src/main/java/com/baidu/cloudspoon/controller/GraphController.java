package com.baidu.cloudspoon.controller;

import com.baidu.cloudspoon.service.CallGraphService;
import com.baidu.cloudspoon.service.CallGraphService.ClassGraph;
import com.baidu.cloudspoon.service.CallGraphService.MethodGraph;
import com.baidu.cloudspoon.service.CallGraphService.FilterMode;
import com.baidu.cloudspoon.service.CallGraphService.FilterOptions;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/graph")
public class GraphController {

    private final CallGraphService callGraphService;

    public GraphController(CallGraphService callGraphService) {
        this.callGraphService = callGraphService;
    }

    @GetMapping(value = "/build", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> buildGraph(@RequestParam("source") String sourceRoot,
                                          @RequestParam(value = "class", required = false) String clazz,
                                          @RequestParam(value = "level", required = false, defaultValue = "method") String level,
                                          @RequestParam(value = "filterMode", required = false, defaultValue = "CALLEE_IN_PROJECT") String filterMode,
                                          @RequestParam(value = "include", required = false) String include,
                                          @RequestParam(value = "exclude", required = false) String exclude) {

        FilterMode fm;
        try {
            fm = FilterMode.valueOf(filterMode.toUpperCase());
        } catch (Exception e) {
            fm = FilterMode.CALLEE_IN_PROJECT;
        }
        FilterOptions options = new FilterOptions(
                fm,
                splitCsv(include),
                splitCsv(exclude)
        );

        MethodGraph mg = callGraphService.buildMethodGraph(sourceRoot, clazz, options);
        if ("class".equalsIgnoreCase(level)) {
            ClassGraph cg = callGraphService.buildClassGraphFrom(mg);
            Map<String, Object> resp = new HashMap<>();
            resp.put("level", "class");
            resp.put("nodes", cg.nodes);
            resp.put("links", cg.links);
            return resp;
        }
        Map<String, Object> resp = new HashMap<>();
        resp.put("level", "method");
        resp.put("nodes", mg.nodes);
        resp.put("links", mg.links);
        return resp;
    }

    private static java.util.List<String> splitCsv(String s) {
        if (s == null || s.isBlank()) return java.util.Collections.emptyList();
        String[] parts = s.split(",");
        java.util.List<String> list = new java.util.ArrayList<>();
        for (String p : parts) {
            String v = p.trim();
            if (!v.isEmpty()) list.add(v);
        }
        return list;
    }
}


