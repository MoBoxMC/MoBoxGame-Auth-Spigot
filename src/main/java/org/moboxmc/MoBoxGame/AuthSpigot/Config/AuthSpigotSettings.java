package org.moboxmc.MoBoxGame.AuthSpigot.Config;

import org.moboxmc.MoBoxGame.AuthSpigot.Util.CommandWhitelist;
import org.moboxmc.MoBoxGame.Lib.Config.Config;
import org.moboxmc.MoBoxGame.Lib.Config.ConfigException;

import java.util.List;

/**
 * MoBoxGame-Auth-Spigot 配置快照。
 *
 * 每次重载创建新对象，业务类只读取快照，不直接操作 YAML。
 */
public final class AuthSpigotSettings {
    public static final int CURRENT_CONFIG_VERSION = 1;

    private final int configVersion;
    private final long refreshIntervalSeconds;
    private final EffectDefinition blindness;
    private final EffectDefinition slowness;
    private final boolean hideOtherPlayers;
    private final long visibilityRefreshIntervalSeconds;
    private final boolean disablePlayerDamage;
    private final boolean blockChat;
    private final boolean blockCommands;
    private final CommandWhitelist commandWhitelist;
    private final boolean authMessageEnabled;
    private final String authMessageChannel;

    private AuthSpigotSettings(int configVersion, long refreshIntervalSeconds,
                               EffectDefinition blindness, EffectDefinition slowness,
                               boolean hideOtherPlayers, long visibilityRefreshIntervalSeconds,
                               boolean disablePlayerDamage,
                               boolean blockChat, boolean blockCommands,
                               CommandWhitelist commandWhitelist,
                               boolean authMessageEnabled, String authMessageChannel) {
        this.configVersion = configVersion;
        this.refreshIntervalSeconds = refreshIntervalSeconds;
        this.blindness = blindness;
        this.slowness = slowness;
        this.hideOtherPlayers = hideOtherPlayers;
        this.visibilityRefreshIntervalSeconds = visibilityRefreshIntervalSeconds;
        this.disablePlayerDamage = disablePlayerDamage;
        this.blockChat = blockChat;
        this.blockCommands = blockCommands;
        this.commandWhitelist = commandWhitelist;
        this.authMessageEnabled = authMessageEnabled;
        this.authMessageChannel = authMessageChannel;
    }

    /**
     * 从只读配置对象加载并校验完整配置快照。
     */
    public static AuthSpigotSettings load(Config config) {
        if (config == null) {
            throw new ConfigException("Auth-Spigot 配置不能为空");
        }
        int version = config.getInt("config-version",-1);
        if (version != CURRENT_CONFIG_VERSION) {
            throw new ConfigException("Auth-Spigot 配置版本不受支持：当前 " + version
                    + "，要求 " + CURRENT_CONFIG_VERSION);
        }

        long refreshSeconds = config.getLong("effects.refresh-interval-seconds",5L);
        if (refreshSeconds <= 0L) {
            throw new ConfigException("effects.refresh-interval-seconds 必须大于 0");
        }
        EffectDefinition blindness = loadEffect(config,"effects.blindness");
        EffectDefinition slowness = loadEffect(config,"effects.slowness");
        if (blindness.isEnabled() || slowness.isEnabled()) {
            long shortest = Long.MAX_VALUE;
            if (blindness.isEnabled()) {
                shortest = Math.min(shortest,blindness.getDurationSeconds());
            }
            if (slowness.isEnabled()) {
                shortest = Math.min(shortest,slowness.getDurationSeconds());
            }
            if (refreshSeconds >= shortest) {
                throw new ConfigException("effects.refresh-interval-seconds 必须小于已启用效果的最短持续时间");
            }
        }

        boolean hideOtherPlayers = config.getBoolean("visibility.hide-other-players",true);
        long visibilityRefreshSeconds = config.getLong("visibility.refresh-interval-seconds",5L);
        if (visibilityRefreshSeconds <= 0L) {
            throw new ConfigException("visibility.refresh-interval-seconds 必须大于 0");
        }
        boolean disablePlayerDamage = config.getBoolean("damage.disable-player-damage",true);

        boolean blockChat = config.getBoolean("chat.block-unauthenticated",true);
        boolean blockCommands = config.getBoolean("commands.block-unauthenticated",true);
        List<String> configuredWhitelist = config.getStringList("commands.whitelist");
        CommandWhitelist whitelist = new CommandWhitelist(configuredWhitelist);

        boolean authMessageEnabled = config.getBoolean("auth-message.enabled",true);
        String authChannel = trim(config.getString("auth-message.channel","moboxgame:authstate"));
        if (authMessageEnabled && !isNamespacedChannel(authChannel)) {
            throw new ConfigException("auth-message.channel 必须使用 namespace:channel 格式");
        }
        return new AuthSpigotSettings(version,refreshSeconds,blindness,slowness,
                hideOtherPlayers,visibilityRefreshSeconds,disablePlayerDamage,
                blockChat,blockCommands,whitelist,authMessageEnabled,authChannel);
    }

    private static EffectDefinition loadEffect(Config config, String path) {
        boolean enabled = config.getBoolean(path + ".enabled",true);
        int amplifier = config.getInt(path + ".amplifier",0);
        if (amplifier < 0 || amplifier > 255) {
            throw new ConfigException(path + ".amplifier 必须在 0 到 255 之间");
        }
        long durationSeconds = config.getLong(path + ".duration-seconds",3600L);
        if (durationSeconds <= 0L) {
            throw new ConfigException(path + ".duration-seconds 必须大于 0");
        }
        return new EffectDefinition(enabled,amplifier,durationSeconds);
    }

    private static boolean isNamespacedChannel(String channel) {
        int separator = channel == null ? -1 : channel.indexOf(":");
        return separator > 0 && separator + 1 < channel.length();
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public int getConfigVersion() {
        return configVersion;
    }

    public long getRefreshIntervalSeconds() {
        return refreshIntervalSeconds;
    }

    public long getRefreshIntervalMillis() {
        return refreshIntervalSeconds * 1000L;
    }

    public EffectDefinition getBlindness() {
        return blindness;
    }

    public EffectDefinition getSlowness() {
        return slowness;
    }

    public boolean isHideOtherPlayers() {
        return hideOtherPlayers;
    }

    public long getVisibilityRefreshIntervalSeconds() {
        return visibilityRefreshIntervalSeconds;
    }

    public long getVisibilityRefreshIntervalMillis() {
        return visibilityRefreshIntervalSeconds * 1000L;
    }

    public boolean isDisablePlayerDamage() {
        return disablePlayerDamage;
    }

    public boolean isBlockChat() {
        return blockChat;
    }

    public boolean isBlockCommands() {
        return blockCommands;
    }

    public CommandWhitelist getCommandWhitelist() {
        return commandWhitelist;
    }

    public boolean isAuthMessageEnabled() {
        return authMessageEnabled;
    }

    public String getAuthMessageChannel() {
        return authMessageChannel;
    }
}
