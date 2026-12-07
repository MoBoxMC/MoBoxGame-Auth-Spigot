package org.moboxmc.MoBoxGame.AuthSpigot.Network;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Auth 登录成功通知解析器。
 *
 * 固定格式：v1|AUTH_SUCCESS|uuid，编码为 UTF-8。
 */
public final class AuthStatePayloadParser {
    private static final String VERSION = "v1";
    private static final String AUTH_SUCCESS = "AUTH_SUCCESS";
    private static final int MAX_PAYLOAD_BYTES = 128;
    private static final String UUID_PATTERN =
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}";

    /**
     * 严格解析认证成功载荷；格式不符合时返回 null。
     */
    public UUID parseAuthSuccess(byte[] data) {
        if (data == null || data.length == 0 || data.length > MAX_PAYLOAD_BYTES) {
            return null;
        }
        String text = new String(data,StandardCharsets.UTF_8);
        if (!text.equals(text.trim())) {
            return null;
        }
        String[] parts = text.split("\\|",-1);
        if (parts.length != 3) {
            return null;
        }
        if (!VERSION.equals(parts[0]) || !AUTH_SUCCESS.equals(parts[1])) {
            return null;
        }
        if (!parts[2].matches(UUID_PATTERN)) {
            return null;
        }
        try {
            return UUID.fromString(parts[2]);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
