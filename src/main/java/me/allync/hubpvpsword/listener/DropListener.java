package me.allync.hubpvpsword.listener;

import me.allync.hubpvpsword.HubPvPSword;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;

public final class DropListener implements Listener {

    private final HubPvPSword plugin;

    public DropListener(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (this.plugin.getItemManager().isManagedItem(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
        }
    }
}
