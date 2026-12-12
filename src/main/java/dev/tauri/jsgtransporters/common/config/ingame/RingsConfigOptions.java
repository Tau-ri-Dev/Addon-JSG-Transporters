package dev.tauri.jsgtransporters.common.config.ingame;

import dev.tauri.jsgcore.common.config.ingame.BEConfigOptionProvider;
import dev.tauri.jsgcore.common.config.ingame.option.ConfigOptionsHolder;
import dev.tauri.jsgcore.common.config.ingame.option.type.IntegerBEConfigOption;

public class RingsConfigOptions {
    public static class Common {
        public static final ConfigOptionsHolder HOLDER = new ConfigOptionsHolder();

        // TODO: Refactor to max_crystals - require version change
        public static final BEConfigOptionProvider<Integer> MAX_CAPACITORS = HOLDER.register("max_capacitors", (onChanged) -> new IntegerBEConfigOption(onChanged, 2, 0, 3));
    }
}
