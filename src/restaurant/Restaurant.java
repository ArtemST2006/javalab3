package restaurant;

import kitchen.Kitchen;
import model.DishType;
import util.Logger;
import waiter.Waiter;

import java.util.*;

public class Restaurant {
    private final String name;
    private final Kitchen kitchen;
    private final List<Waiter> waiters = new ArrayList<>();
    private final List<Thread> threads = new ArrayList<>();
    private boolean isOpen = false;

    public Restaurant(String name, int waiterCount, int cookCount, int queueSize) {
        this.name = name;
        this.kitchen = new Kitchen(cookCount, queueSize);

        for (int i = 1; i <= waiterCount; i++) {
            Waiter w = new Waiter(i, kitchen);
            waiters.add(w);
            Thread t = new Thread(w, "Waiter-" + i);
            t.setDaemon(true);
            threads.add(t);
        }
    }

    public void open() {
        Logger.separator();
        Logger.log("Система", "Ресторан '" + name + "' открывается!");
        Logger.log("Система", "Официантов: " + waiters.size());
        Logger.separator();
        threads.forEach(Thread::start);
        isOpen = true;
    }

    public void order(int waiterId, DishType dish, int table) {
        if (!isOpen) { System.out.println("Ресторан закрыт!"); return; }
        Waiter w = waiters.stream().filter(x -> x.id == waiterId).findFirst().orElse(null);
        if (w == null) { System.out.println("Официант #" + waiterId + " не найден!"); return; }
        w.takeOrder(dish, table);
    }

    public void randomOrder(int waiterId) {
        DishType[] dishes = DishType.values();
        order(waiterId, dishes[new Random().nextInt(dishes.length)], new Random().nextInt(10) + 1);
    }

    public void stress(int count) {
        Logger.log("Система", "Генерация " + count + " случайных заказов...");
        Random r = new Random();
        DishType[] dishes = DishType.values();
        for (int i = 0; i < count; i++) {
            order(r.nextInt(waiters.size()) + 1, dishes[r.nextInt(dishes.length)], r.nextInt(15) + 1);
            try { Thread.sleep(100); } catch (InterruptedException e) { break; }
        }
    }

    public void printWaitersStatus() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    СТАТУС ОФИЦИАНТОВ                         ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        for (Waiter w : waiters) {
            System.out.printf("║ Официант #%d: %-47s ║%n", w.id, w.getCurrentTask());
            System.out.printf("║   Обслужено: %-3d | В работе: %-3d | В очереди: %-14d ║%n",
                    w.getServed(), w.getActiveOrders().size(), w.getPendingTasks());
            for (var o : w.getActiveOrders())
                System.out.printf("║   └─ %-55s ║%n", o.toString());
        }
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }

    public void printFullStatus() {
        System.out.println("\n" + "═".repeat(70));
        System.out.println("     РЕСТОРАН: " + name + (isOpen ? " [ОТКРЫТ]" : " [ЗАКРЫТ]"));
        System.out.println("═".repeat(70));
        kitchen.printStatus();
        printWaitersStatus();
    }

    public void printMenu() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║              МЕНЮ                    ║");
        System.out.println("╠══════════════════════════════════════╣");
        for (DishType d : DishType.values())
            System.out.printf("║ %-10s %-15s %3d сек  ║%n", d.name(), d.displayName, d.cookTime / 1000);
        System.out.println("╚══════════════════════════════════════╝");
    }

    public void close() {
        Logger.separator();
        Logger.log("Система", "Ресторан закрывается...");

        waiters.forEach(Waiter::stop);
        threads.forEach(t -> { try { t.join(5000); } catch (Exception e) {} });
        kitchen.shutdown();
        isOpen = false;

        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                  ИТОГОВАЯ СТАТИСТИКА                         ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        int total = 0;
        for (Waiter w : waiters) {
            System.out.printf("║ Официант #%d обслужил заказов: %-29d ║%n", w.id, w.getServed());
            total += w.getServed();
        }
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.printf("║ ВСЕГО обслужено: %-43d ║%n", total);
        System.out.println("╚══════════════════════════════════════════════════════════════╝");

        Logger.separator();
        Logger.log("Система", "Ресторан '" + name + "' закрыт. До свидания!");
        Logger.separator();
    }

    public int getWaiterCount() { return waiters.size(); }
}