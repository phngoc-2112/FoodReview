package com.example.foodreview.util;

import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Slide 12, 29: Application owns one executor for the whole process.
public final class AppExecutors {
    private final ExecutorService diskIO = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Executor mainThread = command -> mainHandler.post(command);

    public Executor diskIO() { return diskIO; }
    public Executor mainThread() { return mainThread; }
}
