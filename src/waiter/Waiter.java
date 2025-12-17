package waiter;

import kitchen.Kitchen;
import model.DishType;
import model.Order;
import util.Logger;

import java.util.concurrent.*;

public class Waiter implements Runnable {
    public final int id;
    private final Kitchen kitchen;
    private final BlockingQueue<Order> tasks = new LinkedBlockingQueue<>();
    private final ConcurrentLinkedQueue<Order> activeOrders = new ConcurrentLinkedQueue<>();
    private volatile boolean working = true;
    private int served = 0;
    private volatile String currentTask = "Ожидает задание";

    public Waiter(int id, Kitchen kitchen) {
        this.id = id;
        this.kitchen = kitchen;
    }

    public void takeOrder(DishType dish, int table) {
        Order o = new Order(dish, table, id);
        tasks.offer(o);
        Logger.log("Официант-" + id, "Принял заказ #" + o.id + ": " + dish.displayName + " для стола " + table);
    }

    @Override
    public void run() {
        Logger.log("Официант-" + id, "Приступил к работе");
        while (working || !tasks.isEmpty()) {
            try {
                Order o = tasks.poll(500, TimeUnit.MILLISECONDS);
                if (o != null) process(o);
            } catch (InterruptedException e) { break; }
        }
        Logger.log("Официант-" + id, "Смена окончена. Обслужено: " + served);
    }

    private void process(Order o) {
        currentTask = "Несёт заказ #" + o.id + " на кухню";
        Logger.log("Официант-" + id, "Несу заказ #" + o.id + " на кухню");

        try { Thread.sleep(500); } catch (InterruptedException e) { return; }

        if (!kitchen.submit(o)) {
            Logger.log("Официант-" + id, "Кухня не приняла заказ #" + o.id);
            return;
        }

        activeOrders.add(o);
        currentTask = "Ожидает заказ #" + o.id;
        Logger.log("Официант-" + id, "Жду готовности заказа #" + o.id);

        try {
            // Ждём сигнал готовности через CompletableFuture
            o.future.get(5, TimeUnit.MINUTES);

            currentTask = "Забирает заказ #" + o.id;
            Logger.log("Официант-" + id, "Забираю заказ #" + o.id + " (готовил " + o.cook + ")");
            Thread.sleep(800);

            currentTask = "Доставляет заказ #" + o.id;
            o.status = "доставлен";
            served++;
            activeOrders.remove(o);
            Logger.log("Официант-" + id, "Заказ #" + o.id + " доставлен на стол " + o.table +
                    " (ожидание: " + o.getWaitTime() + " сек)");
        } catch (Exception e) {
            Logger.log("Официант-" + id, "Проблема с заказом #" + o.id);
            activeOrders.remove(o);
        }
        currentTask = "Ожидает задание";
    }

    public void stop() { working = false; }
    public int getServed() { return served; }
    public String getCurrentTask() { return currentTask; }
    public ConcurrentLinkedQueue<Order> getActiveOrders() { return activeOrders; }
    public int getPendingTasks() { return tasks.size(); }
}