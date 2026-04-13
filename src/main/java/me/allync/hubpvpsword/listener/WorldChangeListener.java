package me.allync.hubpvpsword.listener;

import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.user.UserState;
import me.allync.hubpvpsword.util.SchedulerUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.inventory.ItemStack;

public final class WorldChangeListener implements Listener {

    private final HubPvPSword plugin;

    public WorldChangeListener(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        UserState state = this.plugin.getUserManager().getUser(player);
        if (state == null) {
            return;
        }

        if (!this.plugin.getUserManager().isEnabledWorld(player.getWorld())) {
            if (state.isPvpModeActive()) {
                state.setPvpModeActive(false);
                SchedulerUtil.cancel(state.getCountdownTask());
                state.setCountdownTask(null);
                this.plugin.getItemManager().clearArmor(player);
            }

            for (ItemStack itemStack : player.getInventory().getContents()) {
                if (this.plugin.getItemManager().isManagedItem(itemStack)) {
                    player.getInventory().remove(itemStack);
                }
            }
            return;
        }

        if (!this.plugin.getUserManager().isEnabledWorld(event.getFrom())) {
            this.plugin.getItemManager().giveSword(player);
        }
    }
}
