package me.allync.hubpvpsword.listener;

import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.user.UserState;
import me.allync.hubpvpsword.util.SchedulerUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;

public final class ItemHeldListener implements Listener {

    private final HubPvPSword plugin;

    public ItemHeldListener(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        if (!this.plugin.getUserManager().isEnabledWorld(player.getWorld())) {
            return;
        }

        UserState state = this.plugin.getUserManager().getUser(player);
        if (state == null) {
            return;
        }

        if (state.getLastRespawnAt() + 400L > System.currentTimeMillis()) {
            return;
        }

        int newSlot = event.getNewSlot();
        if (newSlot == this.plugin.getItemManager().getSword().getSlot()
            && this.plugin.getItemManager().getSword().matches(player.getInventory().getItem(newSlot))) {
            this.plugin.getCountdownManager().requestActivationCheck(state, player);
            return;
        }

        if (state.isPvpModeActive() && !state.isDeactivationPending()) {
            this.plugin.getCountdownManager().startDeactivation(state, player);
            return;
        }

        if (state.getCountdownTask() != null && !state.isDeactivationPending()) {
            state.setActivationPending(false);
            state.setDeactivationPending(false);
            SchedulerUtil.cancel(state.getCountdownTask());
            state.setCountdownTask(null);
            state.setPvpModeActive(false);
        }
    }
}
