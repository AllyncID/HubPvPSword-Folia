package me.allync.hubpvpsword.listener;

import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.user.UserState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

public final class InteractListener implements Listener {

    private final HubPvPSword plugin;

    public InteractListener(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        if (!this.plugin.getUserManager().isEnabledWorld(player.getWorld())) {
            return;
        }

        UserState state = this.plugin.getUserManager().getUser(player);
        if (state == null || !state.isPvpModeActive()) {
            return;
        }

        if (!this.plugin.getItemManager().getSword().matches(player.getInventory().getItem(player.getInventory().getHeldItemSlot()))) {
            return;
        }

        if (!this.plugin.getMagicSpellManager().isEnabled()) {
            return;
        }

        if (this.plugin.getMagicSpellManager().shouldCheckPermission() && !player.hasPermission("hubpvpsword.magicspell")) {
            return;
        }

        this.plugin.getMagicSpellManager().cast(player);
    }
}
