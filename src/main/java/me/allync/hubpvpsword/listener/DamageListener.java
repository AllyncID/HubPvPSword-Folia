package me.allync.hubpvpsword.listener;

import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.user.UserState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class DamageListener implements Listener {

    private final HubPvPSword plugin;

    public DamageListener(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim) || !(event.getDamager() instanceof Player attacker)) {
            return;
        }

        if (!this.plugin.getUserManager().isEnabledWorld(attacker.getWorld())) {
            return;
        }

        UserState attackerState = this.plugin.getUserManager().getUser(attacker);
        if (attackerState != null && !attackerState.isPvpModeActive()) {
            event.setCancelled(true);
            return;
        }

        UserState victimState = this.plugin.getUserManager().getUser(victim);
        if (victimState != null && !victimState.isPvpModeActive()) {
            event.setCancelled(true);
            return;
        }

        this.plugin.getUserManager().refreshHealthDisplayLater(victim);
        this.plugin.getUserManager().refreshHealthDisplayLater(attacker);
    }
}
