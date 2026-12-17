package dev.tauri.jsgtransporters.common.integration.cctweaked.methods;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.ILuaContext;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.lua.LuaValues;
import dev.tauri.jsgcore.common.integration.cctweaked.methods.AbstractCCMethods;
import dev.tauri.jsgcore.common.symbol.SymbolInterface;
import dev.tauri.jsgcore.common.symbol.SymbolType;
import dev.tauri.jsgcore.common.symbol.SymbolUtil;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.common.blockentity.rings.RingsAbstractBE;
import dev.tauri.jsgtransporters.common.integration.cctweaked.CCDevicesRegistry;
import dev.tauri.jsgtransporters.common.registry.JSGTSymbolTypes;
import dev.tauri.jsgtransporters.common.registry.JSGTSymbolUsages;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import dev.tauri.jsgtransporters.common.rings.RingsConnectResult;
import dev.tauri.jsgtransporters.common.rings.network.RingsNetwork;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.List;
public class RingsCCMethods extends AbstractCCMethods<RingsAbstractBE> {
    public RingsCCMethods(BlockEntity ringsTile) {
        super((RingsAbstractBE) ringsTile, CCDevicesRegistry.RINGS);
    }

    @LuaFunction(mainThread = true)
    public final Object[] abortDialing() {
        deviceTile.clearDialedAddress();
        return new Object[]{true};
    }

    @LuaFunction(mainThread = true)
    public final Object[] isDialing() {
        return new Object[]{deviceTile.getDialedAddress().getSize() > 0 && !deviceTile.busy};
    }

    private final SymbolInterface getSymbol(Object symbol) throws IllegalArgumentException {
        if (symbol == null || !(symbol instanceof String) && !(symbol instanceof Number)) {
            throw new IllegalArgumentException("type");
        }
        SymbolInterface targetSymbol = deviceTile.getSymbolFromNameIndex(symbol);
        if (!targetSymbol.isValidForAddress() && !targetSymbol.origin()) {
            throw new IllegalArgumentException("invalid");
        }
        return targetSymbol;
    }

    @LuaFunction(mainThread = true)
    public final Object[] engageSymbol(ILuaContext ctx, IArguments args) throws LuaException {
        if (deviceTile.busy) {
            return new Object[]{false, "rings_failure_busy", "Rings are busy"};
        }
        var symbol = args.get(0);
        SymbolInterface targetSymbol = null;
        try {
            targetSymbol = getSymbol(symbol);
        } catch (IllegalArgumentException e) {
            switch (e.getMessage()) {
                case "type" -> {
                    throw LuaValues.badArgumentOf(args, 0, "string or number");
                }
                case "invalid" -> {
            throw new IllegalArgumentException("bad argument (symbol name/index invalid");
                }
            }
        }
        deviceTile.addSymbolToAddress(targetSymbol);
        deviceTile.setChanged();
        return new Object[]{true};

    }

    @LuaFunction(mainThread = true)
    public final Object[] dialAddress(ILuaContext ctx, IArguments args) throws LuaException {
        if (deviceTile.busy) {
            return new Object[]{false, "rings_failure_busy", "Rings are busy"};
        }
        boolean table = args.count() == 1;
        Map<?, ?> toParse = table? args.getTable(0) : Map.of(
                        1.0, args.get(0),
                        2.0, args.get(1),
                        3.0, args.get(2),
                        4.0, args.get(3),
                        5.0, args.get(4)
                    );
        var toDial = new LinkedList<SymbolInterface>();
        for (double i = 0; i < 5; i++) {
            var input = toParse.get((table?1:0) +i);
            if (i == 4 && input == null) {
                input = deviceTile.getSymbolType().getOrigin().getEnglishName();
            }
            SymbolInterface targetSymbol = null;
            try {
                targetSymbol = getSymbol(input);
            } catch (IllegalArgumentException e) {
                switch (e.getMessage()) {
                    case "type" -> {
                        throw table?LuaValues.badTableItem((int) i, "string or number", LuaValues.getType(input)): LuaValues.badArgumentOf(args, (int) i, "string or number");
                    }
                    case "invalid" -> {
                        throw new IllegalArgumentException("bad argument (symbol " + (int) i + " name/index invalid");
                    }
                }
            }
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

    @LuaFunction(mainThread = true)
    public final Object[] getDialedAddress() {
        var address = deviceTile.getDialedAddress();
        var toReturn = new Object[address.getSize()];
        for (int i = 0; i < address.getSize(); i++) {
            toReturn[i] = address.get(i).getEnglishName();
        }
        return toReturn;
    }

    @LuaFunction(mainThread = true)
    public final Object[] getRingsAddress() {
        var a = new HashMap<String, List<String>>();
        for (var symbolType : SymbolType.values(JSGTSymbolUsages.RINGS.get())) {
            var address = deviceTile.getRingsAddress(symbolType);
            if (address == null) continue;
            a.put(symbolType.getId().toString(), address.getNameList());
        }
        return new Object[]{a};
    }

    @LuaFunction(mainThread = true)
    public final Object[] getEnergyStored() {
        return new Object[]{deviceTile.getEnergyStorage().getTrueEnergyStored()};
    }

    @LuaFunction(mainThread = true)
    public final Object[] getMaxEnergyStored() {
        return new Object[]{deviceTile.getEnergyStorage().getTrueMaxEnergyStored()};
    }

    @LuaFunction(mainThread = true)
    public final Object[] getSymbolType() {
        return new Object[]{deviceTile.getSymbolType().toString()};
    }

    @LuaFunction(mainThread = true)
    public final Object[] getSymbolsMap() {
        return new Object[]{Arrays.stream(deviceTile.getSymbolType().getValues()).map(s -> s.getEnglishName()).toList()};
    }

    @LuaFunction(mainThread = true)
    public final Object[] getNearbyRings(ILuaContext ctx, IArguments args) throws LuaException {
        var specificType = args.optString(0).map(t -> (SymbolType<?>)SymbolType.byId(ResourceLocation.parse(t)));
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

    @LuaFunction(mainThread = true)
    public final Object[] getName() {
        return new Object[]{deviceTile.getRingsName()};
    }

    @LuaFunction(mainThread = true)
    public final void setName(ILuaContext ctx, IArguments args) throws LuaException {
        var name = args.getString(0);
        deviceTile.renameRings(name);
    }

    @LuaFunction(mainThread = true)
    public final Object[] canTransportCrossDim() {
        return new Object[]{deviceTile.canTransportCrossDim()};
    }

    @LuaFunction(mainThread = true)
    public final Object[] getOffset() {
        return new Object[]{deviceTile.getVerticalOffset()};
    }

    @LuaFunction(mainThread = true)
    public final void setOffset(ILuaContext ctx, IArguments args) throws LuaException {
        var offset = args.getInt(0);
        deviceTile.setVerticalOffset(offset);
    }
}