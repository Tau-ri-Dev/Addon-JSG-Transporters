package dev.tauri.jsgtransporters.client.screen;

import dev.tauri.jsgcore.common.helper.ItemEnergyHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import dev.tauri.jsgcore.client.loader.texture.Texture;
import dev.tauri.jsgcore.client.screen.tab.ITab;
import dev.tauri.jsgcore.client.screen.tab.TabSideEnum;
import dev.tauri.jsgcore.client.screen.tab.TabbedContainerScreen;
import dev.tauri.jsgcore.client.screen.tab.tabs.Tab;
import dev.tauri.jsgcore.client.screen.tab.tabs.TabAddress;
import dev.tauri.jsgcore.client.screen.tab.tabs.TabBiomeOverlay;
import dev.tauri.jsgcore.client.screen.tab.tabs.TabConfig;
import dev.tauri.jsgcore.client.screen.util.GuiHelper;
import dev.tauri.jsgcore.common.forgeutil.SlotHandler;
import dev.tauri.jsgcore.common.packet.JSGCorePacketHandler;
import dev.tauri.jsgcore.common.packet.packets.SaveConfigToServer;
import dev.tauri.jsgcore.common.power.JSGEnergyStorage;
import dev.tauri.jsgcore.common.power.general.LargeEnergyStorage;
import dev.tauri.jsgcore.common.symbol.SymbolType;
import dev.tauri.jsgcore.common.util.I18n;
import dev.tauri.jsgcore.mapping.JSGMapping;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.client.screen.tab.TabTRSettings;
import dev.tauri.jsgtransporters.common.inventory.RingsContainer;
import dev.tauri.jsgtransporters.common.packet.JSGTPacketHandler;
import dev.tauri.jsgtransporters.common.packet.packets.SaveRingsSettingsToServer;
import dev.tauri.jsgtransporters.common.registry.JSGTSymbolUsages;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static dev.tauri.jsgcore.client.screen.util.GuiHelper.*;

public class RingsGui extends TabbedContainerScreen<RingsContainer> {
    public static final Identifier BACKGROUND_TEXTURE = JSGMapping.rl(JSGTransporters.MOD_ID, "textures/gui/container/transport_rings/gui.png");
    private final Map<SymbolType<?>, TabAddress> addressTabs = new LinkedHashMap<>();

    private final BlockPos pos;
    private TabConfig configTab;
    private TabBiomeOverlay overlayTab;
    private TabTRSettings ringsSettings;

    private long energyStored;
    private long energyStoredInternally;
    private long maxEnergyStored;

    public RingsGui(RingsContainer container, Inventory pPlayerInventory, Component pTitle) {
        super(container, pPlayerInventory, pTitle, 176, 173);

        this.pos = container.ringsTile.getBlockPos();
    }

    @Override
    public void init() {
        super.init();
        int ii = 0;
        for (var tab : addressTabs.values()) {
            if (ii + 7 == 10) ii++;
            menu.slots.set(ii + 7, tab.createAndSaveSlot((SlotHandler) menu.getSlot(ii + 7)));
            ii++;
        }
        menu.slots.set(10, overlayTab.createAndSaveSlot((SlotHandler) menu.getSlot(10)));
    }

    @Override
    protected void initTabs(List<Tab> tabs) {
        int i = 0;
        for (SymbolType<?> type : SymbolType.values(JSGTSymbolUsages.RINGS.get())) {
            ITab.ITabBuilder tab = TabAddress.builder()
                    .setAddressProvider(menu.ringsTile)
                    .setSymbolType(type)
                    .setProgressColor(0x98BCF9)
                    .setGuiSize(imageWidth, imageHeight)
                    .setGuiPosition(leftPos, topPos)
                    .setTabPosition(-21, 11 + 22 * i)
                    .setOpenX(-128)
                    .setHiddenX(-6)
                    .setTabSize(128, 113)
                    .setTabTitle(I18n.format("gui.transportrings." + type.getId().toString().replace(":", ".") + "_address"))
                    .setTabSide(TabSideEnum.LEFT);
            tab = type.finalizeAddressTab(tab);
            addressTabs.put(type, (TabAddress) ((TabAddress) tab.build()).setMenu(menu));
            i++;
        }

        configTab = createConfigTab(menu.ringsTile.getConfig(), imageWidth, imageHeight, leftPos, topPos);
        ringsSettings = (TabTRSettings) TabTRSettings.builder()
                .setParams(menu.ringsTile.getRingsName(), menu.ringsTile.getVerticalOffset())
                .setGuiSize(imageWidth, imageHeight)
                .setGuiPosition(leftPos, topPos)
                .setTabPosition(176 - 107, 2)
                .setOpenX(176)
                .setHiddenX(54)
                .setTabSize(128, 68)
                .setTabTitle(I18n.format("gui.transportrings.parameters"))
                .setTabSide(TabSideEnum.RIGHT)
                .setTexture(BACKGROUND_TEXTURE, 512)
                .setBackgroundTextureLocation(176, 113)
                .setIconRenderPos(107, 5)
                .setIconSize(22, 22)
                .setIconTextureLocation(304, 0).build();


        overlayTab = createOverlayTab(imageWidth, imageHeight, leftPos, topPos);
        overlayTab.setMenu(menu);
        configTab.setOnTabClose(this::saveConfig);

        tabs.addAll(addressTabs.values());
        tabs.add(configTab);

        tabs.add(overlayTab);
        tabs.add(ringsSettings);
    }


    @Override
    public void extractBackground(@Nonnull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(graphics, mouseX, mouseY, partialTicks);
        GuiHelper.currentGraphics = graphics;

        if (menu.ringsTile.getConfig().getOptions().size() != configTab.getConfig().getOptions().size())
            configTab.updateConfig(menu.ringsTile.getConfig(), true);
        renderTabsBg(graphics, mouseX, mouseY);

        Texture.bindTextureWithMc(BACKGROUND_TEXTURE);
        GuiHelper.setColor(1, 1, 1, 1);
        drawModalRectWithCustomSizedTexture(leftPos, topPos, 0, 0, imageWidth, imageHeight, 512, 512);

        // Draw cross on inactive capacitors
        for (int i = 0; i < 3 - menu.ringsTile.getSupportedCapacitors(); i++) {
            drawModalRectWithCustomSizedTexture(leftPos + 151 - 18 * i, topPos + 27, 24, 180, 16, 16, 512, 512);
        }

        int energyBarMaxWidth = 156;
        int currentIndex = 3;
        for (int i = 4; i < 7; i++) {
            var energyStorage = ItemEnergyHelper.getStorage(menu.getSlot(i).getItem());
            if (energyStorage != null)
                continue;
            energyBarMaxWidth -= 39;
            drawModalRectWithCustomSizedTexture(leftPos + 10 + 39 * currentIndex--, topPos + 69, 0, 173, 39, 6, 512, 512);
        }

        int width = maxEnergyStored == 0 ? 0 : Math.round((JSGEnergyStorage.getEnergyPercent(energyStored, maxEnergyStored) * energyBarMaxWidth));
        int widthInternal = maxEnergyStored == 0 ? 0 : Math.round((JSGEnergyStorage.getEnergyPercent(energyStoredInternally, maxEnergyStored) * energyBarMaxWidth));
        drawGradientRect(leftPos + 10, topPos + 69, leftPos + 10 + width, topPos + 69 + 6, 0xffcc2828, 0xff731616);
        drawGradientRect(leftPos + 10, topPos + 69 + 3, leftPos + 10 + widthInternal, topPos + 69 + 6, 0xffCDBC29, 0xff707316);

        // Draw ancient title
        /*int[] pos = menu.ringsTile.getSymbolType().getAncientTitlePos();
        drawModalRectWithCustomSizedTexture(leftPos + 137, topPos + 4, pos[0], pos[1], 35, 8, 512, 512);*/

        boolean drawICFirstCable = false;

        // Draw cables
        for (int i = 0; i < 7; i++) {
            if (menu.getSlot(i).hasItem()) {
                if (i < 4) drawICFirstCable = true;
                // render activated wires/cables
                switch (i) {
                    // upgrades
                    case 0:
                        drawModalRectWithCustomSizedTexture(leftPos + 16, topPos + 44, 11, 239, 32 - 10, 254 - 238, 512, 512);
                        break;
                    case 1:
                        drawModalRectWithCustomSizedTexture(leftPos + 34, topPos + 44, 7, 237, 4, 10, 512, 512);
                        break;
                    case 2:
                        drawModalRectWithCustomSizedTexture(leftPos + 50, topPos + 44, 2, 237, 4, 10, 512, 512);
                        break;
                    case 3:
                        drawModalRectWithCustomSizedTexture(leftPos + 50, topPos + 44, 0, 255, 22, 270 - 254, 512, 512);
                        break;

                    // capacitors
                    case 4:
                        drawModalRectWithCustomSizedTexture(leftPos + 121, topPos + 44, 0, 225, 14, 236 - 224, 512, 512);
                        break;
                    case 5:
                        drawModalRectWithCustomSizedTexture(leftPos + 139, topPos + 44, 14, 225, 4, 230 - 224, 512, 512);
                        break;
                    case 6:
                        drawModalRectWithCustomSizedTexture(leftPos + 147, topPos + 44, 18, 225, 31 - 17, 238 - 224, 512, 512);
                        break;
                    default:
                        break;
                }
            }
        }

        // render cables from 1. IC to power line
        if (drawICFirstCable) {
            drawModalRectWithCustomSizedTexture(leftPos + 41, topPos + 62, 0, 239, 2, 6, 512, 512);
            drawModalRectWithCustomSizedTexture(leftPos + 45, topPos + 62, 11, 239, 2, 6, 512, 512);
        }
    }

    @Override
    public void extractRenderState(@Nonnull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        boolean hasAddressUpgrade = false;

        for (var entry : addressTabs.entrySet()) {
            entry.getValue().setVisible(false);
        }

        for (int i = 0; i < 4; i++) {
            ItemStack itemStack = menu.getSlot(i).getItem();

            if (!itemStack.isEmpty()) {
                for (var entry : addressTabs.entrySet()) {
                    if (itemStack.getItem() == entry.getKey().getGlyphUpgrade()) {
                        entry.getValue().setVisible(true);
                    }
                }
            }
        }

        for (var entry : addressTabs.entrySet()) {
            entry.getValue().setMaxSymbols(entry.getKey().getMaxSymbolsDisplay(hasAddressUpgrade));
        }
        configTab.setVisible(menu.hasCreative);

        LargeEnergyStorage energyStorageInternal = menu.ringsTile.getEnergyStorage();
        energyStorageInternal.clearStorages();
        energyStoredInternally = energyStorageInternal.getTrueEnergyStored();

        for (int i = 4; i < 7; i++) {
            var energyStorage = ItemEnergyHelper.getStorage(menu.getSlot(i).getItem());

            if (energyStorage == null)
                continue;
            energyStorageInternal.addStorage(energyStorage);
        }

        energyStored = energyStorageInternal.getTrueEnergyStored();
        maxEnergyStored = energyStorageInternal.getTrueMaxEnergyStored();

        for (int i = 7; i < 11; i++) {
            Tab.SlotTab slot = ((Tab.SlotTab) menu.getSlot(i)).updatePos();
            slot.setSlotIndex(i);
            menu.slots.set(i, slot);
        }

        super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
    }

    @Override
    protected void extractLabels(@Nonnull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        String caps = I18n.format("gui.transportrings.energy_crystals");
        graphics.text(font, caps, this.imageWidth - 8 - font.width(caps), 16, 0xFF404040, false);

        String energyPercent = String.format("%.2f", energyStored / (float) maxEnergyStored * 100) + " %";
        graphics.text(font, energyPercent, this.imageWidth - 8 - font.width(energyPercent), 79, 0xFF404040, false);

        graphics.text(font, I18n.format("gui.upgrades"), 8, 16, 0xFF404040, false);
        graphics.text(font, I18n.format("container.inventory"), 8, imageHeight - 96 + 2, 0xFF404040, false);

        renderTabsFg(graphics, mouseX, mouseY);

        long transferred = menu.ringsTile.getEnergyTransferredLastTick();
        ChatFormatting transferredFormatting = ChatFormatting.GRAY;
        String transferredSign = "";

        if (transferred > 0) {
            transferredFormatting = ChatFormatting.GREEN;
            transferredSign = "+";
        } else if (transferred < 0) {
            transferredFormatting = ChatFormatting.RED;
        }

        if (isPointInRegion(10, 69, 156, 6, mouseX - leftPos, mouseY - topPos)) {
            List<String> power = new ArrayList<>();
            power.add(I18n.format("gui.energyBuffer"));
            power.add(ChatFormatting.GRAY + JSGEnergyStorage.energyToString(energyStored, maxEnergyStored));
            power.add(transferredFormatting + transferredSign + String.format("%,d FE/t", transferred));
            drawHoveringText(graphics, font, power, mouseX, mouseY);
        }
    }

    @Override
    public void onClose() {
        saveConfig();
        saveSettings();
        super.onClose();
    }

    private void saveConfig() {
        JSGCorePacketHandler.sendToServer(new SaveConfigToServer(pos, configTab.config));
        menu.ringsTile.setConfig(configTab.getConfig());
    }

    private void saveSettings() {
        var offset = 2;
        try {
            offset = Integer.parseInt(ringsSettings.distanceTextField.getValue());
        } catch (Exception ignored) {
        }
        var name = ringsSettings.nameTextField.getValue();
        JSGTPacketHandler.sendToServer(new SaveRingsSettingsToServer(pos, name, offset));
        menu.ringsTile.setVerticalOffset(offset);
        menu.ringsTile.renameRings(name);
    }
}
