package dev.tauri.jsgtransporters.common.blockentity.lantean_transporter;

import org.jetbrains.annotations.NotNull;

import dev.tauri.jsgcore.common.blockentity.IStateProvider;
import dev.tauri.jsgcore.common.blockentity.ITickable;
import dev.tauri.jsgcore.common.entity.State;
import dev.tauri.jsgcore.common.entity.StateType;
import dev.tauri.jsgtransporters.client.renderer.blockentity.lantean_transporter.LanteanTransporterRenderState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.INBTSerializable;

/**
 * LanteanTransporterStateManager
 */
public class LanteanTransporterStateManager implements INBTSerializable<CompoundTag>, IStateProvider, ITickable {

    @Override
    public void tick(@NotNull Level arg0) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'tick'");
    }

    @Override
    public State createState(StateType arg0) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createState'");
    }

    @Override
    public State getState(StateType arg0) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getState'");
    }

    @Override
    public void requestState(StateType arg0) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'requestState'");
    }

    @Override
    public void sendState(StateType arg0, State arg1) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'sendState'");
    }

    @Override
    public void setState(StateType arg0, State arg1) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setState'");
    }

    @Override
    public CompoundTag serializeNBT() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'serializeNBT'");
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deserializeNBT'");
    }

    public <S extends LanteanTransporterRenderState> S getRendererStateClient() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getRendererStateClient'");
    }

}
