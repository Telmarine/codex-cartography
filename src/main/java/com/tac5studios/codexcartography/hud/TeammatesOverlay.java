package com.tac5studios.codexcartography.hud;

import com.tac5studios.codexcartography.client.Teammates;
import com.tac5studios.codexcartography.config.ClientConfig;
import com.tac5studios.codexcartography.ui.Codex;
import com.tac5studios.codexcartography.ui.Tex;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Teammates and allies on the minimap: arrows in their team's color, pinned to the edge when out of range. */
public final class TeammatesOverlay {

    private TeammatesOverlay() {}

    static void drawOnMinimap(GuiGraphics g, Projection proj, ResourceLocation dim, float myYaw, float partial) {
        if (!ClientConfig.TEAMMATES_MINIMAP.get()) return;
        float size = Math.max(5, proj.radius / 8f) * 1.4f;
        boolean rotate = ClientConfig.ROTATE.get();
        boolean edge = ClientConfig.TEAMMATES_EDGE.get();
        for (Teammates.Spot s : Teammates.in(dim, partial)) {
            int argb = 0xFF000000 | s.mate().color();
            if (proj.inside(s.x(), s.z())) {
                float[] o = proj.offset(s.x(), s.z());
                float angle = rotate ? s.yaw() - myYaw : s.yaw() + 180f;
                Codex.texAt(g, Tex.GLOW, proj.cx + o[0], proj.cy + o[1], size * 1.6f, 0, 64, (argb & 0x00FFFFFF) | 0x90000000);
                Codex.texAt(g, Tex.OTHER, proj.cx + o[0], proj.cy + o[1], size, angle, 32, argb);
            } else if (edge) {
                float[] p = proj.toScreenClamped(s.x(), s.z());
                Codex.texAt(g, Tex.MATE_PIN, p[0], p[1], size * 0.75f, 0, 16, argb);
            }
        }
    }
}
