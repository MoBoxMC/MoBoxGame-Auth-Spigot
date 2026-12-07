package org.moboxmc.MoBoxGame.AuthSpigot.Config;

/**
 * 单个药水效果配置快照。
 */
public final class EffectDefinition {
    private final boolean enabled;
    private final int amplifier;
    private final long durationSeconds;
    private final int durationTicks;

    public EffectDefinition(boolean enabled, int amplifier, long durationSeconds) {
        this.enabled = enabled;
        this.amplifier = amplifier;
        this.durationSeconds = durationSeconds;
        long ticks = durationSeconds > Integer.MAX_VALUE / 20L
                ? Integer.MAX_VALUE
                : durationSeconds * 20L;
        this.durationTicks = (int) Math.min(Integer.MAX_VALUE,ticks);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getAmplifier() {
        return amplifier;
    }

    public int getLevel() {
        return amplifier + 1;
    }

    public long getDurationSeconds() {
        return durationSeconds;
    }

    public int getDurationTicks() {
        return durationTicks;
    }
}
