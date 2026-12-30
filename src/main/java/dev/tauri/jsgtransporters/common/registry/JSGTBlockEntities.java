package dev.tauri.jsgtransporters.common.registry;

import dev.tauri.jsgcore.common.registry.helper.RegistryHelper;
import dev.tauri.jsgcore.common.registry.helper.RegistryObjectWrapper;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.client.renderer.blockentity.controller.RingsAncientCPRenderer;
import dev.tauri.jsgtransporters.client.renderer.blockentity.controller.RingsGoauldCPRenderer;
import dev.tauri.jsgtransporters.client.renderer.blockentity.controller.RingsOriCPRenderer;
import dev.tauri.jsgtransporters.client.renderer.blockentity.lantean_transporter.LanteanTransporterRenderer;
import dev.tauri.jsgtransporters.client.renderer.blockentity.rings.RingsAncientRenderer;
import dev.tauri.jsgtransporters.client.renderer.blockentity.rings.RingsGoauldRenderer;
import dev.tauri.jsgtransporters.client.renderer.blockentity.rings.RingsOriRenderer;
import dev.tauri.jsgtransporters.common.blockentity.controller.RingsAncientCPBE;
import dev.tauri.jsgtransporters.common.blockentity.controller.RingsGoauldCPBE;
import dev.tauri.jsgtransporters.common.blockentity.controller.RingsOriCPBE;
import dev.tauri.jsgtransporters.common.blockentity.lantean_transporter.LanteanTransporterMemberBE;
import dev.tauri.jsgtransporters.common.blockentity.rings.RingsAncientBE;
import dev.tauri.jsgtransporters.common.blockentity.rings.RingsGoauldBE;
import dev.tauri.jsgtransporters.common.blockentity.rings.RingsOriBE;
import dev.tauri.jsgtransporters.common.blockentity.lantean_transporter.LanteanTransporterBE;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.List;

public class JSGTBlockEntities {
    /**
     * TRANSPORT RINGS
     */
    public static final RegistryObjectWrapper<BlockEntityType<RingsAncientBE>> RINGS_ANCIENT_BE = JSGTransporters.REGISTRY_HELPER.be().register("rings_ancient_block", RegistryHelper.beSupplier(RingsAncientBE::new, JSGTBlocks.RINGS_ANCIENT));
    public static final RegistryObjectWrapper<BlockEntityType<RingsGoauldBE>> RINGS_GOAULD_BE = JSGTransporters.REGISTRY_HELPER.be().register("rings_goauld_block", RegistryHelper.beSupplier(RingsGoauldBE::new, JSGTBlocks.RINGS_GOAULD));
    public static final RegistryObjectWrapper<BlockEntityType<RingsOriBE>> RINGS_ORI_BE = JSGTransporters.REGISTRY_HELPER.be().register("rings_ori_block", RegistryHelper.beSupplier(RingsOriBE::new, JSGTBlocks.RINGS_ORI));

    public static final RegistryObjectWrapper<BlockEntityType<RingsGoauldCPBE>> RINGS_CP_GOAULD_BE = JSGTransporters.REGISTRY_HELPER.be().register("rings_goauld_control_panel_block", RegistryHelper.beSupplier(RingsGoauldCPBE::new, JSGTBlocks.RINGS_CP_GOAULD));
    public static final RegistryObjectWrapper<BlockEntityType<RingsOriCPBE>> RINGS_CP_ORI_BE = JSGTransporters.REGISTRY_HELPER.be().register("rings_ori_control_panel_block", RegistryHelper.beSupplier(RingsOriCPBE::new, JSGTBlocks.RINGS_CP_ORI));
    public static final RegistryObjectWrapper<BlockEntityType<RingsAncientCPBE>> RINGS_CP_ANCIENT_BE = JSGTransporters.REGISTRY_HELPER.be().register("rings_ancient_control_panel_block", RegistryHelper.beSupplier(RingsAncientCPBE::new, JSGTBlocks.RINGS_CP_ANCIENT));

    /**
     * LANTEAN TRANSPORTER
     */
    public static final RegistryObjectWrapper<BlockEntityType<LanteanTransporterBE>> LANTEAN_TRANSPORTER_BE = JSGTransporters.REGISTRY_HELPER.be().register("lantean_transporter_block", RegistryHelper.beSupplier(LanteanTransporterBE::new, JSGTBlocks.LANTEAN_TRANSPORTER_ACCESS_PANEL));
    public static final RegistryObjectWrapper<BlockEntityType<LanteanTransporterMemberBE>> LANTEAN_TRANSPORTER_MEMBER_BE = JSGTransporters.REGISTRY_HELPER.be().register("lantean_transporter_member_block", RegistryHelper.beSupplier(LanteanTransporterMemberBE::new, List.of(
         JSGTBlocks.LANTEAN_TRANSPORTER_FRAME,
         JSGTBlocks.LANTEAN_TRANSPORTER_PANELING,
         JSGTBlocks.LANTEAN_TRANSPORTER_PLATFORM,
         JSGTBlocks.LANTEAN_TRANSPORTER_PYLON,
         JSGTBlocks.LANTEAN_TRANSPORTER_SCREEN
    )));

    public static void init() {
        JSGTransporters.REGISTRY_HELPER.beRenderers(() -> List.of(
                new RegistryHelper.BlockEntityRendererPair<>(RINGS_GOAULD_BE.get(), RingsGoauldRenderer::new),
                new RegistryHelper.BlockEntityRendererPair<>(RINGS_ORI_BE.get(), RingsOriRenderer::new),
                new RegistryHelper.BlockEntityRendererPair<>(RINGS_ANCIENT_BE.get(), RingsAncientRenderer::new),

                new RegistryHelper.BlockEntityRendererPair<>(RINGS_CP_GOAULD_BE.get(), RingsGoauldCPRenderer::new),
                new RegistryHelper.BlockEntityRendererPair<>(RINGS_CP_ORI_BE.get(), RingsOriCPRenderer::new),
                new RegistryHelper.BlockEntityRendererPair<>(RINGS_CP_ANCIENT_BE.get(), RingsAncientCPRenderer::new),

                new RegistryHelper.BlockEntityRendererPair<>(LANTEAN_TRANSPORTER_BE.get(), LanteanTransporterRenderer::new)
        ));
    }
}
