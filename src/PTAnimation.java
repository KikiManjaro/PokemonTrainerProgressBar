/**
 * Pure layout and motion math for the progress bar.
 *
 * <p>This class deliberately has no IntelliJ or Swing imports: the plugin is built as a
 * plain IntelliJ module without Gradle, so this file can be compiled and exercised with
 * {@code javac} / {@code java} alone (see {@code test/PTAnimationTest.java}).
 *
 * <p>Icon geometry: logical sprites are 16x16 and the bar is 20 logical pixels high. A
 * percentage between 50 and 150 scales the sprite around its current anchor. Shifts are
 * expressed in the same pixels the caller passes in (already HiDPI-scaled), so the caller
 * multiplies the logical sizes by the IDE scale before calling these helpers.
 */
public final class PTAnimation {

    /** Smallest accepted icon size, in percent of the original sprite. */
    public static final int MIN_ICON_PERCENT = 50;
    /** Largest accepted icon size, in percent of the original sprite. */
    public static final int MAX_ICON_PERCENT = 150;
    /** Value used when the setting is missing or out of range. */
    public static final int DEFAULT_ICON_PERCENT = 100;

    private PTAnimation() {
    }

    /** Clamps a percentage to the supported 50..150 range. */
    public static int clampIconPercent(int percent) {
        return Math.max(MIN_ICON_PERCENT, Math.min(MAX_ICON_PERCENT, percent));
    }

    /** Drawing factor for a percentage: 50 gives 0.5f, 100 gives 1f, 150 gives 1.5f. */
    public static float scaleFactor(int percent) {
        return clampIconPercent(percent) / 100f;
    }

    /**
     * Size in pixels of an icon after scaling, rounded to the nearest pixel and never
     * smaller than 1 so a shrunken sprite stays visible.
     */
    public static int scaledSize(int baseSizePx, int percent) {
        int scaled = Math.round(baseSizePx * scaleFactor(percent));
        return Math.max(1, scaled);
    }

    /**
     * Offset correction that keeps a scaled icon centered on the slot occupied by the
     * unscaled sprite (the slot is defined by the original top-left corner).
     */
    public static int centerShift(int baseSizePx, int percent) {
        return -(scaledSize(baseSizePx, percent) - baseSizePx) / 2;
    }

    /**
     * Offset correction that keeps the right or bottom edge of a scaled icon on the same
     * position as the unscaled sprite. Used for the determinate icons, which are anchored
     * to the end of the filled area.
     */
    public static int endShift(int baseSizePx, int percent) {
        return -(scaledSize(baseSizePx, percent) - baseSizePx);
    }

    /**
     * Top coordinate that vertically centers the scaled icon inside a bar of the given
     * height. Both arguments are in the same (already HiDPI-scaled) pixel unit.
     */
    public static int centeredTop(int barHeightPx, int iconBasePx, int percent) {
        return (barHeightPx - scaledSize(iconBasePx, percent)) / 2;
    }

    /**
     * Bar height needed to show the scaled icon with a margin of at least
     * {@code marginPx} above and below it. The bar never shrinks below its original
     * height, so a 50 percent icon leaves the bar layout untouched.
     */
    public static int barHeight(int baseBarHeightPx, int iconBasePx, int marginPx, int percent) {
        int needed = scaledSize(iconBasePx, percent) + marginPx;
        return Math.max(baseBarHeightPx, needed);
    }

    /**
     * Pixels to add to the indeterminate offset on the given paint tick. Returns 0 when
     * the tick is skipped by the speed preset (SLOW moves on every second tick only).
     */
    public static int advance(int tick, PTAnimationSpeed speed) {
        PTAnimationSpeed resolved = speed == null ? PTAnimationSpeed.NORMAL : speed;
        int divisor = resolved.tickDivisor();
        if (divisor > 1 && Math.floorMod(tick, divisor) != 0) {
            return 0;
        }
        return resolved.stepPerTick();
    }

    /**
     * Advances the moving icon, clamped to the [min, max] travel range. The long
     * intermediate prevents overflow if a caller ever passes extreme values or a fast
     * preset with a large step. When max is below min (very narrow bar) the range
     * collapses to min.
     */
    public static int nextOffset2(int offset2, int velocity, int advance, int min, int max) {
        int upper = Math.max(min, max);
        long candidate = (long) offset2 + (long) velocity * (long) advance;
        if (candidate <= min) {
            return min;
        }
        if (candidate >= upper) {
            return upper;
        }
        return (int) candidate;
    }

    /**
     * Direction of the moving icon for the next tick: +1 at the left bound, -1 at the
     * right bound, unchanged in between. A zero velocity is treated as moving right.
     */
    public static int nextVelocity(int offset2, int velocity, int min, int max) {
        int upper = Math.max(min, max);
        if (offset2 <= min) {
            return 1;
        }
        if (offset2 >= upper) {
            return -1;
        }
        return velocity < 0 ? -1 : 1;
    }
}
