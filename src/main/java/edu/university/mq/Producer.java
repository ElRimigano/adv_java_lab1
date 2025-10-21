package edu.university.mq;

//Producer (Runnable)
public class Producer implements Runnable {
    private final SafeMessageQueue<String> safeQueue;
    private final UnsafeMessageQueue<String> unsafeQueue;
    private final int messagesToProduce;
    private final boolean useUnsafe;
    private final int producerId;

    public Producer(int producerId, SafeMessageQueue<String> safeQueue, int messagesToProduce) {
        this.producerId = producerId;
        this.safeQueue = safeQueue;
        this.unsafeQueue = null;
        this.messagesToProduce = messagesToProduce;
        this.useUnsafe = false;
    }

    public Producer(int producerId, UnsafeMessageQueue<String> unsafeQueue, int messagesToProduce) {
        this.producerId = producerId;
        this.unsafeQueue = unsafeQueue;
        this.safeQueue = null;
        this.messagesToProduce = messagesToProduce;
        this.useUnsafe = true;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < messagesToProduce; i++) {
                String msg = String.format("P%d-M%d", producerId, i);
                if (useUnsafe) {
                    try {
                        unsafeQueue.put(msg);
                        System.out.printf("Producer %d put (unsafe): %s%n", producerId, msg);
                    } catch (IllegalStateException e) {
                        System.out.printf("Producer %d failed to put (unsafe): %s - %s%n",
                                producerId, msg, e.getMessage());
                    }
                } else {
                    safeQueue.put(msg);
                    System.out.printf("Producer %d put: %s%n", producerId, msg);
                }
                Thread.sleep(10);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
