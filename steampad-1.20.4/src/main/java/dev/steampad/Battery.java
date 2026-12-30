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
                        found = read(d);
                    } finally {
                        d.close();
                    }
                    if (found) break;
                }
                if (!found) percent = -1;
                Thread.sleep(found ? 30_000 : 10_000);
            }
        } catch (Throwable e) {
            percent = -1;
            System.err.println("[SteamPad X] Battery unavailable: " + e);
        }
    }

    /** The report only arrives every few seconds, so wait for it among the input reports. */
    private static boolean read(HidDevice d) {
        byte[] data = new byte[64];
        long end = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < end) {
            int n = d.read(data, 500);
            if (n < 0) return false;
            if (n >= 3 && data[0] == 0x43 && data[2] >= 0 && data[2] <= 100) {
                percent = data[2];
                charging = data[1] == 2;
                return true;
            }
        }
        return false;
    }
}
