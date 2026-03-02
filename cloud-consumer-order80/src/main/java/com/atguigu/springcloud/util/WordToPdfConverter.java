package com.atguigu.springcloud.util;


import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.*;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;

import java.io.*;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WordToPdfConverter {
    public static void main(String[] args) throws IOException, DocumentException {

        Map<String, Object> data = new HashMap<>();//要插入的数据
        data.put("add","guangzhou");
        //初始化itext
        //设置编码
        BaseFont baseFont = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H",BaseFont.NOT_EMBEDDED);

        FileOutputStream outputStream = new FileOutputStream("/Users/dongyangwei/Documents/测试1.pdf");
        FileInputStream fileInputStream = new FileInputStream("/Users/dongyangwei/Documents/测试.pdf");
        PdfReader pdfReader = new PdfReader(fileInputStream);
        PdfStamper stamper = new PdfStamper(pdfReader,outputStream);

        AcroFields acroFields = stamper.getAcroFields();

        acroFields.addSubstitutionFont(baseFont);

        acroFields.setField("${name}","zs");
        //写入数据
        for(String key:data.keySet()){
            String value=data.get(key).toString();

            //key对应模板数据域的名称
            acroFields.setField(key,value);
        }
        stamper.setFormFlattening(true);
        stamper.close();
        pdfReader.close();


    }

    public static void mains(String[] args) throws DocumentException {
        String inputWordFile ="/Users/dongyangwei/Documents/开心项目.docx";
        String outputPdfFile = "/Users/dongyangwei/Documents/开心项目导出.pdf";

        try {
            // 读取Word文档
            FileInputStream fis = new FileInputStream(inputWordFile);
            XWPFDocument document = new XWPFDocument(fis);
            Document pdf = new Document();
            PdfWriter.getInstance(pdf,new FileOutputStream(outputPdfFile));
            pdf.open();

            List<XWPFParagraph> paragraphs = document.getParagraphs();
            for (XWPFParagraph paragraph : paragraphs) {
                Paragraph elements = new Paragraph(paragraph.getText());
                elements.setFont(new Font(Font.FontFamily.HELVETICA));
                pdf.add(elements);

            }
            pdf.close();
            document.close();

//
//            PdfOptions pdfOptions = PdfOptions.create();
//            FileOutputStream fileOutputStream = new FileOutputStream(outputPdfFile);
//            PdfConverter.getInstance().convert(document, fileOutputStream, pdfOptions);

//
//            // 创建PDF文档
//            PDDocument pdfDocument = new PDDocument();
//            PDPage page = new PDPage();
//            pdfDocument.addPage(page);
//
//            // 创建PDF内容流
////            PDPageContentStream contentStream = new PDPageContentStream(pdfDocument, page, PDPageContentStream.AppendMode.APPEND, true);
////            contentStream.setFont(PDType1Font.HELVETICA, 12);
//
//            PDPageContentStream contentStream = new PDPageContentStream(pdfDocument, page, PDPageContentStream.AppendMode.APPEND, true);
//            PDType0Font font = PDType0Font.load(pdfDocument, WordToPdfConverter.class.getResourceAsStream("/arialuni.ttf"));
//            contentStream.setFont(font, 12);
//            // 提取Word文档中的段落和表格并写入PDF
//            // 提取Word文档中的段落和表格并写入PDF
//            List<XWPFParagraph> paragraphs = document.getParagraphs();
//            for (XWPFParagraph para : paragraphs) {
//                float x = para.getBorderLeft().getValue();
//
//                float y = para.getBorderTop().getValue();
//
//                contentStream.beginText();
//                contentStream.setFont(font, 12);
//                contentStream.newLineAtOffset(x, y); // 设置文本位置
//                contentStream.showText(para.getText());
//                contentStream.endText();
//            }
//
//            List<XWPFTable> tables = document.getTables();
//            for (XWPFTable table : tables) {
//                List<XWPFTableRow> rows = table.getRows();
//                for (XWPFTableRow row : rows) {
//                    List<XWPFTableCell> cells = row.getTableCells();
//                    for (XWPFTableCell cell : cells) {
//                        float x = getXCoordinate(cell);
//                        float y = getYCoordinate(cell);
//
//                        contentStream.beginText();
//                        contentStream.setFont(font, 12);
//                        contentStream.newLineAtOffset(x, y);
//                        contentStream.showText(cell.getText());
//                        contentStream.endText();
//                    }
//                }
//            }
//
//            contentStream.close();
//            pdfDocument.save(outputPdfFile);
//            pdfDocument.close();
//            fis.close();
//
//            System.out.println("Word文档已成功转换为PDF文件。");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}

