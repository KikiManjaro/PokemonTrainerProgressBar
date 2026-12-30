/**
 * Dependency-free test runner for the pure logic. Run with:
 *
 * <pre>
 *   javac -d out-test src/PTAnimation.java src/PTAnimationSpeed.java test/PTAnimationTest.java
 *   java -cp out-test PTAnimationTest
 * </pre>
 *
 * Exits with status 1 on the first failed assertion so CI can gate on it.
 */
public final class PTAnimationTest {

    private static int passed = 0;

    private PTAnimationTest() {
    }

    public static void main(String[] args) {
        clampIconPercent();
        scaleFactor();
        scaledSize();
        centerShift();
        endShift();
        centeredTop();
        barHeight();
        advance();
        nextOffset2();
        nextVelocity();
        speedLookup();
        travelStaysInBounds();
        System.out.println("PTAnimationTest: " + passed + " assertions passed");
    }

    private static void check(boolean condition, String label) {
        if (!condition) {
            System.exit(fail(label));
        }
        passed++;
    }

    private static void checkEquals(long expected, long actual, String label) {
        if (expected != actual) {
            System.err.println("FAILED " + label + ": expected " + expected + " but was " + actual);
            System.exit(1);
        }
        passed++;
    }

    private static void checkEquals(String expected, String actual, String label) {
        if (!expected.equals(actual)) {
            System.err.println("FAILED " + label + ": expected " + expected + " but was " + actual);
            System.exit(1);
        }
        passed++;
    }

    private static void checkFloat(float expected, float actual, String label) {
        if (Math.abs(expected - actual) > 0.0001f) {
            System.err.println("FAILED " + label + ": expected " + expected + " but was " + actual);
            System.exit(1);
        }
        passed++;
    }

    private static int fail(String label) {
        System.err.println("FAILED " + label);
        return 1;
    }

    private static void clampIconPercent() {
        checkEquals(50, PTAnimation.clampIconPercent(0), "clamp 0");
        checkEquals(50, PTAnimation.clampIconPercent(49), "clamp 49");
        checkEquals(50, PTAnimation.clampIconPercent(50), "clamp 50");
        checkEquals(100, PTAnimation.clampIconPercent(100), "clamp 100");
        checkEquals(150, PTAnimation.clampIconPercent(150), "clamp 150");
        checkEquals(150, PTAnimation.clampIconPercent(151), "clamp 151");
        checkEquals(50, PTAnimation.clampIconPercent(Integer.MIN_VALUE), "clamp MIN");
        checkEquals(150, PTAnimation.clampIconPercent(Integer.MAX_VALUE), "clamp MAX");
    }

    private static void scaleFactor() {
        checkFloat(0.5f, PTAnimation.scaleFactor(50), "factor 50");
        checkFloat(1.0f, PTAnimation.scaleFactor(100), "factor 100");
        checkFloat(1.5f, PTAnimation.scaleFactor(150), "factor 150");
        checkFloat(0.5f, PTAnimation.scaleFactor(10), "factor below range");
        checkFloat(1.5f, PTAnimation.scaleFactor(900), "factor above range");
    }

    private static void scaledSize() {
        checkEquals(16, PTAnimation.scaledSize(16, 100), "scaled 16 at 100");
        checkEquals(8, PTAnimation.scaledSize(16, 50), "scaled 16 at 50");
        checkEquals(24, PTAnimation.scaledSize(16, 150), "scaled 16 at 150");
        checkEquals(18, PTAnimation.scaledSize(16, 110), "scaled 16 at 110 rounds up");
        checkEquals(14, PTAnimation.scaledSize(16, 90), "scaled 16 at 90 rounds down");
        checkEquals(17, PTAnimation.scaledSize(16, 105), "scaled 16 at 105");
        checkEquals(1, PTAnimation.scaledSize(1, 50), "scaled 1 at 50 never zero");
        checkEquals(1, PTAnimation.scaledSize(0, 100), "scaled 0 stays visible");
        checkEquals(32, PTAnimation.scaledSize(32, 100), "scaled 32 at 100");
        checkEquals(48, PTAnimation.scaledSize(32, 150), "scaled 32 at 150");
    }

    private static void centerShift() {
        checkEquals(0, PTAnimation.centerShift(16, 100), "center shift 100");
        checkEquals(-4, PTAnimation.centerShift(16, 150), "center shift 150");
        checkEquals(4, PTAnimation.centerShift(16, 50), "center shift 50");
        checkEquals(-1, PTAnimation.centerShift(16, 110), "center shift 110");
    }

    private static void endShift() {
        checkEquals(0, PTAnimation.endShift(16, 100), "end shift 100");
        checkEquals(-8, PTAnimation.endShift(16, 150), "end shift 150");
        checkEquals(8, PTAnimation.endShift(16, 50), "end shift 50");
        checkEquals(-2, PTAnimation.endShift(16, 110), "end shift 110");
    }

    private static void centeredTop() {
        checkEquals(2, PTAnimation.centeredTop(20, 16, 100), "top at 100");
        checkEquals(2, PTAnimation.centeredTop(28, 16, 150), "top at 150 in grown bar");
        checkEquals(6, PTAnimation.centeredTop(20, 16, 50), "top at 50");
        checkEquals(-2, PTAnimation.centeredTop(20, 16, 300), "top clamps percent to 150");
    }

    private static void barHeight() {
        checkEquals(20, PTAnimation.barHeight(20, 16, 4, 100), "height at 100");
        checkEquals(20, PTAnimation.barHeight(20, 16, 4, 50), "height at 50 unchanged");
        checkEquals(28, PTAnimation.barHeight(20, 16, 4, 150), "height at 150 grows");
        checkEquals(23, PTAnimation.barHeight(20, 16, 4, 120), "height at 120");
        checkEquals(40, PTAnimation.barHeight(40, 32, 8, 100), "height HiDPI at 100");
        checkEquals(56, PTAnimation.barHeight(40, 32, 8, 150), "height HiDPI at 150");
    }

    private static void advance() {
        checkEquals(1, PTAnimation.advance(0, PTAnimationSpeed.NORMAL), "normal tick 0");
        checkEquals(1, PTAnimation.advance(7, PTAnimationSpeed.NORMAL), "normal tick 7");
        checkEquals(1, PTAnimation.advance(0, PTAnimationSpeed.SLOW), "slow tick 0");
        checkEquals(0, PTAnimation.advance(1, PTAnimationSpeed.SLOW), "slow tick 1 skipped");
        checkEquals(1, PTAnimation.advance(2, PTAnimationSpeed.SLOW), "slow tick 2");
        checkEquals(0, PTAnimation.advance(3, PTAnimationSpeed.SLOW), "slow tick 3 skipped");
        checkEquals(0, PTAnimation.advance(-1, PTAnimationSpeed.SLOW), "slow negative tick skipped");
        checkEquals(1, PTAnimation.advance(-2, PTAnimationSpeed.SLOW), "slow negative tick active");
        checkEquals(2, PTAnimation.advance(0, PTAnimationSpeed.FAST), "fast tick 0");
        checkEquals(2, PTAnimation.advance(1, PTAnimationSpeed.FAST), "fast tick 1");
        checkEquals(1, PTAnimation.advance(0, null), "null speed defaults");
    }

    private static void nextOffset2() {
        checkEquals(3, PTAnimation.nextOffset2(2, 1, 1, 2, 100), "move right");
        checkEquals(2, PTAnimation.nextOffset2(2, -1, 1, 2, 100), "clamp left");
        checkEquals(99, PTAnimation.nextOffset2(100, -1, 1, 2, 100), "move left");
        checkEquals(100, PTAnimation.nextOffset2(99, 1, 1, 2, 100), "clamp right");
        checkEquals(100, PTAnimation.nextOffset2(99, 1, 2, 2, 100), "fast step clamped right");
        checkEquals(2, PTAnimation.nextOffset2(3, -1, 2, 2, 100), "fast step clamped left");
        checkEquals(2, PTAnimation.nextOffset2(2, 1, 0, 2, 100), "slow skipped tick");
        checkEquals(50, PTAnimation.nextOffset2(40, 1, 1, 50, 20), "narrow bar collapses to min");
        checkEquals(100, PTAnimation.nextOffset2(Integer.MAX_VALUE, 1, 2, 2, 100), "overflow safe");
        checkEquals(2, PTAnimation.nextOffset2(Integer.MIN_VALUE, -1, 2, 2, 100), "underflow safe");
    }

    private static void nextVelocity() {
        checkEquals(1, PTAnimation.nextVelocity(2, -1, 2, 100), "flip right at left bound");
        checkEquals(-1, PTAnimation.nextVelocity(100, 1, 2, 100), "flip left at right bound");
        checkEquals(1, PTAnimation.nextVelocity(50, 1, 2, 100), "keep right");
        checkEquals(-1, PTAnimation.nextVelocity(50, -1, 2, 100), "keep left");
        checkEquals(1, PTAnimation.nextVelocity(50, 0, 2, 100), "zero velocity goes right");
        checkEquals(1, PTAnimation.nextVelocity(50, 1, 50, 20), "narrow bar stays at min");
    }

    private static void speedLookup() {
        checkEquals("Slow", PTAnimationSpeed.SLOW.getDisplayName(), "slow label");
        checkEquals("Normal", PTAnimationSpeed.NORMAL.getDisplayName(), "normal label");
        checkEquals("Fast", PTAnimationSpeed.FAST.getDisplayName(), "fast label");
        checkEquals("Fast", PTAnimationSpeed.FAST.toString(), "combo uses label");
        check(PTAnimationSpeed.fromName("FAST") == PTAnimationSpeed.FAST, "fromName FAST");
        check(PTAnimationSpeed.fromName("SLOW") == PTAnimationSpeed.SLOW, "fromName SLOW");
        check(PTAnimationSpeed.fromName("NORMAL") == PTAnimationSpeed.NORMAL, "fromName NORMAL");
        check(PTAnimationSpeed.fromName(null) == PTAnimationSpeed.NORMAL, "fromName null");
        check(PTAnimationSpeed.fromName("slow") == PTAnimationSpeed.NORMAL, "fromName lowercase");
        check(PTAnimationSpeed.fromName("TURBO") == PTAnimationSpeed.NORMAL, "fromName unknown");
        checkEquals(3, PTAnimationSpeed.values().length, "preset count");
    }

    private static void travelStaysInBounds() {
        int ticks = 200;
        int min = 2;
        int max = 120;
        for (PTAnimationSpeed speed : PTAnimationSpeed.values()) {
            int position = min;
            int velocity = 1;
            int previous = position;
            int distance = 0;
            for (int tick = 0; tick < ticks; tick++) {
                int step = PTAnimation.advance(tick, speed);
                position = PTAnimation.nextOffset2(position, velocity, step, min, max);
                velocity = PTAnimation.nextVelocity(position, velocity, min, max);
                check(position >= min && position <= max, speed + " stays in bounds at tick " + tick);
                distance += Math.abs(position - previous);
                previous = position;
            }
            check(distance > 0, speed + " moves the icon");
            if (speed == PTAnimationSpeed.SLOW) {
                checkEquals(102, position, "slow position after 200 ticks");
            } else if (speed == PTAnimationSpeed.NORMAL) {
                checkEquals(38, position, "normal position after 200 ticks");
            } else {
                checkEquals(74, position, "fast position after 200 ticks");
            }
        }

        checkEquals(22, simulate(PTAnimationSpeed.FAST, 10, min, max), "fast distance 10 ticks");
        checkEquals(12, simulate(PTAnimationSpeed.NORMAL, 10, min, max), "normal distance 10 ticks");
        checkEquals(7, simulate(PTAnimationSpeed.SLOW, 10, min, max), "slow distance 10 ticks");
    }

    private static int simulate(PTAnimationSpeed speed, int ticks, int min, int max) {
        int position = min;
        int velocity = 1;
        for (int tick = 0; tick < ticks; tick++) {
            position = PTAnimation.nextOffset2(position, velocity, PTAnimation.advance(tick, speed), min, max);
            velocity = PTAnimation.nextVelocity(position, velocity, min, max);
        }
        return position;
    }
}
