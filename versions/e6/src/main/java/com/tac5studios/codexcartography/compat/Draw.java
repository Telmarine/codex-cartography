package com.tac5studios.codexcartography.compat;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;

/**
 * The GUI drawing calls that changed shape between Minecraft versions. This copy is for 1.21.6 and up, where the
 * GUI is collected first and drawn later: shapes and models go in as render states.
 */
public final class Draw {

    private Draw() {}

    /** Registers the renderer that draws mob heads into the GUI. */
    public static void init(IEventBus modBus) {
        modBus.addListener(RegisterPictureInPictureRenderersEvent.class, e -> e.register(PartState.class, PartRenderer::new));
    }

    public static void push(GuiGraphics g) {
        g.pose().pushMatrix();
    }

    public static void pop(GuiGraphics g) {
        g.pose().popMatrix();
    }

    /** Lifts what follows above everything drawn so far (popups, tooltips). */
    public static void raise(GuiGraphics g, float z) {
        g.nextStratum();
    }

    public static void translate(GuiGraphics g, float x, float y) {
        g.pose().translate(x, y);
    }

    public static void scale(GuiGraphics g, float sx, float sy) {
        g.pose().scale(sx, sy);
    }

    public static void scale(GuiGraphics g, float s) {
        scale(g, s, s);
    }

    public static void rotate(GuiGraphics g, float degrees) {
        g.pose().rotate((float) Math.toRadians(degrees));
    }

    /** Draws a whole texture into a rectangle, tinted with an ARGB color. */
    public static void blit(GuiGraphics g, ResourceLocation id, int x, int y, int w, int h, int texW, int texH, int argb) {
        g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0, 0, w, h, texW, texH, texW, texH, argb);
    }

    /** A flat-colored four-corner shape, corners in the same turning order as GuiGraphics.fill. */
    public static void quad(GuiGraphics g, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, int argb) {
        Matrix3x2f pose = new Matrix3x2f(g.pose());
        ScreenRectangle scissor = g.peekScissorStack();
        int minX = (int) Math.floor(Math.min(Math.min(x0, x1), Math.min(x2, x3)));
        int minY = (int) Math.floor(Math.min(Math.min(y0, y1), Math.min(y2, y3)));
        int maxX = (int) Math.ceil(Math.max(Math.max(x0, x1), Math.max(x2, x3)));
        int maxY = (int) Math.ceil(Math.max(Math.max(y0, y1), Math.max(y2, y3)));
        ScreenRectangle bounds = new ScreenRectangle(minX, minY, maxX - minX, maxY - minY).transformMaxBounds(pose);
        if (scissor != null) bounds = scissor.intersection(bounds);
        g.submitGuiElementRenderState(new QuadState(pose, new float[]{x0, y0, x1, y1, x2, y2, x3, y3}, argb, scissor, bounds));
    }

    /**
     * Draws one model part (a mob's head) face-on: centered on (x, y), about size pixels across, scaled, with
     * (cx, cy, cz) as its middle.
     */
    public static void modelPart(GuiGraphics g, ModelPart part, ResourceLocation tex, float x, float y, float size, float scale,
                                 float cx, float cy, float cz) {
        Matrix3x2f pose = new Matrix3x2f(g.pose()).translate(x, y);
        int half = (int) Math.ceil(size * 0.75f) + 1;
        ScreenRectangle scissor = g.peekScissorStack();
        ScreenRectangle bounds = new ScreenRectangle(-half, -half, half * 2, half * 2).transformMaxBounds(pose);
        if (scissor != null) bounds = scissor.intersection(bounds);
        g.submitPictureInPictureRenderState(new PartState(part, tex, cx, cy, cz, -half, -half, half, half, scale, pose, scissor, bounds));
    }

    /** Nothing to do: the GUI keeps draw order by itself on these versions. */
    public static void flush(GuiGraphics g) {
        // drawn in order
    }

    /** A filled four-corner shape. */
    private record QuadState(Matrix3x2f pose, float[] corners, int color, @Nullable ScreenRectangle scissorArea,
                             @Nullable ScreenRectangle bounds) implements GuiElementRenderState {

        @Override
        public void buildVertices(VertexConsumer vc, float z) {
            for (int i = 0; i < 8; i += 2) vc.addVertexWith2DPose(pose, corners[i], corners[i + 1], z).setColor(color);
        }

        @Override
        public RenderPipeline pipeline() {
            return RenderPipelines.GUI;
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.noTexture();
        }
    }

    /** A model part drawn into its own small texture, then placed on the GUI. */
    private record PartState(ModelPart part, ResourceLocation texture, float cx, float cy, float cz,
                             int x0, int y0, int x1, int y1, float scale, Matrix3x2f pose,
                             @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds)
            implements PictureInPictureRenderState {}

    private static final class PartRenderer extends PictureInPictureRenderer<PartState> {

        PartRenderer(MultiBufferSource.BufferSource buffers) {
            super(buffers);
        }

        @Override
        public Class<PartState> getRenderStateClass() {
            return PartState.class;
        }

        @Override
        protected void renderToTexture(PartState s, PoseStack pose) {
            Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
            pose.translate(-s.cx(), -s.cy(), -s.cz());
            s.part().render(pose, bufferSource.getBuffer(RenderType.entityCutoutNoCull(s.texture())), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }

        @Override
        protected float getTranslateY(int height, int guiScale) {
            return height / 2f;
        }

        @Override
        protected String getTextureLabel() {
            return "codex_cartography mob head";
        }
    }
}
