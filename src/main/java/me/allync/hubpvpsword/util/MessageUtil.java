package me.allync.hubpvpsword.util;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public final class MessageUtil {

    private MessageUtil() {
    }

    public static String colorize(String input) {
        if (input == null) {
            return "";
        }
        return ChatColor.translateAlternateColorCodes('&', input);
    }

    public static void send(CommandSender sender, String input) {
        if (sender == null) {
            return;
        }

        String message = colorize(input);
        if (message.isBlank() || message.equalsIgnoreCase("disabled")) {
            return;
        }

        sender.sendMessage(message);
    }
}
