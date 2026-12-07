package org.moboxmc.MoBoxGame.AuthSpigot.Integration;

import org.junit.Test;
import org.moboxmc.MoBoxGame.AuthSpigot.MoBoxGameAuthSpigot;
import org.moboxmc.MoBoxGame.Lib.API.LibApi;
import org.moboxmc.MoBoxGame.Lib.Config.Config;
import org.moboxmc.MoBoxGame.Lib.Config.YamlConfig;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class PluginContractTest {
    @Test
    public void pluginDescriptorDeclaresSharedLibCommandAndPermissions() throws Exception {
        Path dataDirectory = Files.createTempDirectory("moboxgame-auth-spigot-plugin-test");
        Path descriptorPath = dataDirectory.resolve("plugin.yml");
        InputStream input = MoBoxGameAuthSpigot.class.getResourceAsStream("/plugin.yml");
        assertNotNull("插件 JAR 缺少 plugin.yml",input);
        try {
            Files.copy(input,descriptorPath);
        } finally {
            input.close();
        }
        Config descriptor = new YamlConfig(descriptorPath);

        assertEquals("org.moboxmc.MoBoxGame.AuthSpigot.MoBoxGameAuthSpigot",
                descriptor.getString("main",""));
        assertTrue(descriptor.getStringList("depend").contains("MoBoxGame-Lib"));
        assertTrue(descriptor.contains("commands.authspigot"));
        Config permissions = descriptor.getSection("permissions");
        assertTrue(permissions.asMap().containsKey("moboxgame.authspigot.admin"));
        assertTrue(permissions.asMap().containsKey("moboxgame.authspigot.admin.reload"));
        assertTrue(permissions.asMap().containsKey("moboxgame.authspigot.admin.status"));
    }

    @Test
    public void mainClassUsesSharedLibApi() throws Exception {
        assertEquals(LibApi.class,MoBoxGameAuthSpigot.class.getDeclaredField("lib").getType());
    }
}
