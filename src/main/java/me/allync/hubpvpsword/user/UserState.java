package me.allync.hubpvpsword.user;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

import java.util.UUID;

public final class UserState {

    private final UUID uniqueId;

    private boolean pvpModeActive;
    private boolean activationPending;
    private boolean deactivationPending;
    private long lastRespawnAt;
    private ScheduledTask countdownTask;

    public UserState(UUID uniqueId) {
        this.uniqueId = uniqueId;
    }

    public UUID getUniqueId() {
        return this.uniqueId;
    }

    public boolean isPvpModeActive() {
        return this.pvpModeActive;
    }

    public void setPvpModeActive(boolean pvpModeActive) {
        this.pvpModeActive = pvpModeActive;
    }

    public boolean isActivationPending() {
        return this.activationPending;
    }

    public void setActivationPending(boolean activationPending) {
        this.activationPending = activationPending;
    }

    public boolean isDeactivationPending() {
        return this.deactivationPending;
    }

    public void setDeactivationPending(boolean deactivationPending) {
        this.deactivationPending = deactivationPending;
    }

    public long getLastRespawnAt() {
        return this.lastRespawnAt;
    }

    public void setLastRespawnAt(long lastRespawnAt) {
        this.lastRespawnAt = lastRespawnAt;
    }

    public ScheduledTask getCountdownTask() {
        return this.countdownTask;
    }

    public void setCountdownTask(ScheduledTask countdownTask) {
        this.countdownTask = countdownTask;
    }
}
