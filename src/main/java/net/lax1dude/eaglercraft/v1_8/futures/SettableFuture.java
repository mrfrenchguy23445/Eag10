package net.lax1dude.eaglercraft.v1_8.futures;

import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

/**
 * Eaglercraft: browser-safe replacement for Guava's SettableFuture.
 */
public class SettableFuture<V> implements ListenableFuture<V> {

	private V value;
	private Throwable failure;
	private boolean done;
	private boolean cancelled;
	private Runnable listener;
	private Executor listenerExecutor;

	private SettableFuture() {
	}

	public static <V> SettableFuture<V> create() {
		return new SettableFuture<V>();
	}

	public boolean set(V value) {
		if (done) {
			return false;
		}
		this.value = value;
		this.done = true;
		notifyListener();
		return true;
	}

	public boolean setException(Throwable throwable) {
		if (done) {
			return false;
		}
		this.failure = throwable;
		this.done = true;
		notifyListener();
		return true;
	}

	private void notifyListener() {
		Runnable r = listener;
		Executor e = listenerExecutor;
		if (r != null) {
			listener = null;
			listenerExecutor = null;
			if (e != null) {
				e.execute(r);
			} else {
				r.run();
			}
		}
	}

	@Override
	public void addListener(Runnable runnable, Executor executor) {
		if (done || cancelled) {
			if (executor != null) {
				executor.execute(runnable);
			} else {
				runnable.run();
			}
		} else {
			listener = runnable;
			listenerExecutor = executor;
		}
	}

	@Override
	public boolean cancel(boolean mayInterruptIfRunning) {
		if (done) {
			return false;
		}
		cancelled = true;
		done = true;
		notifyListener();
		return true;
	}

	@Override
	public boolean isCancelled() {
		return cancelled;
	}

	@Override
	public boolean isDone() {
		return done;
	}

	@Override
	public V get() throws InterruptedException, ExecutionException {
		if (cancelled) {
			throw new CancellationException("Task was cancelled");
		}
		if (failure != null) {
			throw new ExecutionException(failure);
		}
		return value;
	}

	@Override
	public V get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException {
		return get();
	}

}
