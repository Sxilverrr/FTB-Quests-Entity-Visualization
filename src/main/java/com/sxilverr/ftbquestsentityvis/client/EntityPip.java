package com.sxilverr.ftbquestsentityvis.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sxilverr.ftbquestsentityvis.mixin.GuiGraphicsAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

public class EntityPip extends PictureInPictureRenderer<EntityPip.State> {
    private static final int BLACK = 0xFF000000;

    public record State(EntityRenderState entity, float offsetX, float offsetY, float scale, float tilt, float yaw, boolean silhouette,
                        int x0, int y0, int x1, int y1, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds)
            implements PictureInPictureRenderState {
    }

    public EntityPip(MultiBufferSource.BufferSource buffers) {
        super(buffers);
    }

    public static void submit(GuiGraphicsExtractor graphics, EntityRenderState entity, float x, float y, float scale, float radius,
                              float tilt, float yaw, boolean silhouette) {
        ScreenRectangle scissor = graphics.textRenderer().defaultParameters().scissor();
        int reach = Mth.ceil(radius * scale);
        int left = Mth.floor(x) - reach;
        int top = Mth.floor(y) - reach;
        ScreenRectangle area = new ScreenRectangle(left, top, reach * 2 + 1, reach * 2 + 1)
                .intersection(new ScreenRectangle(0, 0, graphics.guiWidth(), graphics.guiHeight()));
        if (area != null && scissor != null) {
            area = area.intersection(scissor);
        }
        if (area == null || area.width() <= 0 || area.height() <= 0) {
            return;
        }
        ((GuiGraphicsAccessor) graphics).ftbquestsentityvis$guiRenderState().addPicturesInPictureState(new State(
                entity, x - (area.left() + area.right()) / 2.0F, y - (area.top() + area.bottom()) / 2.0F, scale, tilt, yaw, silhouette,
                area.left(), area.top(), area.right(), area.bottom(), scissor, area));
    }

    @Override
    public Class<State> getRenderStateClass() {
        return State.class;
    }

    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2.0F;
    }

    @Override
    protected void renderToTexture(State state, PoseStack pose) {
        Minecraft mc = Minecraft.getInstance();
        mc.gameRenderer.getLighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        pose.translate(state.offsetX() / state.scale(), state.offsetY() / state.scale(), 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(180.0F + state.tilt()));
        pose.mulPose(Axis.YP.rotationDegrees(state.yaw()));
        FeatureRenderDispatcher features = mc.gameRenderer.getFeatureRenderDispatcher();
        try {
            mc.getEntityRenderDispatcher().submit(state.entity(), new CameraRenderState(), 0.0D, 0.0D, 0.0D, pose, features.getSubmitNodeStorage());
            features.renderAllFeatures();
        } catch (Throwable ignored) {
            features.getSubmitNodeStorage().clear();
        }
    }

    @Override
    protected void blitTexture(State state, GuiRenderState gui) {
        super.blitTexture(state, !state.silhouette() ? gui : new GuiRenderState() {
            @Override
            public void addBlitToCurrentLayer(BlitRenderState blit) {
                gui.addBlitToCurrentLayer(new BlitRenderState(blit.pipeline(), blit.textureSetup(), blit.pose(),
                        blit.x0(), blit.y0(), blit.x1(), blit.y1(), blit.u0(), blit.u1(), blit.v0(), blit.v1(),
                        BLACK, blit.scissorArea(), blit.bounds()));
            }
        });
    }

    @Override
    protected String getTextureLabel() {
        return "ftbquestsentityvis_entity";
    }
}
