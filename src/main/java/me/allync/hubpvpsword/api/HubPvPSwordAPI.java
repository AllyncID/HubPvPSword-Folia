package me.allync.hubpvpsword.api;

import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.user.UserState;
import org.bukkit.entity.Player;

public final class HubPvPSwordAPI {

    private static HubPvPSword plugin;

    public HubPvPSwordAPI(HubPvPSword plugin) {
        HubPvPSwordAPI.plugin = plugin;
    }

    public static boolean isInPvPMode(Player player) {
        if (plugin == null || player == null) {
            return false;
        }

        UserState state = plugin.getUserManager().getUser(player);
        return state != null && state.isPvpModeActive();
    }
}
