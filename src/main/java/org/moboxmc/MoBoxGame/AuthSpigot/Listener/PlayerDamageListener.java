package org.moboxmc.MoBoxGame.AuthSpigot.Listener;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.projectiles.ProjectileSource;
import org.moboxmc.MoBoxGame.AuthSpigot.Config.AuthSpigotSettings;
import org.moboxmc.MoBoxGame.AuthSpigot.MoBoxGameAuthSpigot;

/**
 * Login 登录服玩家对玩家伤害兜底。
 *
 * 环境伤害不接管；只取消玩家近战和玩家发射弹射物造成的玩家伤害。
 */
public final class PlayerDamageListener implements Listener {
    private final MoBoxGameAuthSpigot plugin;

    public PlayerDamageListener(MoBoxGameAuthSpigot plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
        AuthSpigotSettings settings = plugin.getSettings();
        if (!settings.isDisablePlayerDamage() || !(event.getEntity() instanceof Player)) {
            return;
        }
        Player victim = (Player) event.getEntity();
        Player attacker = resolvePlayer(event.getDamager());
        if (attacker != null && !attacker.getUniqueId().equals(victim.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    private Player resolvePlayer(Entity entity) {
        if (entity instanceof Player) {
            return (Player) entity;
        }
        if (entity instanceof Projectile) {
            ProjectileSource shooter = ((Projectile) entity).getShooter();
            if (shooter instanceof Player) {
                return (Player) shooter;
            }
        }
        return null;
    }
}
