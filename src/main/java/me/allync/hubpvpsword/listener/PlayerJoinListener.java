package me.allync.hubpvpsword.listener;

import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.user.UserState;
import me.allync.hubpvpsword.util.SchedulerUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class PlayerJoinListener implements Listener {

    private final HubPvPSword plugin;

    public PlayerJoinListener(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UserState state = this.plugin.getUserManager().createUser(player);

        SchedulerUtil.runEntityLater(this.plugin, player, () -> {
            if (!player.isOnline() || !this.plugin.getUserManager().isEnabledWorld(player.getWorld())) {
                return;
            }

            if (this.plugin.getConfigManager().config().getBoolean("settings.sword.give-on-join", true)) {
                this.plugin.getItemManager().giveSword(player);
            }

            this.plugin.getUserManager().ensureHealthDisplay(player);

            if (this.plugin.getItemManager().getSword().matches(
                player.getInventory().getItem(player.getInventory().getHeldItemSlot())
            )) {
                this.plugin.getCountdownManager().requestActivationCheck(state, player);
            }
        }, 5L);
    }
}
