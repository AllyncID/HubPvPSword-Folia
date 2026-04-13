package me.allync.hubpvpsword.util;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.allync.hubpvpsword.HubPvPSword;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;

import java.util.function.Consumer;

public final class SchedulerUtil {

    private SchedulerUtil() {
    }

    public static ScheduledTask runEntity(HubPvPSword plugin, Entity entity, Runnable runnable) {
        return entity.getScheduler().run(plugin, task -> runnable.run(), null);
    }

    public static ScheduledTask runEntityLater(HubPvPSword plugin, Entity entity, Runnable runnable, long delayTicks) {
        if (delayTicks <= 0L) {
            return runEntity(plugin, entity, runnable);
        }
        return entity.getScheduler().runDelayed(plugin, task -> runnable.run(), null, delayTicks);
    }

    public static ScheduledTask runEntityTimer(
        HubPvPSword plugin,
        Entity entity,
        Consumer<ScheduledTask> runnable,
        long delayTicks,
        long periodTicks
    ) {
        long safeDelayTicks = Math.max(1L, delayTicks);
        long safePeriodTicks = Math.max(1L, periodTicks);
        return entity.getScheduler().runAtFixedRate(plugin, runnable, null, safeDelayTicks, safePeriodTicks);
    }

    public static ScheduledTask runRegion(HubPvPSword plugin, Location location, Consumer<ScheduledTask> runnable) {
        return Bukkit.getRegionScheduler().run(plugin, location, runnable);
    }

    public static ScheduledTask runRegionLater(
        HubPvPSword plugin,
        Location location,
        Consumer<ScheduledTask> runnable,
        long delayTicks
    ) {
        if (delayTicks <= 0L) {
            return runRegion(plugin, location, runnable);
        }
        return Bukkit.getRegionScheduler().runDelayed(plugin, location, runnable, delayTicks);
    }

    public static void runGlobal(HubPvPSword plugin, Runnable runnable) {
        Bukkit.getGlobalRegionScheduler().run(plugin, task -> runnable.run());
    }

    public static void runAsync(HubPvPSword plugin, Runnable runnable) {
        Bukkit.getAsyncScheduler().runNow(plugin, task -> runnable.run());
    }

    public static void cancel(ScheduledTask task) {
        if (task != null && !task.isCancelled()) {
            task.cancel();
        }
    }
}
