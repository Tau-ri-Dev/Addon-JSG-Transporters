package dev.tauri.jsgtransporters.common.integration.cctweaked;

import dev.tauri.jsgcore.common.integration.cctweaked.CCDevice;
import dev.tauri.jsgtransporters.common.integration.cctweaked.methods.LanteanTransporterCCMethods;
import dev.tauri.jsgtransporters.common.integration.cctweaked.methods.RingsCCMethods;

public class CCDevicesRegistry {
    public static CCDevice RINGS = new CCDevice("RINGS", "rings", RingsCCMethods::new);
    public static CCDevice LANTEAN_TRANSPORTER = new CCDevice("LANTEAN_TRANSPORTER", "lantean_transporter", LanteanTransporterCCMethods::new);

    public static void load() {
    }
}
