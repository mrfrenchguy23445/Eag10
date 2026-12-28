package net.lax1dude.eaglercraft.v1_8.concurrent;

import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

import net.lax1dude.eaglercraft.v1_8.futures.ListenableFuture;

/**
 * Eaglercraft: replacement for guava's ListenableFutureTask, which extends
 * java.util.concurrent.FutureTask and therefore cannot be linked for WASM-GC.
 */
public class EaglerFutureTask<V> implements ListenableFuture<V>, Runnable
{
    private final Callable<V> callable;
    private V value;
    private Throwable failure;
    private boolean done;
    private boolean cancelled;

    public EaglerFutureTask(Callable<V> callable)
    {
        this.callable = callable;
    }

    public static <V> EaglerFutureTask<V> create(Callable<V> callable)
    {
        return new EaglerFutureTask<V>(callable);
    }

    public void run()
    {
        if (this.done || this.cancelled)
        {
            return;
        }

        try
        {
            this.value = this.callable.call();
        }
        catch (Throwable throwable)
        {
            this.failure = throwable;
        }

        this.done = true;
    }

    public boolean cancel(boolean mayInterruptIfRunning)
    {
        this.cancelled = true;
        this.done = true;
        return true;
    }

    public boolean isCancelled()
    {
        return this.cancelled;
    }

    public boolean isDone()
    {
        return this.done;
    }

    public V get()
    {
        if (this.failure != null)
        {
            throw new RuntimeException(this.failure);
        }

        return this.value;
    }

    public V get(long timeout, TimeUnit unit)
    {
        return this.get();
    }

    public void addListener(Runnable listener, Executor executor)
    {
        listener.run();
    }
}
