package dev.tauri.jsgtransporters.common.blockentity.lantean_transporter;

import dev.tauri.jsgcore.common.blockentity.JSGBlockEntity;
import dev.tauri.jsgtransporters.common.registry.JSGTBlockEntities;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Optional;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class LanteanTransporterMemberBE extends JSGBlockEntity {
    @Nullable
    protected BlockPos basePos = null;

    public LanteanTransporterMemberBE(BlockPos pPos, BlockState pBlockState) {
        super(JSGTBlockEntities.LANTEAN_TRANSPORTER_MEMBER_BE.get(), pPos, pBlockState);
    }

    public void setBaseTile(@Nullable BlockPos pos) {
        basePos = pos;
        setChanged();
    }

    public Optional<BlockPos> getBasePos() {
        return Optional.ofNullable(basePos);
    }

    @Override
    protected void saveAdditional(CompoundTag compound) {
        super.saveAdditional(compound);
        if (basePos != null)
            compound.putLong("basePos", basePos.asLong());
    }

    @Override
    public void load(CompoundTag compound) {
        super.load(compound);
        if (compound.contains("basePos"))
            basePos = BlockPos.of(compound.getLong("basePos"));
    }
}
