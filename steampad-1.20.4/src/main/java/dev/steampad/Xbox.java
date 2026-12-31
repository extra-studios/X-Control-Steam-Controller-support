package dev.steampad;

import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.Platform;

/** Vibration and battery for Xbox controllers, through Windows' XInput. Does nothing on other systems. */
final class Xbox {
    private static Function capabilities, setState, batteryInfo;

    static {
        if (Platform.isWindows()) {
            try {
                capabilities = Function.getFunction("xinput1_4", "XInputGetCapabilities");
                setState = Function.getFunction("xinput1_4", "XInputSetState");
                batteryInfo = Function.getFunction("xinput1_4", "XInputGetBatteryInformation");
            } catch (Throwable e) {
                capabilities = null;
                System.err.println("[SteamPad X] XInput unavailable: " + e);
            }
        }
    }

    /** The first XInput slot in use, or -1. */
    static int slot() {
        if (capabilities == null) return -1;
        Memory out = new Memory(20);
        for (int i = 0; i < 4; i++) {
            if (capabilities.invokeInt(new Object[]{i, 0, out}) == 0) return i;
        }
        return -1;
    }

    /** XInput only reports four rough levels. Sets Battery.percent and Battery.wired. */
    static void readBattery(int slot) {
        Memory out = new Memory(2); // type, level
        boolean ok = batteryInfo.invokeInt(new Object[]{slot, (byte) 0, out}) == 0;
        int type = ok ? out.getByte(0) & 0xFF : 0xFF, level = ok ? out.getByte(1) & 3 : 0;
        Battery.wired = type == 1;
        Battery.charging = false;
        Battery.percent = type == 2 || type == 3 ? new int[]{5, 15, 60, 100}[level] : -1;
    }

    /** Sets both motors on every XInput controller; empty slots ignore it. */
    static void rumble(int power) {
        if (setState == null) return;
        Memory motors = new Memory(4);
        motors.setShort(0, (short) power);
        motors.setShort(2, (short) power);
        for (int i = 0; i < 4; i++) setState.invokeInt(new Object[]{i, motors});
    }
}
