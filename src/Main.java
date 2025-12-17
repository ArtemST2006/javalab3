import model.DishType;
import restaurant.Restaurant;
import util.Logger;

import java.util.Scanner;

public class Main {
    private static Restaurant restaurant;
    private static Scanner sc;

    public static void main(String[] args) {
        sc = new Scanner(System.in);

        printWelcome();
        initRestaurant();
        restaurant.open();
        printHelp();

        while (true) {
            System.out.print("\n> ");
            String[] p = sc.nextLine().trim().split("\\s+");
            if (p[0].isEmpty()) continue;

            switch (p[0].toLowerCase()) {
                case "order":
                    if (p.length < 4) {
                        System.out.println("Использование: order <официант> <блюдо> <стол>");
                        restaurant.printMenu();
                        break;
                    }
                    int wid = parseInt(p[1], -1);
                    DishType d = DishType.parse(p[2]);
                    int t = parseInt(p[3], -1);
                    if (wid < 1 || wid > restaurant.getWaiterCount()) {
                        System.out.println("Официант #" + wid + " не найден. Доступны: 1-" + restaurant.getWaiterCount());
                        break;
                    }
                    if (d == null) { System.out.println("Неизвестное блюдо"); restaurant.printMenu(); break; }
                    if (t < 1 || t > 20) { System.out.println("Стол должен быть 1-20"); break; }
                    restaurant.order(wid, d, t);
                    break;

                case "random":
                    if (p.length < 2) { System.out.println("Использование: random <официант>"); break; }
                    restaurant.randomOrder(parseInt(p[1], 1));
                    break;

                case "stress":
                    restaurant.stress(p.length > 1 ? Math.min(100, Math.max(1, parseInt(p[1], 10))) : 10);
                    break;

                case "status": restaurant.printFullStatus(); break;
                case "waiters": restaurant.printWaitersStatus(); break;
                case "kitchen": restaurant.printFullStatus(); break;
                case "menu": restaurant.printMenu(); break;

                case "log":
                    if (p.length < 2) { System.out.println("Использование: log on/off"); break; }
                    Logger.setEnabled(p[1].equalsIgnoreCase("on"));
                    System.out.println("Логирование " + (p[1].equalsIgnoreCase("on") ? "включено" : "выключено"));
                    break;

                case "help": printHelp(); break;

                case "exit": case "quit": case "q":
                    restaurant.close();
                    sc.close();
                    return;

                default:
                    System.out.println("❓ Неизвестная команда. Введите 'help'");
            }
        }
    }

    static void printWelcome() {
        System.out.println("╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║             СИСТЕМА УПРАВЛЕНИЯ РЕСТОРАНОМ                     ║");
        System.out.println("║              Многопоточная симуляция                          ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝");
    }

    static void initRestaurant() {
        System.out.println("\n  Настройка ресторана:");
        System.out.print("Количество официантов (1-10) [3]: ");
        int w = readInt(3, 1, 10);
        System.out.print("Количество поваров (1-5) [2]: ");
        int c = readInt(2, 1, 5);
        System.out.print("Размер очереди кухни (5-50) [20]: ");
        int q = readInt(20, 5, 50);
        System.out.print("Название ресторана [У Джавы]: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) name = "У Джавы";

        restaurant = new Restaurant(name, w, c, q);
    }

    static void printHelp() {
        System.out.println("\n╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                        КОМАНДЫ                                ║");
        System.out.println("╠═══════════════════════════════════════════════════════════════╣");
        System.out.println("║  order <официант> <блюдо> <стол>  - Создать заказ             ║");
        System.out.println("║     Пример: order 1 STEAK 5                                   ║");
        System.out.println("║                                                               ║");
        System.out.println("║  random <официант>     - Случайный заказ                      ║");
        System.out.println("║  stress <количество>   - Стресс-тест                          ║");
        System.out.println("║                                                               ║");
        System.out.println("║  status   - Полный статус ресторана                           ║");
        System.out.println("║  waiters  - Статус официантов                                 ║");
        System.out.println("║  menu     - Показать меню                                     ║");
        System.out.println("║                                                               ║");
        System.out.println("║  log on/off  - Логирование                                    ║");
        System.out.println("║  help        - Справка                                        ║");
        System.out.println("║  exit        - Выход                                          ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝");
    }

    static int readInt(int def, int min, int max) {
        try {
            String s = sc.nextLine().trim();
            if (s.isEmpty()) return def;
            return Math.max(min, Math.min(max, Integer.parseInt(s)));
        } catch (Exception e) { return def; }
    }

    static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}