package com.tac5studios.codexcartography.compat;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * The game's projection for the current frame, for placing things from the world on the HUD. This copy is for
 * 26.1 and up, where the camera keeps its own projection.
 */
public final class WorldProjection {

    private WorldProjection() {}

    public static void init() {
        // the camera has it; nothing to collect
    }

    /** The projection, or null before the world has been drawn. */
    public static @Nullable Matrix4f get() {
        Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        if (!cam.isInitialized()) return null;
        Matrix4f view = cam.getViewRotationMatrix(new Matrix4f());
        return cam.getViewRotationProjectionMatrix(new Matrix4f()).mul(view.invert());
    }
}
