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
