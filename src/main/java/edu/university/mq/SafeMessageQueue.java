package edu.university.mq;

import java.util.LinkedList;
import java.util.Queue;

//Синхронізована черга повідомлень з використанням wait,notify та synchronized
public class SafeMessageQueue<T> {
    private final Queue<T> queue = new LinkedList<>();
    private final int capacity;

    public SafeMessageQueue(int capacity) {
        if (capacity <= 0)
            throw new IllegalArgumentException("capacity must be > 0");
        this.capacity = capacity;
    }

    public synchronized void put(T item) throws InterruptedException {
        while (queue.size() >= capacity) {
            wait();
        }
        queue.add(item);
        notifyAll();
    }

    public synchronized T take() throws InterruptedException {
        while (queue.isEmpty()) {
            wait();
        }
        T item = queue.remove();
        notifyAll();
        return item;
    }

    public synchronized int size() {
        return queue.size();
    }

    public int capacity() {
        return capacity;
    }
}
