package com.atguigu.springcloud.threadPool;

import org.apache.tomcat.jni.Time;

import java.util.ArrayList;
import java.util.concurrent.*;

public class MyTheadPool {
    private ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(3,10,
            10, TimeUnit.SECONDS,new ArrayBlockingQueue<>(10),new ThreadPoolExecutor.AbortPolicy());
    public MyTheadPool(){

    }

    public ThreadPoolExecutor getThreadPoolExecutor(){
        return  threadPoolExecutor;
    }

    public void testAsync(){

        ThreadPoolExecutor executor = this.threadPoolExecutor;
        long startTime = System.currentTimeMillis();
        System.out.println("主线程开始");

        executor.submit(new Runnable() {
            @Override
            public void run() {
                System.out.println("线程1，等待5S");
                try {
                    Thread.sleep(5);
                    System.out.println("线程1，等待结束");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        executor.submit(new Runnable() {
            @Override
            public void run() {
                System.out.println("线程2，等待5S");
                try {
                    Thread.sleep(5);
                    System.out.println("线程2，等待结束");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        executor.submit(new Runnable() {
            @Override
            public void run() {
                System.out.println("线程3，等待5S");
                try {
                    Thread.sleep(5);
                    System.out.println("线程3，等待结束");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        long costTime = System.currentTimeMillis()-startTime;
        System.out.println("主线程结束,耗时："+ costTime);
    }

    public CountDownLatch testAsyncCountDownWatch(){
        ThreadPoolExecutor executor = this.threadPoolExecutor;
        long startTime = System.currentTimeMillis();
        System.out.println("主线程开始");
        CountDownLatch downLatch = new CountDownLatch(3);
        executor.submit(new Runnable() {
            @Override
            public void run() {
                System.out.println("线程1，等待5S");
                try {
                    Thread.sleep(5000);
                    System.out.println("线程1，等待结束");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                downLatch.countDown();

            }
        });
        executor.submit(new Runnable() {
            @Override
            public void run() {
                System.out.println("线程2，等待5S");
                try {
                    Thread.sleep(1500);
                    System.out.println("线程2，等待结束");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                downLatch.countDown();

            }
        });
        executor.submit(new Runnable() {
            @Override
            public void run() {
                System.out.println("线程3，等待5S");
                try {
                    Thread.sleep(15000);
                    System.out.println("线程3，等待结束");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                downLatch.countDown();

            }
        });
        long costTime = System.currentTimeMillis()-startTime;
        System.out.println("主线程结束,耗时："+ costTime);
        return downLatch;
    }

    public void testCompletableFuture(){
        long s = System.currentTimeMillis();
        CountDownLatch countDownLatch = new CountDownLatch(3);
        CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            countDownLatch.countDown();
            System.out.println(Thread.currentThread().getName()+" 执行结束");
            return "线程1";
        }, this.threadPoolExecutor);

        CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(13000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            countDownLatch.countDown();
            System.out.println(Thread.currentThread().getName()+" 执行结束");
            return "线程2";
        }, this.threadPoolExecutor);

        CompletableFuture<String> future3 = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(4000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            countDownLatch.countDown();
            System.out.println(Thread.currentThread().getName()+" 执行结束");
            return "线程3";
        }, this.threadPoolExecutor);


        try {
            System.out.println("返回："+future1.get(5, TimeUnit.SECONDS));
        } catch (Exception e) {
            System.out.println(e);
        }
        try {
            System.out.println("返回："+future2.get(5, TimeUnit.SECONDS));
        } catch (Exception e) {
            System.out.println(e);
        }
        try {
            System.out.println("返回："+future3.get(5, TimeUnit.SECONDS));
        } catch (Exception e) {
            System.out.println(e);
        }
        long e = System.currentTimeMillis() - s;
        System.out.println(Thread.currentThread().getName()+"  等待时间:"+e);
    }


    public void testCompletableFutureWithCountDownLatch(){
        long s = System.currentTimeMillis();
        CountDownLatch countDownLatch = new CountDownLatch(3);
        CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            countDownLatch.countDown();
            System.out.println(Thread.currentThread().getName()+" 执行结束");
            return "线程1";
        }, this.threadPoolExecutor);

        CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(13000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            countDownLatch.countDown();
            System.out.println(Thread.currentThread().getName()+" 执行结束");
            return "线程2";
        }, this.threadPoolExecutor);

        CompletableFuture<String> future3 = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(4000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            countDownLatch.countDown();
            System.out.println(Thread.currentThread().getName()+" 执行结束");
            return "线程3";
        }, this.threadPoolExecutor);


        try {
            System.out.println("返回："+future1.get(5, TimeUnit.SECONDS));
        } catch (Exception e) {
            System.out.println(e);
        }
        try {
            System.out.println("返回："+future2.get(5, TimeUnit.SECONDS));
        } catch (Exception e) {
            System.out.println(e);
        }
        try {
            System.out.println("返回："+future3.get(5, TimeUnit.SECONDS));
        } catch (Exception e) {
            System.out.println(e);
        }
        long e = System.currentTimeMillis() - s;
        System.out.println(Thread.currentThread().getName()+"  等待时间:"+e);
    }


    public void testStartAtSameTime(){
        CountDownLatch countDownLatch = new CountDownLatch(1);
        CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> {

            try {
                countDownLatch.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println(Thread.currentThread().getId()+",开始时间："+System.currentTimeMillis());
            System.out.println(Thread.currentThread().getName()+" 执行结束");
            return "线程1";
        }, this.threadPoolExecutor);

        CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> {

            try {
                countDownLatch.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println(Thread.currentThread().getId()+",开始时间："+System.currentTimeMillis());

            System.out.println(Thread.currentThread().getName()+" 执行结束");
            return "线程2";
        }, this.threadPoolExecutor);

        CompletableFuture<String> future3 = CompletableFuture.supplyAsync(() -> {
            try {
                countDownLatch.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            System.out.println(Thread.currentThread().getId()+",开始时间："+System.currentTimeMillis());

            System.out.println(Thread.currentThread().getName()+" 执行结束");
            return "线程3";
        }, this.threadPoolExecutor);
        countDownLatch.countDown();
    }


    public void testStartAtSameTimeWithCyclicBarrier(){
        CyclicBarrier cyclicBarrier = new CyclicBarrier(3);
        CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> {

            try {
                cyclicBarrier.await();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            System.out.println(Thread.currentThread().getId()+",开始时间："+System.currentTimeMillis());
            System.out.println(Thread.currentThread().getName()+" 执行结束");
            return "线程1";
        }, this.threadPoolExecutor);

        CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> {

            try {
                cyclicBarrier.await();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            System.out.println(Thread.currentThread().getId()+",开始时间："+System.currentTimeMillis());

            System.out.println(Thread.currentThread().getName()+" 执行结束");
            return "线程2";
        }, this.threadPoolExecutor);

        CompletableFuture<String> future3 = CompletableFuture.supplyAsync(() -> {
            try {
                cyclicBarrier.await();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            System.out.println(Thread.currentThread().getId()+",开始时间："+System.currentTimeMillis());

            System.out.println(Thread.currentThread().getName()+" 执行结束");
            return "线程3";
        }, this.threadPoolExecutor);
    }


    public void testStartAtSameTimeWithAllof(){
        long s = System.currentTimeMillis();
        CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> {
            System.out.println("线程1 开始时间："+System.currentTimeMillis());
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println("线程1 执行结束");
            return "线程1";
        }, this.threadPoolExecutor);

        CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> {
            System.out.println("线程2 开始时间："+System.currentTimeMillis());
            try {
                Thread.sleep(15000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println("线程2 执行结束");


            return "线程2";
        }, this.threadPoolExecutor);

        CompletableFuture<String> future3 = CompletableFuture.supplyAsync(() -> {
            System.out.println("线程3 开始时间："+System.currentTimeMillis());
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println("线程3 执行完成");

            return "线程3";
        }, this.threadPoolExecutor);

        CompletableFuture[] completableFutures2 = new CompletableFuture[]{future1, future2, future3};
        try {

            CompletableFuture.allOf(completableFutures2).get(4, TimeUnit.SECONDS);
        } catch (InterruptedException |ExecutionException | TimeoutException e) {
            System.out.println(e);
            System.out.println("定时4s 后退出等待");
        }

        for (CompletableFuture future : completableFutures2) {

            if (future.isDone()){
                try {
                    System.out.println("子线程执行结果： " + future.get());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else {
                System.out.println("子线程 手动停止： " + future.toString());
                future.cancel(true);
            }
        }

        long e = System.currentTimeMillis() - s;
        System.out.println("总耗时： " + e);

    }


    public static void main(String[] args) {
        MyTheadPool myTheadPool = new MyTheadPool();
//        myTheadPool.testAsync();
//        CountDownLatch countDownLatch = myTheadPool.testAsyncCountDownWatch();
//        try {
//            System.out.println("main主线程等待");
//            long s = System.currentTimeMillis();
//            countDownLatch.await(6,TimeUnit.SECONDS);
//            long e = System.currentTimeMillis()-s;
//            System.out.println("main主线程的等待结束,耗时："+e);
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//        myTheadPool.testCompletableFuture();
//        myTheadPool.testCompletableFutureWithCountDownLatch();
//        myTheadPool.testStartAtSameTimeWithCyclicBarrier();
        myTheadPool.testStartAtSameTimeWithAllof();
    }




}
