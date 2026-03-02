package com.baidu.cloudes.es;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.util.ObjectBuilder;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Function;
import com.baidu.cloudes.es.ESClientFactory;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

public class App {
    public static void main(String[] args) throws IOException {
        ElasticsearchClient client = ESClientFactory.create();

        String indexName = "宁波银行";
        String filePath = "/Users/dongyangwei/IdeaProjects/springcloud/cloud-Job4-service-Product-Management/src/main/resources/doc/宁波银行加保标准化接口文档v1.3.docx"; // 替换为你的 txt 文件路径
        // 使用 Apache POI 读取 .docx 文件内容
        StringBuilder contentBuilder = new StringBuilder();
        try (FileInputStream fis = new FileInputStream(filePath);
             XWPFDocument document = new XWPFDocument(fis)) {
            document.getParagraphs().forEach(p -> contentBuilder.append(p.getText()).append("\n"));
        }
        String content = contentBuilder.toString();

        // 上传文档
        IndexRequest<Map<String, Object>> request = IndexRequest.of(i -> i
                .index(indexName)
                .document(Map.of(
                        "filename", filePath,
                        "content", content
                ))
        );
        client.index(request);
        System.out.println("上传完成");

        // 搜索关键词
        String keyword = "Elasticsearch"; // 替换为你的关键词
        SearchRequest searchRequest = SearchRequest.of(s -> s
                .index(indexName)
                .query(q -> q
                        .match(m -> m
                                .field("content")
                                .query(keyword)
                        )
                )
        );

        SearchResponse<Map> response = client.search(searchRequest, Map.class);

        System.out.println("搜索结果：");
        for (Hit<Map> hit : response.hits().hits()) {
            System.out.println("文件: " + hit.source().get("filename"));
            System.out.println("内容片段: " + hit.source().get("content").toString().substring(0, 100));
        }
    }
}