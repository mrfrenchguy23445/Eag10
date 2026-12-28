package net.minecraft.util;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import javax.annotation.Nullable;
import net.lax1dude.eaglercraft.v1_8.futures.Futures;
import net.lax1dude.eaglercraft.v1_8.futures.ListenableFuture;
import com.google.common.util.concurrent.ListeningExecutorService;
import net.minecraft.util.IProgressUpdate;

/**
 * Eaglercraft: java.net.URL/HttpURLConnection based downloads are unavailable in the browser.
 * Requests are served through the Eaglercraft networking layer instead, so these helpers are
 * inert placeholders that keep the vanilla call sites compiling.
 */
public class HttpUtil
{
    public static final ListeningExecutorService DOWNLOADER_EXECUTOR = null;

    public static String buildPostString(Map<String, Object> data)
    {
        StringBuilder stringbuilder = new StringBuilder();

        for (Map.Entry<String, Object> entry : data.entrySet())
        {
            if (stringbuilder.length() > 0)
            {
                stringbuilder.append('&');
            }

            stringbuilder.append(entry.getKey());
            stringbuilder.append('=');
            stringbuilder.append(entry.getValue());
        }

        return stringbuilder.toString();
    }

    /**
     * Eaglercraft: no arbitrary HTTP posts from the browser client.
     */
    public static String postMap(String url, Map<String, Object> data, boolean skipLoggingErrors)
    {
        return null;
    }

    /**
     * Eaglercraft: resource packs are loaded from the client's own file system, not downloaded.
     */
    public static ListenableFuture<Object> downloadResourcePack(final File saveFile, final String packUrl, final Map<String, String> headers, final int maxSize, @Nullable final IProgressUpdate progressUpdate)
    {
        return Futures.immediateFailedFuture(new IOException("Resource pack downloads are not supported in the browser"));
    }

    public static int getSuitableLanPort() throws IOException
    {
        return 0;
    }
}
