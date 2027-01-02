package dev.tauri.jsgtransporters.common.integration.oc;

import dev.tauri.jsgcore.common.integration.oc.OCDevice;
import dev.tauri.jsgtransporters.common.integration.oc.methods.LanteanTransporterOCMethods;
import dev.tauri.jsgtransporters.common.integration.oc.methods.RingsOCMethods;

public class OCDevicesRegistry {
    public static OCDevice RINGS = new OCDevice("RINGS", "rings", RingsOCMethods::new);
    public static OCDevice LANTEAN_TRANSPORTER = new OCDevice("LANTEAN_TRANSPORTER", "lantean_transporter", LanteanTransporterOCMethods::new);

    public static void load() {
    }
}
