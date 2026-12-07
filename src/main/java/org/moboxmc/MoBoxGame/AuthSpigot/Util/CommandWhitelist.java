package org.moboxmc.MoBoxGame.AuthSpigot.Util;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 未认证玩家命令白名单。
 *
 * 四个认证命令始终允许，配置只能追加，不能移除基础白名单。
 */
public final class CommandWhitelist {
    private static final Set<String> MANDATORY = Collections.unmodifiableSet(
            new LinkedHashSet<String>(Arrays.asList("l","login","reg","register")));

    private final Set<String> labels;

    public CommandWhitelist(Collection<String> configuredLabels) {
        Set<String> merged = new LinkedHashSet<String>(MANDATORY);
        if (configuredLabels != null) {
            for (String label : configuredLabels) {
                String normalized = normalizeLabel(label);
                if (!normalized.isEmpty()) {
                    merged.add(normalized);
                }
            }
        }
        this.labels = Collections.unmodifiableSet(merged);
    }

    public boolean isAllowed(String commandMessage) {
        String label = labelOf(commandMessage);
        return !label.isEmpty() && labels.contains(label);
    }

    /**
     * 提取命令根节点，忽略斜杠、参数和命名空间前缀。
     */
    public String labelOf(String commandMessage) {
        if (commandMessage == null) {
            return "";
        }
        String normalized = commandMessage.trim();
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1).trim();
        }
        if (normalized.isEmpty()) {
            return "";
        }
        int space = normalized.indexOf(' ');
        if (space >= 0) {
            normalized = normalized.substring(0,space);
        }
        int tab = normalized.indexOf('\t');
        if (tab >= 0) {
            normalized = normalized.substring(0,tab);
        }
        int colon = normalized.lastIndexOf(':');
        if (colon >= 0 && colon + 1 < normalized.length()) {
            normalized = normalized.substring(colon + 1);
        }
        return normalizeLabel(normalized);
    }

    public int size() {
        return labels.size();
    }

    public Set<String> getLabels() {
        return labels;
    }

    private String normalizeLabel(String value) {
        if (value == null) {
            return "";
        }
        String normalized = value.trim();
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1).trim();
        }
        return normalized.toLowerCase(Locale.ROOT);
    }
}
