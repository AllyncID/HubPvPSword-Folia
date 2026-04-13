package me.allync.hubpvpsword.command;

import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.item.ConfiguredItem;
import me.allync.hubpvpsword.user.UserState;
import me.allync.hubpvpsword.util.MessageUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class HubPvPSwordCommand implements CommandExecutor, TabCompleter {

    private final HubPvPSword plugin;

    public HubPvPSwordCommand(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("hubpvpsword.command")) {
            MessageUtil.send(sender, this.plugin.getConfigManager().messages().getString("messages.chat.not-permission", ""));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();
        if (subCommand.equals("get")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(ChatColor.RED + "Only players can use this subcommand.");
                return true;
            }

            if (!this.plugin.getUserManager().isEnabledWorld(player.getWorld())) {
                sender.sendMessage(ChatColor.RED + "You are not in an enabled world.");
                return true;
            }

            ConfiguredItem sword = this.plugin.getItemManager().getSword();
            this.plugin.getItemManager().giveSword(player);
            MessageUtil.send(sender, this.plugin.getConfigManager().messages()
                .getString("messages.chat.equipped", "")
                .replace("%sword%", sword.getDisplayName()));

            if (player.getInventory().getHeldItemSlot() == sword.getSlot()) {
                UserState state = this.plugin.getUserManager().getUser(player);
                if (state != null) {
                    this.plugin.getCountdownManager().requestActivationCheck(state, player);
                }
            }
            return true;
        }

        if (subCommand.equals("reload")) {
            long start = System.currentTimeMillis();
            sender.sendMessage(ChatColor.YELLOW + "Reloading " + this.plugin.getName() + "...");
            this.plugin.reloadPluginState();
            sender.sendMessage(ChatColor.GREEN + this.plugin.getName() + " reloaded in " + (System.currentTimeMillis() - start) + "ms.");
            return true;
        }

        sendHelp(sender);
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(
        @NotNull CommandSender sender,
        @NotNull Command command,
        @NotNull String alias,
        @NotNull String[] args
    ) {
        if (!sender.hasPermission("hubpvpsword.command")) {
            return List.of();
        }

        if (args.length == 1) {
            return List.of("get", "reload").stream()
                .filter(entry -> entry.startsWith(args[0].toLowerCase()))
                .toList();
        }

        return List.of();
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.AQUA + this.plugin.getDescription().getName() + " commands:");
        sender.sendMessage(ChatColor.YELLOW + "/hubpvpsword get");
        sender.sendMessage(ChatColor.YELLOW + "/hubpvpsword reload");
    }
}
