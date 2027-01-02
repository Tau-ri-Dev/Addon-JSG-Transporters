package dev.tauri.jsgtransporters.common.raycaster;

import java.util.List;

import dev.tauri.jsgcore.common.blockstate.JSGProperties;
import dev.tauri.jsgcore.common.raycaster.Raycaster;
import dev.tauri.jsgcore.common.raycaster.util.RayCastedButton;
import dev.tauri.jsgcore.common.util.vectors.Vector3f;
import dev.tauri.jsgtransporters.common.blockentity.lantean_transporter.LanteanTransporterBE;
import dev.tauri.jsgtransporters.common.registry.JSGTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class LTAccessPanelRaycaster extends Raycaster{
    public static final int ACCESS_PANEL_OPEN_BUTTON_ID = 0;
    public static final int ACCESS_PANEL_CLOSE_BUTTON_ID = 1;
    public static final LTAccessPanelRaycaster INSTANCE = new LTAccessPanelRaycaster();
    public static final List<RayCastedButton> BUTTONS = List.of(
        // Slot 0: any upgrade crystal
        new RayCastedButton(0, List.of(
            new Vector3f(0.5f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.6f, 0.5f),
            new Vector3f(0.5f, 0.6f, 0.5f)
        )),
        // Slot 1: any upgrade crystal
        new RayCastedButton(1, List.of(
            new Vector3f(0.5f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.6f, 0.5f),
            new Vector3f(0.5f, 0.6f, 0.5f)
        )),
        // Slot 2: any upgrade crystal
        new RayCastedButton(2, List.of(
            new Vector3f(0.5f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.6f, 0.5f),
            new Vector3f(0.5f, 0.6f, 0.5f)
        )),
        // Slot 3: not network upgrade crystal
        new RayCastedButton(3, List.of(
            new Vector3f(0.5f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.6f, 0.5f),
            new Vector3f(0.5f, 0.6f, 0.5f)
        )),
        // Slot 4: not network upgrade crystal
        new RayCastedButton(4, List.of(
            new Vector3f(0.5f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.6f, 0.5f),
            new Vector3f(0.5f, 0.6f, 0.5f)
        )),
        // Slot 5: fuse crystal
        new RayCastedButton(5, List.of(
            new Vector3f(0.5f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.6f, 0.5f),
            new Vector3f(0.5f, 0.6f, 0.5f)
        )),
        // Slot 6: energy crystal
        new RayCastedButton(6, List.of(
            new Vector3f(0.5f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.6f, 0.5f),
            new Vector3f(0.5f, 0.6f, 0.5f)
        )),
        // Slot 7: energy crystal
        new RayCastedButton(7, List.of(
            new Vector3f(0.5f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.6f, 0.5f),
            new Vector3f(0.5f, 0.6f, 0.5f)
        )),
        // Slot 8: energy crystal
        new RayCastedButton(8, List.of(
            new Vector3f(0.5f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.6f, 0.5f),
            new Vector3f(0.5f, 0.6f, 0.5f)
        )),
        // Open access Panel
        new RayCastedButton(ACCESS_PANEL_OPEN_BUTTON_ID, List.of(
            new Vector3f(0.5f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.6f, 0.5f),
            new Vector3f(0.5f, 0.6f, 0.5f)
        )),
        // Close access Panel
        new RayCastedButton(ACCESS_PANEL_CLOSE_BUTTON_ID, List.of(
            new Vector3f(0.5f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.5f, 0.5f),
            new Vector3f(0.6f, 0.6f, 0.5f),
            new Vector3f(0.5f, 0.6f, 0.5f)
        ))
    );

    @Override
    protected List<RayCastedButton> getButtons() {
        return BUTTONS;
    }

    @Override
    public boolean testBlockState(BlockState state) {
        return state.is(JSGTBlocks.LANTEAN_TRANSPORTER_ACCESS_PANEL.get());
    }

    @Override
    public float getRotation(Level level, BlockPos pos, Player player) {
        if (!testBlockState(level.getBlockState(pos))) {
            return 0;
        }
        return AbstractCPRaycaster.getIntRotation(level.getBlockState(pos).getValue(JSGProperties.FACING_HORIZONTAL_PROPERTY));
    }

    @Override
    public boolean isButtonEnabled(Level level, Player player, int buttonId, BlockPos pos, InteractionHand hand) {
        var transporter = (LanteanTransporterBE) level.getBlockEntity(pos);
        if (transporter != null) {
            if (!transporter.isMerged()) {
                return false;
            }
            if (buttonId == ACCESS_PANEL_OPEN_BUTTON_ID) {
                return transporter.accessPanelClosed();
            } else {
                return transporter.accessPanelOpen();
            }
        }
        return super.isButtonEnabled(level, player, buttonId, pos, hand);
    }

    private static final Vector3f TRANSLATION = new Vector3f(0.5f, 0, 0.5f);

    @Override
    public Vector3f getTranslation(Level level, BlockPos pos) {
        return TRANSLATION;
    }

    @Override
    protected boolean buttonClicked(Level level, Player player, int buttonId, BlockPos pos, InteractionHand hand) {
        if (level.isClientSide) {
            var transporter = (LanteanTransporterBE) level.getBlockEntity(pos);
            if (transporter != null) {
                if (buttonId == ACCESS_PANEL_OPEN_BUTTON_ID) {
                    // TODO open access panel
                } else if (buttonId == ACCESS_PANEL_CLOSE_BUTTON_ID) {
                    // TODO close access panel
                } else {
                    var itemStack = player.getItemInHand(hand);
                    if (itemStack.isEmpty()) {
                        // TODO remove crystal
                    } else {
                        // TODO insert crystal
                    }
                }
            }
        }
        return false;
    }

}
