package dev.tauri.jsgtransporters.client.screen.lantean_transporter;

import java.util.Arrays;
import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

import com.mojang.blaze3d.systems.RenderSystem;

import dev.tauri.jsgcore.client.screen.util.GuiHelper;
import dev.tauri.jsgcore.client.texture.ITexture;
import dev.tauri.jsgcore.common.helper.JSGMinecraftHelper;
import dev.tauri.jsgcore.common.util.JSGAxisAlignedBB;
import dev.tauri.jsgcore.mapping.JSGMapping;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.client.screen.lantean_transporter.element.LTNetworkTabBar;
import dev.tauri.jsgtransporters.client.screen.lantean_transporter.tabs.INetworkTab;
import dev.tauri.jsgtransporters.client.screen.lantean_transporter.tabs.NetworkTab;
import dev.tauri.jsgtransporters.client.screen.lantean_transporter.tabs.NetworkUnavailableTab;
import dev.tauri.jsgtransporters.common.blockentity.lantean_transporter.LanteanTransporterBE;
import dev.tauri.jsgtransporters.common.helpers.TeleportHelper;
import dev.tauri.jsgtransporters.common.lantean_transporter.LanteanTransporterData;
import dev.tauri.jsgtransporters.common.lantean_transporter.network.LanteanTransporterPos;
import dev.tauri.jsgtransporters.common.packet.JSGTPacketHandler;
import dev.tauri.jsgtransporters.common.packet.packets.LanteanTransporterDataRequestPacketToServer;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import static dev.tauri.jsgcore.client.screen.util.GuiHelper.drawModalRectWithCustomSizedTexture;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class LanteanTransporterGUI extends Screen {

    public static final ResourceLocation BACKGROUND_TEXTURE = JSGMapping.rl(JSGTransporters.MOD_ID,
            "textures/gui/lantean_transporter/lantean_transporter.png");

    @Nonnull
    public final Player player;
    @Nonnull
    public final ClientLevel level;
    @Nonnull
    public final LanteanTransporterPos transporterPos;

    private final TabManager tabManager = new TabManager(this::addRenderableWidget, this::removeWidget);

    public final int xSize;
    public final int ySize;
    public final int xInnerSize;
    public final int yInnerSize;

    public int guiLeft;
    public int guiInnerLeft;
    public int guiTop;
    public int guiInnerTop;

    protected LTNetworkTabBar networkTabBar;

    public LanteanTransporterData data = new LanteanTransporterData();
    private INetworkTab[] tabs = new INetworkTab[3];

    public void setData(LanteanTransporterData data) {
        var oldData = this.data;
        this.data = data;
        if (!Arrays.equals(oldData.networks, data.networks)) {
            recomputeTabs();
        }
        for (var tab : tabs) {
            tab.reloadNetwork();
        }
    }

    public LanteanTransporterGUI(Player player, ClientLevel level, BlockPos transporterPos) {
        super(net.minecraft.network.chat.Component.translatable("gui.lantean_transporter.name"));
        this.player = player;
        this.level = level;
        this.xSize = 512;
        this.xInnerSize = xSize - 6;
        this.ySize = 256;
        this.yInnerSize = ySize - 4 - 16;
        var transporter = Optional.of(transporterPos).map(this.level::getBlockEntity).flatMap(t -> {
            if (t instanceof LanteanTransporterBE casted) {
                return Optional.ofNullable(casted);
            }
            return Optional.empty();
        }).orElseThrow();
        this.transporterPos = transporter.getNetworkPos();
        requestTransporterData();
    }

    public void requestTransporterData() {
        JSGTPacketHandler.sendToServer(new LanteanTransporterDataRequestPacketToServer(transporterPos));
    }

    public void recomputeTabs() {
        JSGTransporters.logger.debug("Recomputing tabs with networks: {}", (Object) data.networks);
        var seletedTab = Optional.ofNullable(networkTabBar).map(t -> t.selectedTab).orElse(0);
        removeWidget(networkTabBar);
        var builder = LTNetworkTabBar.builder(this.tabManager, this.guiInnerLeft, this.guiTop + this.ySize,
                this.xInnerSize);
        for (int i = 0; i < data.networks.length; i++) {
            INetworkTab tab = new NetworkUnavailableTab(this);
            if (data.networks[i] != null) {
                tab = new NetworkTab(this, data.networks[i],
                        Optional.ofNullable(data.connectedNetworks.get(data.networks[i])).orElse("Unknown"));
            }
            tabs[i] = tab;
            builder.addTabs(tab);
        }
        this.networkTabBar = builder.build();
        addRenderableWidget(networkTabBar);
        this.networkTabBar.selectTab(seletedTab, false);
        repositionElements();
    }

    public boolean isValid() {
        final AABB volume = Optional.of(transporterPos.transporterPos).map(this.level::getBlockEntity).flatMap(t -> {
            if (t instanceof LanteanTransporterBE casted) {
                return Optional.ofNullable(casted);
            }
            return Optional.empty();
        }).map(LanteanTransporterBE::getVolume)
                .map(v -> new JSGAxisAlignedBB(v.backLeftTop().getCenter(), v.frontRightBottom().getCenter()).grow(0.5,
                        0.5, 0.5))
                .orElse(null);
        if (volume != null && volume.contains(player.getEyePosition())) {
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!isValid()) {
            onClose();
            return;
        }
        this.tabManager.tickCurrent();
        if (JSGMinecraftHelper.getPlayerTickClientSide() % 20 == 0) {
            requestTransporterData();
        }
    }

    @Override
    public void resize(Minecraft pMinecraft, int pWidth, int pHeight) {
        super.resize(pMinecraft, pWidth, pHeight);
        clearWidgets();
        init();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        super.init();
        if (!isValid()) {
            onClose();
            return;
        }
        this.guiLeft = (this.width - this.xSize) / 2;
        this.guiTop = (this.height - this.ySize) / 2;
        this.guiInnerLeft = this.guiLeft + 4;
        this.guiInnerTop = this.guiTop + 16;
        recomputeTabs();
    }

    @Override
    public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        GuiHelper.currentStack = pGuiGraphics.pose();
        renderBackground(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
    }

    private void renderBackground(GuiGraphics graphics, int pMouseX, int pMouseY, float pPartialTick) {
        renderBackground(graphics);
        ITexture.bindTextureWithMc(BACKGROUND_TEXTURE);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        drawModalRectWithCustomSizedTexture(guiLeft, guiTop, 0, 0, xSize, ySize, 512, 512);
    }

    @Override
    protected void repositionElements() {
        if (networkTabBar != null) {
            networkTabBar.setWidth(xInnerSize);
            networkTabBar.arrangeElements();
            ScreenRectangle screenRect = new ScreenRectangle(guiInnerLeft, guiInnerTop, xInnerSize, yInnerSize);
            tabManager.setTabArea(screenRect);
        }
    }

    @Override
    public boolean keyPressed(int pKeyCode, int pScanCode, int pModifiers) {
        if (networkTabBar != null && this.networkTabBar.keyPressed(pKeyCode)) {
            return true;
        } else if (super.keyPressed(pKeyCode, pScanCode, pModifiers)) {
            return true;
        }
        return pKeyCode == 257 || pKeyCode == 335;
    }

}
