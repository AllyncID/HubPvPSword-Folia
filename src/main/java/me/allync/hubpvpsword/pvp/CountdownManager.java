package me.allync.hubpvpsword.pvp;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.api.event.PlayerEnterPvPModeEvent;
import me.allync.hubpvpsword.api.event.PlayerExitPvPModeEvent;
import me.allync.hubpvpsword.user.UserState;
import me.allync.hubpvpsword.util.MessageUtil;
import me.allync.hubpvpsword.util.SchedulerUtil;
import me.allync.hubpvpsword.util.SoundUtil;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

public final class CountdownManager {

    private final HubPvPSword plugin;

    public CountdownManager(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    public void requestActivationCheck(UserState state, Player player) {
        if (state.isPvpModeActive() && state.getCountdownTask() != null) {
            SchedulerUtil.cancel(state.getCountdownTask());
            state.setCountdownTask(null);
            state.setDeactivationPending(false);
            return;
        }

        if (this.plugin.getConfigManager().config().getBoolean("pvp-mode.wait-before-start", true)) {
            SchedulerUtil.runEntityLater(this.plugin, player, () -> {
                if (!player.isOnline()) {
                    return;
                }

                if (this.plugin.getItemManager().getSword().matches(
                    player.getInventory().getItem(player.getInventory().getHeldItemSlot())
                )) {
                    startActivation(state, player);
                }
            }, 10L);
            return;
        }

        startActivation(state, player);
    }

    public void startActivation(UserState state, Player player) {
        if (state.isPvpModeActive() || state.isActivationPending()) {
            return;
        }

        state.setActivationPending(true);
        int[] remaining = {Math.max(0, this.plugin.getConfigManager().config().getInt("pvp-mode.activate.countdown-duration", 5))};
        ScheduledTask task = SchedulerUtil.runEntityTimer(this.plugin, player, scheduledTask -> {
            if (!player.isOnline() || !this.plugin.getUserManager().isEnabledWorld(player.getWorld())) {
                scheduledTask.cancel();
                state.setCountdownTask(null);
                state.setActivationPending(false);
                return;
            }

            if (remaining[0] > 0) {
                MessageUtil.send(player, this.plugin.getConfigManager().messages()
                    .getString("messages.chat.pvp-mode.activating", "")
                    .replace("%seconds%", Integer.toString(remaining[0])));

                SoundUtil.play(
                    player,
                    this.plugin.getConfigManager().sounds().getString("sounds.countdown.activating.sound", ""),
                    this.plugin.getConfigManager().sounds().getDouble("sounds.countdown.activating.volume", 0.5D),
                    this.plugin.getConfigManager().sounds().getDouble("sounds.countdown.activating.pitch", 0.0D)
                );

                remaining[0]--;
                return;
            }

            player.setLevel(0);
            player.setExp(0.0F);
            MessageUtil.send(player, this.plugin.getConfigManager().messages().getString("messages.chat.pvp-mode.activated", ""));
            SoundUtil.play(
                player,
                this.plugin.getConfigManager().sounds().getString("sounds.countdown.activated.sound", ""),
                this.plugin.getConfigManager().sounds().getDouble("sounds.countdown.activated.volume", 0.5D),
                this.plugin.getConfigManager().sounds().getDouble("sounds.countdown.activated.pitch", 1.0D)
            );

            state.setActivationPending(false);
            state.setPvpModeActive(true);
            state.setCountdownTask(null);

            if (player.getAllowFlight() && this.plugin.getConfigManager().config().getBoolean("pvp-mode.prevent-flight", true)) {
                player.setFlying(false);
                player.setAllowFlight(false);
            }

            this.plugin.getItemManager().equipArmor(player);
            this.plugin.getServer().getPluginManager().callEvent(new PlayerEnterPvPModeEvent(player));
            scheduledTask.cancel();
        }, 0L, 20L);

        state.setCountdownTask(task);
    }

    public void startDeactivation(UserState state, Player player) {
        if (!state.isPvpModeActive() || state.isDeactivationPending()) {
            return;
        }

        state.setDeactivationPending(true);
        int[] remaining = {Math.max(0, this.plugin.getConfigManager().config().getInt("pvp-mode.deactivate.countdown-duration", 5))};
        ScheduledTask task = SchedulerUtil.runEntityTimer(this.plugin, player, scheduledTask -> {
            if (!player.isOnline() || !this.plugin.getUserManager().isEnabledWorld(player.getWorld())) {
                scheduledTask.cancel();
                state.setCountdownTask(null);
                state.setDeactivationPending(false);
                return;
            }

            if (remaining[0] > 0) {
                MessageUtil.send(player, this.plugin.getConfigManager().messages()
                    .getString("messages.chat.pvp-mode.deactivating", "")
                    .replace("%seconds%", Integer.toString(remaining[0])));

                SoundUtil.play(
                    player,
                    this.plugin.getConfigManager().sounds().getString("sounds.countdown.deactivating.sound", ""),
                    this.plugin.getConfigManager().sounds().getDouble("sounds.countdown.deactivating.volume", 0.5D),
                    this.plugin.getConfigManager().sounds().getDouble("sounds.countdown.deactivating.pitch", 0.0D)
                );

                remaining[0]--;
                return;
            }

            player.setLevel(0);
            player.setExp(0.0F);
            if (player.getAttribute(Attribute.MAX_HEALTH) != null) {
                player.setHealth(player.getAttribute(Attribute.MAX_HEALTH).getValue());
            }

            MessageUtil.send(player, this.plugin.getConfigManager().messages().getString("messages.chat.pvp-mode.deactivated", ""));
            SoundUtil.play(
                player,
                this.plugin.getConfigManager().sounds().getString("sounds.countdown.deactivated.sound", ""),
                this.plugin.getConfigManager().sounds().getDouble("sounds.countdown.deactivated.volume", 0.5D),
                this.plugin.getConfigManager().sounds().getDouble("sounds.countdown.deactivated.pitch", 1.0D)
            );

            state.setDeactivationPending(false);
            state.setPvpModeActive(false);
            state.setCountdownTask(null);
            this.plugin.getItemManager().clearArmor(player);
            this.plugin.getServer().getPluginManager().callEvent(new PlayerExitPvPModeEvent(player));
            scheduledTask.cancel();
        }, 0L, 20L);

        state.setCountdownTask(task);
    }

    public void cancelPending(UserState state) {
        SchedulerUtil.cancel(state.getCountdownTask());
        state.setCountdownTask(null);
        state.setActivationPending(false);
        state.setDeactivationPending(false);
    }
}
