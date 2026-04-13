package me.allync.hubpvpsword;

import me.allync.hubpvpsword.api.HubPvPSwordAPI;
import me.allync.hubpvpsword.command.HubPvPSwordCommand;
import me.allync.hubpvpsword.config.ConfigManager;
import me.allync.hubpvpsword.item.ItemManager;
import me.allync.hubpvpsword.listener.BlockedCommandListener;
import me.allync.hubpvpsword.listener.DamageListener;
import me.allync.hubpvpsword.listener.DeathListener;
import me.allync.hubpvpsword.listener.DropListener;
import me.allync.hubpvpsword.listener.InteractListener;
import me.allync.hubpvpsword.listener.InventoryClickListener;
import me.allync.hubpvpsword.listener.ItemHeldListener;
import me.allync.hubpvpsword.listener.PlayerJoinListener;
import me.allync.hubpvpsword.listener.PlayerQuitListener;
import me.allync.hubpvpsword.listener.RespawnListener;
import me.allync.hubpvpsword.listener.SwapHandListener;
import me.allync.hubpvpsword.listener.ToggleFlightListener;
import me.allync.hubpvpsword.listener.WorldChangeListener;
import me.allync.hubpvpsword.magic.MagicSpellManager;
import me.allync.hubpvpsword.pvp.CountdownManager;
import me.allync.hubpvpsword.user.UserManager;
import me.allync.hubpvpsword.user.UserState;
import me.allync.hubpvpsword.util.SchedulerUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class HubPvPSword extends JavaPlugin {

    private ConfigManager configManager;
    private UserManager userManager;
    private ItemManager itemManager;
    private CountdownManager countdownManager;
    private MagicSpellManager magicSpellManager;

    @Override
    public void onEnable() {
        long start = System.currentTimeMillis();
        getLogger().info("Starting HubPvPSword...");

        this.configManager = new ConfigManager(this);
        this.itemManager = new ItemManager(this);
        this.countdownManager = new CountdownManager(this);
        this.magicSpellManager = new MagicSpellManager(this);
        this.userManager = new UserManager(this);
        new HubPvPSwordAPI(this);

        registerCommand();
        registerListeners();

        getLogger().info("HubPvPSword enabled in " + (System.currentTimeMillis() - start) + "ms.");
    }

    @Override
    public void onDisable() {
        shutdownUserStates();
    }

    public void reloadPluginState() {
        shutdownUserStates();
        this.configManager.reload();
        this.itemManager = new ItemManager(this);
        this.countdownManager = new CountdownManager(this);
        this.magicSpellManager = new MagicSpellManager(this);
        this.userManager = new UserManager(this);

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (this.userManager.isEnabledWorld(player.getWorld())) {
                this.userManager.ensureHealthDisplay(player);
            }
        }
    }

    public ConfigManager getConfigManager() {
        return this.configManager;
    }

    public UserManager getUserManager() {
        return this.userManager;
    }

    public ItemManager getItemManager() {
        return this.itemManager;
    }

    public CountdownManager getCountdownManager() {
        return this.countdownManager;
    }

    public MagicSpellManager getMagicSpellManager() {
        return this.magicSpellManager;
    }

    private void registerCommand() {
        PluginCommand command = getCommand("HubPvPSword");
        if (command == null) {
            getLogger().warning("Could not register HubPvPSword command from plugin.yml.");
            return;
        }

        HubPvPSwordCommand executor = new HubPvPSwordCommand(this);
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }

    private void registerListeners() {
        List<Listener> listeners = List.of(
            new DamageListener(this),
            new InventoryClickListener(this),
            new WorldChangeListener(this),
            new BlockedCommandListener(this),
            new DeathListener(this),
            new DropListener(this),
            new InteractListener(this),
            new ItemHeldListener(this),
            new PlayerJoinListener(this),
            new PlayerQuitListener(this),
            new RespawnListener(this),
            new SwapHandListener(this),
            new ToggleFlightListener(this)
        );

        for (Listener listener : listeners) {
            getServer().getPluginManager().registerEvents(listener, this);
        }
    }

    private void shutdownUserStates() {
        if (this.userManager == null) {
            return;
        }

        for (UserState state : this.userManager.getUsers().values()) {
            Player player = Bukkit.getPlayer(state.getUniqueId());
            SchedulerUtil.cancel(state.getCountdownTask());

            if (player != null && state.isPvpModeActive()) {
                this.itemManager.clearArmor(player);
                player.setExp(0.0F);
                player.setLevel(0);
            }
        }
    }
}
