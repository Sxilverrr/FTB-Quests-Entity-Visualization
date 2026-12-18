package com.sxilverr.ftbquestsentityvis.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.util.List;

public final class ModelBounds implements VertexConsumer, SubmitNodeCollector {
    private static final float MIN_EXTENT = 0.1F;

    float minY = Float.MAX_VALUE;
    float maxY = -Float.MAX_VALUE;
    float halfWidth;

    private ModelBounds() {
    }

    public static ModelBounds measure(EntityRenderState state) {
        ModelBounds bounds = new ModelBounds();
        try {
            Minecraft.getInstance().getEntityRenderDispatcher().submit(state, new CameraRenderState(), 0.0D, 0.0D, 0.0D, new PoseStack(), bounds);
        } catch (Throwable ignored) {
            return null;
        }
        return bounds.maxY < bounds.minY ? null : bounds;
    }

    public float fit(float w, float h) {
        return Math.min(h / Math.max(maxY - minY, MIN_EXTENT), w / Math.max(halfWidth * 2.0F, MIN_EXTENT));
    }

    @Override
    public <S> void submitModel(Model<? super S> model, S state, PoseStack pose, RenderType type, int light, int overlay, int tint,
                                TextureAtlasSprite sprite, int outline, ModelFeatureRenderer.CrumblingOverlay crumbling) {
        model.setupAnim(state);
        model.renderToBuffer(pose, this, light, overlay);
    }

    @Override
    public void submitModelPart(ModelPart part, PoseStack pose, RenderType type, int light, int overlay, TextureAtlasSprite sprite,
                                boolean sheeted, boolean foil, int tint, ModelFeatureRenderer.CrumblingOverlay crumbling, int outline) {
        part.render(pose, this, light, overlay);
    }

    @Override
    public void submitCustomGeometry(PoseStack pose, RenderType type, SubmitNodeCollector.CustomGeometryRenderer renderer) {
        renderer.render(pose.last(), this);
    }

    @Override
    public OrderedSubmitNodeCollector order(int order) {
        return this;
    }

    @Override
    public void submitShadow(PoseStack pose, float radius, List<EntityRenderState.ShadowPiece> pieces) {
    }

    @Override
    public void submitNameTag(PoseStack pose, Vec3 attachment, int offset, Component name, boolean seeThrough, int light, double distance, CameraRenderState camera) {
    }

    @Override
    public void submitText(PoseStack pose, float x, float y, FormattedCharSequence text, boolean shadow, Font.DisplayMode mode, int light, int color, int background, int outline) {
    }

    @Override
    public void submitFlame(PoseStack pose, EntityRenderState state, Quaternionf rotation) {
    }

    @Override
    public void submitLeash(PoseStack pose, EntityRenderState.LeashState leash) {
    }

    @Override
    public void submitMovingBlock(PoseStack pose, MovingBlockRenderState block) {
    }

    @Override
    public void submitBlockModel(PoseStack pose, RenderType type, List<BlockStateModelPart> parts, int[] tints, int light, int overlay, int outline) {
    }

    @Override
    public void submitBreakingBlockModel(PoseStack pose, BlockStateModel model, long seed, int progress) {
    }

    @Override
    public void submitItem(PoseStack pose, ItemDisplayContext context, int light, int overlay, int outline, int[] tints, List<BakedQuad> quads,
                           ItemStackRenderState.FoilType foil) {
    }

    @Override
    public void submitParticleGroup(SubmitNodeCollector.ParticleGroupRenderer renderer) {
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        minY = Math.min(minY, y);
        maxY = Math.max(maxY, y);
        halfWidth = Math.max(halfWidth, Math.max(Math.abs(x), Math.abs(z)));
        return this;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        return this;
    }

    @Override
    public VertexConsumer setColor(int color) {
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        return this;
    }

    @Override
    public VertexConsumer setLineWidth(float width) {
        return this;
    }
}
