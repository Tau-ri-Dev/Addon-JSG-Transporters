package dev.tauri.jsgtransporters.client.renderer.blockentity.lantean_transporter;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.tauri.jsgcore.client.renderer.IRaycasterButtonsRenderer;
import dev.tauri.jsgcore.client.renderer.LinkableRenderer;
import dev.tauri.jsgcore.common.blockstate.JSGProperties;
import dev.tauri.jsgcore.common.multistructure.IMultiStructureRenderer;
import dev.tauri.jsgcore.common.raycaster.Raycaster;
import dev.tauri.jsgcore.common.raycaster.util.RayCastedButton;
import dev.tauri.jsgtransporters.common.blockentity.lantean_transporter.LanteanTransporterBE;
import dev.tauri.jsgtransporters.common.raycaster.LTAccessPanelRaycaster;
import dev.tauri.jsgtransporters.common.state.renderer.LanteanTransporterRendererState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class LanteanTransporterRenderer<S extends LanteanTransporterRendererState> implements LinkableRenderer, BlockEntityRenderer<LanteanTransporterBE>, IMultiStructureRenderer<LanteanTransporterBE>, IRaycasterButtonsRenderer {

    public LanteanTransporterRenderer(BlockEntityRendererProvider.Context context) {
    }

    public LanteanTransporterBE tileEntity;
    public PoseStack stack;
    public MultiBufferSource source;
    public int combinedLight;
    public Level level;
    public float partialTicks;
    public S rendererState;

    @Override
    @ParametersAreNonnullByDefault
    public boolean shouldRenderOffScreen(LanteanTransporterBE pBlockEntity) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 64*3;
    }

    @Override
    public boolean shouldRender(LanteanTransporterBE be, Vec3 cameraPos) {
        return BlockEntityRenderer.super.shouldRender(be, cameraPos);
    }


    public int getCombinedLight() {
        return combinedLight;
    }
    // protected LanteanTransporterRenderer

    @Override
    public void render(LanteanTransporterBE baseBE, float partialTick, PoseStack stack,
            MultiBufferSource bufferSource, int ignoredLight, int combinedOverlay) {
                renderLink(baseBE.getBlockPos(), baseBE, stack, bufferSource);
                tileEntity = baseBE;
                rendererState = (S) baseBE.getRendererStateClient();
                this.stack = stack;
                this.partialTicks = partialTick;
                this.source = bufferSource;
                this.combinedLight = getCombinedLight();

                if (!shouldRender()) {
                    renderBuildingHelper(tileEntity, stack, bufferSource,combinedLight, combinedOverlay);
                } else {
                    // intermed stuff
                    renderRaycasterButtons(tileEntity, this.stack, bufferSource);
                    this.stack.pushPose();
                    // do translation
                    this.stack.pushPose();
                    renderTransporter();
                    this.stack.popPose();
                    this.stack.popPose();
                }
    }

    private void renderTransporter() {
        // TODO Auto-generated method stub
    }

    protected boolean shouldRender() {
        if (tileEntity == null || rendererState == null) {
            return false;
        }
        return !tileEntity.getBlockState().getOptionalValue(JSGProperties.RENDER_BLOCK_PROPERTY).orElse(true);
    }

    @Override
    public Raycaster getRaycaster() {
        return LTAccessPanelRaycaster.INSTANCE;
    }

    @Override
    public List<RayCastedButton> getRaycasterButtons() {
        return LTAccessPanelRaycaster.BUTTONS;
    }

}
