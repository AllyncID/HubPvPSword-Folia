package me.allync.hubpvpsword.listener;

import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.user.UserState;
import me.allync.hubpvpsword.util.SchedulerUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;

public final class RespawnListener implements Listener {

    private final HubPvPSword plugin;

    public RespawnListener(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        UserState state = this.plugin.getUserManager().getUser(player);
        if (state == null) {
            return;
        }

        state.setLastRespawnAt(System.currentTimeMillis());
        SchedulerUtil.runEntityLater(this.plugin, player, () -> {
            if (!player.isOnline() || !this.plugin.getUserManager().isEnabledWorld(player.getWorld())) {
                return;
            }

            this.plugin.getItemManager().giveSword(player);
            this.plugin.getUserManager().ensureHealthDisplay(player);

            if (player.getInventory().getHeldItemSlot() == this.plugin.getItemManager().getSword().getSlot()) {
                this.plugin.getItemManager().equipArmor(player);
                return;
            }

            this.plugin.getItemManager().clearArmor(player);
            state.setPvpModeActive(false);
            state.setActivationPending(false);
            state.setDeactivationPending(false);
            SchedulerUtil.cancel(state.getCountdownTask());
            state.setCountdownTask(null);
        }, 2L);
    }
}
