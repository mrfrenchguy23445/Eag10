package net.lax1dude.eaglercraft.v1_8.concurrent;

/**
 * Eaglercraft: the browser runtime is single threaded, so java.util.concurrent locks
 * (which the WASM-GC target does not provide) are replaced with these no-ops.
 */
public class EaglerLock
{
    public static final EaglerLock INSTANCE = new EaglerLock();

    public void lock()
    {
    }

    public void unlock()
    {
    }

    public boolean tryLock()
    {
        return true;
    }

    public boolean isHeldByCurrentThread()
    {
        return true;
    }

    public boolean isLocked()
    {
        return false;
    }

    public static class ReadWriteLock
    {
        public static final ReadWriteLock INSTANCE = new ReadWriteLock();

        public EaglerLock readLock()
        {
            return EaglerLock.INSTANCE;
        }

        public EaglerLock writeLock()
        {
            return EaglerLock.INSTANCE;
        }
    }
}
