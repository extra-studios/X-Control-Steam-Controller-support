package dev.steampad;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Settings stored in config/steampad.properties. */
public final class Config {
    public static float lookSpeed = 220f;    // degrees per second at full tilt
    public static float cursorSpeed = 600f;  // menu pixels per second at full tilt
    public static float deadzone = 0.18f;
    public static boolean invertY = false;
    public static String emoteKey = "";      // key binding id for D-pad left

    static {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("steampad.properties");
        Properties p = new Properties();
        try {
            if (Files.exists(file)) {
                try (Reader r = Files.newBufferedReader(file)) {
                    p.load(r);
                }
                lookSpeed = number(p, "lookSpeed", lookSpeed);
                cursorSpeed = number(p, "cursorSpeed", cursorSpeed);
                deadzone = Math.max(0f, Math.min(0.9f, number(p, "deadzone", deadzone)));
                invertY = Boolean.parseBoolean(p.getProperty("invertY", "false"));
                emoteKey = p.getProperty("emoteKey", "").trim();
            } else {
                p.setProperty("lookSpeed", String.valueOf(lookSpeed));
                p.setProperty("cursorSpeed", String.valueOf(cursorSpeed));
                p.setProperty("deadzone", String.valueOf(deadzone));
                p.setProperty("invertY", String.valueOf(invertY));
                p.setProperty("emoteKey", emoteKey);
                try (Writer w = Files.newBufferedWriter(file)) {
                    p.store(w, "SteamPad settings");
                }
            }
        } catch (IOException e) {
            System.err.println("[SteamPad] Could not load config: " + e.getMessage());
        }
    }

    private static float number(Properties p, String key, float fallback) {
        try {
            return Float.parseFloat(p.getProperty(key, String.valueOf(fallback)).trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
