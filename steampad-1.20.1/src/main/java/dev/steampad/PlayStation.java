package dev.steampad;

import org.hid4java.HidDevice;

/**
 * Battery and vibration for DualShock 4 and DualSense over USB. Report layouts are community
 * reverse-engineered. Bluetooth uses a different, checksummed format that is not handled.
 */
final class PlayStation {
    static boolean matches(HidDevice d) {
        int p = d.getProductId() & 0xFFFF;
        return (d.getVendorId() & 0xFFFF) == 0x054C && d.getUsagePage() == 1 && d.getUsage() == 5
                && (p == 0x05C4 || p == 0x09CC || p == 0x0CE6 || p == 0x0DF2);
    }

    private static boolean dualSense(HidDevice d) {
        int p = d.getProductId() & 0xFFFF;
        return p == 0x0CE6 || p == 0x0DF2;
    }

    static void readBattery(HidDevice d) {
        Battery.percent = -1;
        Battery.charging = false;
        if (!d.open()) return;
        try {
            byte[] data = new byte[1024];
            // A USB report is 64 bytes starting with 1. Anything else is Bluetooth.
            if (d.read(data, 500) != 64 || data[0] != 1) return;
            if (dualSense(d)) {
                int status = data[53] & 0xFF;
                Battery.charging = status >> 4 == 1;
                Battery.percent = status >> 4 == 2 ? 100 : Math.min(100, (status & 15) * 10 + 5);
            } else {
                int status = data[30] & 0xFF;
                Battery.charging = (status & 16) != 0 && (status & 15) < 11;
                Battery.percent = Math.min(100, (status & 15) * 10 + 5);
            }
        } finally {
            d.close();
        }
    }

    /** The device must already be open. */
    static void rumble(HidDevice d, int power) {
        byte level = (byte) (power >> 8);
        if (dualSense(d)) {
            byte[] out = new byte[47];
            out[0] = 3;
            out[2] = level;
            out[3] = level;
            d.write(out, out.length, (byte) 0x02);
        } else {
            byte[] out = new byte[31];
            out[0] = 1;
            out[3] = level;
            out[4] = level;
            d.write(out, out.length, (byte) 0x05);
        }
    }
}
