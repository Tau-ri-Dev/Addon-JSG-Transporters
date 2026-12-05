package dev.tauri.jsgtransporters.client.renderer.blockentity.controller;

import javax.annotation.Nullable;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import dev.tauri.jsgcore.client.renderer.SubmitBufferSource;
import dev.tauri.jsgcore.client.renderer.IBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tauri.jsgcore.client.renderer.IRaycasterButtonsRenderer;
import dev.tauri.jsgcore.client.renderer.LinkableRenderer;
import dev.tauri.jsgtransporters.common.block.controller.AbstractRingsCPBlock;
import dev.tauri.jsgtransporters.common.blockentity.controller.AbstractRingsCPBE;
import dev.tauri.jsgtransporters.common.state.renderer.RingsControlPanelRendererState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;

import javax.annotation.ParametersAreNonnullByDefault;

public abstract class AbstractRingsCPRenderer<S extends RingsControlPanelRendererState, T extends AbstractRingsCPBE> implements BlockEntityRenderer<T, AbstractRingsCPRenderer.RenderState>, LinkableRenderer, IRaycasterButtonsRenderer {
    public AbstractRingsCPRenderer(BlockEntityRendererProvider.Context ignored) {
    }

    public T tileEntity;
    public PoseStack stack;
    public IBufferSource source;
    public int combinedLight;
    public Level level;
    public float partialTicks;
    public S rendererState;

    @Override
    public int getViewDistance() {
        return 64 * 3;
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    protected abstract void renderController();

    @Override
    public RenderState createRenderState() {
        return new RenderState();
    }

    @Override
    @ParametersAreNonnullByDefault
    public void extractRenderState(T be, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.be = be;
        state.partialTick = partialTick;
    }

    @Override
    @ParametersAreNonnullByDefault
    @SuppressWarnings("unchecked")
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        var buffer = new SubmitBufferSource(collector);
        render((T) state.be, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.flush(poseStack);
    }

    @ParametersAreNonnullByDefault
    @SuppressWarnings("unchecked")
    public void render(T pBlockEntity, float pPartialTick, PoseStack pPoseStack, IBufferSource pBuffer, int pPackedLight, int pPackedOverlay) {
        tileEntity = pBlockEntity;
        if (tileEntity.getRendererStateClient() == null) return;
        rendererState = (S) pBlockEntity.getRendererStateClient();
        this.stack = pPoseStack;
        this.partialTicks = pPartialTick;
        this.source = pBuffer;
        level = tileEntity.getLevel();
        if (level == null) return;
        this.combinedLight = pPackedLight;

        if (!(level.getBlockState(tileEntity.getBlockPos()).getBlock() instanceof AbstractRingsCPBlock)) return;
        renderLink(tileEntity.getBlockPos(), tileEntity, pPoseStack, pBuffer);
        renderRaycasterButtons(tileEntity, pPoseStack, pBuffer);

        stack.pushPose();
        renderController();
        stack.popPose();

        rendererState.iterate(level, partialTicks);
    }

    public static class RenderState extends BlockEntityRenderState {
        protected AbstractRingsCPBE be;
        protected float partialTick;
    }
}
