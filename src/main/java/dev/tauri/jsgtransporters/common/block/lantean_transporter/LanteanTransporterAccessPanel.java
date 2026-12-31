package dev.tauri.jsgtransporters.common.block.lantean_transporter;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import dev.tauri.jsgcore.common.block.ITickableBEBlock;
import dev.tauri.jsgcore.common.block.util.IItemBlock;
import dev.tauri.jsgcore.common.blockstate.JSGProperties;
import dev.tauri.jsgcore.common.item.JSGBlockItem;
import dev.tauri.jsgcore.common.block.TickableBEBlock;
import dev.tauri.jsgcore.common.registry.CoreTabs;
import dev.tauri.jsgcore.common.registry.helper.RegistryObjectWrapper;
import dev.tauri.jsgtransporters.common.item.lantean_transporter.LanteanTransporterAccessPanelItem;
import dev.tauri.jsgtransporters.common.item.lantean_transporter.LanteanTransporterNetworkCrystal;
import dev.tauri.jsgtransporters.common.registry.JSGTItems;
import dev.tauri.jsgtransporters.common.blockentity.lantean_transporter.LanteanTransporterBE;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;
import java.util.function.Supplier;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class LanteanTransporterAccessPanel extends AbstractLanteanTransporterBlock implements ITickableBEBlock, IItemBlock, SimpleWaterloggedBlock {
    public static final Properties PANEL_PROPS = Properties.of()
            .explosionResistance(30f)
            .destroyTime(3f)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .sound(SoundType.METAL);

    public LanteanTransporterAccessPanel() {
        super(PANEL_PROPS);
        this.registerDefaultState(
                defaultBlockState()
                        .setValue(JSGProperties.FACING_HORIZONTAL_PROPERTY, Direction.EAST)
                        .setValue(BlockStateProperties.WATERLOGGED, false)
        );
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new LanteanTransporterBE(pPos, pState);
    }

    @Override
    public JSGBlockItem getItemBlock() {
        return new LanteanTransporterAccessPanelItem(this, new Item.Properties(), getTabs());
    }

    public List<Supplier<RegistryObjectWrapper<CreativeModeTab>>> getTabs() {
        return List.of(CoreTabs.TAB_TRANSPORTATION);
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> blockStateBuilder) {
        blockStateBuilder
            .add(JSGProperties.FACING_HORIZONTAL_PROPERTY)
            .add(BlockStateProperties.WATERLOGGED);
        super.createBlockStateDefinition(blockStateBuilder);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        return defaultBlockState()
                .setValue(JSGProperties.FACING_HORIZONTAL_PROPERTY, pContext.getHorizontalDirection().getOpposite())
                .setValue(BlockStateProperties.WATERLOGGED, pContext.getLevel().getFluidState(pContext.getClickedPos()).getType() == Fluids.WATER);
    }

    @Override
    protected VoxelShape getUnmergedShape(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        return Shapes.block();
    }

    @Override
    protected VoxelShape getMergedShape(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        // TODO: Fix the shape when merged
        return Shapes.block();
    }

    //! Temporary
    //TODO remove once access panel raycasters implimented
    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand,
            BlockHitResult pHit) {
        if (!pLevel.isClientSide && pPlayer instanceof ServerPlayer sp) {
            var be = (LanteanTransporterBE) pLevel.getBlockEntity(pPos);
            var held = sp.getItemInHand(pHand);
            if (be.isMerged() &&  held.is(JSGTItems.LANTEAN_TRANSPORTER_NETWORK_CRYSTAL.get())) {
                if (!be.getInventory().getStackInSlot(0).isEmpty()){
                    sp.addItem(be.getInventory().extractItem(0, 1, false));
                }
                sp.setItemInHand(pHand, be.getInventory().insertItem(0, held, false));
                return InteractionResult.SUCCESS;
            }
        }
        return super.use(pState, pLevel, pPos, pPlayer, pHand, pHit);
    }
}
