package org.moboxmc.MoBoxGame.AuthSpigot.Command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.moboxmc.MoBoxGame.AuthSpigot.Config.AuthSpigotSettings;
import org.moboxmc.MoBoxGame.AuthSpigot.Config.EffectDefinition;
import org.moboxmc.MoBoxGame.AuthSpigot.MoBoxGameAuthSpigot;
import org.moboxmc.MoBoxGame.AuthSpigot.PermissionNodes;
import org.moboxmc.MoBoxGame.AuthSpigot.Util.TextUtil;
import org.moboxmc.MoBoxGame.Lib.Message.MessageService;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * /authspigot 管理命令。
 */
public final class AuthSpigotCommand implements CommandExecutor, TabCompleter {
    private final MoBoxGameAuthSpigot plugin;

    public AuthSpigotCommand(MoBoxGameAuthSpigot plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(PermissionNodes.ADMIN)) {
            send(sender,"general.no-permission",null);
            return true;
        }
        if (args.length == 0 || "help".equalsIgnoreCase(args[0])) {
            showHelp(sender);
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if ("reload".equals(sub)) {
            if (!sender.hasPermission(PermissionNodes.RELOAD)) {
                send(sender,"general.no-permission",null);
                return true;
            }
            if (plugin.reloadPlugin()) {
                send(sender,"general.reload-success",null);
            } else {
                send(sender,"general.reload-failed",
                        TextUtil.placeholders("reason",plugin.getLastReloadError()));
            }
            return true;
        }
        if ("status".equals(sub)) {
            if (!sender.hasPermission(PermissionNodes.STATUS)) {
                send(sender,"general.no-permission",null);
                return true;
            }
            showStatus(sender);
            return true;
        }
        send(sender,"general.unknown-command",TextUtil.placeholders("command",args[0]));
        return true;
    }

    private void showHelp(CommandSender sender) {
        MessageService messages = plugin.getMessages();
        send(sender,"admin.header",null);
        for (String line : messages.getList("admin.help")) {
            sender.sendMessage(line);
        }
    }

    private void showStatus(CommandSender sender) {
        MessageService messages = plugin.getMessages();
        AuthSpigotSettings settings = plugin.getSettings();
        Map<String,Object> placeholders = TextUtil.placeholders(
                "server",plugin.getLib().getServerId(),
                "version",plugin.getDescription().getVersion(),
                "lib_version",plugin.getLib().getVersion(),
                "protocol",String.valueOf(plugin.getLib().getProtocolVersion()),
                "restricted",String.valueOf(plugin.getRestrictionService().getRestrictedCount()),
                "refresh",String.valueOf(settings.getRefreshIntervalSeconds()),
                "blindness",effectText(messages,settings.getBlindness()),
                "slowness",effectText(messages,settings.getSlowness()),
                "chat",enabledText(messages,settings.isBlockChat()),
                "commands",commandsText(messages,settings),
                "visibility",visibilityText(messages,settings),
                "damage",enabledText(messages,settings.isDisablePlayerDamage()),
                "auth_message",authText(messages,settings));
        send(sender,"admin.header",null);
        for (String line : messages.getList("admin.status")) {
            sender.sendMessage(TextUtil.format(line,placeholders));
        }
    }

    private String effectText(MessageService messages, EffectDefinition effect) {
        if (!effect.isEnabled()) {
            return messages.get("admin.disabled");
        }
        return messages.get("admin.effect-enabled",TextUtil.placeholders(
                "level",String.valueOf(effect.getLevel()),
                "amplifier",String.valueOf(effect.getAmplifier())));
    }

    private String commandsText(MessageService messages, AuthSpigotSettings settings) {
        if (!settings.isBlockCommands()) {
            return messages.get("admin.disabled");
        }
        return messages.get("admin.commands-enabled",
                TextUtil.placeholders("count",String.valueOf(settings.getCommandWhitelist().size())));
    }

    private String visibilityText(MessageService messages, AuthSpigotSettings settings) {
        if (!settings.isHideOtherPlayers()) {
            return messages.get("admin.disabled");
        }
        return messages.get("admin.visibility-enabled",TextUtil.placeholders(
                "interval",String.valueOf(settings.getVisibilityRefreshIntervalSeconds())));
    }

    private String authText(MessageService messages, AuthSpigotSettings settings) {
        if (!settings.isAuthMessageEnabled()) {
            return messages.get("admin.disabled");
        }
        return messages.get("admin.auth-enabled",
                TextUtil.placeholders("channel",settings.getAuthMessageChannel()));
    }

    private String enabledText(MessageService messages, boolean enabled) {
        return messages.get(enabled ? "admin.enabled" : "admin.disabled");
    }

    private void send(CommandSender sender, String key, Map<String,Object> placeholders) {
        MessageService messages = plugin.getMessages();
        String text = placeholders == null ? messages.get(key) : messages.get(key,placeholders);
        sender.sendMessage(messages.prefix() + text);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<String>();
        if (args.length != 1 || !sender.hasPermission(PermissionNodes.ADMIN)) {
            return result;
        }
        add(result,args[0],"help");
        if (sender.hasPermission(PermissionNodes.STATUS)) {
            add(result,args[0],"status");
        }
        if (sender.hasPermission(PermissionNodes.RELOAD)) {
            add(result,args[0],"reload");
        }
        return result;
    }

    private void add(List<String> result, String typed, String value) {
        String prefix = typed == null ? "" : typed.toLowerCase(Locale.ROOT);
        if (value.startsWith(prefix)) {
            result.add(value);
        }
    }
}
