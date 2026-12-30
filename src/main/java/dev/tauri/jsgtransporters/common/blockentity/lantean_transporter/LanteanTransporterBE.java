package dev.tauri.jsgtransporters.common.blockentity.lantean_transporter;

import dev.tauri.jsgcore.common.blockentity.BEStateProvider;
import dev.tauri.jsgcore.common.blockentity.IPreparable;
import dev.tauri.jsgcore.common.blockentity.ITickable;
import dev.tauri.jsgcore.common.blockentity.JSGBlockEntity;
import dev.tauri.jsgcore.common.entity.State;
import dev.tauri.jsgcore.common.entity.StateType;
import dev.tauri.jsgcore.common.multistructure.IMultiStructureBE;
import dev.tauri.jsgcore.common.packet.JSGCorePacketHandler;
import dev.tauri.jsgcore.common.packet.packets.StateUpdatePacketToClient;
import dev.tauri.jsgcore.common.packet.packets.StateUpdateRequestToServer;
import dev.tauri.jsgcore.common.power.general.LargeEnergyStorage;
import dev.tauri.jsgcore.common.registry.CoreStateTypes;
import dev.tauri.jsgcore.common.util.EnumKeyInterface;
import dev.tauri.jsgcore.common.util.EnumKeyMap;
import dev.tauri.jsgcore.common.util.IUpgrade;
import dev.tauri.jsgcore.common.util.JSGItemStackHandler;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.common.multistructure.mergehelper.LanteanTransporterMergeHelper;
import dev.tauri.jsgtransporters.common.registry.JSGTBlockEntities;
import dev.tauri.jsgtransporters.common.registry.JSGTItems;
import dev.tauri.jsgtransporters.common.registry.tags.JSGTItemTags;
import dev.tauri.jsgtransporters.common.state.renderer.LanteanTransporterRendererState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.network.PacketDistributor.TargetPoint;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.Arrays;
import java.util.UUID;

public class LanteanTransporterBE extends JSGBlockEntity implements ITickable, IPreparable, BEStateProvider, IMultiStructureBE<LanteanTransporterMergeHelper> {

    protected final UUID[] networks = new UUID[3];

    public UUID[] getNetworks() {
        return Arrays.copyOf(networks, networks.length);
    }

    private float doorState = 0f;
    private LanteanTransporterMergeHelper mergeHelper;
    protected boolean isMerged;

    public LanteanTransporterBE(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
        super(pType, pPos, pBlockState);
        this.mergeHelper = new LanteanTransporterMergeHelper(this);
    }

    public LanteanTransporterBE(BlockPos pPos, BlockState pBlockState) {
        this(JSGTBlockEntities.LANTEAN_TRANSPORTER_BE.get(), pPos, pBlockState);
    }

    @Override
    public void tick(@NotNull Level arg0) {
        getMergeHelper().tick(arg0);
    }

    @Override
    public LanteanTransporterMergeHelper getMergeHelper() {
        if (mergeHelper == null) mergeHelper = new LanteanTransporterMergeHelper(this);
        return mergeHelper;
    }

    public final boolean isMerged() {
        return isMerged;
    }

    public void setMerged(boolean merged) {
        // TODO: maybe handle on unmerged and merged?
        isMerged = merged;
        setChanged();
    }

    public void onTransporterBroken() {

    }

    public void refresh() {
        // TODO: implement network connection refresh
    }

    @Override
    public boolean prepareBE() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'prepareBE'");
    }

    protected final JSGItemStackHandler inventory = new JSGItemStackHandler(10) {
        public boolean isItemValid(int slot, net.minecraft.world.item.ItemStack stack) {
            Item item = stack.getItem();
            boolean isItemEnergyCrystal = stack.is(JSGTItemTags.LANTEAN_TRANSPORTER_ENERGY_CRYSTALS) && stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
            return switch (slot) {
                case 0, 1, 2 -> false; // TODO Network filter/link items
                case 3, 4, 5, 6 -> false; //TODO other crystals
                case 7, 8, 9 -> isItemEnergyCrystal;
                default -> false;
            };
        }

        protected int getStackLimit(int slot, net.minecraft.world.item.ItemStack stack) {
            return 1;
        }

        protected void onContentsChanged(int slot) {
            switch (slot) {
                case 0, 1, 2 -> {
                    updateNetworkLinks();
                }
                case 7, 8, 9 -> {
                    updatePowerTier();
                }
            }
        }
    };

    private final LargeEnergyStorage energyStorage = new LargeEnergyStorage() {
        @Override
        public void onEnergyChanged() {
            setChanged();
        }
    };

    /**
     * @return the energyStorage
     */
    public LargeEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public int getEnergyStored() {
        return energyStorage.getEnergyStored();
    }

    protected int currentPowerTier = 1;
    private LanteanTransporterRendererState rendererState;

    public int getCurrentPowerTier() {
        return currentPowerTier;
    }

    public void updatePowerTier() {
        int powerTier = 1;

        for (int i = 7; i < 10; i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) {
                powerTier++;
            }
        }

        if (powerTier != currentPowerTier) {
            currentPowerTier = powerTier;

            energyStorage.clearStorages();

            for (int i = 7; i < 10; i++) {
                ItemStack stack = inventory.getStackInSlot(i);

                if (!stack.isEmpty()) {
                    LazyOptional<IEnergyStorage> capCapability = stack.getCapability(ForgeCapabilities.ENERGY, null);
                    if (capCapability.isPresent() && capCapability.resolve().isPresent()) {
                        energyStorage.addStorage(capCapability.resolve().get());
                    }
                }
            }

            JSGTransporters.logger.debug("Updated to power tier: {}", powerTier);
        }
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ENERGY) {
            return LazyOptional.of(this::getEnergyStorage).cast();
        }
        return super.getCapability(cap, side);
    }

    public void updateIdentity() {
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method 'updateIdentity'");
    }

    public void updateNetworkLinks() {
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method 'updateNetworkLinks'");
    }

    @Override
    public void load(@Nonnull CompoundTag compound) {
        if (compound.contains("networks")) {
            CompoundTag networksTag = compound.getCompound("networks");
            networks[0] = networksTag.contains("A") ? networksTag.getUUID("A") : null;
            networks[1] = networksTag.contains("B") ? networksTag.getUUID("B") : null;
            networks[2] = networksTag.contains("C") ? networksTag.getUUID("C") : null;
        } else {
            networks[0] = null;
            networks[1] = null;
            networks[2] = null;
        }
        this.doorState = compound.getFloat("doorState");
        this.isMerged = compound.getBoolean("isMerged");
        super.load(compound);
    }

    @Override
    protected void saveAdditional(@Nonnull CompoundTag compound) {
        CompoundTag networksTag = new CompoundTag();
        if (networks[0] != null) {
            networksTag.putUUID("A", networks[0]);
        }
        if (networks[1] != null) {
            networksTag.putUUID("B", networks[1]);
        }
        if (networks[2] != null) {
            networksTag.putUUID("C", networks[2]);
        }
        if (!networksTag.isEmpty()) {
            compound.put("networks", networksTag);
        }
        compound.putFloat("doorState", doorState);
        compound.putBoolean("isMerged", isMerged);
        super.saveAdditional(compound);
    }

    @Override
    public State createState(StateType stateType) {
        return stateType.stateSupplier()
                .tryType(CoreStateTypes.RENDERER_STATE, LanteanTransporterRendererState::new)
                .orElseThrow(this);
    }

    @Override
    public State getState(StateType stateType) {
        return stateType.stateSupplier()
                .tryType(CoreStateTypes.RENDERER_STATE, () -> getRendererStateClient())
                .orElseThrow(this);

    }

    public LanteanTransporterRendererState getRendererStateClient() {
        return rendererState;
    }

    @Override
    public void sendState(StateType stateType, State state) {
        var level = getLevel();
        if (level == null) return;
        if (level.isClientSide) return;
        if (targetPoint != null) {
            JSGCorePacketHandler.sendToClient(new StateUpdatePacketToClient(getBlockPos(), stateType, state), targetPoint);
        } else {
            JSGTransporters.logger.debug("targetPoint was null trying to send {} from {}", this, this.getClass().getCanonicalName());
        }
    }

    @Override
    public void setState(StateType stateType, State state) {
        stateType.stateExecutor()
                .tryType(CoreStateTypes.RENDERER_STATE, () -> {
                    this.rendererState = (LanteanTransporterRendererState) state;
                    setChanged();
                })
                .run();
    }

    protected TargetPoint targetPoint;

    @Override
    public void onLoad() {
        var pos = getBlockPos();
        if (level != null) {
            if (!level.isClientSide) {
                this.targetPoint = new TargetPoint(pos.getX(), pos.getY(), pos.getZ(), 512, level.dimension());

                updatePowerTier();
            } else {
                JSGCorePacketHandler.sendToServer(new StateUpdateRequestToServer(getBlockPos(), CoreStateTypes.RENDERER_STATE.get()));
                JSGCorePacketHandler.sendToServer(new StateUpdateRequestToServer(getBlockPos(), CoreStateTypes.GUI_STATE.get()));
            }
        }
        super.onLoad();
    }

    @Override
    public TargetPoint getTargetPoint() {
        return this.targetPoint;
    }

    public enum LanteanTransporterUpgradeEnum implements EnumKeyInterface<Item>, IUpgrade {
        EFFICIENCY(JSGTItems.LANTEAN_TRANSPORTER_EFFICIENCY_CRYSTAL.get()),
        TRANSLATION(JSGTItems.LANTEAN_TRANSPORTER_TRANSLATION_CRYSTAL.get()),
        NETWORK_FILTER(JSGTItems.LANTEAN_TRANSPORTER_NETWORK_CRYSTAL.get());

        public final Item item;

        private LanteanTransporterUpgradeEnum(Item item) {
            this.item = item;
        }

        @Override
        public Item getKey() {
            return item;
        }

        private static final EnumKeyMap<Item, LanteanTransporterUpgradeEnum> BY_ITEM = new EnumKeyMap<>(values());

        public static LanteanTransporterUpgradeEnum valueOf(Item item) {
            return BY_ITEM.valueOf(item);
        }

        public static boolean contains(Item item) {
            return BY_ITEM.contains(item);
        }

    }

    public LanteanTransporterStateManager getStateManager() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getStateManager'");
    }
}
