package com.example.cloudjob4serviceproductmanagement.product.es;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;

import java.io.IOException;
import java.util.Map;

public class TxtSearcher {
    private final ElasticsearchClient client;

    public TxtSearcher(ElasticsearchClient client) {
        this.client = client;
    }

    public void search(String index, String keyword) throws IOException {
        SearchResponse<Map> response = client.search(s -> s
                        .index(index)
                        .query(q -> q
                                .match(m -> m
                                        .field("content")
                                        .query(keyword)
                                )
                        )
                        .size(10),
                Map.class);

        for (Hit<Map> hit : response.hits().hits()) {
            String filename = (String) hit.source().get("filename");
            String content = (String) hit.source().get("content");
            System.out.println("Matched: " + filename + "\nContent: " + content + "\n");
        }
    }
}
