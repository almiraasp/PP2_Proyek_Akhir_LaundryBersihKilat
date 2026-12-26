/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.util;

import laundry.util.exception.AppException;
import laundry.util.exception.DataAccessException;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

/**
 *
 * @author macbook
 */

/**
 * Pembungkus SwingWorker: task berjalan di thread latar, callback berjalan di EDT.
 * Jangan menyentuh komponen Swing di dalam task.
 */
public class DbWorker<T> extends SwingWorker<T, Void> {
    private final Callable<T> task;
    private final Consumer<T> onSuccess;
    private final Consumer<String> onError;
    private final Runnable onStart;
    private final Runnable onFinish;

    public DbWorker(Callable<T> task, Consumer<T> onSuccess, Consumer<String> onError,
                    Runnable onStart, Runnable onFinish) {
        this.task = task;
        this.onSuccess = onSuccess;
        this.onError = onError;
        this.onStart = onStart;
        this.onFinish = onFinish;
    }

    public void mulai() {
        if (onStart != null) onStart.run();
        execute();
    }

    @Override
    protected T doInBackground() throws Exception {
        return task.call();
    }

    @Override
    protected void done() {
        try {
            T hasil = get();
            if (onSuccess != null) onSuccess.accept(hasil);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            if (onError != null) onError.accept(pesan(e.getCause()));
        } catch (CancellationException ignored) {
            // dibatalkan pengguna
        } finally {
            if (onFinish != null) onFinish.run();
        }
    }

    static String pesan(Throwable t) {
        if (t instanceof DataAccessException) return t.getMessage();
        if (t instanceof AppException) return t.getMessage();
        return "Terjadi kesalahan tak terduga: " + t.getClass().getSimpleName()
                + (t.getMessage() == null ? "" : " - " + t.getMessage());
    }
}
