package me.allync.hubpvpsword.listener;

import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.user.UserState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerToggleFlightEvent;

public final class ToggleFlightListener implements Listener {

    private final HubPvPSword plugin;

    public ToggleFlightListener(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onToggleFlight(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        UserState state = this.plugin.getUserManager().getUser(player);
        if (state == null) {
            return;
        }

        if (!player.isFlying() && state.isPvpModeActive()) {
            player.setAllowFlight(false);
            event.setCancelled(true);
        }
    }
}
