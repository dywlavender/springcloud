package com.baidu.cloudsecurity.service;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.*;



public class SqlFieldChecker {

    private final Map<String, Set<String>> mapperFieldMap = new HashMap<>();
    private final Map<String, String> mapperPoClassMap = new HashMap<>();

    public void loadFieldMapping(String jsonPath) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Map<String, Object>> jsonData = mapper.readValue(
                new File(jsonPath),
                mapper.getTypeFactory().constructMapType(Map.class, String.class, Map.class)
        );

        for (Map.Entry<String, Map<String, Object>> entry : jsonData.entrySet()) {
            String mapperMethod = entry.getKey();
            Map<String, Object> data = entry.getValue();
            String poClass = (String) data.get("poClass");
            List<String> fields = (List<String>) data.get("fields");
            mapperFieldMap.put(mapperMethod, new HashSet<>(fields));
            mapperPoClassMap.put(mapperMethod, poClass);
        }
    }

    public boolean containsMapper(String fullMethod) {
        return mapperFieldMap.containsKey(fullMethod);
    }

    public boolean isFieldMissing(String mapperMethod, String field) {
        Set<String> fields = mapperFieldMap.get(mapperMethod);
        return fields != null && !fields.contains(field);
    }

    public String getPoClass(String mapperMethod) {
        return mapperPoClassMap.get(mapperMethod);
    }
}