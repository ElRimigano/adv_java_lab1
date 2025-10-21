package edu.university.mq;

import java.util.LinkedList;
import java.util.Queue;

//Несинхронізована черга повідомлень
public class UnsafeMessageQueue<T> {
    private final Queue<T> queue = new LinkedList<>();
    private final int capacity;

    public UnsafeMessageQueue(int capacity) {
        if (capacity <= 0)
            throw new IllegalArgumentException("capacity must be > 0");
        this.capacity = capacity;
    }

    public void put(T item) throws IllegalStateException {
        if (queue.size() >= capacity) {
            throw new IllegalStateException("Queue is full (unsafe)");
        }
        // Симуляція колізій
        try {
            Thread.sleep((long) (Math.random() * 5));
        } catch (InterruptedException ignored) {
        }
        queue.add(item);
    }

    public T take() throws IllegalStateException {
        if (queue.isEmpty()) {
            throw new IllegalStateException("Queue is empty (unsafe)");
        }
        try {
            Thread.sleep((long) (Math.random() * 5));
        } catch (InterruptedException ignored) {
        }
        return queue.remove();
    }

    public int size() {
        return queue.size();
    }

    public int capacity() {
        return capacity;
    }
}
