package dev.tauri.jsgtransporters.datagen.tags;

import dev.tauri.jsgcore.common.registry.tag.CoreBlockTags;
import dev.tauri.jsgcore.datagen.tag.CoreBlockTagGenerator;
import dev.tauri.jsgcore.mapping.JSGMapping;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.common.registry.JSGTBlocks;
import dev.tauri.jsgtransporters.common.registry.tags.JSGTBlockTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.concurrent.CompletableFuture;

public class JSGTBlockTagGenerator extends CoreBlockTagGenerator {
    public JSGTBlockTagGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, JSGTransporters.MOD_ID);
    }

    @Override
    @ParametersAreNonnullByDefault
    protected void addTags(HolderLookup.Provider pProvider) {

        //JSG TRANSPORTERS TAGS
        tag(JSGTBlockTags.UNTRANSPORTABLE_BLOCK)
                .addTag(JSGTBlockTags.RINGS_BLOCK)
                .addTag(JSGTBlockTags.RINGS_CONTROLLER_BLOCK)
                //.addTag(JSGTBlockTags.ATLANTIS_TRANSPORTER_BLOCK)
                //.addTag(JSGTBlockTags.OBELISK_BLOCK)
                .addTag(BlockTags.PORTALS)
                .add(
                        key(Blocks.BARRIER),
                        key(Blocks.BEDROCK),
                        key(Blocks.COMMAND_BLOCK),
                        key(Blocks.CHAIN_COMMAND_BLOCK),
                        key(Blocks.REPEATING_COMMAND_BLOCK),
                        key(Blocks.STRUCTURE_BLOCK),
                        key(Blocks.JIGSAW),
                        key(Blocks.SPAWNER),
                        key(Blocks.OBSIDIAN),
                        key(Blocks.CRYING_OBSIDIAN),
                        key(Blocks.END_PORTAL_FRAME),
                        key(Blocks.REINFORCED_DEEPSLATE))
                .addOptionalTag(BlockTags.create(JSGMapping.rl("jsg", "stargate_any")))
                .addOptionalTag(BlockTags.create(JSGMapping.rl("jsg", "dhd_any")));

        tag(JSGTBlockTags.UNPENETRABLE_BLOCK)
                .addTag(BlockTags.PORTALS)
                .add(
                        key(Blocks.BARRIER),
                        key(Blocks.BEDROCK),
                        key(Blocks.END_PORTAL_FRAME),
                        key(Blocks.COMMAND_BLOCK),
                        key(Blocks.CHAIN_COMMAND_BLOCK),
                        key(Blocks.REPEATING_COMMAND_BLOCK),
                        key(Blocks.STRUCTURE_BLOCK),
                        key(Blocks.JIGSAW)
                        );

        //TRANSPORT RINGS
        tag(JSGTBlockTags.RINGS_GOAULD_LINKABLE).add(key(JSGTBlocks.RINGS_CP_GOAULD.get()));
        tag(JSGTBlockTags.RINGS_ORI_LINKABLE).add(key(JSGTBlocks.RINGS_CP_ORI.get()));
        tag(JSGTBlockTags.RINGS_ANCIENT_LINKABLE).add(key(JSGTBlocks.RINGS_CP_ANCIENT.get()));

        tag(JSGTBlockTags.RINGS_BLOCK).add(
                key(JSGTBlocks.RINGS_GOAULD.get()),
                key(JSGTBlocks.RINGS_ORI.get()),
                key(JSGTBlocks.RINGS_ANCIENT.get())
        );

        //TRANSPORT RINGS CONTROLLERS
        tag(JSGTBlockTags.PANEL_GOAULD_LINKABLE).add(key(JSGTBlocks.RINGS_GOAULD.get()));
        tag(JSGTBlockTags.PANEL_ORI_LINKABLE).add(key(JSGTBlocks.RINGS_ORI.get()));
        tag(JSGTBlockTags.PANEL_ANCIENT_LINKABLE).add(key(JSGTBlocks.RINGS_ANCIENT.get()));

        tag(JSGTBlockTags.RINGS_CONTROLLER_BLOCK).add(
                key(JSGTBlocks.RINGS_CP_GOAULD.get()),
                key(JSGTBlocks.RINGS_CP_ORI.get()),
                key(JSGTBlocks.RINGS_CP_ANCIENT.get())
        );

        //CORE TAGS
        tag(CoreBlockTags.BOSS_IMMUNE)
                .addTag(JSGTBlockTags.RINGS_BLOCK)
                .addTag(JSGTBlockTags.RINGS_CONTROLLER_BLOCK
                );


        //MINECRAFT TAGS
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .addTag(JSGTBlockTags.RINGS_CONTROLLER_BLOCK)
                .addTag(JSGTBlockTags.RINGS_BLOCK);

        tag(BlockTags.NEEDS_DIAMOND_TOOL)
                .addTag(JSGTBlockTags.RINGS_CONTROLLER_BLOCK)
                .addTag(JSGTBlockTags.RINGS_BLOCK);

        tag(BlockTags.FEATURES_CANNOT_REPLACE)
                .addTag(JSGTBlockTags.RINGS_CONTROLLER_BLOCK)
                .addTag(JSGTBlockTags.RINGS_BLOCK);

        tag(BlockTags.INVALID_SPAWN_INSIDE)
                .addTag(JSGTBlockTags.RINGS_CONTROLLER_BLOCK)
                .addTag(JSGTBlockTags.RINGS_BLOCK);

    }
}
