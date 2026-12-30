package dev.tauri.jsgtransporters.common.state.renderer;

import dev.tauri.jsgcore.common.entity.State;
import io.netty.buffer.ByteBuf;

public class LanteanTransporterRendererState extends State {
    public long doorAnimationStart;
    public boolean doorIsAnimating;
    public long screenCoverAnimationStart;
    public boolean screenCoverIsAnimating;
    public long accessPanelAnimationStart;
    public boolean accessPanelIsAnimating;

    public LanteanTransporterRendererState() {
    }

    public LanteanTransporterRendererState(long doorAnimationStart, boolean doorIsAnimating,
            long screenCoverAnimationStart, boolean screenCoverIsAnimating, long accessPanelAnimationStart,
            boolean accessPanelIsAnimating) {
        this.doorAnimationStart = doorAnimationStart;
        this.doorIsAnimating = doorIsAnimating;
        this.screenCoverAnimationStart = screenCoverAnimationStart;
        this.screenCoverIsAnimating = screenCoverIsAnimating;
        this.accessPanelAnimationStart = accessPanelAnimationStart;
        this.accessPanelIsAnimating = accessPanelIsAnimating;
    }

    public double getDoorAnimationTick(long ticks, float partialTicks) {
        if (!doorIsAnimating)
            return 0;
        var tick = (((double) ticks + (double) partialTicks) - (double) doorAnimationStart);
        if (tick > 20) {
            doorIsAnimating = false;
            return 0;
        }
        return tick;
    }

    public double getScreenCoverAnimationTick(long ticks, float partialTicks) {
        if (!screenCoverIsAnimating)
            return 0;
        var tick = (((double) ticks + (double) partialTicks) - (double) screenCoverAnimationStart);
        if (tick > 20) {
            screenCoverIsAnimating = false;
            return 0;
        }
        return tick;
    }

    public double getAccessPanelAnimationTick(long ticks, float partialTicks) {
        if (!accessPanelIsAnimating)
            return 0;
        var tick = (((double) ticks + (double) partialTicks) - (double) accessPanelAnimationStart);
        if (tick > 20) {
            accessPanelIsAnimating = false;
            return 0;
        }
        return tick;
    }

    public void startDoorAnimation(long time) {
        doorIsAnimating = true;
        doorAnimationStart = time;
    }

    public void startScreenCoverAnimation(long time) {
        screenCoverIsAnimating = true;
        screenCoverAnimationStart = time;
    }

    public void startAccessPanelAnimation(long time) {
        accessPanelIsAnimating = true;
        accessPanelAnimationStart = time;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        doorIsAnimating = buf.readBoolean();
        doorAnimationStart = buf.readLong();
        screenCoverIsAnimating = buf.readBoolean();
        screenCoverAnimationStart = buf.readLong();
        accessPanelIsAnimating = buf.readBoolean();
        accessPanelAnimationStart = buf.readLong();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(doorIsAnimating);
        buf.writeLong(doorAnimationStart);
        buf.writeBoolean(screenCoverIsAnimating);
        buf.writeLong(screenCoverAnimationStart);
        buf.writeBoolean(accessPanelIsAnimating);
        buf.writeLong(accessPanelAnimationStart);
    }

}
