package com.baidu.cloudsecurity.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.dom4j.*;
import org.dom4j.io.SAXReader;

import java.io.File;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MyBatisMapperParserJson {

    public static void main(String[] args) throws Exception {
        File file = new File("/Users/dongyangwei/IdeaProjects/springcloud/cloud-security/src/main/resources/mapper/UserMapper.xml");
        SAXReader reader = new SAXReader();
        Document doc = reader.read(file);
        Element root = doc.getRootElement();
        String namespace = root.attributeValue("namespace");

        // 1. 解析 <sql> 片段
        Map<String, String> sqlFragments = new HashMap<>();
        for (Iterator<?> it = root.elementIterator("sql"); it.hasNext(); ) {
            Element sql = (Element) it.next();
            String id = sql.attributeValue("id");
            sqlFragments.put(id, sql.getText().trim().replaceAll("\\s+", " ").toUpperCase());
        }

        // 2. 解析 <resultMap>
        Map<String, ResultMapInfo> resultMaps = new HashMap<>();
        for (Iterator<?> it = root.elementIterator("resultMap"); it.hasNext(); ) {
            Element resultMap = (Element) it.next();
            String id = resultMap.attributeValue("id");
            String type = resultMap.attributeValue("type");

            ResultMapInfo info = new ResultMapInfo();
            info.type = type;

            for (Iterator<?> childIt = resultMap.elementIterator(); childIt.hasNext(); ) {
                Element child = (Element) childIt.next();
                String column = child.attributeValue("column").toUpperCase();
                String property = child.attributeValue("property");
                if (column != null && property != null) {
                    info.fieldMap.put(column, property);
                }
            }
            resultMaps.put(id, info);
        }
        // 3. 解析 <select>
        Map<String, Object> result = new LinkedHashMap<>();

        for (Iterator<?> it = root.elementIterator("select"); it.hasNext(); ) {
            Element select = (Element) it.next();
            String id = select.attributeValue("id");
            String resultMapId = select.attributeValue("resultMap");
            String resultType = select.attributeValue("resultType");

            // 构建 SQL 内容（处理 <include>）
            StringBuilder sqlBuilder = new StringBuilder();
            for (Iterator<?> childIt = select.nodeIterator(); childIt.hasNext(); ) {
                Node node = (Node) childIt.next();
                if (node instanceof Element && "include".equals(node.getName())) {
                    String refid = ((Element) node).attributeValue("refid");
                    sqlBuilder.append(sqlFragments.getOrDefault(refid, "")).append(" ");
                } else if (node instanceof Text) {
                    sqlBuilder.append(node.getText().trim()).append(" ");
                }
            }

            String fullSql = sqlBuilder.toString().replaceAll("\\s+", " ");
            Set<String> columns = extractColumns(fullSql);

            if (fullSql.contains("*") && StringUtils.isNotBlank(resultMapId)){
                columns = resultMaps.get(resultMapId).fieldMap.keySet();
            }

            List<String> poFields = new ArrayList<>();

            String poClass;
            if (resultMapId != null) {
                ResultMapInfo mapInfo = resultMaps.get(resultMapId);
                if (mapInfo != null) {
                    poClass = mapInfo.type != null ? mapInfo.type : "N/A";
                    Map<String, String> fieldMap = mapInfo.fieldMap;
                    for (String column : columns) {
                        String property = fieldMap.get(column);
                        if (property != null) {
                            poFields.add(property);
                        }
                    }
                } else {
                    poClass = "N/A";
                }
            } else if (resultType != null) {
                poClass = resultType;
                for (String column : columns) {
                    poFields.add(toCamelCase(column));
                }
            } else {
                poClass = "N/A";
            }

            // 构造 JSON 对象
            Map<String, Object> oneMethod = new LinkedHashMap<>();
            oneMethod.put("poClass", poClass);
            oneMethod.put("fields", poFields);

            result.put(namespace + "." + id, oneMethod);
        }

        // 输出 JSON
        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(result);
        System.out.println(json);
    }

    // 提取 SELECT 字段
    private static Set<String> extractColumns(String sql) {
        Set<String> columns = new LinkedHashSet<>();
        Pattern pattern = Pattern.compile("select(.*?)from", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(sql);
        if (matcher.find()) {
            String selectPart = matcher.group(1);
            String[] fields = selectPart.split(",");
            for (String field : fields) {
                String col = field.trim();
                if (col.contains(" as ")) {
                    col = col.substring(col.lastIndexOf(" as ") + 4).trim();
                }else if (col.contains(" AS ")){
                    col = col.substring(col.lastIndexOf(" AS ") + 4).trim();
                }
                else if (col.contains(".")) {
                    col = col.substring(col.lastIndexOf('.') + 1).trim().toUpperCase();
                }
                if (!col.isEmpty()) {
                    columns.add(col);
                }
            }
        }
        return columns;
    }

    // 下划线转驼峰
    private static String toCamelCase(String input) {
        StringBuilder result = new StringBuilder();
        if (!input.contains("_")) return input;
        boolean nextUpper = false;
        for (char c : input.toCharArray()) {
            if (c == '_') {
                nextUpper = true;
            } else {
                result.append(nextUpper ? Character.toUpperCase(c) : Character.toLowerCase(c));
                nextUpper = false;
            }
        }
        return result.toString();
    }
    static class ResultMapInfo {
        String type;
        Map<String, String> fieldMap = new LinkedHashMap<>();
    }
}