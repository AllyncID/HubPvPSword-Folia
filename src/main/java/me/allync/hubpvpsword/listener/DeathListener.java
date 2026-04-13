package me.allync.hubpvpsword.listener;

import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.user.UserState;
import me.allync.hubpvpsword.util.SchedulerUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public final class DeathListener implements Listener {

    private final HubPvPSword plugin;

    public DeathListener(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Player killer = player.getKiller();

        if (killer != null) {
            String message = this.plugin.getConfigManager().messages().getString("messages.chat.player-killed", "");
            if (!message.isBlank()) {
                String formatted = message
                    .replace("%player%", player.getName())
                    .replace("%killer%", killer.getName());
                Bukkit.getOnlinePlayers().forEach(onlinePlayer -> onlinePlayer.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', formatted)));
            }
        }

        if (this.plugin.getConfigManager().config().getBoolean("settings.player-death.deactivate-pvp-mode", false)) {
            UserState state = this.plugin.getUserManager().getUser(player);
            if (state != null) {
                SchedulerUtil.cancel(state.getCountdownTask());
                state.setCountdownTask(null);
                state.setPvpModeActive(false);
                state.setActivationPending(false);
                state.setDeactivationPending(false);

                int swordSlot = this.plugin.getItemManager().getSword().getSlot();
                int heldSlot = player.getInventory().getHeldItemSlot();
                if (heldSlot == swordSlot) {
                    player.getInventory().setHeldItemSlot(swordSlot == 0 ? 1 : swordSlot - 1);
                }
                this.plugin.getItemManager().clearArmor(player);
            }
        }

        event.getDrops().removeIf(this.plugin.getItemManager()::isManagedItem);
    }
}
