package dev.steampad;

import org.hid4java.HidDevice;
import org.hid4java.HidManager;
import org.hid4java.HidServices;
import org.hid4java.HidServicesSpecification;

/**
 * Reads the 2026 Steam Controller's battery report (ID 0x43: [1] = charge state, [2] = percent).
 * The format is community reverse-engineered, so every failure just means "unknown".
 */
public final class Battery {
    public static volatile int percent = -1;
    public static volatile boolean charging;
    private static boolean started;

    public static synchronized void start() {
        if (started) return;
        started = true;
        Thread t = new Thread(Battery::run, "SteamPad X battery");
        t.setDaemon(true);
        t.start();
    }

    private static void run() {
        try {
            HidServicesSpecification spec = new HidServicesSpecification();
            spec.setAutoStart(false);
            HidServices services = HidManager.getHidServices(spec);
            while (true) {
                boolean found = false;
                for (HidDevice d : services.getAttachedHidDevices()) {
                    int product = d.getProductId() & 0xFFFF;
                    if ((d.getVendorId() & 0xFFFF) != 0x28DE || product < 0x1302 || product > 0x1305) continue;
                    if ((d.getUsagePage() & 0xFFFF) != 0xFF00 || !d.open()) continue;
                    try {
                        found = serve(d);
                    } finally {
                        d.close();
                    }
                    if (found) break;
                }
                percent = -1;
                Thread.sleep(found ? 1_000 : 10_000);
            }
        } catch (Throwable e) {
            percent = -1;
            System.err.println("[SteamPad X] Battery unavailable: " + e);
        }
    }

    private static volatile long rumbleEnd;
    private static volatile int strength;

    /** Asks for a short buzz. Strength is 0 to 65535. */
    public static void rumble(int power, int millis) {
        long now = System.currentTimeMillis();
        if (now < rumbleEnd && power < strength) return; // a stronger buzz is still playing
        strength = power;
        rumbleEnd = now + millis;
    }

    /** Stays on the controller while it keeps reporting. Returns false if it never sent a battery report. */
    private static boolean serve(HidDevice d) throws InterruptedException {
        byte[] data = new byte[64];
        boolean found = false, buzzing = false;
        long lastReport = System.currentTimeMillis(), lastSend = 0;
        while (true) {
            long now = System.currentTimeMillis();
            int n = d.read(data, 20);
            if (n < 0) return found;
            if (n >= 3 && data[0] == 0x43 && data[2] >= 0 && data[2] <= 100) {
                percent = data[2];
                charging = data[1] == 2;
                found = true;
                lastReport = now;
            }
            if (now - lastReport > (found ? 60_000 : 5_000)) return found;
            if (!found) continue;
            if (now < rumbleEnd) {
                if (now - lastSend >= 40) {
                    send(d, strength);
                    lastSend = now;
                    buzzing = true;
                }
            } else if (buzzing) {
                send(d, 0);
                buzzing = false;
            }
        }
    }

    /** Rumble report 0x80, layout as in SDL's Steam Controller driver. */
    private static void send(HidDevice d, int power) {
        byte lo = (byte) power, hi = (byte) (power >> 8);
        d.write(new byte[]{0, 0, 0, lo, hi, 0, lo, hi, 0}, 9, (byte) 0x80);
    }
}
