package com.gtextras.load;

import net.minecraft.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** JEI search indexes being written on worker threads. JEI waits for all of them before it goes on. */
public final class SearchIndexJobs {
    public interface Index {
        void gtextras$write();
    }

    private static final ThreadLocal<Boolean> COLLECTING = ThreadLocal.withInitial(() -> false);
    private static final List<CompletableFuture<Void>> RUNNING = new ArrayList<>();

    private SearchIndexJobs() {
    }

    public static void collecting(boolean value) {
        COLLECTING.set(value);
    }

    public static void write(Index index) {
        if (COLLECTING.get()) RUNNING.add(CompletableFuture.runAsync(index::gtextras$write, Util.backgroundExecutor()));
        else index.gtextras$write();
    }

    public static void await() {
        List<CompletableFuture<Void>> jobs = new ArrayList<>(RUNNING);
        RUNNING.clear();
        jobs.forEach(CompletableFuture::join);
    }
}
