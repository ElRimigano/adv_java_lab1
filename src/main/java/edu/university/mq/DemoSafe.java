package edu.university.mq;

//Демонстрація роботи з синхронізацією
public class DemoSafe {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("--- Demo: SafeMessageQueue (з синхронізацією) ---");
        SafeMessageQueue<String> queue = new SafeMessageQueue<>(5);

        Thread p1 = new Thread(new Producer(1, queue, 10));
        Thread p2 = new Thread(new Producer(2, queue, 10));
        Thread c1 = new Thread(new Consumer(1, queue, 10));
        Thread c2 = new Thread(new Consumer(2, queue, 10));

        p1.start();
        p2.start();
        c1.start();
        c2.start();
        p1.join();
        p2.join();
        c1.join();
        c2.join();

        System.out.println("Safe demo finished. Queue size=" + queue.size());
    }
}
