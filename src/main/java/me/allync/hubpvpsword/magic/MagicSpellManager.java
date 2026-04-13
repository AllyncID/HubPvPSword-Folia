package me.allync.hubpvpsword.magic;

import me.allync.hubpvpsword.HubPvPSword;
import me.allync.hubpvpsword.user.UserState;
import me.allync.hubpvpsword.util.SchedulerUtil;
import me.allync.hubpvpsword.util.SoundUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.Collection;
import java.util.UUID;

public final class MagicSpellManager {

    private final HubPvPSword plugin;

    public MagicSpellManager(HubPvPSword plugin) {
        this.plugin = plugin;
    }

    public boolean isEnabled() {
        return this.plugin.getConfigManager().config().getBoolean("settings.sword.magic-spell.enable", true);
    }

    public boolean shouldCheckPermission() {
        return this.plugin.getConfigManager().config().getBoolean("settings.sword.magic-spell.use-permission", false);
    }

    public void cast(Player shooter) {
        if (shooter.getExp() > 0.0F) {
            return;
        }

        SoundUtil.play(
            shooter,
            this.plugin.getConfigManager().sounds().getString("sounds.magic-spell.shoot.sound", ""),
            this.plugin.getConfigManager().sounds().getDouble("sounds.magic-spell.shoot.volume", 0.5D),
            this.plugin.getConfigManager().sounds().getDouble("sounds.magic-spell.shoot.pitch", 1.0D)
        );

        startCooldown(shooter);

        Location start = shooter.getLocation().clone().subtract(0.0D, 0.5D, 0.0D);
        Vector direction = shooter.getLocation().getDirection().normalize();
        new MagicProjectile(shooter.getUniqueId(), start, direction).schedule(0L);
    }

    private void startCooldown(Player player) {
        long totalTicks = Math.max(1L, this.plugin.getConfigManager().config().getLong("settings.sword.magic-spell.recharge-seconds", 5L) * 20L);
        float decrement = 1.0F / totalTicks;
        player.setExp(1.0F);

        SchedulerUtil.runEntityTimer(this.plugin, player, task -> {
            if (!player.isOnline()) {
                task.cancel();
                return;
            }

            float newExp = Math.max(0.0F, player.getExp() - decrement);
            player.setExp(newExp);
            if (newExp > 0.0F) {
                return;
            }

            SoundUtil.play(
                player,
                this.plugin.getConfigManager().sounds().getString("sounds.magic-spell.recharged.sound", ""),
                this.plugin.getConfigManager().sounds().getDouble("sounds.magic-spell.recharged.volume", 0.5D),
                this.plugin.getConfigManager().sounds().getDouble("sounds.magic-spell.recharged.pitch", 2.0D)
            );
            task.cancel();
        }, 0L, 1L);
    }

    private final class MagicProjectile {

        private final UUID shooterId;
        private Location location;
        private final Vector direction;
        private double distanceTravelled;

        private MagicProjectile(UUID shooterId, Location location, Vector direction) {
            this.shooterId = shooterId;
            this.location = location;
            this.direction = direction.clone();
        }

        private void schedule(long delayTicks) {
            Location scheduledLocation = this.location.clone();
            SchedulerUtil.runRegionLater(MagicSpellManager.this.plugin, scheduledLocation, task -> tick(), delayTicks);
        }

        private void tick() {
            Player shooter = MagicSpellManager.this.plugin.getServer().getPlayer(this.shooterId);
            if (shooter == null || !shooter.isOnline()) {
                return;
            }

            this.location.getWorld().spawnParticle(Particle.WITCH, this.location, 20, 0.0D, 0.0D, 0.0D, 0.0D);
            this.location.getWorld().spawnParticle(Particle.SMOKE, this.location, 2, 0.1D, 0.1D, 0.1D, 0.0D);

            this.location.add(this.direction.clone().multiply(0.5D));
            this.distanceTravelled += 0.5D;

            if (this.distanceTravelled >= 15.0D) {
                this.location.getWorld().spawnParticle(Particle.LAVA, this.location, 15, 0.0D, 0.0D, 0.0D, 0.0D);
                return;
            }

            if (!MagicSpellManager.this.plugin.getConfigManager().config().getBoolean("settings.sword.magic-spell.go-through-blocks", false)
                && !this.location.getBlock().isPassable()
                && this.location.getBlock().getType() != Material.AIR) {
                this.location.getWorld().spawnParticle(
                    Particle.BLOCK,
                    this.location,
                    20,
                    0.25D,
                    0.25D,
                    0.25D,
                    this.location.getBlock().getBlockData()
                );

                SchedulerUtil.runEntity(MagicSpellManager.this.plugin, shooter, () -> SoundUtil.play(
                    shooter,
                    MagicSpellManager.this.plugin.getConfigManager().sounds().getString("sounds.magic-spell.hit-block.sound", ""),
                    MagicSpellManager.this.plugin.getConfigManager().sounds().getDouble("sounds.magic-spell.hit-block.volume", 0.5D),
                    MagicSpellManager.this.plugin.getConfigManager().sounds().getDouble("sounds.magic-spell.hit-block.pitch", 1.0D)
                ));
                return;
            }

            Collection<Player> nearbyPlayers = this.location.getWorld().getNearbyPlayers(
                this.location,
                0.9D,
                player -> !player.getUniqueId().equals(this.shooterId)
            );

            for (Player target : nearbyPlayers) {
                UserState state = MagicSpellManager.this.plugin.getUserManager().getUser(target);
                if (state == null || !state.isPvpModeActive()) {
                    continue;
                }

                Location hitLocation = this.location.clone();
                SchedulerUtil.runEntity(MagicSpellManager.this.plugin, target, () -> handleHit(shooter, target, hitLocation));
                return;
            }

            schedule(1L);
        }

        private void handleHit(Player shooter, Player target, Location hitLocation) {
            UserState state = MagicSpellManager.this.plugin.getUserManager().getUser(target);
            if (state == null || !state.isPvpModeActive()) {
                return;
            }

            double damage = MagicSpellManager.this.plugin.getConfigManager().config().getDouble("settings.sword.magic-spell.damage", 6.0D);
            double newHealth = target.getHealth() - damage;

            if (newHealth < 1.0D) {
                target.getWorld().spawnParticle(Particle.CRIT, target.getLocation().clone().add(0.0D, 1.5D, 0.0D), 25, 0.5D, 0.5D, 0.5D, 0.0D);
                SoundUtil.play(
                    target,
                    hitLocation,
                    MagicSpellManager.this.plugin.getConfigManager().sounds().getString("sounds.magic-spell.player-protected-hit.sound", ""),
                    MagicSpellManager.this.plugin.getConfigManager().sounds().getDouble("sounds.magic-spell.player-protected-hit.volume", 0.5D),
                    MagicSpellManager.this.plugin.getConfigManager().sounds().getDouble("sounds.magic-spell.player-protected-hit.pitch", 1.0D)
                );
                return;
            }

            target.setHealth(Math.min(newHealth, target.getAttribute(Attribute.MAX_HEALTH).getValue()));
            target.setVelocity(new Vector(0.0D, 0.3D, 0.0D));
            target.playHurtAnimation(0.0F);

            SoundUtil.play(
                target,
                hitLocation,
                MagicSpellManager.this.plugin.getConfigManager().sounds().getString("sounds.magic-spell.hit-player.sound", ""),
                MagicSpellManager.this.plugin.getConfigManager().sounds().getDouble("sounds.magic-spell.hit-player.volume", 0.5D),
                MagicSpellManager.this.plugin.getConfigManager().sounds().getDouble("sounds.magic-spell.hit-player.pitch", 1.0D)
            );

            SchedulerUtil.runEntity(MagicSpellManager.this.plugin, shooter, () -> SoundUtil.play(
                shooter,
                MagicSpellManager.this.plugin.getConfigManager().sounds().getString("sounds.magic-spell.attacker-hit.sound", ""),
                MagicSpellManager.this.plugin.getConfigManager().sounds().getDouble("sounds.magic-spell.attacker-hit.volume", 0.5D),
                MagicSpellManager.this.plugin.getConfigManager().sounds().getDouble("sounds.magic-spell.attacker-hit.pitch", 1.0D)
            ));

            if (MagicSpellManager.this.plugin.getConfigManager().config().getBoolean("settings.sword.magic-spell.particle-on-hit", true)) {
                target.getWorld().spawnParticle(Particle.EXPLOSION, hitLocation.clone().add(0.0D, 1.0D, 0.0D), 4, 0.0D, 0.0D, 0.0D, 0.0D);
                target.getWorld().spawnParticle(Particle.FLAME, hitLocation.clone().add(0.0D, 1.0D, 0.0D), 30, 0.1D, 0.1D, 0.1D, 0.0D);
                target.getWorld().spawnParticle(Particle.LARGE_SMOKE, hitLocation.clone().add(0.0D, 1.0D, 0.0D), 8, 0.1D, 0.1D, 0.1D, 0.0D);
            }
        }
    }
}
