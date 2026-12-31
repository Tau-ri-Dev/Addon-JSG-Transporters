package dev.tauri.jsgtransporters.common.packet.packets;

import dev.tauri.jsgtransporters.client.screen.lantean_transporter.LanteanTransporterGUI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

public class LanteanTransporterGuiOpenHandler {
    public static void openGui(BlockPos pos) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;
        Minecraft.getInstance().setScreen(new LanteanTransporterGUI(player, (ClientLevel) player.level(), pos));
    }
}
