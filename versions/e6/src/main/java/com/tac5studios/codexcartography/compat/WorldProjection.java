package com.tac5studios.codexcartography.compat;

import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * The game's projection for the current frame, for placing things from the world on the HUD. This copy is for
 * 1.21.6 and up, where the world render events no longer carry it: it is rebuilt from the field of view the
 * world was drawn with.
 */
public final class WorldProjection {

    private static float fov;

    private WorldProjection() {}

    public static void init() {
        NeoForge.EVENT_BUS.addListener(WorldProjection::onFov);
    }

    private static void onFov(ViewportEvent.ComputeFov event) {
        if (event.usedConfiguredFov()) fov = event.getFOV();
    }

    /** The projection, or null before the world has been drawn. */
    public static @Nullable Matrix4f get() {
        return fov > 0 ? Minecraft.getInstance().gameRenderer.getProjectionMatrix(fov) : null;
    }
}
