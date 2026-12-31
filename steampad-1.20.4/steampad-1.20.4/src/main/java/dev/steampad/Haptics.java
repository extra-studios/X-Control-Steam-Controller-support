package dev.steampad;

/** The haptic groups the player can switch on and off, and the one place that buzzes. */
public enum Haptics {
    HURT("Damage"), MINING("Mining"), COMBAT("Attacking"), BOW("Bows"), BLAST("Explosions"), ACTIONS("Eat and fish");

    public final String label;
    public boolean on = true;

    Haptics(String label) {
        this.label = label;
    }

    /** Power is 0 to 65535 at 100% strength. */
    public void play(int power, int millis) {
        if (!on || !Config.setupDone || !Config.haptics || !Pad.connected) return;
        Battery.rumble(Math.min(65535, power * Config.hapticStrength / 100), millis);
    }
}
