package com.baidu.cloudsecurity.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FileTest {
    public static void main(String[] args) {
        ExecutorService pool = Executors.newFixedThreadPool(50);
        String base = "/Users/dongyangwei/IdeaProjects/springcloud/cloud-security/src/main/java/com/baidu/cloudsecurity/test-iofile/no";
//        String base = "/Users/dongyangwei/IdeaProjects/springcloud/cloud-security/src/main/java/com/baidu/cloudsecurity/test-iofile/no";

        for (int i = 0; i < 1000; i++) {
            File f = new File(base);
            f.delete();

            for (int j = 0; j < 50; j++) {
                pool.submit(() -> {
                    File dir = new File(base);
                    boolean ok = dir.mkdirs();
                    if (!ok && !dir.exists()) {
                        System.out.println("失败但目录不存在 => 并发问题");
                    }
//                    try {
//                        Files.createDirectories(Paths.get(base));
//                    } catch (FileAlreadyExistsException e) {
//                        e.printStackTrace();
//                    }catch (IOException e){
//                        System.out.println("失败但目录不存在 => 并发问题");
//                    }
                });
            }
        }
        pool.shutdown();
    }
}
