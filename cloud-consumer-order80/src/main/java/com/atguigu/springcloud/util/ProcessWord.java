package com.atguigu.springcloud.util;

import java.io.FileInputStream;
import java.io.FileNotFoundException;

public class ProcessWord {
    public static void main(String[] args) throws FileNotFoundException {
        String path = "/Users/dongyangwei/Documents/开心项目.docx";
        FileInputStream fileInputStream = new FileInputStream(path);
        XWPFDocument document = new XWPFDocument(fileInputStream);
    }
}
