package dev.tauri.jsgtransporters.common.item.lantean_transporter;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import javax.annotation.Nullable;

import dev.tauri.jsgcore.common.helper.ItemHelper;
import dev.tauri.jsgcore.common.item.JSGUpgradeItem;
import dev.tauri.jsgcore.common.registry.CoreFonts;
import dev.tauri.jsgcore.common.registry.CoreTabs;
import dev.tauri.jsgcore.common.util.I18n;
import dev.tauri.jsgtransporters.common.blockentity.lantean_transporter.LanteanTransporterBE.LanteanTransporterUpgradeEnum;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class LanteanTransporterNetworkCrystal extends JSGUpgradeItem {

    public static final String network_tag_name = "network_id";

    public LanteanTransporterNetworkCrystal() {
        super(new Properties(), List.of(CoreTabs.TAB_UPGRADES), () -> LanteanTransporterUpgradeEnum.NETWORK_FILTER);
    }

    @Nullable 
    public static UUID getNetworkIdFromStack(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.hasUUID(network_tag_name)) {
            return tag.getUUID(network_tag_name);
        }
        return null;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        ItemStack stack = pPlayer.getItemInHand(pUsedHand);
        if (getNetworkIdFromStack(stack) != null) {
            return InteractionResultHolder.pass(stack);
        }
        if (!pLevel.isClientSide) {
            CompoundTag tag = stack.getOrCreateTag();
            tag.putUUID(network_tag_name, UUID.randomUUID());
        }
        return InteractionResultHolder.sidedSuccess(stack, pLevel.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents,
            TooltipFlag pIsAdvanced) {
        ItemHelper.applyGenericToolTip(getDescriptionId(), pTooltipComponents, pIsAdvanced);

        UUID networkId = getNetworkIdFromStack(pStack);
        if (networkId != null) {
            pTooltipComponents.add(Component.translatable(getDescriptionId() + ".tooltip.id", Component.literal(networkId.toString()).withStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW).withFont(CoreFonts.ANCIENT_FONT))));
        } else {
            pTooltipComponents.addAll(I18n.getAdvancedTooltip(getDescriptionId() + ".tooltip.id.not_set", (i, line) -> line).formatLines());
        }
        super.appendHoverText(pStack, pLevel, pTooltipComponents, pIsAdvanced);
    }


}