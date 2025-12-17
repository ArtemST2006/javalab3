package kitchen;

import model.Order;
import util.Logger;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Kitchen {
    private final BlockingQueue<Order> queue;
    private final ExecutorService cooks;
    private final int cookCount;
    private final AtomicInteger inQueue = new AtomicInteger();
    private final AtomicInteger cooking = new AtomicInteger();
    private final AtomicInteger done = new AtomicInteger();
    private volatile boolean open = true;
    private final String[] cookNames = {"Антон", "Борис", "Виктор", "Григорий", "Дмитрий"};

    public Kitchen(int cookCount, int queueSize) {
        this.cookCount = cookCount;
        this.queue = new LinkedBlockingQueue<>(queueSize);

        AtomicInteger idx = new AtomicInteger();
        this.cooks = Executors.newFixedThreadPool(cookCount, r -> {
            Thread t = new Thread(r, "Повар-" + cookNames[idx.getAndIncrement() % cookNames.length]);
            t.setDaemon(true);
            return t;
        });

        // Диспетчер: забирает заказы из очереди и раздаёт поварам
        Thread dispatcher = new Thread(() -> {
            while (open || !queue.isEmpty()) {
                try {
                    Order o = queue.poll(1, TimeUnit.SECONDS);
                    if (o != null) {
                        inQueue.decrementAndGet();
                        cooking.incrementAndGet();
                        cooks.submit(() -> cook(o));
                    }
                } catch (InterruptedException e) { break; }
            }
        }, "KitchenDispatcher");
        dispatcher.setDaemon(true);
        dispatcher.start();

        Logger.log("Кухня", "Открыта! Поваров: " + cookCount + ", вместимость: " + queueSize);
    }

    public boolean submit(Order o) {
        if (!open) return false;
        try {
            if (queue.offer(o, 3, TimeUnit.SECONDS)) {
                o.status = "в очереди";
                inQueue.incrementAndGet();
                Logger.log("Кухня", "Заказ #" + o.id + " в очереди. Всего в очереди: " + inQueue.get());
                return true;
            }
            Logger.log("Кухня", "Очередь полна! Заказ #" + o.id + " отклонён");
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return false;
    }

    private void cook(Order o) {
        String name = Thread.currentThread().getName();
        o.cook = name;
        o.status = "готовится";
        Logger.log(name, "Готовлю " + o.dish.displayName + " (заказ #" + o.id + ")");

        try {
            Thread.sleep(o.dish.cookTime);
            o.status = "готов";
            cooking.decrementAndGet();
            done.incrementAndGet();
            Logger.log(name, "Готово: " + o.dish.displayName + " #" + o.id);
            o.future.complete(o);
        } catch (InterruptedException e) {
            o.status = "отменён";
            o.future.completeExceptionally(e);
        }
    }

    public void printStatus() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║           СТАТУС КУХНИ               ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf("║ Поваров:          %-18d ║%n", cookCount);
        System.out.printf("║ В очереди:        %-18d ║%n", inQueue.get());
        System.out.printf("║ Готовится:        %-18d ║%n", cooking.get());
        System.out.printf("║ Выполнено:        %-18d ║%n", done.get());
        System.out.printf("║ Статус:           %-18s ║%n", open ? "ОТКРЫТА" : "ЗАКРЫТА");
        System.out.println("╚══════════════════════════════════════╝");
    }

    public int getQueueSize() { return inQueue.get(); }
    public int getCooking() { return cooking.get(); }
    public int getDone() { return done.get(); }

    public void shutdown() {
        open = false;
        cooks.shutdown();
        try { cooks.awaitTermination(30, TimeUnit.SECONDS); }
        catch (InterruptedException e) { cooks.shutdownNow(); }
        Logger.log("Кухня", "Закрыта. Приготовлено блюд: " + done.get());
    }
}