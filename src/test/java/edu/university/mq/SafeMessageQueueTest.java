package edu.university.mq;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class SafeMessageQueueTest {

    @Test
    public void testPutTakeSingleThread() throws InterruptedException {
        SafeMessageQueue<String> q = new SafeMessageQueue<>(3);
        q.put("a");
        q.put("b");
        assertEquals(2, q.size());
        String x = q.take();
        assertEquals("a", x);
        assertEquals(1, q.size());
    }

    @Test
    public void testMultipleProducersConsumers() throws InterruptedException {
        final int producers = 3;
        final int consumers = 3;
        final int messagesPerProducer = 50;
        final SafeMessageQueue<String> q = new SafeMessageQueue<>(10);
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch done = new CountDownLatch(producers + consumers);
        final AtomicInteger consumedCount = new AtomicInteger(0);

        for (int i = 0; i < producers; i++) {
            final int id = i;
            new Thread(() -> {
                try {
                    startLatch.await();
                    for (int m = 0; m < messagesPerProducer; m++) {
                        q.put("P" + id + "-" + m);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            }).start();
        }

        for (int i = 0; i < consumers; i++) {
            new Thread(() -> {
                try {
                    startLatch.await();
                    for (int k = 0; k < (producers * messagesPerProducer) / consumers; k++) {
                        String msg = q.take();
                        if (msg != null)
                            consumedCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            }).start();
        }

        startLatch.countDown();
        done.await();
        assertEquals(producers * messagesPerProducer, consumedCount.get());
    }
}
