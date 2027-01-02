package dev.tauri.jsgtransporters.common.config;

import dev.tauri.jsgcore.common.config.JSGConfigChild;
import dev.tauri.jsgcore.common.config.JSGCoreConfig;
import dev.tauri.jsgcore.common.config.values.JSGConfigValue;
import dev.tauri.jsgtransporters.JSGTransporters;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;

import java.util.ArrayList;

public class JSGTConfig {
    public static final JSGConfigChild C_GENERAL = new JSGConfigChild(() -> General.BUILDER, "General", JSGTransporters.MOD_ID);
    public static final JSGConfigChild C_ENERGY = new JSGConfigChild(() -> Energy.BUILDER, "Energy", JSGTransporters.MOD_ID);


    public static class General {
        private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

        public static final JSGConfigValue.IntValue ringsRange = C_GENERAL.add(new JSGConfigValue.IntValue(BUILDER, "Rings Horizontal Radius", 64, 5, Integer.MAX_VALUE,
                "Rings range radius in same dimension",
                "SIDE: SERVER"
        ));

        public static final JSGConfigValue.IntValue ringsRangeInterDim = C_GENERAL.add(new JSGConfigValue.IntValue(BUILDER, "Rings Dimension Range", 8, 0, 64,
                "Rings range between dimensions.",
                "To setup space between dimensions, use the JSG dimensional config",
                "SIDE: SERVER"
        ));

        public static final JSGConfigValue.IntValue lanteanTransporterMaxGraphEdgeLength = C_GENERAL.add(new JSGConfigValue.IntValue(
            BUILDER,
            "Lantean Transporter Max Graph Edge Length",
            32, 5, Integer.MAX_VALUE, // TODO decide on a good default value for this
            "Maximum length of an edge in the graph used for Lantean Transporter networks",
            "SIDE: SERVER"
        ));

        // TODO: Determine good default value for this
        public static final JSGConfigValue.IntValue lanteanTransporterMaxGraphTraversalDepth = C_GENERAL.add(new JSGConfigValue.IntValue(
            BUILDER,
            "Lantean Transporter Max Graph Traversal Depth",
            16, 1, Integer.MAX_VALUE,
            "Maximum depth of graph traversal when searching for reachable transporters in a Lantean Transporter network",
            "SIDE: SERVER"
        ));

        public enum LanteanTransporterGUINameDisplayModes {
            Always,
            InMap,
            OnHover;
            public boolean hover() {
                return this != InMap;
            }
            public boolean map() {
                return this != OnHover;
            }
        }

        public static final JSGConfigValue.EnumValue<LanteanTransporterGUINameDisplayModes> lanteanTransporterGUINameDisplayMode = C_GENERAL.add(new JSGConfigValue.EnumValue<>(BUILDER, "Lantean Transporter GUI Name Display Mode", LanteanTransporterGUINameDisplayModes.OnHover,
                "When to display the name of a Lantean Transporter in the GUI",
                "SIDE: CLIENT",
                "\"Always\" always displays the name",
                "\"InMap\" only displays the name when the transporter is visible in the network map",
                "\"OnHover\" (Default) only displays the name when hovering over the transporter in the network map"
        ));

        public enum FluidTreatmentModes {
            Always,
            Never,
            ByTag,
            ExcludeTag
        }

        public static final JSGConfigValue.EnumValue<FluidTreatmentModes> ringsFluidTreatmentMode = C_GENERAL.add(new JSGConfigValue.EnumValue<>(BUILDER, "Rings fluid treatment mode", FluidTreatmentModes.ExcludeTag,
                "When to affect fluids when transporting them",
                "SIDE: SERVER",
                "\"Always\" always converts source blocks to flowing blocks when transporting them",
                "\"Never\" never converts",
                "\"ByTag\" only converts fluids contained within the jsg_transporters:transporter_fluids tag",
                "\"ExcludeTag\" (Default) converts all fluids except those within the tag"
        ));
    }

    public static class Energy {
        private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

        public static final JSGConfigValue.IntValue ringsStartEnergy = C_ENERGY.add(new JSGConfigValue.IntValue(BUILDER, "Rings start power draw", 2048, 0, 500000,
                "SIDE: SERVER"
        ));

        public static final JSGConfigValue.IntValue ringsTransportEnergy = C_ENERGY.add(new JSGConfigValue.IntValue(BUILDER, "Rings entity/block transport power draw", 56, 0, 500000,
                "SIDE: SERVER"
        ));
    }

    // ----------------------------------------------------
    // REGISTRATION

    private static final String CONFIG_FILE_NAME = "jsg/transporters/";

    private static final ArrayList<JSGConfigChild> LIST = new ArrayList<>();

    public static void register(ModLoadingContext ctx) {
        LIST.clear();
        LIST.add(C_GENERAL);
        LIST.add(C_ENERGY);

        JSGCoreConfig.register(ctx, JSGTransporters.MOD_ID, CONFIG_FILE_NAME, LIST);
    }

    public static void load() {
    }
}
