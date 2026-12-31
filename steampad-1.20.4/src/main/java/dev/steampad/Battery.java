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
    public static volatile boolean charging, wired;
    /** True while the controller in use is an Xbox one. */
    public static volatile boolean xbox;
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
            HidDevice pad = null; // the one that reported its battery
            long nextCheck = 0;
            int slot = -1; // XInput slot of an Xbox controller
            while (true) {
                if (System.currentTimeMillis() >= nextCheck) {
                    pad = null;
                    boolean steamHardware = false, microsoftPad = false;
                    for (HidDevice d : services.getAttachedHidDevices()) {
                        int product = d.getProductId() & 0xFFFF;
                        if ((d.getVendorId() & 0xFFFF) == 0x045E && d.getUsagePage() == 1
                                && (d.getUsage() == 4 || d.getUsage() == 5) && product != 0x028E) microsoftPad = true;
                        if ((d.getVendorId() & 0xFFFF) == 0x28DE && product >= 0x1302 && product <= 0x1305) steamHardware = true;
                        if ((d.getVendorId() & 0xFFFF) != 0x28DE || product < 0x1302 || product > 0x1305) continue;
                        if ((d.getUsagePage() & 0xFFFF) != 0xFF00 || !d.open()) continue;
                        boolean found;
                        try {
                            found = read(d);
                        } finally {
                            d.close();
                        }
                        if (found) {
                            pad = d;
                            break;
                        }
                    }
                    slot = pad == null ? Xbox.slot() : -1;
                    // Steam's own virtual pad also shows up in XInput, so rule that out.
                    xbox = slot >= 0 && (microsoftPad || !steamHardware);
                    if (xbox) {
                        Xbox.readBattery(slot);
                    } else if (pad == null) {
                        percent = -1;
                        wired = false;
                    } else {
                        wired = false;
                    }
                    nextCheck = System.currentTimeMillis() + (pad != null ? 30_000 : 10_000);
                }
                if (System.currentTimeMillis() < rumbleEnd) {
                    if (pad != null) {
                        buzz(pad);
                    } else if (xbox) {
                        while (System.currentTimeMillis() < rumbleEnd) {
                            Xbox.rumble(slot, strength);
                            Thread.sleep(20);
                        }
                        Xbox.rumble(slot, 0);
                    }
                }
                Thread.sleep(20);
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

    /** Opens the controller just long enough to buzz, then lets go. */
    private static void buzz(HidDevice d) throws InterruptedException {
        if (!d.open()) {
            rumbleEnd = 0;
            return;
        }
        try {
            while (System.currentTimeMillis() < rumbleEnd) {
                send(d, strength);
                Thread.sleep(40);
            }
            send(d, 0);
        } finally {
            d.close();
        }
    }

    /** Rumble report 0x80, layout as in SDL's Steam Controller driver. */
    private static void send(HidDevice d, int power) {
        byte lo = (byte) power, hi = (byte) (power >> 8);
        d.write(new byte[]{0, 0, 0, lo, hi, 0, lo, hi, 0}, 9, (byte) 0x80);
    }
}
