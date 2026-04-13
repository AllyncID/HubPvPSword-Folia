package me.allync.hubpvpsword.listener;

import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.user.UserState;
import me.allync.hubpvpsword.util.SchedulerUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerQuitListener implements Listener {

    private final HubPvPSword plugin;

    public PlayerQuitListener(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UserState state = this.plugin.getUserManager().getUser(player);
        if (state == null) {
            return;
        }

        SchedulerUtil.cancel(state.getCountdownTask());
        if (state.isPvpModeActive()) {
            this.plugin.getItemManager().clearArmor(player);
            player.setExp(0.0F);
            player.setLevel(0);
        }

        this.plugin.getUserManager().removeUser(player);
    }
}
