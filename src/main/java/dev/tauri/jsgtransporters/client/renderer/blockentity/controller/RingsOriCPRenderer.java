package dev.tauri.jsgtransporters.client.renderer.blockentity.controller;

import dev.tauri.jsgcore.client.renderer.PoseUtil;
import com.mojang.math.Axis;
import dev.tauri.jsgcore.common.blockstate.JSGProperties;
import dev.tauri.jsgcore.common.raycaster.Raycaster;
import dev.tauri.jsgcore.common.raycaster.util.RayCastedButton;
import dev.tauri.jsgtransporters.client.ClientConstants;
import dev.tauri.jsgtransporters.client.ModelsHolder;
import dev.tauri.jsgtransporters.common.blockentity.controller.RingsOriCPBE;
import dev.tauri.jsgtransporters.common.raycaster.OriCPRaycaster;
import dev.tauri.jsgtransporters.common.rings.network.SymbolOriEnum;
import dev.tauri.jsgtransporters.common.state.renderer.RingsOriCPRendererState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

import java.util.List;

public class RingsOriCPRenderer extends AbstractRingsCPRenderer<RingsOriCPRendererState, RingsOriCPBE> {
    public RingsOriCPRenderer(BlockEntityRendererProvider.Context ignored) {
        super(ignored);
    }

    //todo: refactor this to new rotation system
    protected void translateToPos() {
        var rotation = level.getBlockState(tileEntity.getBlockPos()).getOptionalValue(JSGProperties.FACING_HORIZONTAL_PROPERTY).orElse(Direction.NORTH);
        switch (rotation) {
            case WEST:
                stack.translate(0.97, 0.5, 0.51);
                PoseUtil.rotate(stack, Axis.YP.rotationDegrees(270));
                break;
            case SOUTH:
                stack.translate(0.5, 0.5, 0.03);
                break;
            case NORTH:
                stack.translate(0.5, 0.5, 0.97);
                PoseUtil.rotate(stack, Axis.YP.rotationDegrees(180));
                break;
            case EAST:
                stack.translate(0.03, 0.5, 0.49);
                PoseUtil.rotate(stack, Axis.YP.rotationDegrees(90));
                break;
            default:
                break;
        }
    }

    @Override
    protected void renderController() {
        translateToPos();
        stack.scale(1.5f, 1.5f, 1.5f);

        ModelsHolder.RINGS_CONTROLLER_ORI_BASE.bindTexture().render(stack, source, combinedLight);


        for (var symbol : SymbolOriEnum.values()) {
            stack.pushPose();
            var state = rendererState.getActualButtonState(symbol) / 15f;
            stack.translate(0, 0, -0.008f * state);
            var tex = rendererState.getButtonTexture(symbol, rendererState.getBiomeOverlay());
            ClientConstants.LOADERS_HOLDER.texture().getTexture(tex).bindTexture();
            ClientConstants.LOADERS_HOLDER.model().getModel(symbol.modelResource).render(stack, source, combinedLight, rendererState.isButtonActive(symbol));
            stack.popPose();
        }
    }

    @Override
    public List<RayCastedButton> getRaycasterButtons() {
        return OriCPRaycaster.BUTTONS;
    }

    @Override
    public Raycaster getRaycaster() {
        return OriCPRaycaster.INSTANCE;
    }
}
