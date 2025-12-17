package model;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

public class Order {
    private static final AtomicInteger counter = new AtomicInteger(0);

    public final int id;
    public final DishType dish;
    public final int table;
    public final int waiterId;
    public final long createdAt;
    public final CompletableFuture<Order> future = new CompletableFuture<>();

    public volatile String status = "создан";
    public volatile String cook;

    public Order(DishType dish, int table, int waiterId) {
        this.id = counter.incrementAndGet();
        this.dish = dish;
        this.table = table;
        this.waiterId = waiterId;
        this.createdAt = System.currentTimeMillis();
    }

    public long getWaitTime() {
        return (System.currentTimeMillis() - createdAt) / 1000;
    }

    @Override
    public String toString() {
        return String.format("#%d %s стол:%d [%s]", id, dish.displayName, table, status);
    }
}