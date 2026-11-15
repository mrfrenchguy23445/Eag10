package net.minecraft.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 1.8 translation helper, used by the Eaglercraft integrated server to receive the
 * client's language table and translate server side strings with it.
 */
public class StringTranslate
{
    private static final Map<String, String> languageList = new HashMap<>();
    private static final StringTranslate instance = new StringTranslate();

    public static StringTranslate getInstance()
    {
        return instance;
    }

    public static synchronized void initServer(List<String> data)
    {
        languageList.clear();

        for (String s : data)
        {
            int i = s.indexOf('=');

            if (i > 0)
            {
                languageList.put(s.substring(0, i), s.substring(i + 1));
            }
        }
    }

    public static synchronized List<String> dump()
    {
        List<String> ret = new ArrayList<>(languageList.size());

        for (Map.Entry<String, String> etr : languageList.entrySet())
        {
            ret.add(etr.getKey() + "=" + etr.getValue());
        }

        return ret;
    }

    public String translateKey(String key)
    {
        return translateKeyFormat(key);
    }

    public String translateKeyFormat(String key, Object... args)
    {
        String s = languageList.get(key);
        return s == null ? key : String.format(s, args);
    }
}
