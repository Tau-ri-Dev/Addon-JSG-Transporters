package dev.tauri.jsgtransporters.client.screen.lantean_transporter;

import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

import dev.tauri.jsgcore.mapping.JSGMapping;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.common.blockentity.lantean_transporter.LanteanTransporterBE;
import dev.tauri.jsgtransporters.common.lantean_transporter.LanteanTransporterData;
import dev.tauri.jsgtransporters.common.packet.JSGTPacketHandler;
import dev.tauri.jsgtransporters.common.packet.packets.LanteanTranporterDataRequestPacketToServer;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class LanteanTransporterGUI extends Screen {

    public static final ResourceLocation BACKGROUND_TEXTURE = JSGMapping.rl(JSGTransporters.MOD_ID, "textures/gui/lantean_transporter.png");

    @Nonnull
    public final Player player;
    @Nonnull
    public final ClientLevel level;


    private final TabManager tabManager = new TabManager(this::addRenderableWidget, this::removeWidget);

    public final int xSize;
    public final int ySize;
    public final int xInnerSize;
    public final int yInnerSize;

    public int guiLeft;
    public int guiInnerLeft;
    public int guiTop;
    public int guiInnerTop;

    public LanteanTransporterData data = null;


    public void setData(LanteanTransporterData data) {
        this.data = data;
    }


    public LanteanTransporterGUI(Player player, ClientLevel level, BlockPos transporterPos) {
        super(net.minecraft.network.chat.Component.translatable("gui.lantean_transporter.name"));
        this.player = player;
        this.level = level;
        this.xSize = 512;
        this.xInnerSize = xSize - 6;
        this.ySize = 256;
        this.yInnerSize = ySize - 6;
        var transporter = Optional.of(transporterPos).map(this.level::getBlockEntity).flatMap(t -> {
            if (t instanceof LanteanTransporterBE casted) {
                return Optional.ofNullable(casted);
            }
            return Optional.empty();
        }).orElseThrow();
        JSGTPacketHandler.sendToServer(new LanteanTranporterDataRequestPacketToServer(transporter.getNetworkPos()));
    }

}
