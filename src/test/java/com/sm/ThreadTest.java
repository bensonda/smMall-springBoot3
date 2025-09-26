package com.sm;

import org.junit.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
public class ThreadTest {

//   volatile ReentrantLock reentrantLock= new ReentrantLock(true);
     AtomicBoolean t=new AtomicBoolean(false);
    public volatile LinkedBlockingQueue<String> blockingQueue =new LinkedBlockingQueue<>();
    @Test
    public void start() throws InterruptedException {
        AtomicInteger c =new AtomicInteger(1);
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(2, 2, 1, TimeUnit.MINUTES, new ArrayBlockingQueue<>(100), r -> new Thread(r, "r" + c.getAndIncrement()), new ThreadPoolExecutor.AbortPolicy());
        for (int i=0;i<100;i++){
            blockingQueue.add(String.valueOf(i) );
        }
        getBlock getBlock = new getBlock(blockingQueue,t);
        getBlock1 getBlock1 = new getBlock1(blockingQueue,t);
        threadPoolExecutor.execute(getBlock);
        threadPoolExecutor.execute(getBlock1);
        Thread.sleep(1000);
    }

    static class getBlock implements Runnable{
        public volatile LinkedBlockingQueue<String> blockingQueue;
        volatile AtomicBoolean t;
        public getBlock(LinkedBlockingQueue<String> blockingQueue,AtomicBoolean t){
            this.blockingQueue=blockingQueue;
            this.t=t;
        }

        @Override
        public void run() {
            while (!blockingQueue.isEmpty()) {
                try {
                    if (t.get())
                        System.out.println(Thread.currentThread().getName()+blockingQueue.take());
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }finally {
                    if (t.get())
                        t.set(false);
                    Thread.yield();
                }
            }
        }
    }

    static class getBlock1 implements Runnable {
        public volatile LinkedBlockingQueue<String> blockingQueue;
        volatile AtomicBoolean t;

        public getBlock1(LinkedBlockingQueue<String> blockingQueue, AtomicBoolean t) {
            this.blockingQueue = blockingQueue;
            this.t = t;
        }

        @Override
        public void run() {
            while (!blockingQueue.isEmpty()) {
                try {
                    if (!t.get())
                        System.out.println(Thread.currentThread().getName() + blockingQueue.take());
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                } finally {
                    if (!t.get())
                        t.set(true);
                    Thread.yield();
                }
            }
        }
    }


}
