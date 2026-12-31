package dev.tauri.jsgtransporters.common.energy;

import dev.tauri.jsgcore.common.power.general.EnergyRequiredToOperate;

/**
 * EnergyRequiredToOperateLanteanTransporter
 */
public class EnergyRequiredToOperateLanteanTransporter extends EnergyRequiredToOperate{

    public EnergyRequiredToOperateLanteanTransporter(long energyToOpen, long keepAlive) {
        super(energyToOpen, keepAlive);
    }

    public EnergyRequiredToOperateLanteanTransporter(double energyToOpen, double keepAlive) {
        super(energyToOpen, keepAlive);
    }

    public long getEnergyForTransport(Object object) {
        return keepAlive;
    }

    public double getEnergyToStart() {
        return energyToOpen;
    }

}
