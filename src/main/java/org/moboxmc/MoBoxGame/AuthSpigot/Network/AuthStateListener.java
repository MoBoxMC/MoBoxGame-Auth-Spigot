package org.moboxmc.MoBoxGame.AuthSpigot.Network;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.moboxmc.MoBoxGame.AuthSpigot.Config.AuthSpigotSettings;
import org.moboxmc.MoBoxGame.AuthSpigot.MoBoxGameAuthSpigot;
import org.moboxmc.MoBoxGame.AuthSpigot.Util.TextUtil;
import org.moboxmc.MoBoxGame.Lib.Protocol.RawMessage;
import org.moboxmc.MoBoxGame.Lib.Protocol.RawMessageHandler;

import java.util.UUID;

/**
 * 监听 Auth 的登录服认证状态通知。
 *
 * 只接受代理来源、固定通道和标准 v1 文本，并按载荷 UUID 精确解除对应玩家限制。
 */
public final class AuthStateListener implements RawMessageHandler {
    private final MoBoxGameAuthSpigot plugin;
    private final AuthStatePayloadParser parser;

    public AuthStateListener(MoBoxGameAuthSpigot plugin) {
        this.plugin = plugin;
        this.parser = new AuthStatePayloadParser();
    }

    @Override
    public void handle(RawMessage rawMessage) {
        if (rawMessage == null) {
            return;
        }
        AuthSpigotSettings settings = plugin.getSettings();
        if (!settings.isAuthMessageEnabled()) {
            return;
        }
        if (!settings.getAuthMessageChannel().equals(rawMessage.getChannel())) {
            return;
        }
        if (!"proxy".equals(rawMessage.getSenderId())) {
            plugin.getLib().getPlatform().getLogger().warn("认证状态通知来源不是代理，已忽略");
            return;
        }
        final UUID playerId = parser.parseAuthSuccess(rawMessage.getData());
        if (playerId == null) {
            plugin.getLib().getPlatform().getLogger().warn("认证状态通知格式无效，已忽略");
            return;
        }
        plugin.getLib().getPlatform().getScheduler().runSync(new Runnable() {
            @Override
            public void run() {
                Player player = Bukkit.getPlayer(playerId);
                if (player == null || !player.isOnline()) {
                    plugin.getLib().getPlatform().getLogger().debug(
                            "认证状态通知对应玩家不在线：" + playerId);
                    return;
                }
                if (!plugin.getRestrictionService().isRestricted(playerId)) {
                    return;
                }
                plugin.getRestrictionService().release(player);
                String line = TextUtil.format(plugin.getMessages().raw("console.auth-success"),
                        TextUtil.placeholders("player",player.getName()));
                plugin.getLib().getPlatform().getLogger().info(line);
            }
        });
    }
}
