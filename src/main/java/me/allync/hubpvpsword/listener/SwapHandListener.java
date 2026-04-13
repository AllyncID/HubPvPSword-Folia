package me.allync.hubpvpsword.listener;

import me.allync.hubpvpsword.HubPvPSword;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

public final class SwapHandListener implements Listener {

    private final HubPvPSword plugin;

    public SwapHandListener(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent event) {
        if (!this.plugin.getUserManager().isEnabledWorld(event.getPlayer().getWorld())) {
            return;
        }

        if (this.plugin.getItemManager().getSword().matches(event.getOffHandItem())) {
            event.setCancelled(true);
        }
    }
}
