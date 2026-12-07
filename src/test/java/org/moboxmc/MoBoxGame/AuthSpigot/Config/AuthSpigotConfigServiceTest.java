package org.moboxmc.MoBoxGame.AuthSpigot.Config;

import org.junit.Test;
import org.moboxmc.MoBoxGame.AuthSpigot.MoBoxGameAuthSpigot;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class AuthSpigotConfigServiceTest {
    @Test
    public void templatesExistInPluginClassLoader() throws Exception {
        InputStream config = MoBoxGameAuthSpigot.class.getResourceAsStream(
                "/" + AuthSpigotConfigService.CONFIG_RESOURCE);
        InputStream messages = MoBoxGameAuthSpigot.class.getResourceAsStream(
                "/" + AuthSpigotConfigService.MESSAGES_RESOURCE);
        try {
            assertNotNull("插件 JAR 缺少 config.yml 模板",config);
            assertNotNull("插件 JAR 缺少 messages.yml 模板",messages);
        } finally {
            if (config != null) {
                config.close();
            }
            if (messages != null) {
                messages.close();
            }
        }
    }

    @Test
    public void firstStartupReleasesTemplatesAndLoadsThem() throws Exception {
        Path dataDirectory = Files.createTempDirectory("moboxgame-auth-spigot-first-start");
        AuthSpigotConfigService service = new AuthSpigotConfigService(
                MoBoxGameAuthSpigot.class,dataDirectory);

        assertTrue(Files.exists(dataDirectory.resolve("config.yml")));
        assertTrue(Files.exists(dataDirectory.resolve("messages.yml")));
        assertEquals(1,service.getConfig().getInt("config-version",-1));
        assertEquals("moboxgame:authstate",
                service.getConfig().getString("auth-message.channel",""));
        assertTrue(service.getConfig().getBoolean("visibility.hide-other-players",false));
        assertTrue(service.getConfig().getBoolean("damage.disable-player-damage",false));
        assertEquals("&b[MoBoxGame] &r",service.getMessages().getString("prefix",""));
    }

    @Test
    public void repeatedStartupDoesNotOverwriteExistingFiles() throws Exception {
        Path dataDirectory = Files.createTempDirectory("moboxgame-auth-spigot-repeat-start");
        new AuthSpigotConfigService(MoBoxGameAuthSpigot.class,dataDirectory);

        Path configPath = dataDirectory.resolve("config.yml");
        Path messagesPath = dataDirectory.resolve("messages.yml");
        String customConfig = "config-version: 1\n"
                + "messages:\n"
                + "  file: \"messages.yml\"\n"
                + "custom-existing: \"keep-me\"\n";
        String customMessages = "prefix: \"&aCUSTOM\"\n";
        Files.write(configPath,customConfig.getBytes(StandardCharsets.UTF_8));
        Files.write(messagesPath,customMessages.getBytes(StandardCharsets.UTF_8));

        AuthSpigotConfigService restarted = new AuthSpigotConfigService(
                MoBoxGameAuthSpigot.class,dataDirectory);

        assertEquals(customConfig,new String(Files.readAllBytes(configPath),StandardCharsets.UTF_8));
        assertEquals(customMessages,new String(Files.readAllBytes(messagesPath),StandardCharsets.UTF_8));
        assertEquals("keep-me",restarted.getConfig().getString("custom-existing",""));
        assertEquals("&aCUSTOM",restarted.getMessages().getString("prefix",""));
    }
}
