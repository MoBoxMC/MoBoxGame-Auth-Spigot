package org.moboxmc.MoBoxGame.AuthSpigot.Config;

import org.moboxmc.MoBoxGame.Lib.Config.Config;
import org.moboxmc.MoBoxGame.Lib.Config.ConfigException;
import org.moboxmc.MoBoxGame.Lib.Config.ConfigService;
import org.moboxmc.MoBoxGame.Lib.Config.YamlConfig;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Auth-Spigot 自己的配置服务。
 *
 * 配置模板位于本插件 JAR，必须通过本插件实例或本插件类加载器读取，
 * 不能交给 MoBoxGame-Lib 的 ConfigTemplate 使用共享 Lib 类加载器查找。
 */
public final class AuthSpigotConfigService implements ConfigService {
    public static final String CONFIG_RESOURCE = "moboxgame/authspigot/config.yml";
    public static final String MESSAGES_RESOURCE = "moboxgame/authspigot/messages.yml";

    private final Class<?> resourceAnchor;
    private final Path dataDirectory;
    private YamlConfig config;
    private YamlConfig messages;
    private Path messagesPath;

    public AuthSpigotConfigService(Class<?> resourceAnchor, Path dataDirectory) {
        if (resourceAnchor == null) {
            throw new ConfigException("Auth-Spigot 资源入口不能为空");
        }
        if (dataDirectory == null) {
            throw new ConfigException("Auth-Spigot 数据目录不能为空");
        }
        this.resourceAnchor = resourceAnchor;
        this.dataDirectory = dataDirectory.toAbsolutePath().normalize();
        Path configPath = this.dataDirectory.resolve("config.yml");
        copyResourceIfMissing(configPath,CONFIG_RESOURCE);
        this.config = new YamlConfig(configPath);
        this.messagesPath = resolveMessagesPath(
                this.config.getString("messages.file","messages.yml"));
        copyResourceIfMissing(this.messagesPath,MESSAGES_RESOURCE);
        this.messages = new YamlConfig(this.messagesPath);
    }

    /**
     * 只在目标不存在时从本插件 JAR 释放资源。
     */
    public boolean copyResourceIfMissing(Path target, String resourcePath) {
        if (target == null || resourcePath == null || resourcePath.trim().isEmpty()) {
            throw new ConfigException("Auth-Spigot 配置模板参数不能为空");
        }
        if (Files.exists(target)) {
            return false;
        }
        Path parent = target.toAbsolutePath().normalize().getParent();
        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new ConfigException("创建 Auth-Spigot 配置目录失败：" + parent,e);
            }
        }
        InputStream input = resourceAnchor.getResourceAsStream("/" + resourcePath);
        if (input == null) {
            throw new ConfigException("找不到 Auth-Spigot 内置配置模板：" + resourcePath);
        }
        try {
            Files.copy(input,target);
            return true;
        } catch (IOException e) {
            throw new ConfigException("释放 Auth-Spigot 配置模板失败：" + target,e);
        } finally {
            try {
                input.close();
            } catch (IOException ignored) {
                //关闭失败不覆盖原始异常
            }
        }
    }

    private Path resolveMessagesPath(String fileName) {
        String resolvedName = fileName == null || fileName.trim().isEmpty()
                ? "messages.yml"
                : fileName;
        Path resolved = dataDirectory.resolve(resolvedName).normalize();
        if (!resolved.startsWith(dataDirectory)) {
            throw new ConfigException("Auth-Spigot 消息文件必须位于数据目录内：" + resolvedName);
        }
        return resolved;
    }

    @Override
    public Path getDataDirectory() {
        return dataDirectory;
    }

    @Override
    public Config getConfig() {
        return config;
    }

    @Override
    public Config getMessages() {
        return messages;
    }

    @Override
    public void reload() {
        this.config.reload();
        Path newMessagesPath = resolveMessagesPath(
                this.config.getString("messages.file","messages.yml"));
        if (!newMessagesPath.equals(this.messagesPath)) {
            copyResourceIfMissing(newMessagesPath,MESSAGES_RESOURCE);
            this.messagesPath = newMessagesPath;
            this.messages = new YamlConfig(newMessagesPath);
        } else {
            this.messages.reload();
        }
    }
}
