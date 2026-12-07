package org.moboxmc.MoBoxGame.AuthSpigot.Service;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.moboxmc.MoBoxGame.AuthSpigot.Config.AuthSpigotSettings;
import org.moboxmc.MoBoxGame.AuthSpigot.Config.EffectDefinition;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录服未认证限制状态与药水效果管理。
 *
 * 所有玩家操作都在 Bukkit 主线程执行；集合本身使用并发实现，便于状态查询。
 */
public final class RestrictionService {
    private final Set<UUID> restrictedPlayers;
    private volatile AuthSpigotSettings settings;

    public RestrictionService(AuthSpigotSettings settings) {
        if (settings == null) {
            throw new IllegalArgumentException("Auth-Spigot 配置不能为空");
        }
        this.settings = settings;
        this.restrictedPlayers = Collections.newSetFromMap(new ConcurrentHashMap<UUID,Boolean>());
    }

    public void reload(AuthSpigotSettings settings) {
        if (settings == null) {
            throw new IllegalArgumentException("Auth-Spigot 配置不能为空");
        }
        this.settings = settings;
        refreshAll();
    }

    public void restrict(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        restrictedPlayers.add(player.getUniqueId());
        applyRestrictions(player);
    }

    public void release(Player player) {
        if (player == null) {
            return;
        }
        restrictedPlayers.remove(player.getUniqueId());
        removeRestrictionEffects(player);
    }

    public void release(UUID playerId) {
        if (playerId == null) {
            return;
        }
        restrictedPlayers.remove(playerId);
        Player player = Bukkit.getPlayer(playerId);
        if (player != null) {
            removeRestrictionEffects(player);
        }
    }

    public void refreshAll() {
        ArrayList<UUID> snapshot = new ArrayList<UUID>(restrictedPlayers);
        for (UUID playerId : snapshot) {
            Player player = Bukkit.getPlayer(playerId);
            if (player == null || !player.isOnline()) {
                restrictedPlayers.remove(playerId);
                continue;
            }
            applyRestrictions(player);
        }
    }

    public void refresh(Player player) {
        if (player != null && restrictedPlayers.contains(player.getUniqueId())) {
            applyRestrictions(player);
        }
    }

    public boolean isRestricted(UUID playerId) {
        return playerId != null && restrictedPlayers.contains(playerId);
    }

    public int getRestrictedCount() {
        return restrictedPlayers.size();
    }

    public void shutdown() {
        for (UUID playerId : new ArrayList<UUID>(restrictedPlayers)) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                removeRestrictionEffects(player);
            }
        }
        restrictedPlayers.clear();
    }

    private void applyRestrictions(Player player) {
        AuthSpigotSettings current = settings;
        applyEffect(player,PotionEffectType.BLINDNESS,current.getBlindness());
        applyEffect(player,PotionEffectType.SLOW,current.getSlowness());
    }

    private void applyEffect(Player player, PotionEffectType type, EffectDefinition definition) {
        if (definition.isEnabled()) {
            PotionEffect effect = new PotionEffect(type,definition.getDurationTicks(),
                    definition.getAmplifier(),false,false);
            player.addPotionEffect(effect,true);
        } else {
            player.removePotionEffect(type);
        }
    }

    private void removeRestrictionEffects(Player player) {
        player.removePotionEffect(PotionEffectType.BLINDNESS);
        player.removePotionEffect(PotionEffectType.SLOW);
    }
}
