package com.nox.hzcode.entities;

import com.nox.hzcode.horde.HordeLink;
import com.nox.hzcode.horde.HordeType;
import com.nox.hzcode.sound.SoundCues;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Base class for humanoid horde members (soldiers, scavengers, terrorists): horde link plus a
 * persisted 27-slot inventory exposed through the Forge item-handler capability.
 */
public abstract class AbstractHordeMob extends PathfinderMob implements IHordeEntity, ITameableHorde {
    private static final EntityDataAccessor<Integer> ORDER =
            SynchedEntityData.defineId(AbstractHordeMob.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<java.util.Optional<UUID>> OWNER =
            SynchedEntityData.defineId(AbstractHordeMob.class, EntityDataSerializers.OPTIONAL_UUID);
    private final HordeLink hordeLink = new HordeLink();
    private final UnitOrderState unitOrderState = new UnitOrderState();
    private final ItemStackHandler inventory = new ItemStackHandler(27);
    private final LazyOptional<IItemHandler> itemCapability = LazyOptional.of(() -> inventory);
    private LivingEntity lastVoiceTarget;

    protected AbstractHordeMob(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            SoundCues.tickAmbient(this);
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive() && target != lastVoiceTarget) SoundCues.onTargetAcquired(this);
            lastVoiceTarget = target;
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ORDER, EntityOrder.FOLLOW.ordinal());
        this.entityData.define(OWNER, java.util.Optional.empty());
    }

    @Override
    public UUID getHordeId() { return hordeLink.getHordeId(); }

    @Override
    public void setHordeId(UUID hordeId) { hordeLink.setHordeId(hordeId); }

    @Override
    public boolean isHordeLeader() { return hordeLink.isLeader(); }

    @Override
    public void setHordeLeader(boolean leader) { hordeLink.setLeader(leader); }

    public ItemStackHandler getInventory() { return inventory; }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemCapability.cast();
        return super.getCapability(cap, side);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        hordeLink.writeNBT(tag);
        tag.put("Inventory", inventory.serializeNBT());
        UUID owner = getOwnerUUID();
        if (owner != null) tag.putUUID("Owner", owner);
        unitOrderState.writeNBT(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        hordeLink.readNBT(tag);
        if (tag.contains("Inventory")) inventory.deserializeNBT(tag.getCompound("Inventory"));
        setTamed(tag.hasUUID("Owner") ? tag.getUUID("Owner") : null);
        unitOrderState.readNBT(tag);
        this.entityData.set(ORDER, unitOrderState.getOrder().ordinal());
    }

    @Override
    public boolean isTamed() { return getOwnerUUID() != null; }

    @Override
    @Nullable
    public UUID getOwnerUUID() { return this.entityData.get(OWNER).orElse(null); }

    @Override
    public void setTamed(@Nullable UUID owner) {
        this.entityData.set(OWNER, java.util.Optional.ofNullable(owner));
    }

    public EntityOrder getOrder() {
        return EntityOrder.fromOrdinal(this.entityData.get(ORDER));
    }

    public void setOrder(EntityOrder order) {
        if (order == null) return;
        unitOrderState.setOrder(order, order == EntityOrder.DEFEND ? blockPosition() : null);
        this.entityData.set(ORDER, order.ordinal());
    }

    @Nullable
    public BlockPos getDefendAnchor() {
        return unitOrderState.getDefendAnchor();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return getHordeId() == null && !isTamed() && super.removeWhenFarAway(distanceToClosestPlayer);
    }

    @Override
    public void remove(net.minecraft.world.entity.Entity.RemovalReason reason) {
        super.remove(reason);
        itemCapability.invalidate();
    }
}
