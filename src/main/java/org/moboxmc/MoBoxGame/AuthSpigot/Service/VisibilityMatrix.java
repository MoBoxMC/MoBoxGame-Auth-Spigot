package org.moboxmc.MoBoxGame.AuthSpigot.Service;

import java.util.List;

/**
 * 登录服玩家互隐矩阵工具。
 *
 * 对在线玩家执行全量双向操作，排除玩家自身，便于独立验证 1.8 的 hide/show 行为。
 */
public final class VisibilityMatrix {
    public interface Actions<T> {
        void hide(T viewer, T target);

        void show(T viewer, T target);
    }

    private VisibilityMatrix() {
    }

    public static <T> void hideAll(List<T> players, Actions<T> actions) {
        if (players == null || actions == null) {
            return;
        }
        for (T viewer : players) {
            for (T target : players) {
                if (viewer != null && target != null && !viewer.equals(target)) {
                    actions.hide(viewer,target);
                }
            }
        }
    }

    public static <T> void showAll(List<T> players, Actions<T> actions) {
        if (players == null || actions == null) {
            return;
        }
        for (T viewer : players) {
            for (T target : players) {
                if (viewer != null && target != null && !viewer.equals(target)) {
                    actions.show(viewer,target);
                }
            }
        }
    }
}
