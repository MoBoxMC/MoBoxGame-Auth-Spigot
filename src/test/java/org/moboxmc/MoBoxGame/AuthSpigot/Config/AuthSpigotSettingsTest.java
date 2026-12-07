package org.moboxmc.MoBoxGame.AuthSpigot.Config;

import org.junit.Test;
import org.moboxmc.MoBoxGame.Lib.Config.ConfigException;
import org.moboxmc.MoBoxGame.Lib.Config.MapConfig;
import org.moboxmc.MoBoxGame.AuthSpigot.MoBoxGameAuthSpigot;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AuthSpigotSettingsTest {
    @Test
    public void loadsBundledTemplate() throws Exception {
        Path dataDirectory = Files.createTempDirectory("moboxgame-auth-spigot-config-test");
        AuthSpigotConfigService service = new AuthSpigotConfigService(
                MoBoxGameAuthSpigot.class,dataDirectory);
        AuthSpigotSettings settings = AuthSpigotSettings.load(service.getConfig());

        assertEquals(1,settings.getConfigVersion());
        assertTrue(settings.getBlindness().isEnabled());
        assertEquals(0,settings.getBlindness().getAmplifier());
        assertTrue(settings.getSlowness().isEnabled());
        assertEquals(1,settings.getSlowness().getAmplifier());
        assertEquals(5L,settings.getRefreshIntervalSeconds());
        assertTrue(settings.isHideOtherPlayers());
        assertEquals(5L,settings.getVisibilityRefreshIntervalSeconds());
        assertTrue(settings.isDisablePlayerDamage());
        assertTrue(settings.isBlockChat());
        assertTrue(settings.isBlockCommands());
        assertTrue(settings.getCommandWhitelist().isAllowed("/login"));
        assertTrue(settings.getCommandWhitelist().isAllowed("/reg"));
        assertTrue(settings.isAuthMessageEnabled());
        assertEquals("moboxgame:authstate",settings.getAuthMessageChannel());
    }

    @Test
    public void loadsVisibilityAndDamageOverrides() {
        Map<String,Object> root = baseConfig();
        Map<String,Object> visibility = new LinkedHashMap<String,Object>();
        visibility.put("hide-other-players",Boolean.FALSE);
        visibility.put("refresh-interval-seconds",Long.valueOf(9L));
        root.put("visibility",visibility);
        Map<String,Object> damage = new LinkedHashMap<String,Object>();
        damage.put("disable-player-damage",Boolean.FALSE);
        root.put("damage",damage);

        AuthSpigotSettings settings = AuthSpigotSettings.load(new MapConfig(root));

        assertFalse(settings.isHideOtherPlayers());
        assertEquals(9L,settings.getVisibilityRefreshIntervalSeconds());
        assertFalse(settings.isDisablePlayerDamage());
    }

    @Test(expected = ConfigException.class)
    public void rejectsInvalidVisibilityRefreshInterval() {
        Map<String,Object> root = baseConfig();
        Map<String,Object> visibility = new LinkedHashMap<String,Object>();
        visibility.put("refresh-interval-seconds",Long.valueOf(0L));
        root.put("visibility",visibility);
        AuthSpigotSettings.load(new MapConfig(root));
    }
    @Test(expected = ConfigException.class)
    public void rejectsFutureConfigVersion() {
        Map<String,Object> root = new LinkedHashMap<String,Object>();
        root.put("config-version",Integer.valueOf(99));
        AuthSpigotSettings.load(new MapConfig(root));
    }

    @Test(expected = ConfigException.class)
    public void rejectsRefreshIntervalNotShorterThanDuration() {
        Map<String,Object> root = baseConfig();
        root.put("effects",effectConfig(10L,10L,""));
        AuthSpigotSettings.load(new MapConfig(root));
    }

    @Test
    public void keepsUnknownKeysWhenReloading() throws Exception {
        Path dataDirectory = Files.createTempDirectory("moboxgame-auth-spigot-unknown-test");
        AuthSpigotConfigService service = new AuthSpigotConfigService(
                MoBoxGameAuthSpigot.class,dataDirectory);
        Path configPath = dataDirectory.resolve("config.yml");
        String custom = "\n# 用户自定义配置\ncustom-unknown-key: \"keep-me\"\n";
        Files.write(configPath,custom.getBytes(StandardCharsets.UTF_8),StandardOpenOption.APPEND);
        String before = new String(Files.readAllBytes(configPath),StandardCharsets.UTF_8);
        service.reload();
        String after = new String(Files.readAllBytes(configPath),StandardCharsets.UTF_8);

        assertEquals(before,after);
        assertEquals("keep-me",service.getConfig().getString("custom-unknown-key",""));
        assertFalse(service.getConfig().contains("server-id"));
    }

    private Map<String,Object> baseConfig() {
        Map<String,Object> root = new LinkedHashMap<String,Object>();
        root.put("config-version",Integer.valueOf(1));
        return root;
    }

    private Map<String,Object> effectConfig(long refresh, long blindnessDuration, String ignored) {
        Map<String,Object> effects = new LinkedHashMap<String,Object>();
        effects.put("refresh-interval-seconds",Long.valueOf(refresh));
        effects.put("blindness",effect(true,0,blindnessDuration));
        effects.put("slowness",effect(true,1,blindnessDuration));
        return effects;
    }

    private Map<String,Object> effect(boolean enabled, int amplifier, long duration) {
        Map<String,Object> value = new LinkedHashMap<String,Object>();
        value.put("enabled",Boolean.valueOf(enabled));
        value.put("amplifier",Integer.valueOf(amplifier));
        value.put("duration-seconds",Long.valueOf(duration));
        return value;
    }
}
