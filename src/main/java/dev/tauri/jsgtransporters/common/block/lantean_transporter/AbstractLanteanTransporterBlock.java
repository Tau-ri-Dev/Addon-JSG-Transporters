package dev.tauri.jsgtransporters.common.block.lantean_transporter;

import dev.tauri.jsgcore.common.block.ITickableBEBlock;
import dev.tauri.jsgcore.common.block.JSGTabbedBlock;
import dev.tauri.jsgcore.common.blockstate.JSGProperties;
import dev.tauri.jsgtransporters.common.blockentity.lantean_transporter.LanteanTransporterBE;
import dev.tauri.jsgtransporters.common.blockentity.lantean_transporter.LanteanTransporterMemberBE;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.concurrent.atomic.AtomicReference;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public abstract class AbstractLanteanTransporterBlock extends JSGTabbedBlock implements EntityBlock {
    public AbstractLanteanTransporterBlock(Properties pProperties) {
        super(pProperties);
        registerDefaultState(defaultBlockState().setValue(JSGProperties.RENDER_BLOCK_PROPERTY, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(JSGProperties.RENDER_BLOCK_PROPERTY);
        super.createBlockStateDefinition(pBuilder);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new LanteanTransporterMemberBE(pPos, pState);
    }

    @Override
    @SuppressWarnings("deprecation")
    public RenderShape getRenderShape(BlockState blockState) {
        return (blockState.getValue(JSGProperties.RENDER_BLOCK_PROPERTY) ? RenderShape.MODEL : RenderShape.ENTITYBLOCK_ANIMATED);
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return (blockState.getValue(JSGProperties.RENDER_BLOCK_PROPERTY) ? getUnmergedShape(blockState, blockGetter, blockPos) : getMergedShape(blockState, blockGetter, blockPos));
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getVisualShape(BlockState blockState, BlockGetter pReader, BlockPos pPos, CollisionContext pContext) {
        return (blockState.getValue(JSGProperties.RENDER_BLOCK_PROPERTY) ? getUnmergedShape(blockState, pReader, pPos) : Shapes.empty());
    }

    protected abstract VoxelShape getUnmergedShape(BlockState pState, BlockGetter pLevel, BlockPos pPos);

    protected abstract VoxelShape getMergedShape(BlockState pState, BlockGetter pLevel, BlockPos pPos);

    @Override
    @ParametersAreNonnullByDefault
    @SuppressWarnings("deprecation")
    public boolean isPathfindable(BlockState state, BlockGetter world, BlockPos pos, PathComputationType type) {
        return false;
    }

    @Override
    @ParametersAreNonnullByDefault
    public void setPlacedBy(Level level, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity, ItemStack itemStack) {
        super.setPlacedBy(level, blockPos, blockState, livingEntity, itemStack);
        if (level.isClientSide) return;
        AtomicReference<BlockEntity> blockEntity = new AtomicReference<>(level.getBlockEntity(blockPos));
        if (blockEntity.get() instanceof LanteanTransporterMemberBE memberBE) {
            memberBE.getBasePos().ifPresent(basePos -> {
                blockEntity.set(level.getBlockEntity(basePos));
            });
        }
        if (blockEntity.get() instanceof LanteanTransporterBE lanteanTransporter) {
            //lanteanTransporter.updateContainerItemsByItemStack(itemStack);
            lanteanTransporter.getMergeHelper().updateMemberStateAndCheck(null);
        }
    }

    @Override
    @ParametersAreNonnullByDefault
    public void playerWillDestroy(Level level, BlockPos pos, BlockState blockState, Player player) {
        super.playerWillDestroy(level, pos, blockState, player);
        if (!level.isClientSide()) {
            AtomicReference<BlockEntity> blockEntity = new AtomicReference<>(level.getBlockEntity(pos));
            if (blockEntity.get() instanceof LanteanTransporterMemberBE memberBE) {
                memberBE.getBasePos().ifPresent(basePos -> {
                    blockEntity.set(level.getBlockEntity(basePos));
                });
            }
            if (blockEntity.get() instanceof LanteanTransporterBE lanteanTransporter) {
                lanteanTransporter.getMergeHelper().updateMemberStateAndCheck(false);
                /*.if (player.isCreative()) {
                    var drop = lanteanTransporter.getDropBaseBlock((ServerPlayer) player);
                    ItemHandlerHelper.spawnItemStack(level, pos, drop);
                }*/
                lanteanTransporter.onTransporterBroken();
            }
        }
    }

    @Override
    @ParametersAreNonnullByDefault
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        super.wasExploded(level, pos, explosion);
        if (!level.isClientSide()) {
            AtomicReference<BlockEntity> blockEntity = new AtomicReference<>(level.getBlockEntity(pos));
            if (blockEntity.get() instanceof LanteanTransporterMemberBE memberBE) {
                memberBE.getBasePos().ifPresent(basePos -> {
                    blockEntity.set(level.getBlockEntity(basePos));
                });
            }
            if (blockEntity.get() instanceof LanteanTransporterBE lanteanTransporter) {
                lanteanTransporter.getMergeHelper().updateMemberStateAndCheck(false);
                lanteanTransporter.onTransporterBroken();
            }
        }
    }
}
