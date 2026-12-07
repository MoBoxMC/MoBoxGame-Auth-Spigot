package org.moboxmc.MoBoxGame.AuthSpigot.Listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.moboxmc.MoBoxGame.AuthSpigot.Service.RestrictionService;
import org.moboxmc.MoBoxGame.AuthSpigot.Service.VisibilityService;
import org.moboxmc.MoBoxGame.Lib.API.LibApi;

/**
 * 玩家进入、离开和重生时的登录服限制监听。
 */
public final class PlayerRestrictionListener implements Listener {
    private final LibApi lib;
    private final RestrictionService restrictionService;
    private final VisibilityService visibilityService;

    public PlayerRestrictionListener(LibApi lib, RestrictionService restrictionService,
                                     VisibilityService visibilityService) {
        this.lib = lib;
        this.restrictionService = restrictionService;
        this.visibilityService = visibilityService;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        restrictionService.restrict(event.getPlayer());
        visibilityService.applyForJoin(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        restrictionService.release(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        final Player player = event.getPlayer();
        lib.getPlatform().getScheduler().runSyncLater(new Runnable() {
            @Override
            public void run() {
                restrictionService.refresh(player);
                visibilityService.applyAll();
            }
        },50L);
    }
}
