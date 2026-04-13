package me.allync.hubpvpsword.item;

import me.allync.hubpvpsword.HubPvPSword;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.List;

public final class ItemManager {

    private final HubPvPSword plugin;

    private final ConfiguredItem sword;
    private final ConfiguredItem helmet;
    private final ConfiguredItem chestplate;
    private final ConfiguredItem leggings;
    private final ConfiguredItem boots;
    private final List<ConfiguredItem> managedItems;

    public ItemManager(HubPvPSword plugin) {
        this.plugin = plugin;
        this.sword = new ConfiguredItem(this.plugin.getConfigManager().items().getConfigurationSection("items.sword"));
        this.helmet = new ConfiguredItem(this.plugin.getConfigManager().items().getConfigurationSection("items.helmet"));
        this.chestplate = new ConfiguredItem(this.plugin.getConfigManager().items().getConfigurationSection("items.chestplate"));
        this.leggings = new ConfiguredItem(this.plugin.getConfigManager().items().getConfigurationSection("items.leggings"));
        this.boots = new ConfiguredItem(this.plugin.getConfigManager().items().getConfigurationSection("items.boots"));
        this.managedItems = List.of(this.sword, this.helmet, this.chestplate, this.leggings, this.boots);
    }

    public ConfiguredItem getSword() {
        return this.sword;
    }

    public List<ConfiguredItem> getManagedItems() {
        return this.managedItems;
    }

    public void giveSword(Player player) {
        player.getInventory().setItem(this.sword.getSlot(), this.sword.createItemStack());
    }

    public void equipArmor(Player player) {
        if (!this.plugin.getConfigManager().config().getBoolean("settings.sword.give-armor", true)) {
            return;
        }

        PlayerInventory inventory = player.getInventory();

        if (this.helmet.createItemStack().getType() != Material.AIR) {
            inventory.setHelmet(this.helmet.createItemStack());
        }
        if (this.chestplate.createItemStack().getType() != Material.AIR) {
            inventory.setChestplate(this.chestplate.createItemStack());
        }
        if (this.leggings.createItemStack().getType() != Material.AIR) {
            inventory.setLeggings(this.leggings.createItemStack());
        }
        if (this.boots.createItemStack().getType() != Material.AIR) {
            inventory.setBoots(this.boots.createItemStack());
        }

        player.updateInventory();
    }

    public void clearArmor(Player player) {
        if (!this.plugin.getConfigManager().config().getBoolean("settings.sword.give-armor", true)) {
            return;
        }

        player.getInventory().setArmorContents(null);
        player.updateInventory();
    }

    public boolean isManagedItem(ItemStack itemStack) {
        return this.managedItems.stream().anyMatch(configuredItem -> configuredItem.matches(itemStack));
    }
}
