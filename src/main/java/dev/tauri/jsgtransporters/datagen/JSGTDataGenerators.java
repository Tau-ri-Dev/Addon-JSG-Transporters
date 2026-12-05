package dev.tauri.jsgtransporters.datagen;

import java.util.Map;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import dev.tauri.jsgtransporters.datagen.loot.JSGTChestLootTableProvider;
import dev.tauri.jsgtransporters.datagen.loot.JSGTBlockLootTables;
import dev.tauri.jsgcore.mapping.datagen.DatagenMapping;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.datagen.tags.JSGTBlockTagGenerator;
import dev.tauri.jsgtransporters.datagen.tags.JSGTFluidTagGenerator;
import dev.tauri.jsgtransporters.datagen.tags.JSGTItemTagGenerator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = JSGTransporters.MOD_ID)
public class JSGTDataGenerators {
    @SubscribeEvent
    public static void generate(GatherDataEvent.Client event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        var lookupProvider = DatagenMapping.getLookupProvider(event);

        DatagenMapping.addProviders(event, JSGTransporters.MOD_ID, JSGTWorldgenProvider.BUILDER, JSGTRecipeProvider::new, Map.of(
                LootContextParamSets.BLOCK, JSGTBlockLootTables::new,
                LootContextParamSets.CHEST, JSGTChestLootTableProvider::new
        ), JSGTAdvancementProvider::new);

        event.addProvider(new JSGTBlockStateProvider(output));
        event.addProvider(new JSGTItemModelProvider(output));

        event.addProvider(new JSGTBlockTagGenerator(output, lookupProvider));
        event.addProvider(new JSGTItemTagGenerator(output, lookupProvider));
        event.addProvider(new JSGTFluidTagGenerator(output, lookupProvider));

        event.addProvider(new JSGTLanguageProvider(output, "en_us"));

    }
}
