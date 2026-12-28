package net.lax1dude.eaglercraft.v1_8.futures;

/**
 * Eaglercraft: browser-safe replacement for Guava's FutureCallback.
 */
public interface FutureCallback<V> {

	void onSuccess(V result);

	void onFailure(Throwable throwable);

}
