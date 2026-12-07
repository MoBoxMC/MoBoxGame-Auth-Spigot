package org.moboxmc.MoBoxGame.AuthSpigot;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import org.moboxmc.MoBoxGame.AuthSpigot.Command.AuthSpigotCommand;
import org.moboxmc.MoBoxGame.AuthSpigot.Config.AuthSpigotConfigService;
import org.moboxmc.MoBoxGame.AuthSpigot.Config.AuthSpigotSettings;
import org.moboxmc.MoBoxGame.AuthSpigot.Listener.ChatCommandListener;
import org.moboxmc.MoBoxGame.AuthSpigot.Listener.PlayerDamageListener;
import org.moboxmc.MoBoxGame.AuthSpigot.Listener.PlayerRestrictionListener;
import org.moboxmc.MoBoxGame.AuthSpigot.Network.AuthStateListener;
import org.moboxmc.MoBoxGame.AuthSpigot.Service.RestrictionService;
import org.moboxmc.MoBoxGame.AuthSpigot.Service.VisibilityService;
import org.moboxmc.MoBoxGame.AuthSpigot.Util.TextUtil;
import org.moboxmc.MoBoxGame.Lib.API.LibApi;
import org.moboxmc.MoBoxGame.Lib.Message.MessageService;
import org.moboxmc.MoBoxGame.Lib.Message.YamlMessageService;
import org.moboxmc.MoBoxGame.Lib.Platform.LibLogger;
import org.moboxmc.MoBoxGame.Lib.Platform.LibTask;

import java.util.Map;
import java.util.logging.Level;

/**
 * MoBoxGame-Auth-Spigot 插件入口。
 *
 * 只安装在登录服，为 Auth 的 Bungee 登录流程提供 Spigot 侧药水、聊天和命令兜底。
 */
public final class MoBoxGameAuthSpigot extends JavaPlugin {
    private LibApi lib;
    private LibLogger logger;
    private volatile AuthSpigotSettings settings;
    private volatile MessageService messages;
    private RestrictionService restrictionService;
    private VisibilityService visibilityService;
    private AuthStateListener authStateListener;
    private String registeredAuthChannel;
    private LibTask refreshTask;
    private LibTask visibilityTask;
    private volatile String lastReloadError = "";

    @Override
    public void onEnable() {
        try {
            if (!getDataFolder().exists() && !getDataFolder().mkdirs()) {
                throw new IllegalStateException("无法创建插件数据目录：" + getDataFolder());
            }
            AuthSpigotConfigService configService = new AuthSpigotConfigService(
                    getClass(),getDataFolder().toPath());
            settings = AuthSpigotSettings.load(configService.getConfig());
            messages = new YamlMessageService(configService.getMessages());

            lib = getServer().getServicesManager().load(LibApi.class);
            if (lib == null || !lib.isStarted()) {
                throw new IllegalStateException("MoBoxGame-Lib 共享插件未提供已启动的 LibApi");
            }
            logger = lib.getPlatform().getLogger();

            restrictionService = new RestrictionService(settings);
            visibilityService = new VisibilityService(settings);
            registerListenersAndCommand();
            authStateListener = new AuthStateListener(this);
            syncAuthStateChannel();
            startRefreshTask();
            startVisibilityTask();
            logMessage("console.starting",TextUtil.placeholders(
                    "server",lib.getServerId(),
                    "refresh",String.valueOf(settings.getRefreshIntervalSeconds())));
        } catch (Exception e) {
            if (logger != null) {
                logger.error("MoBoxGame-Auth-Spigot 启动失败",e);
            } else {
                getLogger().log(Level.SEVERE,"MoBoxGame-Auth-Spigot 启动失败",e);
            }
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        if (refreshTask != null) {
            refreshTask.cancel();
            refreshTask = null;
        }
        if (visibilityTask != null) {
            visibilityTask.cancel();
            visibilityTask = null;
        }
        if (lib != null && registeredAuthChannel != null) {
            lib.getPlatform().getMessenger().unregisterIncoming(registeredAuthChannel);
            registeredAuthChannel = null;
        }
        if (visibilityService != null) {
            visibilityService.shutdown();
        }
        if (restrictionService != null) {
            restrictionService.shutdown();
        }
        if (logger != null && messages != null) {
            logMessage("console.stopped",TextUtil.placeholders());
        }
    }

    /**
     * 重载本插件配置和消息。失败时保留旧快照继续运行。
     */
    public boolean reloadPlugin() {
        try {
            AuthSpigotConfigService candidateService = new AuthSpigotConfigService(
                    getClass(),getDataFolder().toPath());
            AuthSpigotSettings candidateSettings = AuthSpigotSettings.load(candidateService.getConfig());
            MessageService candidateMessages = new YamlMessageService(candidateService.getMessages());

            settings = candidateSettings;
            messages = candidateMessages;
            restrictionService.reload(candidateSettings);
            visibilityService.reload(candidateSettings);
            syncAuthStateChannel();
            startRefreshTask();
            startVisibilityTask();
            lastReloadError = "";
            logMessage("console.reloaded",TextUtil.placeholders("server",lib.getServerId()));
            return true;
        } catch (Exception e) {
            lastReloadError = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            if (logger != null) {
                logger.error("MoBoxGame-Auth-Spigot 配置重载失败",e);
            }
            return false;
        }
    }

    private void registerListenersAndCommand() {
        getServer().getPluginManager().registerEvents(
                new PlayerRestrictionListener(lib,restrictionService,visibilityService),this);
        getServer().getPluginManager().registerEvents(
                new PlayerDamageListener(this),this);
        getServer().getPluginManager().registerEvents(
                new ChatCommandListener(this,restrictionService),this);
        AuthSpigotCommand executor = new AuthSpigotCommand(this);
        PluginCommand command = getCommand("authspigot");
        if (command == null) {
            throw new IllegalStateException("plugin.yml 未声明 authspigot 命令");
        }
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }

    private void syncAuthStateChannel() {
        String desired = settings.isAuthMessageEnabled() ? settings.getAuthMessageChannel() : null;
        if (registeredAuthChannel != null
                && (desired == null || !registeredAuthChannel.equals(desired))) {
            lib.getPlatform().getMessenger().unregisterIncoming(registeredAuthChannel);
            registeredAuthChannel = null;
        }
        if (desired != null && registeredAuthChannel == null) {
            lib.getPlatform().getMessenger().registerIncoming(desired,authStateListener);
            registeredAuthChannel = desired;
        }
    }

    private void startRefreshTask() {
        if (refreshTask != null) {
            refreshTask.cancel();
        }
        final long intervalMillis = settings.getRefreshIntervalMillis();
        refreshTask = lib.getPlatform().getScheduler().runSyncTimer(new Runnable() {
            @Override
            public void run() {
                restrictionService.refreshAll();
            }
        },intervalMillis,intervalMillis);
    }

    private void startVisibilityTask() {
        if (visibilityTask != null) {
            visibilityTask.cancel();
        }
        final long intervalMillis = settings.getVisibilityRefreshIntervalMillis();
        visibilityTask = lib.getPlatform().getScheduler().runSyncTimer(new Runnable() {
            @Override
            public void run() {
                visibilityService.applyAll();
            }
        },intervalMillis,intervalMillis);
    }

    private void logMessage(String key, Map<String,Object> placeholders) {
        if (logger == null || messages == null) {
            return;
        }
        String line = TextUtil.format(messages.raw(key),placeholders);
        logger.info(line);
    }

    public LibApi getLib() {
        return lib;
    }

    public AuthSpigotSettings getSettings() {
        return settings;
    }

    public MessageService getMessages() {
        return messages;
    }

    public RestrictionService getRestrictionService() {
        return restrictionService;
    }

    public String getLastReloadError() {
        return lastReloadError;
    }
}
