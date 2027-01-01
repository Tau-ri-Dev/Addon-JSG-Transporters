package dev.tauri.jsgtransporters.common.block.lantean_transporter;

import dev.tauri.jsgcore.common.block.util.IItemBlock;
import dev.tauri.jsgcore.common.blockstate.JSGProperties;
import dev.tauri.jsgcore.common.item.JSGBlockItem;
import dev.tauri.jsgcore.common.registry.CoreTabs;
import dev.tauri.jsgcore.common.registry.helper.RegistryObjectWrapper;
import dev.tauri.jsgtransporters.common.blockentity.lantean_transporter.LanteanTransporterBE;
import dev.tauri.jsgtransporters.common.blockentity.lantean_transporter.LanteanTransporterMemberBE;
import dev.tauri.jsgtransporters.common.item.lantean_transporter.LanteanTransporterScreenItem;
import dev.tauri.jsgtransporters.common.packet.JSGTPacketHandler;
import dev.tauri.jsgtransporters.common.packet.packets.LanteanTransporterGuiOpenToClient;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;
import java.util.function.Supplier;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class LanteanTransporterScreen extends AbstractLanteanTransporterBlock
        implements IItemBlock, SimpleWaterloggedBlock {
    public static final Properties SCREEN_PROPS = Properties.of()
            .explosionResistance(30f)
            .destroyTime(3f)
            .requiresCorrectToolForDrops()
            .noOcclusion();

    public LanteanTransporterScreen() {
        super(SCREEN_PROPS);
        this.registerDefaultState(
                defaultBlockState());
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
        pBuilder.add(BlockStateProperties.WATERLOGGED).add(JSGProperties.FACING_HORIZONTAL_PROPERTY);
        super.createBlockStateDefinition(pBuilder);
    }

    @Override
    public JSGBlockItem getItemBlock() {
        return new LanteanTransporterScreenItem(this, new Item.Properties(), getTabs());
    }

    public List<Supplier<RegistryObjectWrapper<CreativeModeTab>>> getTabs() {
        return List.of(CoreTabs.TAB_TRANSPORTATION);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        return defaultBlockState()
                .setValue(JSGProperties.FACING_HORIZONTAL_PROPERTY, pContext.getHorizontalDirection().getOpposite())
                .setValue(BlockStateProperties.WATERLOGGED,
                        pContext.getLevel().getFluidState(pContext.getClickedPos()).getType() == Fluids.WATER);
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

    @SuppressWarnings("deprecation")
    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand,
            BlockHitResult pHit) {
        if (!pLevel.isClientSide && pPlayer instanceof ServerPlayer sp
                && pHit.getDirection() == pState.getValue(JSGProperties.FACING_HORIZONTAL_PROPERTY)) {

            var be = (LanteanTransporterMemberBE) pLevel.getBlockEntity(pPos);
            if (be.getBasePos().map(pLevel::getBlockEntity).map(t -> ((LanteanTransporterBE) t).isMerged())
                    .orElse(false)) {
                JSGTPacketHandler.sendTo(new LanteanTransporterGuiOpenToClient(be.getBasePos().get()), sp);
                return InteractionResult.SUCCESS;
            }
        }
        return super.use(pState, pLevel, pPos, pPlayer, pHand, pHit);
    }
}
