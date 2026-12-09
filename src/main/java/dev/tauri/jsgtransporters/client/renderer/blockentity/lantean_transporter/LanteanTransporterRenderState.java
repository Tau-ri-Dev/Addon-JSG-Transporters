package dev.tauri.jsgtransporters.client.renderer.blockentity.lantean_transporter;

import dev.tauri.jsgcore.common.entity.State;
import dev.tauri.jsgtransporters.common.lantean_transporter.EnumLanteanTransporterState;
import dev.tauri.jsgtransporters.common.state.renderer.LanteanTransporterRendererState;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;

/**
 * LanteanTransporterRenderState
 */
public class LanteanTransporterRenderState extends State{
    

    public LanteanTransporterRenderState() {
    }

    protected LanteanTransporterRenderState(LanteanTransporterRenderStateBuilder builder) {
    }

    private BlockPos pos;

    public LanteanTransporterRenderState initClient(BlockPos pos) {
        this.pos = pos;
        return this;
    }

    @Override
    public void fromBytes(ByteBuf arg0) {
        // TODO Auto-generated method stub
    }

    @Override
    public void toBytes(ByteBuf arg0) {
        // TODO Auto-generated method stub
    }

    public static class LanteanTransporterRenderStateBuilder {
        private EnumLanteanTransporterState transporterState;

        public LanteanTransporterRenderStateBuilder setTransporterState(EnumLanteanTransporterState transporterState) {
            this.transporterState = transporterState;
            return this;
        }

        public LanteanTransporterRenderState build() {
            return new LanteanTransporterRenderState(this);
        }
    }
}
