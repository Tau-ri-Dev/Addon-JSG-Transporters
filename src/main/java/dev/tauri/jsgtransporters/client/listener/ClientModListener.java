package dev.tauri.jsgtransporters.client.listener;

import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import dev.tauri.jsgtransporters.common.registry.JSGTBlocks;
import dev.tauri.jsgtransporters.client.renderer.item.controller.RingsOriCPBEWLR;
import dev.tauri.jsgtransporters.client.renderer.item.controller.RingsGoauldCPBEWLR;
import dev.tauri.jsgtransporters.client.renderer.item.controller.RingsAncientCPBEWLR;
import dev.tauri.jsgcore.client.model.JSGBakedModelWrapper;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.client.item.tooltip.ClientRingsInventoryTooltip;
import dev.tauri.jsgtransporters.common.item.tooltip.ServerRingsInventoryTooltip;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;

@EventBusSubscriber(modid = JSGTransporters.MOD_ID, value = Dist.CLIENT)
public class ClientModListener {
    @SubscribeEvent
    public static void registerItemStackRenderableTooltips(RegisterClientTooltipComponentFactoriesEvent e) {
        e.register(ServerRingsInventoryTooltip.class, ClientRingsInventoryTooltip::new);
    }

    /**
     * Assigns renderers to items that are rendered by the {@link dev.tauri.jsgcore.client.renderer.AbstractItemBEWLR}
     */
    @SubscribeEvent
    public static void registerItemModels(RegisterItemModelsEvent event) {
        JSGBakedModelWrapper.registerRenderer(JSGTBlocks.RINGS_CP_GOAULD.get().asItem(), new RingsGoauldCPBEWLR());
        JSGBakedModelWrapper.registerRenderer(JSGTBlocks.RINGS_CP_ORI.get().asItem(), new RingsOriCPBEWLR());
        JSGBakedModelWrapper.registerRenderer(JSGTBlocks.RINGS_CP_ANCIENT.get().asItem(), new RingsAncientCPBEWLR());
    }
}
