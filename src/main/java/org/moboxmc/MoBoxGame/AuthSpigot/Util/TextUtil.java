package org.moboxmc.MoBoxGame.AuthSpigot.Util;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 玩家消息占位符工具。
 */
public final class TextUtil {
    private TextUtil() {
    }

    /**
     * 将命名占位符替换为传入值。
     */
    public static String format(String template, Map<String,?> placeholders) {
        if (template == null || placeholders == null || placeholders.isEmpty()) {
            return template;
        }
        String result = template;
        for (Map.Entry<String,?> entry : placeholders.entrySet()) {
            String value = entry.getValue() == null ? "" : String.valueOf(entry.getValue());
            result = result.replace("{" + entry.getKey() + "}",value);
        }
        return result;
    }

    /**
     * 以键值对构造有序占位符表。
     */
    public static Map<String,Object> placeholders(Object... keyValues) {
        Map<String,Object> result = new LinkedHashMap<String,Object>();
        if (keyValues == null) {
            return result;
        }
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            if (keyValues[i] == null) {
                continue;
            }
            result.put(String.valueOf(keyValues[i]),keyValues[i + 1]);
        }
        return result;
    }
}
