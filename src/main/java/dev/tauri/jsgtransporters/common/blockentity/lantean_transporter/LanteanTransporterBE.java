package dev.tauri.jsgtransporters.common.blockentity.lantean_transporter;

import dev.tauri.jsgcore.common.blockentity.BEStateProvider;
import dev.tauri.jsgcore.common.blockentity.IPreparable;
import dev.tauri.jsgcore.common.blockentity.ITickable;
import dev.tauri.jsgcore.common.blockentity.JSGBlockEntity;
import dev.tauri.jsgcore.common.blockentity.ScheduledTaskExecutorInterface;
import dev.tauri.jsgcore.common.entity.ScheduledTask;
import dev.tauri.jsgcore.common.entity.ScheduledTaskType;
import dev.tauri.jsgcore.common.entity.State;
import dev.tauri.jsgcore.common.entity.StateType;
import dev.tauri.jsgcore.common.integration.ComputerDeviceHolder;
import dev.tauri.jsgcore.common.integration.ComputerDeviceProvider;
import dev.tauri.jsgcore.common.integration.IComputerDeviceHolder;
import dev.tauri.jsgcore.common.item.notebook.PageNotebookItemFilled;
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
import dev.tauri.jsgtransporters.common.energy.EnergyRequiredToOperateLanteanTransporter;
import dev.tauri.jsgtransporters.common.helpers.TeleportHelper;
import dev.tauri.jsgtransporters.common.helpers.UntransportableBlockException;
import dev.tauri.jsgtransporters.common.helpers.TeleportHelper.SwapFailurePowerSide;
import dev.tauri.jsgtransporters.common.item.lantean_transporter.LanteanTransporterNetworkCrystal;
import dev.tauri.jsgtransporters.common.lantean_transporter.LanteanTransporterConnectResult;
import dev.tauri.jsgtransporters.common.lantean_transporter.network.LanteanTransporterNetwork;
import dev.tauri.jsgtransporters.common.lantean_transporter.network.LanteanTransporterPos;
import dev.tauri.jsgtransporters.common.multistructure.mergehelper.LanteanTransporterMergeHelper;
import dev.tauri.jsgtransporters.common.registry.JSGTBlockEntities;
import dev.tauri.jsgtransporters.common.registry.JSGTItems;
import dev.tauri.jsgtransporters.common.registry.tags.JSGTItemTags;
import dev.tauri.jsgtransporters.common.state.renderer.LanteanTransporterRendererState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

public class LanteanTransporterBE extends JSGBlockEntity
        implements ITickable, IPreparable, BEStateProvider, IMultiStructureBE<LanteanTransporterMergeHelper>, ComputerDeviceProvider, ScheduledTaskExecutorInterface {

    public static LanteanTransporterNetwork getNetwork() {
        return LanteanTransporterNetwork.INSTANCE;
    }

    protected final UUID[] networks = new UUID[3];
    protected final String[] networkNames = new String[3];
    protected String name = null;
    protected UUID transporterId = null;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        updateIdentity();
        setChanged();
    }

    public UUID getTransporterId() {
        if (transporterId == null) {
            transporterId = UUID.randomUUID();
            setChanged();
        }
        return transporterId;
    }

    public UUID[] getNetworks() {
        return Arrays.copyOf(networks, networks.length);
    }

    public String[] getNetworkNames() {
        return Arrays.copyOf(networkNames, networkNames.length);
    }

    public LanteanTransporterPos getNetworkPos() {
        return new LanteanTransporterPos(getLevel().dimension(), getBlockPos(), getTransporterId(), name);
    }

    private float doorState = 0f;
    private float screenCoverState = 0f;
    private float accessPanelState = 0f;
    private LanteanTransporterMergeHelper mergeHelper;
    protected boolean isMerged;
    private boolean addedToWirelessNetwork = false;
    private boolean needRegenerate = false;

    protected List<ScheduledTask> scheduledTasks = new ArrayList<>();

    public LanteanTransporterBE(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
        super(pType, pPos, pBlockState);
        this.mergeHelper = new LanteanTransporterMergeHelper(this);
    }

    public LanteanTransporterBE(BlockPos pPos, BlockState pBlockState) {
        this(JSGTBlockEntities.LANTEAN_TRANSPORTER_BE.get(), pPos, pBlockState);
    }

    @Override
    public void tick(@NotNull Level level) {
        getMergeHelper().tick(level);
        if (!level.isClientSide) {
            if (!addedToWirelessNetwork) {
                addedToWirelessNetwork = true;
                getDeviceHolder().connectToWirelessNetwork();
            }
        }
    }

    @Override
    public LanteanTransporterMergeHelper getMergeHelper() {
        if (mergeHelper == null)
            mergeHelper = new LanteanTransporterMergeHelper(this);
        return mergeHelper;
    }

    public final boolean isMerged() {
        return isMerged;
    }

    public void setMerged(boolean merged) {
        if (this.isMerged == merged)
            return;
        isMerged = merged;
        if (isMerged) {
            onMerged();
        } else {
            onUnmerged();
        }
        setChanged();
    }

    public void onMerged() {
        getNetwork().putTransporter(getNetworkPos());
    }

    public void onUnmerged() {
        getNetwork().removeTransporter(getNetworkPos());
    }

    public void onTransporterBroken() {
        setMerged(false);
    }

    @Override
    public boolean prepareBE() {
        needRegenerate = true;
        busy = false;
        scheduledTasks.clear();
        getNetwork().removeTransporter(getNetworkPos());
        Arrays.fill(this.networks, null);
        Arrays.fill(this.networkNames, null);
        this.name = null;
        this.transporterId = null;
        setChanged();
        return true;
    }

    protected final JSGItemStackHandler inventory = new JSGItemStackHandler(9) {
        public boolean isItemValid(int slot, net.minecraft.world.item.ItemStack stack) {
            Item item = stack.getItem();
            boolean isItemEnergyCrystal = stack.is(JSGTItemTags.LANTEAN_TRANSPORTER_ENERGY_CRYSTALS)
                    && stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
            boolean isItemUpgradeCrystal = LanteanTransporterUpgradeEnum.contains(item);
            return switch (slot) {
                case 0, 1, 2 -> isItemUpgradeCrystal;
                case 3, 4 -> isItemUpgradeCrystal && !stack.is(JSGTItems.LANTEAN_TRANSPORTER_NETWORK_CRYSTAL.get());
                case 5 -> false; // TODO: implement fuse crystal
                case 6, 7, 8 -> isItemEnergyCrystal;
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
                case 6, 7, 8 -> {
                    updatePowerTier();
                }
            }
        }
    };

    public JSGItemStackHandler getInventory() {
        return inventory;
    }

    public boolean hasUpgrade(IUpgrade upgrade) {
        for (int i = 0; i <= 2; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty() && LanteanTransporterUpgradeEnum.contains(stack.getItem())) {
                if (LanteanTransporterUpgradeEnum.valueOf(stack.getItem()) == upgrade) {
                    return true;
                }
            }
        }
        return false;
    }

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
    private LanteanTransporterRendererState rendererState = new LanteanTransporterRendererState();

    public int getCurrentPowerTier() {
        return currentPowerTier;
    }

    public void updatePowerTier() {
        int powerTier = 1;

        for (int i = 6; i < 9; i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) {
                powerTier++;
            }
        }

        if (powerTier != currentPowerTier) {
            currentPowerTier = powerTier;

            energyStorage.clearStorages();

            for (int i = 6; i < 9; i++) {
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
        var computerCaps = getDeviceHolder().getOrCreateDeviceBasedOnCap(cap);
        if (computerCaps.isPresent()) {
            return computerCaps;
        }
        return super.getCapability(cap, side);
    }

    public void updateIdentity() {
        getNetwork().renameTransporter(getNetworkPos(), this.name);
    }

    public void updateNetworkLinks() {
        boolean changed = false;

        for (int i = 0; i <= 2; i++) {
            var currenNetwork = networks[i];
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty() && stack.is(JSGTItems.LANTEAN_TRANSPORTER_NETWORK_CRYSTAL.get())) {
                UUID newNetwork = LanteanTransporterNetworkCrystal.getNetworkIdFromStack(stack);
                if (networks[i] != newNetwork) {
                    if (networks[i] != null) {
                        var multiples = getNetworks();
                        multiples[i] = null;
                        if (Stream.of(multiples).filter(Objects::nonNull).noneMatch(id -> id.equals(currenNetwork))){
                            try {
                                getNetwork().removeTransporter(getNetworkPos(), currenNetwork);
                            } catch (NullPointerException e) {
                                JSGTransporters.logger.error("Error while removing transporter from network", e);
                            }
                        }
                    }
                    networks[i] = newNetwork;
                    getNetwork().putTransporter(getNetworkPos(), networks[i]);
                    changed = true;
                }
                String newNetworkName = PageNotebookItemFilled.getNameFromCompoundOptional(stack.getOrCreateTag())
                        .orElse(null); // on 1.21 change to use data component instead of nbt
                if (networkNames[i] != newNetworkName) {
                    networkNames[i] = newNetworkName;
                    changed = true;
                }
            } else {
                if (networks[i] != null) {
                    var multiples = getNetworks();
                    multiples[i] = null;
                    if (Stream.of(multiples).filter(Objects::nonNull).noneMatch(id -> id.equals(currenNetwork))){
                        try {
                            getNetwork().removeTransporter(getNetworkPos(), networks[i]);
                            changed = true;
                            networks[i] = null;
                            networkNames[i] = null;
                        } catch (NullPointerException e) {
                            JSGTransporters.logger.error("Error while removing transporter from network", e);
                        }
                    }
                }
            }
        }
        if (changed) {
            setChanged();
        }
    }

    @Override
    public void load(@Nonnull CompoundTag compound) {
        Arrays.fill(networks, null);
        Arrays.fill(networkNames, null);
        if (compound.contains("networks")) {
            CompoundTag networksTag = compound.getCompound("networks");
            for (int i = 0; i < networks.length; i++) {
                String key = String.valueOf((char) ('A' + i));
                if (networksTag.contains(key, Tag.TAG_COMPOUND)) {
                    CompoundTag networkTag = networksTag.getCompound(key);
                    if (networkTag.hasUUID("id")) {
                        networks[i] = networkTag.getUUID("id");
                        if (networkTag.contains("name", Tag.TAG_STRING)) {
                            networkNames[i] = networkTag.getString("name");
                        }
                    }
                }
            }
        }
        if (compound.contains("doorState")) {
            this.doorState = compound.getFloat("doorState");
        }
        if (compound.contains("screenCoverState")) {
            this.screenCoverState = compound.getFloat("screenCoverState");
        }
        if (compound.contains("accessPanelState")) {
            this.accessPanelState = compound.getFloat("accessPanelState");
        }
        this.isMerged = compound.getBoolean("isMerged");
        if (compound.contains("name", Tag.TAG_STRING)) {
            this.name = compound.getString("name");
        } else {
            this.name = null;
        }
        if (compound.hasUUID("transporterId")) {
            this.transporterId = compound.getUUID("transporterId");
        } else {
            this.transporterId = null;
        }
        if (compound.contains("target", Tag.TAG_COMPOUND)) {
            this.target = new LanteanTransporterPos(compound.getCompound("target")).getBlockEntity();
        } else {
            this.target = null;
        }
        ScheduledTask.deserializeList(compound.getCompound("scheduledTasks"), this.scheduledTasks, this);
        inventory.deserializeNBT(compound.getCompound("itemHandler"));
        energyStorage.deserializeNBT(compound.getCompound("energyStorage"));
        needRegenerate = compound.getBoolean("needRegenerate");
        super.load(compound);
    }

    @Override
    protected void saveAdditional(@Nonnull CompoundTag compound) {
        CompoundTag networksTag = new CompoundTag();
        for (int i = 0; i < networks.length; i++) {
            if (networks[i] != null) {
                String key = String.valueOf((char) ('A' + i));
                CompoundTag networkTag = new CompoundTag();
                networkTag.putUUID("id", networks[i]);
                if (networkNames[i] != null) {
                    networkTag.putString("name", networkNames[i]);
                }
                networksTag.put(key, networkTag);
            }
        }
        if (!networksTag.isEmpty()) {
            compound.put("networks", networksTag);
        }
        compound.putFloat("doorState", doorState);
        compound.putFloat("screenCoverState", screenCoverState);
        compound.putFloat("accessPanelState", accessPanelState);
        compound.putBoolean("isMerged", isMerged);
        if (this.name != null) {
            compound.putString("name", this.name);
        }
        if (this.transporterId != null) {
            compound.putUUID("transporterId", this.transporterId);
        }
        if (target != null) {
            compound.put("target", target.getNetworkPos().serializeNBT());
        }
        compound.put("scheduledTasks", ScheduledTask.serializeList(scheduledTasks));
        compound.put("itemHandler", inventory.serializeNBT());
        compound.put("energyStorage", energyStorage.serializeNBT());
        compound.putBoolean("needRegenerate", needRegenerate);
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
        if (level == null || level.isClientSide) {
            return;
        }
        if (targetPoint != null) {
            JSGCorePacketHandler.sendToClient(new StateUpdatePacketToClient(getBlockPos(), stateType, state),
                    targetPoint);
        } else {
            JSGTransporters.logger.debug("targetPoint was null trying to send {} from {}", this,
                    this.getClass().getCanonicalName());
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
    private boolean busy = false;
    private EnergyRequiredToOperateLanteanTransporter energyToOperate;
    private LanteanTransporterBE target;

    @Override
    public void onLoad() {
        var pos = getBlockPos();
        if (level != null) {
            if (!level.isClientSide) {
                this.targetPoint = new TargetPoint(pos.getX(), pos.getY(), pos.getZ(), 512, level.dimension());

                updatePowerTier();
            } else {
                JSGCorePacketHandler.sendToServer(
                        new StateUpdateRequestToServer(getBlockPos(), CoreStateTypes.RENDERER_STATE.get()));
                // JSGCorePacketHandler
                // .sendToServer(new StateUpdateRequestToServer(getBlockPos(),
                // CoreStateTypes.GUI_STATE.get()));
            }
        }
        getDeviceHolder().onLoad();
        super.onLoad();
    }

    @Override
    public void onChunkUnloaded() {
        getDeviceHolder().disconnectFromWirelessNetwork();
        super.onChunkUnloaded();
    }

    @Override
    public void setRemoved() {
        getDeviceHolder().onUnload();
        super.setRemoved();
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

    public LanteanTransporterConnectResult tryConnect(LanteanTransporterPos remotePos, ServerPlayer sender) {
        if (level == null || level.isClientSide) {
            return LanteanTransporterConnectResult.CLIENT;
        }
        if (!isMerged()) {
            return LanteanTransporterConnectResult.NOT_MERGED;
        }
        if (remotePos.getBlockEntity() == null || !remotePos.getBlockEntity().isMerged()) {
            return LanteanTransporterConnectResult.TARGET_NOT_MERGED;
        }
        if (isBusy()) {
            return LanteanTransporterConnectResult.BUSY;
        }
        if (remotePos.getBlockEntity().isBusy()) {
            return LanteanTransporterConnectResult.BUSY_TARGET;
        }

        var energyNeeded = getEnergyToOperate(remotePos);
        if (energyNeeded.getEnergyToStart() > getEnergyStored()) {
            return LanteanTransporterConnectResult.NO_POWER;
        }
        var remoteBE = remotePos.getBlockEntity();

        busy = true;
        remoteBE.busy = true;
        energyToOperate = energyNeeded;
        remoteBE.energyToOperate = energyNeeded;
        target = remoteBE;
        setChanged();
        remoteBE.setChanged();
        startTeleport(false);
        remoteBE.startTeleport(true);
        return LanteanTransporterConnectResult.OK;
    }

    private void startTeleport(boolean slave) {
        if (slave)
            return;
        teleport();
    }

    private void teleport() {
        var local = getVolume();
        var remote = target.getVolume();
        try {
            SwapFailurePowerSide sucess = TeleportHelper.rotateAndSwapVolumes(local, remote,
                    energyToOperate::getEnergyForTransport, target.energyToOperate::getEnergyForTransport, (l, r) -> {
                        if (!energyStorage.canFullyExtract(l)) {
                            throw new IllegalStateException("local");
                        }
                        if (!target.energyStorage.canFullyExtract(r)) {
                            throw new IllegalStateException("remote");
                        }
                        energyStorage.extractLongEnergy(l, false);
                        target.energyStorage.extractLongEnergy(r, false);
                    });
            if (sucess != SwapFailurePowerSide.OK){
                getDeviceHolder().sendSignal("lantean_transporter_transport_failure_" + sucess.name().toLowerCase(Locale.ROOT));
                target.getDeviceHolder().sendSignal("lantean_transporter_transport_failure_" + sucess.other().name().toLowerCase(Locale.ROOT));
            }
        } catch (IllegalArgumentException e) {
            JSGTransporters.logger.error("Error while transporting", e);
        } catch (UntransportableBlockException e) {
            JSGTransporters.logger.info("Transport failed due to untransportable block", e);
                        final String UNTRANSPORTABLE_BLOCK_ERROR_SIGNAL = "lantean_transporter_transport_failure_untransportable_block";
                        getDeviceHolder().sendSignal(UNTRANSPORTABLE_BLOCK_ERROR_SIGNAL);
                        target.getDeviceHolder().sendSignal(UNTRANSPORTABLE_BLOCK_ERROR_SIGNAL);
                        JSGTransporters.logger.info("Transport failed due to untransportable block", e);
        }
        busy = false;
        target.busy = false;
        setChanged();
        target.setChanged();
    }

    public TeleportHelper.Volume getVolume() {
        final TeleportHelper.Volume volume = new TeleportHelper.Volume(level,
                getBlockPos().offset(mergeHelper.getHorizontalFacing().getNormal()).offset(0, 2, 0),
                getBlockPos().offset(mergeHelper.getHorizontalFacing().getNormal().multiply(3)
                        .offset(mergeHelper.getHorizontalFacing().getClockWise().getNormal())),
                mergeHelper.getHorizontalFacing());
        return volume;
    }

    private EnergyRequiredToOperateLanteanTransporter getEnergyToOperate(LanteanTransporterPos remotePos) {
        return new EnergyRequiredToOperateLanteanTransporter(0, 0); // TODO remove temporary zero energy requirement
    }

    private boolean isBusy() {
        return busy;
    }

    public boolean accessPanelOpen() {
        return false; // !Temp
    }

    public boolean accessPanelClosed() {
        return true; // !Temp
    }

    protected final ComputerDeviceHolder deviceHolder = new ComputerDeviceHolder(this);

    @Override
    public ComputerDeviceHolder getDeviceHolder() {
        return deviceHolder;
    }

    @Override
    public String getDeviceType() {
        return "LANTEAN_TRANSPORTER";
    }

    protected void regenerateTransporter() {
        var level = getLevel();
        if (level == null || level.isClientSide) {
            return;
        }
        JSGTransporters.logger.info("Regenerating transporter at {} in {}", getBlockPos(), level.dimension().location());
        this.transporterId = null;
        updateNetworkLinks();
        updateIdentity();
        setChanged();
    }

    protected void tryRegenerateTransporterIfNeeded() {
        if (needRegenerate) {
            regenerateTransporter();
            needRegenerate = false;
            setChanged();
        }
    }

    @Override
    public void addTask(ScheduledTask arg0) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addTask'");
    }

    @Override
    public void executeTask(ScheduledTaskType arg0, @NotNull CompoundTag arg1) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'executeTask'");
    }
}
