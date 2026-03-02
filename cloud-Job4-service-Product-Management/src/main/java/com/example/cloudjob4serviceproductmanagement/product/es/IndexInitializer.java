package com.example.cloudjob4serviceproductmanagement.product.es;

import co.elastic.clients.elasticsearch.ElasticsearchClient;

import java.io.IOException;

public class IndexInitializer {
    public static void createIndex(ElasticsearchClient client, String index) throws IOException {
        boolean exists = client.indices().exists(e -> e.index(index)).value();
        if (exists) {
            System.out.println("Index already exists: " + index);
            return;
        }

        client.indices().create(c -> c
                .index(index)
                .settings(s -> s
                        .analysis(a -> a
                                .analyzer("ik_custom", ad -> ad
                                        .custom(ca -> ca
                                                .tokenizer("ik_max_word")
                                        )
                                )
                        )
                )
                .mappings(m -> m
                        .properties("filename", p -> p.keyword(k -> k))
                        .properties("content", p -> p
                                .text(t -> t
                                        .analyzer("ik_max_word")
                                        .searchAnalyzer("ik_smart")
                                )
                        )
                )
        );

        System.out.println("Index created: " + index);
    }
}
