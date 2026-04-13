package me.allync.hubpvpsword.listener;

import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.user.UserState;
import me.allync.hubpvpsword.util.MessageUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.List;

public final class BlockedCommandListener implements Listener {

    private final HubPvPSword plugin;

    public BlockedCommandListener(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        UserState state = this.plugin.getUserManager().getUser(player);
        if (state == null || !state.isPvpModeActive()) {
            return;
        }

        String[] parts = event.getMessage().split(" ");
        if (parts.length == 0) {
            return;
        }

        String command = parts[0].replace("/", "");
        List<String> blockedCommands = this.plugin.getConfigManager().config().getStringList("pvp-mode.blocked-commands");
        if (!blockedCommands.contains(command)) {
            return;
        }

        MessageUtil.send(player, this.plugin.getConfigManager().messages().getString("messages.chat.blocked-command", ""));
        event.setCancelled(true);
    }
}
