package com.tac5studios.codexcartography.compat;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import org.joml.Matrix4f;

/**
 * The GUI drawing calls that changed shape between Minecraft versions. This copy is for 1.21.3 - 1.21.5;
 * the builds for 1.21.6 and up swap in their own copy of this file.
 */
public final class Draw {

    private Draw() {}

    /** Start-up hook for the builds that need to register GUI renderers. */
    @SuppressWarnings("unused") // the 1.21.6+ copy registers its GUI renderers on modBus
    public static void init(IEventBus modBus) {
        // nothing to register on these versions
    }

    public static void push(GuiGraphics g) {
        g.pose().pushPose();
    }

    public static void pop(GuiGraphics g) {
        g.pose().popPose();
    }

    /** Lifts what follows above everything drawn so far (popups, tooltips). Call between push and pop. */
    public static void raise(GuiGraphics g, float z) {
        g.pose().translate(0, 0, z);
    }

    public static void translate(GuiGraphics g, float x, float y) {
        g.pose().translate(x, y, 0);
    }

    public static void scale(GuiGraphics g, float sx, float sy) {
        g.pose().scale(sx, sy, 1);
    }

    public static void scale(GuiGraphics g, float s) {
        scale(g, s, s);
    }

    public static void rotate(GuiGraphics g, float degrees) {
        g.pose().last().pose().rotateZ((float) Math.toRadians(degrees));
    }

    /** Draws a whole texture into a rectangle, tinted with an ARGB color. */
    public static void blit(GuiGraphics g, ResourceLocation id, int x, int y, int w, int h, int texW, int texH, int argb) {
        g.blit(RenderType::guiTextured, id, x, y, 0, 0, w, h, texW, texH, texW, texH, argb);
    }

    /** A flat-colored four-corner shape, corners in the same turning order as GuiGraphics.fill. */
    public static void quad(GuiGraphics g, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, int argb) {
        Matrix4f m = g.pose().last().pose();
        g.drawSpecial(buffers -> {
            VertexConsumer vc = buffers.getBuffer(RenderType.gui());
            vc.addVertex(m, x0, y0, 0).setColor(argb);
            vc.addVertex(m, x1, y1, 0).setColor(argb);
            vc.addVertex(m, x2, y2, 0).setColor(argb);
            vc.addVertex(m, x3, y3, 0).setColor(argb);
        });
    }

    /**
     * Draws one model part (a mob's head) face-on: centered on (x, y), about size pixels across, scaled, with
     * (cx, cy, cz) as its middle.
     */
    public static void modelPart(GuiGraphics g, ModelPart part, ResourceLocation tex, float x, float y, float size, float scale,
                                 float cx, float cy, float cz) {
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 120);
        pose.scale(scale, scale, -scale);
        pose.translate(-cx, -cy, -cz);
        Lighting.setupForEntityInInventory();
        g.drawSpecial(buffers -> part.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(tex)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY));
        g.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    /** Sends what's been drawn so far, so later draws land on top. */
    public static void flush(GuiGraphics g) {
        g.flush();
    }
}
