package dev.steampad;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

/** Settings stored in config/steampad.properties, separate from Minecraft's key bindings. */
public final class Config {
    public static float lookSpeed = 220f;    // degrees per second at full tilt
    public static float cursorSpeed = 600f;
    public static float deadzone = 0.18f;
    public static boolean invertY = false;
    public static boolean batteryHud = true;
    public static boolean batteryWarning = true;
    public static boolean contextPrompts = true, haptics = true;
    public static boolean startupScreen = true;
    public static int hapticStrength = 100;   // percent, 25 to 150
    public static boolean setupDone = false;  // first-start choices made
    public static float hudScale = 1f, hudX = 0f, hudY = 0f;
    public static int iconStyle = 0;
    public static boolean overlay = false;
    public static int overlayColor = 0x7ED957;
    public static int overlaySize = 100;     // width in GUI pixels
    public static float overlayX = 1f, overlayY = 0f;
    public static String emoteKey = "";      // key binding id used by the Emote action

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("steampad.properties");

    static {
        if (Files.exists(FILE)) load();
        else save();
    }

    private static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
        } catch (IOException e) {
            System.err.println("[SteamPad X] Could not load config: " + e.getMessage());
        }
        lookSpeed = number(p, "lookSpeed", lookSpeed);
        cursorSpeed = number(p, "cursorSpeed", cursorSpeed);
        deadzone = Math.max(0f, Math.min(0.9f, number(p, "deadzone", deadzone)));
        invertY = Boolean.parseBoolean(p.getProperty("invertY", "false"));
        batteryHud = Boolean.parseBoolean(p.getProperty("batteryHud", "true"));
        batteryWarning = Boolean.parseBoolean(p.getProperty("batteryWarning", "true"));
        contextPrompts = Boolean.parseBoolean(p.getProperty("contextPrompts", "true"));
        haptics = Boolean.parseBoolean(p.getProperty("haptics", "true"));
        startupScreen = Boolean.parseBoolean(p.getProperty("startupScreen", "true"));
        hapticStrength = Math.max(25, Math.min(150, (int) number(p, "hapticStrength", 100)));
        for (Haptics h : Haptics.values()) h.on = Boolean.parseBoolean(p.getProperty("haptic." + h.name(), "true"));
        setupDone = Boolean.parseBoolean(p.getProperty("setupDone", "false"));
        hudScale = Math.max(0.5f, Math.min(2.5f, number(p, "hudScale", hudScale)));
        hudX = Math.max(0f, Math.min(1f, number(p, "hudX", hudX)));
        hudY = Math.max(0f, Math.min(1f, number(p, "hudY", hudY)));
        iconStyle = Math.max(0, Math.min(Icons.STYLES.length - 1, (int) number(p, "iconStyle", iconStyle)));
        overlay = Boolean.parseBoolean(p.getProperty("overlay", "false"));
        overlayColor = (int) number(p, "overlayColor", overlayColor) & 0xFFFFFF;
        overlaySize = Math.max(60, Math.min(200, (int) number(p, "overlaySize", overlaySize)));
        overlayX = Math.max(0f, Math.min(1f, number(p, "overlayX", overlayX)));
        overlayY = Math.max(0f, Math.min(1f, number(p, "overlayY", overlayY)));
        emoteKey = p.getProperty("emoteKey", "").trim();
        for (Action a : Action.values()) {
            int b = (int) number(p, key(a), a.fallback);
            a.button = b >= -1 && b < Pad.COUNT ? b : a.fallback;
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("lookSpeed", String.valueOf(lookSpeed));
        p.setProperty("cursorSpeed", String.valueOf(cursorSpeed));
        p.setProperty("deadzone", String.valueOf(deadzone));
        p.setProperty("invertY", String.valueOf(invertY));
        p.setProperty("batteryHud", String.valueOf(batteryHud));
        p.setProperty("batteryWarning", String.valueOf(batteryWarning));
        p.setProperty("contextPrompts", String.valueOf(contextPrompts));
        p.setProperty("haptics", String.valueOf(haptics));
        p.setProperty("startupScreen", String.valueOf(startupScreen));
        p.setProperty("hapticStrength", String.valueOf(hapticStrength));
        for (Haptics h : Haptics.values()) p.setProperty("haptic." + h.name(), String.valueOf(h.on));
        p.setProperty("setupDone", String.valueOf(setupDone));
        p.setProperty("hudScale", String.valueOf(hudScale));
        p.setProperty("hudX", String.valueOf(hudX));
        p.setProperty("hudY", String.valueOf(hudY));
        p.setProperty("iconStyle", String.valueOf(iconStyle));
        p.setProperty("overlay", String.valueOf(overlay));
        p.setProperty("overlayColor", String.valueOf(overlayColor));
        p.setProperty("overlaySize", String.valueOf(overlaySize));
        p.setProperty("overlayX", String.valueOf(overlayX));
        p.setProperty("overlayY", String.valueOf(overlayY));
        p.setProperty("emoteKey", emoteKey);
        for (Action a : Action.values()) p.setProperty(key(a), String.valueOf(a.button));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "SteamPad X settings");
        } catch (IOException e) {
            System.err.println("[SteamPad X] Could not save config: " + e.getMessage());
        }
    }

    private static String key(Action a) {
        return "bind." + a.name().toLowerCase(Locale.ROOT);
    }

    private static float number(Properties p, String key, float fallback) {
        try {
            return Float.parseFloat(p.getProperty(key, String.valueOf(fallback)).trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
