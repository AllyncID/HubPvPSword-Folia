package me.allync.hubpvpsword.util;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public final class SoundUtil {

    private SoundUtil() {
    }

    public static void play(Player player, String soundName, double volume, double pitch) {
        if (player == null || soundName == null || soundName.isBlank()) {
            return;
        }

        try {
            player.playSound(player.getLocation(), Sound.valueOf(soundName), (float) volume, (float) pitch);
        } catch (IllegalArgumentException ignored) {
        }
    }

    public static void play(Player player, Location location, String soundName, double volume, double pitch) {
        if (player == null || location == null || soundName == null || soundName.isBlank()) {
            return;
        }

        try {
            player.playSound(location, Sound.valueOf(soundName), (float) volume, (float) pitch);
        } catch (IllegalArgumentException ignored) {
        }
    }
}
