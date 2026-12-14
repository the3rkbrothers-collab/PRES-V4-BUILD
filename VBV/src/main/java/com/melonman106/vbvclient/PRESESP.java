package com.melonman106.vbvclient;

import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.phys.AABB;

public final class PRESESP {
    public static boolean enabled = false;

    private static final GizmoStyle STYLE =
        GizmoStyle.stroke(0xFFFFFFFF, 1.0F);

    private PRESESP() {}

    public static void drawBox(AABB box) {
        if (!enabled || box == null) return;

        Gizmos.cuboid(box, STYLE).setAlwaysOnTop();
    }
}
