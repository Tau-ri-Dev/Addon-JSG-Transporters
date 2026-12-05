package dev.tauri.jsgtransporters.datagen.tags;

import dev.tauri.jsgcore.common.registry.CoreItems;
import dev.tauri.jsgcore.datagen.tag.CoreItemTagGenerator;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.common.registry.tags.JSGTItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.concurrent.CompletableFuture;

public class JSGTItemTagGenerator extends CoreItemTagGenerator {
    public JSGTItemTagGenerator(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> pLookupProvider) {
        super(pOutput, pLookupProvider, JSGTransporters.MOD_ID);
    }

    @Override
    @ParametersAreNonnullByDefault
    protected void addTags(HolderLookup.Provider pProvider) {

        tag(JSGTItemTags.RINGS_ENERGY_CRYSTALS)
                .add(key(CoreItems.CRYSTAL_ENERGY_BASIC.get()))
                .add(key(CoreItems.CRYSTAL_ENERGY_ADVANCED.get()))
                .add(key(CoreItems.CRYSTAL_ENERGY_ULTIMATE.get()))
                .add(key(CoreItems.CRYSTAL_ENERGY_CREATIVE.get()));
    }

}

