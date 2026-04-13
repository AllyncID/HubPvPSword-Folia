package me.allync.hubpvpsword.listener;

import me.allync.hubpvpsword.HubPvPSword;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public final class InventoryClickListener implements Listener {

    private final HubPvPSword plugin;

    public InventoryClickListener(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        ItemStack currentItem = event.getCurrentItem();
        if (currentItem == null) {
            return;
        }

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (!this.plugin.getUserManager().isEnabledWorld(player.getWorld())) {
            return;
        }

        if (this.plugin.getItemManager().isManagedItem(currentItem)) {
            event.setCancelled(true);
        }
    }
}
