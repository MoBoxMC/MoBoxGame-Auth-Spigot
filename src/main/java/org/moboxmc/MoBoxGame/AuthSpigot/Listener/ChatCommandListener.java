package org.moboxmc.MoBoxGame.AuthSpigot.Listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.moboxmc.MoBoxGame.AuthSpigot.Config.AuthSpigotSettings;
import org.moboxmc.MoBoxGame.AuthSpigot.MoBoxGameAuthSpigot;
import org.moboxmc.MoBoxGame.AuthSpigot.Service.RestrictionService;
import org.moboxmc.MoBoxGame.AuthSpigot.Util.TextUtil;
import org.moboxmc.MoBoxGame.Lib.Message.MessageService;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 未认证玩家的聊天与命令 Spigot 侧兜底限制。
 */
public final class ChatCommandListener implements Listener {
    private static final long NOTICE_COOLDOWN_MILLIS = 1000L;

    private final MoBoxGameAuthSpigot plugin;
    private final RestrictionService restrictionService;
    private final Map<UUID,Long> lastNoticeAt;

    public ChatCommandListener(MoBoxGameAuthSpigot plugin, RestrictionService restrictionService) {
        this.plugin = plugin;
        this.restrictionService = restrictionService;
        this.lastNoticeAt = new ConcurrentHashMap<UUID,Long>();
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        AuthSpigotSettings settings = plugin.getSettings();
        if (!settings.isBlockChat() || !restrictionService.isRestricted(player.getUniqueId())) {
            return;
        }
        event.setCancelled(true);
        notifyBlocked(player,"restriction.chat-blocked",null);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        AuthSpigotSettings settings = plugin.getSettings();
        if (!settings.isBlockCommands() || !restrictionService.isRestricted(player.getUniqueId())) {
            return;
        }
        if (settings.getCommandWhitelist().isAllowed(event.getMessage())) {
            return;
        }
        String label = settings.getCommandWhitelist().labelOf(event.getMessage());
        event.setCancelled(true);
        Map<String,Object> placeholders = TextUtil.placeholders("command",label);
        notifyBlocked(player,"restriction.command-blocked",placeholders);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastNoticeAt.remove(event.getPlayer().getUniqueId());
    }

    private void notifyBlocked(final Player player, final String messageKey,
                               final Map<String,Object> placeholders) {
        UUID playerId = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long previous = lastNoticeAt.get(playerId);
        if (previous != null && now - previous.longValue() < NOTICE_COOLDOWN_MILLIS) {
            return;
        }
        lastNoticeAt.put(playerId,Long.valueOf(now));
        plugin.getLib().getPlatform().getScheduler().runSync(new Runnable() {
            @Override
            public void run() {
                if (!player.isOnline()) {
                    return;
                }
                MessageService messages = plugin.getMessages();
                player.sendMessage(messages.prefix() + messages.get(messageKey,placeholders));
            }
        });
    }
}
