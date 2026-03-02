package com.baidu.cloudes.controller;

import com.baidu.cloudes.entity.Doc;
import com.baidu.cloudes.entity.UploadFile;
import com.baidu.cloudes.service.DocService;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/doc")
public class DocController {

    @Autowired
    private DocService docService;

    @PostMapping("/importFile")
    public ResponseEntity<String> importDocFile(@RequestBody UploadFile uploadFile ) throws IOException {
        // 使用 Apache POI 读取 .docx 文件内容
        StringBuilder contentBuilder = new StringBuilder();
        try (FileInputStream fis = new FileInputStream(uploadFile.getPath());
             XWPFDocument document = new XWPFDocument(fis)) {
            document.getParagraphs().forEach(p -> contentBuilder.append(p.getText()).append("\n"));
        }
        String content = contentBuilder.toString();
        Doc doc = new Doc();
        doc.setContent(content);
        doc.setTitle(uploadFile.getTitle());
        doc.setId(UUID.randomUUID().toString());
        docService.importDoc(uploadFile.getIndex(), doc);
        return ResponseEntity.ok("Document imported");
    }

    @PostMapping("/import")
    public ResponseEntity<String> importDoc(@RequestBody Doc  doc) throws IOException {

        docService.importDoc(doc.getIndex(), doc);
        return ResponseEntity.ok("Document imported");
    }

    @GetMapping("/search")
    public ResponseEntity<List<Doc>> search(@RequestParam String keyword, @RequestParam String index) throws IOException {
        return ResponseEntity.ok(docService.search(index, keyword));
    }

    @GetMapping("/searchTitle")
    public ResponseEntity<List<Doc>> searchTitle(@RequestParam String title, @RequestParam String index) throws IOException {
        return ResponseEntity.ok(docService.searchByTitle(title, index));
    }

}
