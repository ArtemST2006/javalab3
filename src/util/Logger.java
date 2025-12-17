package util;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    private static boolean enabled = true;

    public static synchronized void log(String src, String msg) {
        if (enabled)
            System.out.printf("[%s] [%-15s] %s%n", LocalTime.now().format(fmt), src, msg);
    }

    public static void setEnabled(boolean e) { enabled = e; }

    public static synchronized void separator() {
        System.out.println("─".repeat(70));
    }
}