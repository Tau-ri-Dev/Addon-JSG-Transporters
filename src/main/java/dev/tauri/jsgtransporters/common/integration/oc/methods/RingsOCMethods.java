package dev.tauri.jsgtransporters.common.integration.oc.methods;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import dev.tauri.jsgcore.common.integration.ComputerDeviceProvider;
import dev.tauri.jsgcore.common.integration.oc.methods.AbstractOCMethods;
import dev.tauri.jsgcore.common.symbol.SymbolInterface;
import dev.tauri.jsgcore.common.symbol.SymbolType;
import dev.tauri.jsgtransporters.common.blockentity.rings.RingsAbstractBE;
import dev.tauri.jsgtransporters.common.integration.oc.OCDevicesRegistry;
import dev.tauri.jsgtransporters.common.registry.JSGTSymbolUsages;
import dev.tauri.jsgtransporters.common.rings.RingsConnectResult;
import java.util.Arrays;
import net.minecraft.resources.ResourceLocation;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;

public class RingsOCMethods extends AbstractOCMethods<RingsAbstractBE> {
    public RingsOCMethods(ComputerDeviceProvider ringsTile) {
        super((RingsAbstractBE) ringsTile, OCDevicesRegistry.RINGS);
    }
    
    @Callback("abortDialing")
    public final Object[] abortDialing(Context ctx, Arguments args) {
        deviceTile.clearDialedAddress();
        return new Object[]{true};
    }

    @Callback("isDialing")
    public final Object[] isDialing(Context ctx, Arguments args) {
        return new Object[]{deviceTile.getDialedAddress().getSize() > 0 && !deviceTile.busy};
    }

    private final SymbolInterface getSymbol(Object symbol) throws IllegalArgumentException {
        SymbolInterface targetSymbol = deviceTile.getSymbolFromNameIndex(symbol);
        if (!targetSymbol.isValidForAddress() && !targetSymbol.origin()) {
            throw new IllegalArgumentException("bad argument (symbol name/index invalid)");
        }
        return targetSymbol;
    }

    @Callback("engageSymbol")
    public final Object[] engageSymbol(Context ctx, Arguments args) {
        if (deviceTile.busy) {
            return new Object[]{false, "rings_failure_busy", "Rings are busy"};
        }
        Object symbol = null;
        if (args.isInteger(0)) {
            symbol = args.checkInteger(0);
        } else if (args.isString(0)) {
            symbol = args.checkString(0);
        } else {
            throw new IllegalArgumentException("bad argument #1 (string or int expected)");
        }
        SymbolInterface targetSymbol = null;
        targetSymbol = getSymbol(symbol);
        deviceTile.addSymbolToAddress(targetSymbol);
        deviceTile.setChanged();
        return new Object[]{true};

    }

    private Object checkGlyph(Arguments args, int index) {
        if (args.isInteger(index)) {
            return args.checkInteger(index);
        } else if (args.isString(index)) {
            return args.checkString(index);
        } else {
            throw new IllegalArgumentException("bad argument #" + (index + 1) + " (string or int expected)");
        }
    }

    @Callback("dialAddress")
    public final Object[] dialAddress(Context ctx, Arguments args) {
        if (deviceTile.busy) {
            return new Object[]{false, "rings_failure_busy", "Rings are busy"};
        }
        boolean table = args.isTable(0);
        Map<?, ?> toParse = table? args.checkTable(0) : Map.of(
                        1.0, checkGlyph(args, 0),
                        2.0, checkGlyph(args, 1),
                        3.0, checkGlyph(args, 2),
                        4.0, checkGlyph(args, 3),
                        5.0, checkGlyph(args, 4)
                    );
        var toDial = new LinkedList<SymbolInterface>();
        for (double i = 0; i < 5; i++) {
            var input = toParse.get((table?1:0) +i);
            if (i == 4 && input == null) {
                input = deviceTile.getSymbolType().getOrigin().getEnglishName();
            }
            SymbolInterface targetSymbol = null;
            targetSymbol = getSymbol(input);
            toDial.add(targetSymbol);
        }
        deviceTile.clearDialedAddress();
        for (SymbolInterface symbol : toDial) {
            var res = deviceTile.addSymbolToAddress(symbol);
            if (res != null) {
                return new Object[]{res.ok(), res.toString().toLowerCase(Locale.ROOT)};
            }
        }
        deviceTile.clearDialedAddress();
        return new Object[]{false, RingsConnectResult.ADDRESS_MALFORMED.toString().toLowerCase(Locale.ROOT)};
    }

    @Callback("getDialedAddress")
    public final Object[] getDialedAddress(Context ctx, Arguments args) {
        var address = deviceTile.getDialedAddress();
        var toReturn = new Object[address.getSize()];
        for (int i = 0; i < address.getSize(); i++) {
            toReturn[i] = address.get(i).getEnglishName();
        }
        return toReturn;
    }

    @Callback("getRingsAddress")
    public final Object[] getRingsAddress(Context ctx, Arguments args) {
        var a = new HashMap<String, List<String>>();
        for (var symbolType : SymbolType.values(JSGTSymbolUsages.RINGS.get())) {
            var address = deviceTile.getRingsAddress(symbolType);
            if (address == null) continue;
            a.put(symbolType.getId().toString(), address.getNameList());
        }
        return new Object[]{a};
    }

    @Callback("getEnergyStored")
    public final Object[] getEnergyStored(Context ctx, Arguments args) {
        return new Object[]{deviceTile.getEnergyStorage().getTrueEnergyStored()};
    }

    @Callback("getMaxEnergyStored")
    public final Object[] getMaxEnergyStored(Context ctx, Arguments args) {
        return new Object[]{deviceTile.getEnergyStorage().getTrueMaxEnergyStored()};
    }

    @Callback("getSymbolType")
    public final Object[] getSymbolType(Context ctx, Arguments args) {
        return new Object[]{deviceTile.getSymbolType().toString()};
    }

    @Callback("getSymbolsMap")
    public final Object[] getSymbolsMap(Context ctx, Arguments args) {
        return new Object[]{Arrays.stream(deviceTile.getSymbolType().getValues()).map(s -> s.getEnglishName()).toList()};
    }

    @Callback("getNearbyRings")
    public final Object[] getNearbyRings(Context ctx, Arguments args) {
        var specificType = Optional.ofNullable(args.optString(0, null)).map(t -> (SymbolType<?>)SymbolType.byId(ResourceLocation.parse(t)));
        var rings = deviceTile.getAvailableRingsAddresses(specificType);
        var toRet = new ArrayList<Map<String, List<String>>>();
        for (var map : rings) {
            var m = new HashMap<String, List<String>>();
            for (var e : map.entrySet()) {
                m.put(e.getKey().toString(), e.getValue().getNameList());
            }
            toRet.add(m);
        }
        return new Object[]{toRet};
    }

    @Callback("getName")
    public final Object[] getName(Context ctx, Arguments args) {
        return new Object[]{deviceTile.getRingsName()};
    }

    @Callback("setName")
    public final Object[] setName(Context ctx, Arguments args) {
        var name = args.checkString(0);
        deviceTile.renameRings(name);
        return new Object[]{};
    }

    @Callback("canTransportCrossDim")
    public final Object[] canTransportCrossDim(Context ctx, Arguments args) {
        return new Object[]{deviceTile.canTransportCrossDim()};
    }

    @Callback("getOffset")
    public final Object[] getOffset(Context ctx, Arguments args) {
        return new Object[]{deviceTile.getVerticalOffset()};
    }

    @Callback("setOffset")
    public final Object[] setOffset(Context ctx, Arguments args) {
        var offset = args.checkInteger(0);
        deviceTile.setVerticalOffset(offset);
        return new Object[]{};
    }
}
