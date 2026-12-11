package com.tac5studios.codexcartography.compat;

import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * The game's projection for the current frame, for placing things from the world on the HUD. This copy is for
 * 1.21.3 - 1.21.5; the builds for 1.21.6 and up swap in their own copy of this file.
 */
public final class WorldProjection {

    private static final Matrix4f MATRIX = new Matrix4f();
    private static boolean have;

    private WorldProjection() {}

    public static void init() {
        NeoForge.EVENT_BUS.addListener(WorldProjection::onRender);
    }

    private static void onRender(RenderLevelStageEvent event) {
        // every stage carries the same projection; taking it from each means no single stage has to fire
        MATRIX.set(event.getProjectionMatrix());
        have = true;
    }

    /** The projection, or null before the world has been drawn. */
    public static @Nullable Matrix4f get() {
        return have ? MATRIX : null;
    }
}
