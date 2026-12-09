package com.melonman106.vbvclient;

import net.minecraft.client.Minecraft;

/** Performance-first automatic quality governor. */
public final class VBVAdaptive {
    private static final long WINDOW_MS = 1000L;
    private static final long COOLDOWN_MS = 4000L;
    private static final int BAD_FPS = 58;
    private static final int BAD_WINDOWS = 2;
    private static final int EMERGENCY_FPS = 35;
    private static final int EMERGENCY_WINDOWS = 2;
    private static final int MIN_RENDER_DISTANCE = 2;
    private static boolean enabled = true;
    private static int badWindows, emergencyWindows;
    private static int lastSetDistance = -1;
    private static long windowStarted, nextChangeAt;
    private static String lastAction = "";
    private static boolean manualDistance;

    private VBVAdaptive() {}
    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean value) { enabled = value; reset(); }
    public static void toggle() { setEnabled(!enabled); }
    public static void reset() {
        badWindows = emergencyWindows = 0;
        lastSetDistance = -1;
        windowStarted = nextChangeAt = 0L;
        lastAction = "";
        manualDistance = false;
    }

    public static void tick(int fps) {
        if (!enabled || fps <= 0) return;
        long now = System.currentTimeMillis();
        if (windowStarted == 0L) { windowStarted = now; return; }
        if (now - windowStarted < WINDOW_MS) return;
        windowStarted = now;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null || mc.player == null || mc.level == null || mc.gui.screen() != null) {
            badWindows = emergencyWindows = 0;
            return;
        }
        int distance = mc.options.renderDistance().get();
        if (lastSetDistance >= 0 && distance != lastSetDistance) {
            manualDistance = true;
            lastAction = "manual render distance respected";
        }
        lastSetDistance = distance;
        badWindows = fps < BAD_FPS ? Math.min(BAD_WINDOWS, badWindows + 1) : 0;
        emergencyWindows = fps < EMERGENCY_FPS ? Math.min(EMERGENCY_WINDOWS, emergencyWindows + 1) : 0;
        if (now < nextChangeAt || badWindows < BAD_WINDOWS) return;
        if (fps < 50 && VBVLod.getLevel() != VBVLod.OFF) {
            VBVLod.setLevel(VBVLod.OFF);
            lastAction = "LOD off";
        } else if (!manualDistance && emergencyWindows >= EMERGENCY_WINDOWS && !VBVPerf.isLowEndMode()) {
            VBVPerf.applyLowEndMode();
            lastSetDistance = mc.options.renderDistance().get();
            lastAction = "low-end profile";
        } else if (!manualDistance && distance > MIN_RENDER_DISTANCE) {
            int next = Math.max(MIN_RENDER_DISTANCE, distance - (fps < 35 ? 2 : 1));
            mc.options.renderDistance().set(next);
            mc.options.save();
            lastSetDistance = next;
            lastAction = "render distance " + next;
        } else {
            return;
        }
        badWindows = emergencyWindows = 0;
        nextChangeAt = now + COOLDOWN_MS;
    }

    public static String reportLine() {
        if (!enabled) return "Auto quality: off";
        return lastAction.isEmpty() ? null : "Auto quality: " + lastAction;
    }
    public static String detail() {
        if (!enabled) return "Auto quality: off";
        return "Auto quality: on (performance-first, target 60 FPS, min render distance "
            + MIN_RENDER_DISTANCE + ")" + (lastAction.isEmpty() ? ", nothing changed yet" : ", last change " + lastAction);
    }
}
