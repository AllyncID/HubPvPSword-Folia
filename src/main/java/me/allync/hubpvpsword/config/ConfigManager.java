package me.allync.hubpvpsword.config;

import me.allync.hubpvpsword.HubPvPSword;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.List;

public final class ConfigManager {

    private static final List<String> RESOURCE_FILES = List.of(
        "config.yml",
        "items.yml",
        "messages.yml",
        "sounds.yml",
        "sounds-legacy.yml",
        "sounds-super-legacy.yml"
    );

    private final HubPvPSword plugin;

    private YamlConfiguration config;
    private YamlConfiguration items;
    private YamlConfiguration messages;
    private YamlConfiguration sounds;
    private YamlConfiguration soundsLegacy;
    private YamlConfiguration soundsSuperLegacy;

    public ConfigManager(HubPvPSword plugin) {
        this.plugin = plugin;
        saveDefaults();
        reload();
    }

    public void reload() {
        this.config = load("config.yml");
        this.items = load("items.yml");
        this.messages = load("messages.yml");
        this.sounds = load("sounds.yml");
        this.soundsLegacy = load("sounds-legacy.yml");
        this.soundsSuperLegacy = load("sounds-super-legacy.yml");
    }

    public YamlConfiguration config() {
        return this.config;
    }

    public YamlConfiguration items() {
        return this.items;
    }

    public YamlConfiguration messages() {
        return this.messages;
    }

    public YamlConfiguration sounds() {
        return this.sounds;
    }

    public YamlConfiguration soundsLegacy() {
        return this.soundsLegacy;
    }

    public YamlConfiguration soundsSuperLegacy() {
        return this.soundsSuperLegacy;
    }

    private void saveDefaults() {
        for (String resourceFile : RESOURCE_FILES) {
            File file = new File(this.plugin.getDataFolder(), resourceFile);
            if (!file.exists()) {
                this.plugin.saveResource(resourceFile, false);
            }
        }
    }

    private YamlConfiguration load(String fileName) {
        return YamlConfiguration.loadConfiguration(new File(this.plugin.getDataFolder(), fileName));
    }
}
