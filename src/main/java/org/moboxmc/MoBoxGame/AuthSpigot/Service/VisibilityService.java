package org.moboxmc.MoBoxGame.AuthSpigot.Service;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.moboxmc.MoBoxGame.AuthSpigot.Config.AuthSpigotSettings;

import java.util.ArrayList;
import java.util.List;

/**
 * Login 登录服玩家互隐服务。
 *
 * Spigot 1.8 的 hidePlayer 也会影响 Tab 显示；Login 不安装 Tab/Sidebar 插件，因此接受该行为。
 */
public final class VisibilityService {
    private volatile AuthSpigotSettings settings;

    public VisibilityService(AuthSpigotSettings settings) {
        if (settings == null) {
            throw new IllegalArgumentException("Auth-Spigot 配置不能为空");
        }
        this.settings = settings;
    }

    public void reload(AuthSpigotSettings settings) {
        if (settings == null) {
            throw new IllegalArgumentException("Auth-Spigot 配置不能为空");
        }
        this.settings = settings;
        applyAll();
    }

    /**
     * 对所有在线玩家重新应用双向隐藏；关闭开关时恢复全部可见。
     */
    public void applyAll() {
        List<Player> players = onlinePlayers();
        if (!settings.isHideOtherPlayers()) {
            VisibilityMatrix.showAll(players,HIDDEN_ACTIONS);
            return;
        }
        VisibilityMatrix.hideAll(players,HIDDEN_ACTIONS);
    }

    public void applyForJoin(Player player) {
        if (player == null || !settings.isHideOtherPlayers()) {
            return;
        }
        List<Player> players = onlinePlayers();
        if (!players.contains(player)) {
            players.add(player);
        }
        VisibilityMatrix.hideAll(players,HIDDEN_ACTIONS);
    }

    public void shutdown() {
        VisibilityMatrix.showAll(onlinePlayers(),HIDDEN_ACTIONS);
    }

    private List<Player> onlinePlayers() {
        return new ArrayList<Player>(Bukkit.getOnlinePlayers());
    }

    private static final VisibilityMatrix.Actions<Player> HIDDEN_ACTIONS =
            new VisibilityMatrix.Actions<Player>() {
                @Override
                public void hide(Player viewer, Player target) {
                    viewer.hidePlayer(target);
                }

                @Override
                public void show(Player viewer, Player target) {
                    viewer.showPlayer(target);
                }
            };
}
