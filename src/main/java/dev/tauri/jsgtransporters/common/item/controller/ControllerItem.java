package dev.tauri.jsgtransporters.common.item.controller;

import dev.tauri.jsgcore.common.helper.ItemHelper;
import dev.tauri.jsgcore.common.item.JSGBlockItem;
import dev.tauri.jsgcore.common.registry.CoreTabs;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

public abstract class ControllerItem extends JSGBlockItem {
    public ControllerItem(Block pBlock) {
        super(pBlock, new Item.Properties(), List.of(CoreTabs.TAB_TRANSPORTATION));
    }

    @Override
    @ParametersAreNonnullByDefault
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        ItemHelper.applyGenericToolTip(this.getDescriptionId(), tooltipComponents, tooltipFlag);
    }
}
