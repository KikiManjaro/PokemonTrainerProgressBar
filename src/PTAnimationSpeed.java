/**
 * Speed presets for the indeterminate (bicycle) animation.
 *
 * <p>Each preset is described by two pure integers so the timing stays testable without
 * Swing or IntelliJ: {@code tickDivisor} skips paint ticks (2 means the offset only moves
 * on every second tick) and {@code stepPerTick} is the number of pixels added to the
 * offset on an active tick. NORMAL (1, 1) reproduces the historical behaviour of the bar.
 */
public enum PTAnimationSpeed {

    SLOW("Slow", 2, 1),
    NORMAL("Normal", 1, 1),
    FAST("Fast", 1, 2);

    private final String displayName;
    private final int tickDivisor;
    private final int stepPerTick;

    PTAnimationSpeed(String displayName, int tickDivisor, int stepPerTick) {
        this.displayName = displayName;
        this.tickDivisor = tickDivisor;
        this.stepPerTick = stepPerTick;
    }

    public String getDisplayName() {
        return displayName;
    }

    int tickDivisor() {
        return tickDivisor;
    }

    int stepPerTick() {
        return stepPerTick;
    }

    /**
     * Resolves a persisted name, falling back to NORMAL for null, unknown or legacy
     * values so a hand-edited settings file can never break the progress bar.
     */
    public static PTAnimationSpeed fromName(String name) {
        if (name != null) {
            for (PTAnimationSpeed speed : values()) {
                if (speed.name().equals(name)) {
                    return speed;
                }
            }
        }
        return NORMAL;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
