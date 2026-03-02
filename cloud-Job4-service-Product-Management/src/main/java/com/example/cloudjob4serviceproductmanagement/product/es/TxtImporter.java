package com.example.cloudjob4serviceproductmanagement.product.es;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import lombok.val;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class TxtImporter {
    private final ElasticsearchClient client;

    public TxtImporter(ElasticsearchClient client) {
        this.client = client;
    }

    public void importTxtFiles(String dirPath, String index) throws IOException {
        Files.walk(Paths.get(dirPath))
                .filter(p -> p.toString().endsWith(".txt"))
                .forEach(path -> {
                    try {
                        String content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
                        String fileName = path.getFileName().toString();

                        Map<String, Object> document = new HashMap<>();
                        document.put("filename", fileName);
                        document.put("content", content);

                        client.index(i -> i
                                .index(index)
                                .id(fileName)  // 使用文件名作为 ID
                                .document(document)
                        );

                        System.out.println("Indexed: " + fileName);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
    }
}
