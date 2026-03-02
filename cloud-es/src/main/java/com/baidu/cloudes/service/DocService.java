package com.baidu.cloudes.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import com.baidu.cloudes.entity.Doc;
import com.sun.source.tree.Tree;
import org.apache.poi.hslf.util.LocaleDateFormat;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import co.elastic.clients.elasticsearch.core.search.Hit;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DocService {

    private final ElasticsearchClient esClient;

    @Autowired
    public DocService(ElasticsearchClient esClient) {
        this.esClient = esClient;
    }

    public void createIndexIfNotExist(String indexName) throws IOException {
        boolean exists = esClient.indices().exists(e -> e.index(indexName)).value();
        if (!exists) {
            esClient.indices().create(c -> c
                    .index(indexName)
                    .settings(s -> s.analysis(a -> a
                            .analyzer("ik_max_word", an -> an
                                    .custom(ca -> ca
                                            .tokenizer("ik_max_word")
                                    )
                            )
                    ))
                    .mappings(m -> m
                            .properties("title", p -> p.text(t -> t.analyzer("ik_max_word")))
                            .properties("content", p -> p.text(t -> t.analyzer("ik_max_word")))
                    )
            );
        }
    }

    public void importDoc(String index, Doc doc) throws IOException {
        createIndexIfNotExist(index);
        esClient.index(i -> i
                .index(index)
                .id(doc.getId())
                .document(doc)
        );
    }

    public List<Doc> search(String index, String keyword) throws IOException {
        SearchResponse<Doc> response = esClient.search(s -> s
                .index(index)
                .query(q -> q
                        .match(m -> m
                                .field("content")
                                .query(keyword)
                        )
                ), Doc.class);


        return response.hits().hits().stream()
                .map(Hit::source)
                .collect(Collectors.toList());
    }

    public List<Doc> searchByTitle(String title, String index) throws IOException {
        SearchResponse<Doc> response = esClient.search(s -> s
                        .index(index)
                        .query(q -> q
                                .match(m -> m
                                        .field("title")
                                        .query(title)
                                )
                        ),
                Doc.class);

        return response.hits().hits().stream()
                .map(Hit::source)
                .collect(Collectors.toList());
    }

    public void parseWordFile(String filePath) {
        try (InputStream is = new FileInputStream(filePath);
             XWPFDocument document = new XWPFDocument(is)) {

            // 1. 读取段落
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            System.out.println(">>> 段落内容：");
            for (XWPFParagraph para : paragraphs) {
                System.out.println(para.getText());
            }

            // 2. 读取表格
            List<XWPFTable> tables = document.getTables();
            System.out.println(">>> 表格内容：");
            for (XWPFTable table : tables) {
                for (XWPFTableRow row : table.getRows()) {
                    List<XWPFTableCell> cells = row.getTableCells();
                    for (XWPFTableCell cell : cells) {
                        System.out.print(cell.getText() + "\t");
                    }
                    System.out.println(); // 换行
                }
                System.out.println("------");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
//        LocalDate date = LocalDate.parse("2026-08-23");
//        LocalDate date2 = LocalDate.parse("2026-09-21");
//        System.out.println(ChronoUnit.DAYS.between(date, date2));
//        System.out.println(date.plusDays(30));
//        System.out.println(date.plusDays(30).compareTo(date2));
//        ArrayList<Object> objects = new ArrayList<>(8);
//        objects.add(1,"1");
        TreeNode root = new TreeNode(1);
        TreeNode left = new TreeNode(2);
        TreeNode right = new TreeNode(3);
        root.left = left;
        root.right = right;

        Stack<TreeNode> stack = new Stack<>();
        stack.push(root);
        List<Integer> arrayList = new ArrayList<>();
        while(!stack.isEmpty()){
            TreeNode pop = stack.pop();
            arrayList.add(pop.val);
            if (pop.left != null){
                stack.push(pop.left);
            }
            if (pop.right != null){
                stack.push(pop.right);
            }
        }
        Collections.reverse(arrayList);
        System.out.println(arrayList);


    }

    public void postOrderT(TreeNode node){
        if (node == null) return;
        postOrderT(node.left);
        postOrderT(node.right);
        System.out.println(node.val);
    }
}

class TreeNode {
    int val;
    TreeNode left;
    TreeNode right;
    TreeNode(int val){
        this.val = val;
    }
}
