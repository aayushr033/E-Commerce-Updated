package com.ecommerce.threads;
import java.awt.Component; import java.util.concurrent.*; import javax.swing.*;
public final class BackgroundTask {
    private static final ExecutorService POOL = Executors.newFixedThreadPool(4, r -> {
        var t = new Thread(r); t.setDaemon(true); return t;
    });
    public interface Done<T> { void accept(T value); }
    public static <T> void run(Component parent, Callable<T> work, Done<T> done) {
        POOL.submit(() -> {
            try {
                T value = work.call();
                SwingUtilities.invokeLater(() -> done.accept(value));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(parent, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
            }
        });
    }
}
