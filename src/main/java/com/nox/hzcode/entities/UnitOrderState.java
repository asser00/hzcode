package com.nox.hzcode.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import org.jetbrains.annotations.Nullable;

/** Persistent unit-order state shared by entity logic and NBT persistence. */
public final class UnitOrderState {
    private EntityOrder order = EntityOrder.FOLLOW;
    @Nullable private BlockPos defendAnchor;

    public EntityOrder getOrder() {
        return order;
    }

    /**
     * Changes the order and captures the current position as the defend anchor when DEFEND is
     * first selected. A null position leaves the previous anchor untouched.
     */
    public void setOrder(EntityOrder order, @Nullable BlockPos currentPosition) {
        if (order == null) return;
        this.order = order;
        if (order == EntityOrder.DEFEND && currentPosition != null) {
            this.defendAnchor = currentPosition.immutable();
        }
    }

    @Nullable
    public BlockPos getDefendAnchor() {
        return defendAnchor;
    }

    public void setDefendAnchor(@Nullable BlockPos defendAnchor) {
        this.defendAnchor = defendAnchor == null ? null : defendAnchor.immutable();
    }

    public void writeNBT(CompoundTag tag) {
        tag.putString("UnitOrder", order.name());
        if (defendAnchor != null) tag.put("DefendAnchor", NbtUtils.writeBlockPos(defendAnchor));
    }

    public void readNBT(CompoundTag tag) {
        EntityOrder parsed = EntityOrder.parse(tag.getString("UnitOrder"));
        order = parsed == null ? EntityOrder.FOLLOW : parsed;
        defendAnchor = tag.contains("DefendAnchor") ? NbtUtils.readBlockPos(tag.getCompound("DefendAnchor")) : null;
    }
}
