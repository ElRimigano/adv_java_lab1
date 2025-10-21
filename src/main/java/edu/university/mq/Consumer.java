package edu.university.mq;

//Consumer (Runnable)
public class Consumer implements Runnable {
    private final SafeMessageQueue<String> safeQueue;
    private final UnsafeMessageQueue<String> unsafeQueue;
    private final int messagesToConsume;
    private final boolean useUnsafe;
    private final int consumerId;

    public Consumer(int consumerId, SafeMessageQueue<String> safeQueue, int messagesToConsume) {
        this.consumerId = consumerId;
        this.safeQueue = safeQueue;
        this.unsafeQueue = null;
        this.messagesToConsume = messagesToConsume;
        this.useUnsafe = false;
    }

    public Consumer(int consumerId, UnsafeMessageQueue<String> unsafeQueue, int messagesToConsume) {
        this.consumerId = consumerId;
        this.unsafeQueue = unsafeQueue;
        this.safeQueue = null;
        this.messagesToConsume = messagesToConsume;
        this.useUnsafe = true;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < messagesToConsume; i++) {
                if (useUnsafe) {
                    try {
                        String msg = unsafeQueue.take();
                        System.out.printf("Consumer %d took (unsafe): %s%n", consumerId, msg);
                    } catch (IllegalStateException e) {
                        System.out.printf("Consumer %d failed to take (unsafe): %s%n",
                                consumerId, e.getMessage());
                    }
                } else {
                    String msg = safeQueue.take();
                    System.out.printf("Consumer %d took: %s%n", consumerId, msg);
                }
                Thread.sleep(15);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
