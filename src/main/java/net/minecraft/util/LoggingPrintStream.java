package net.minecraft.util;

import java.io.OutputStream;
import java.io.PrintStream;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;

public class LoggingPrintStream extends PrintStream
{
    private static final Logger LOGGER = LogManager.getLogger();
    private final String domain;

    public LoggingPrintStream(String domainIn, OutputStream outStream)
    {
        super(outStream);
        this.domain = domainIn;
    }

    public void println(String p_println_1_)
    {
        this.logString(p_println_1_);
    }

    public void println(Object p_println_1_)
    {
        this.logString(String.valueOf(p_println_1_));
    }

    private void logString(String string)
    {
        StackTraceElement[] astacktraceelement = Thread.currentThread().getStackTrace();
        // TeaVM/WASM-GC can return a very short (even empty) stack trace. The
        // original Math.min(3, length) indexed one past the end in that case,
        // so printing any exception crashed with ArrayIndexOutOfBoundsException.
        StackTraceElement stacktraceelement = null;
        if (astacktraceelement.length > 0) {
            stacktraceelement = astacktraceelement[Math.min(3, astacktraceelement.length - 1)];
        }
        String sourceFile = stacktraceelement != null ? stacktraceelement.getFileName() : "unknown";
        int sourceLine = stacktraceelement != null ? stacktraceelement.getLineNumber() : 0;
        LOGGER.info("[{}]@.({}:{}): {}", new Object[] {this.domain, sourceFile, Integer.valueOf(sourceLine), string});
    }
}
