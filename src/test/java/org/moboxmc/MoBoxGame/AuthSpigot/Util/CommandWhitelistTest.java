package org.moboxmc.MoBoxGame.AuthSpigot.Util;

import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CommandWhitelistTest {
    @Test
    public void alwaysAllowsMandatoryAuthCommands() {
        CommandWhitelist whitelist = new CommandWhitelist(Arrays.asList("spawn"));

        assertTrue(whitelist.isAllowed("/l"));
        assertTrue(whitelist.isAllowed("LOGIN password"));
        assertTrue(whitelist.isAllowed("/reg password password"));
        assertTrue(whitelist.isAllowed("/register password password"));
        assertTrue(whitelist.isAllowed("bukkit:login password"));
    }

    @Test
    public void rejectsCommandsOutsideWhitelist() {
        CommandWhitelist whitelist = new CommandWhitelist(Arrays.asList("spawn"));

        assertTrue(whitelist.isAllowed("/spawn"));
        assertFalse(whitelist.isAllowed("/server lobby"));
        assertFalse(whitelist.isAllowed("/"));
        assertFalse(whitelist.isAllowed(""));
    }

    @Test
    public void extractsRootLabelFromArguments() {
        CommandWhitelist whitelist = new CommandWhitelist(Arrays.asList());

        assertEquals("login",whitelist.labelOf("/LOGIN secret"));
        assertEquals("spawn",whitelist.labelOf("  /minecraft:spawn world  "));
    }
}
