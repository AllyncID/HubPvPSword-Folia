package me.allync.hubpvpsword.user;

import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.util.SchedulerUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Scoreboard;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class UserManager {

    private static final String HEALTH_OBJECTIVE = "hubpvpsword_health";

    private final HubPvPSword plugin;
    private final Map<UUID, UserState> users = new ConcurrentHashMap<>();

    public UserManager(HubPvPSword plugin) {
        this.plugin = plugin;
        initializeOnlinePlayers(Bukkit.getOnlinePlayers());
    }

    public void initializeOnlinePlayers(Collection<? extends Player> players) {
        for (Player player : players) {
            createUser(player);
            if (!isEnabledWorld(player.getWorld())) {
                continue;
            }

            ensureHealthDisplay(player);
        }
    }

    public UserState createUser(Player player) {
        UserState state = new UserState(player.getUniqueId());
        this.users.put(player.getUniqueId(), state);
        return state;
    }

    public UserState getUser(Player player) {
        return this.users.get(player.getUniqueId());
    }

    public Map<UUID, UserState> getUsers() {
        return this.users;
    }

    public void removeUser(Player player) {
        this.users.remove(player.getUniqueId());
    }

    public boolean isEnabledWorld(World world) {
        List<String> enabledWorlds = this.plugin.getConfigManager().config().getStringList("enabled-worlds");
        return enabledWorlds.contains(world.getName());
    }

    public void ensureHealthDisplay(Player player) {
        if (!this.plugin.getConfigManager().config().getBoolean("settings.show-hearts", false)) {
            return;
        }

        Scoreboard scoreboard = player.getScoreboard();
        Objective objective = scoreboard.getObjective(HEALTH_OBJECTIVE);
        if (objective == null) {
            objective = scoreboard.registerNewObjective(
                HEALTH_OBJECTIVE,
                Criteria.HEALTH,
                ChatColor.RED + "❤",
                RenderType.HEARTS
            );
        }

        objective.setDisplaySlot(DisplaySlot.BELOW_NAME);
    }

    public void refreshHealthDisplayLater(Player player) {
        if (!this.plugin.getConfigManager().config().getBoolean("settings.show-hearts", false)) {
            return;
        }

        SchedulerUtil.runEntityLater(this.plugin, player, () -> ensureHealthDisplay(player), 1L);
    }
}
