package com.baidu.cloudsecurity.mapper;

import org.camunda.feel.syntaxtree.In;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.concurrent.*;

public class Temperatures {
    private static String  base = "/Users/dongyangwei/IdeaProjects/springcloud/cloud-security/src/main/java/com/baidu/cloudsecurity/test-iofile/no";


    public int[] dailyTemperatures(int[] temperatures) {
        int[] ans = new int[temperatures.length];
        Stack<Integer> stack = new Stack<>();
        for(int i = temperatures.length-1;i>=0;i--){
            while(!stack.isEmpty() && temperatures[stack.peek()]< temperatures[i]) stack.pop();
            if (!stack.isEmpty()) ans[i] = stack.peek() - i;
            stack.push(i);
        }
        return ans;
    }

    public static void main(String[] args) {
        int task = 1000;
        ThreadPoolExecutor executor = new ThreadPoolExecutor(50, 50, 0L, TimeUnit.SECONDS, new ArrayBlockingQueue<>(100000), new ThreadPoolExecutor.DiscardPolicy());

        CyclicBarrier cyclicBarrier = new CyclicBarrier(task);
        CompletableFuture<?>[] futures = new CompletableFuture[task];

        for (int i = 0; i < task; i++) {
            File file = new File(base);
            file.delete();
//            futures[i] = nioCreateFile(i,executor,cyclicBarrier);
            futures[i] = ioCreateFile(i,executor,cyclicBarrier);
//            ioCreateFile(executor);
        }

        CompletableFuture.allOf(futures).join();
        System.out.println("全部任务完成");
        executor.shutdown();

    }

    private static CompletableFuture<Void>   nioCreateFile(int idx,ThreadPoolExecutor executor,CyclicBarrier cyclicBarrier) {
        CompletableFuture<Void> runAsync = CompletableFuture.runAsync(
                () -> {
                    try {
                        System.out.println("线程 " + idx + " 准备完成");
//                        cyclicBarrier.await();
                        Path path = Paths.get(base);
                        Files.createDirectories(path);
                    }
                    catch (FileAlreadyExistsException fe){
                        System.out.println("线程 " + idx + ":FileAlreadyExistsException");
                    }
                    catch (IOException e) {
                        e.printStackTrace();
                    }
                    System.out.println("线程 " + idx + "执行完成");
                }
                , executor);
        return runAsync;
    }
    private static CompletableFuture<Void>  ioCreateFile(int idx,ThreadPoolExecutor executor,CyclicBarrier cyclicBarrier) {
        return CompletableFuture.runAsync(
                () -> {
                    try {
//                        System.out.println("线程 " + idx + " 准备完成");
//                        cyclicBarrier.await();
                        File file = new File(base);
                        if(!file.exists()){
                            boolean ok = file.mkdirs();
                            if (!ok && !file.exists()) {
                                System.out.println("失败但目录不存在 => 并发问题");
                                throw new RuntimeException("创建为文件夹异常");
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("线程 " + idx + ": 创建为文件夹异常" );
                    }
//                    System.out.println("线程 " + idx + "执行完成");
                }
        );
    }
}
