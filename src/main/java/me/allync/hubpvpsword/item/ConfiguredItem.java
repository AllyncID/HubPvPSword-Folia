package me.allync.hubpvpsword.item;

import me.allync.hubpvpsword.util.MessageUtil;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public final class ConfiguredItem {

    private final Material material;
    private final int amount;
    private final int slot;
    private final String displayName;
    private final List<String> lore;
    private final String enchantmentName;
    private final int enchantmentLevel;
    private final int customModelData;
    private final boolean hideAttributes;
    private final ItemStack prototype;

    public ConfiguredItem(ConfigurationSection section) {
        this.material = Material.matchMaterial(section.getString("material", "AIR"));
        this.amount = Math.max(1, section.getInt("amount", 1));
        this.slot = Math.max(0, section.getInt("slot", 0));
        this.displayName = section.getString("displayname", "");
        this.lore = section.getStringList("lore");
        this.enchantmentName = section.getString("enchantment", "");
        this.enchantmentLevel = section.getInt("enchantment-level", -1);
        this.customModelData = section.getInt("custom-model-data", -1);
        this.hideAttributes = section.getBoolean("hide-attributes", false);
        this.prototype = buildPrototype();
    }

    public int getSlot() {
        return this.slot;
    }

    public String getDisplayName() {
        return MessageUtil.colorize(this.displayName);
    }

    public ItemStack createItemStack() {
        return this.prototype.clone();
    }

    public boolean matches(ItemStack itemStack) {
        return itemStack != null && this.prototype.isSimilar(itemStack);
    }

    private ItemStack buildPrototype() {
        Material resolvedMaterial = this.material == null ? Material.AIR : this.material;
        ItemStack itemStack = new ItemStack(resolvedMaterial, this.amount);
        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return itemStack;
        }

        if (!this.displayName.isBlank()) {
            itemMeta.setDisplayName(MessageUtil.colorize(this.displayName));
        }

        if (!this.lore.isEmpty()) {
            List<String> coloredLore = new ArrayList<>(this.lore.size());
            for (String line : this.lore) {
                coloredLore.add(MessageUtil.colorize(line));
            }
            itemMeta.setLore(coloredLore);
        }

        if (this.hideAttributes) {
            itemMeta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE);
        }

        if (this.customModelData != -1) {
            itemMeta.setCustomModelData(this.customModelData);
        }

        itemStack.setItemMeta(itemMeta);

        if (!this.enchantmentName.isBlank() && this.enchantmentLevel != -1) {
            Enchantment enchantment = Enchantment.getByName(this.enchantmentName);
            if (enchantment != null) {
                itemStack.addUnsafeEnchantment(enchantment, this.enchantmentLevel);
            }
        }

        return itemStack;
    }
}
