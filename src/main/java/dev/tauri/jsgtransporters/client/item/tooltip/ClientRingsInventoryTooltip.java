package dev.tauri.jsgtransporters.client.item.tooltip;

import dev.tauri.jsgcore.common.helper.ItemEnergyHelper;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import dev.tauri.jsgcore.client.screen.util.GuiHelper;
import dev.tauri.jsgcore.client.texture.ITexture;
import dev.tauri.jsgcore.common.config.ingame.BEConfig;
import dev.tauri.jsgcore.common.power.JSGEnergyStorage;
import dev.tauri.jsgcore.common.power.general.SmallEnergyStorage;
import dev.tauri.jsgcore.common.util.CurrentRegistries;
import dev.tauri.jsgcore.common.util.ItemNBT;
import dev.tauri.jsgcore.common.util.JSGItemStackHandler;
import dev.tauri.jsgcore.mapping.JSGMapping;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.common.config.ingame.RingsConfigOptions;
import dev.tauri.jsgtransporters.common.energy.PowerUtils;
import dev.tauri.jsgtransporters.common.item.tooltip.ServerRingsInventoryTooltip;
import dev.tauri.jsgcore.common.util.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ClientRingsInventoryTooltip implements ClientTooltipComponent {
    public static final Identifier TEXTURE_LOCATION = JSGMapping.rl(JSGTransporters.MOD_ID, "textures/gui/container/transport_rings/itemstack.png");
    protected final ItemStack stack;

    public ClientRingsInventoryTooltip(ServerRingsInventoryTooltip serverTooltip) {
        stack = serverTooltip.stack();
    }

    @Override
    public int getHeight(Font font) {
        if (!ItemNBT.hasTag(stack)) return 0;
        return 57;
    }

    @Override
    public int getWidth(Font pFont) {
        if (!ItemNBT.hasTag(stack)) return 0;
        return 90;
    }

    @Override
    public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
        if (!ItemNBT.hasTag(stack)) return;
        GuiHelper.currentGraphics = graphics;
        var compound = ItemNBT.getOrCreateTag(stack);
        int offsetY = 0;
        var energyResult = new InventoryRenderEnergyResult(0, 0, 0);
        if (compound.contains("itemHandler")) {
            var handler = new JSGItemStackHandler(1);
            handler.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, CurrentRegistries.getOrThrow(), compound.getCompoundOrEmpty("itemHandler")));
            energyResult = renderInventory(font, x, y, graphics, handler, compound);
            offsetY += 44;
        }
        var energyStorage = PowerUtils.getRings(() -> {});
        if (compound.contains("energyStorage"))
            energyStorage.deserializeNBT(compound.getCompoundOrEmpty("energyStorage"));
        renderEnergyStorage(font, x, y + offsetY, graphics, energyResult, energyStorage);
    }

    protected void renderEnergyStorage(Font font, int x, int y, GuiGraphicsExtractor graphics, InventoryRenderEnergyResult inventoryRenderEnergyResult, SmallEnergyStorage energyStorage) {
        ITexture.bindTextureWithMc(TEXTURE_LOCATION);
        GuiHelper.drawModalRectWithCustomSizedTexture(x, y, 0, 44, 90, 7, 128, 128);

        var energyStored = energyStorage.getTrueEnergyStored() + inventoryRenderEnergyResult.additionalEnergy();
        var maxEnergyStored = energyStorage.getTrueMaxEnergyStored() + inventoryRenderEnergyResult.additionalCapacity();
        var blockedSlots = inventoryRenderEnergyResult.blockedOutSlots();

        var maxWidth = 87;
        for (int i = 2; i >= (3 - blockedSlots); i--) {
            maxWidth -= 22;
            GuiHelper.drawModalRectWithCustomSizedTexture(x + 23 + (22 * i), y + 1, 0, 52, 22, 5, 128, 128);
        }
        int width = Math.round((energyStored / (float) maxEnergyStored * maxWidth));
        GuiHelper.drawGradientRect(x + 1, y + 1, x + 1 + width, y + 6, 0xffcc2828, 0xff731616);
    }

    protected InventoryRenderEnergyResult renderInventory(Font font, int x, int y, GuiGraphicsExtractor graphics, JSGItemStackHandler itemStackHandler, CompoundTag compound) {
        int capacitorsCount = 3;
        int maxCapacitors = 3;
        long additionalEnergy = 0;
        long additionalCapacity = 0;
        if (compound.contains("config")) {
            try {
                var config = new BEConfig(() -> {
                }, RingsConfigOptions.Common.HOLDER);
                config.deserializeNBT(compound.getCompoundOrEmpty("config"));
                var capsMaybe = config.getValue(RingsConfigOptions.Common.MAX_CAPACITORS);
                if (capsMaybe.isPresent())
                    maxCapacitors = capsMaybe.get();
            } catch (Exception ignored) {
            }
        }
        if (itemStackHandler.getSize() > 0) {
            capacitorsCount = 0;
            // inventory background
            ITexture.bindTextureWithMc(TEXTURE_LOCATION);
            GuiHelper.drawModalRectWithCustomSizedTexture(x, y, 0, 0, 90, 40, 128, 128);
            for (int i = 2; i >= maxCapacitors; i--) {
                // blocked slots
                GuiHelper.drawModalRectWithCustomSizedTexture(x + 1 + (18 * i), y + 23, 0, 58, 16, 16, 128, 128);
            }
            for (int slot = 0; slot < itemStackHandler.getSize(); slot++) {
                var item = itemStackHandler.getStackInSlot(slot);
                // pages slots are ignored here - not rendered
                if (slot < 4) {
                    // upgrades
                    renderItemStack(item, x + 18 * slot, y, graphics, font, slot);
                } else if (slot < 7) {
                    // capacitors
                    renderItemStack(item, x + 18 * (slot - 4), y + 22, graphics, font, slot);
                    var energyCap = ItemEnergyHelper.getStorage(item);
                    if (energyCap instanceof JSGEnergyStorage energyStorage) {
                        additionalEnergy += energyStorage.getTrueEnergyStored();
                        additionalCapacity += energyStorage.getTrueMaxEnergyStored();
                        capacitorsCount++;
                    }
                } else if (slot == 10) {
                    // biome overlay slot
                    renderItemStack(item, x + 72, y + 22, graphics, font, slot);
                }
            }
        }
        if (capacitorsCount > 3) capacitorsCount = 3;
        return new InventoryRenderEnergyResult(additionalEnergy, additionalCapacity, 3 - capacitorsCount);
    }

    protected void renderItemStack(ItemStack item, int x, int y, GuiGraphicsExtractor graphics, Font font, int slot) {
        graphics.item(item, x + 1, y + 1, slot);
        graphics.itemDecorations(font, item, x + 1, y + 1);
    }

    public record InventoryRenderEnergyResult(long additionalEnergy, long additionalCapacity, int blockedOutSlots) {
    }
}
