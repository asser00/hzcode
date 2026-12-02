package com.nox.hzcode.network;

import com.nox.hzcode.entities.AbstractHordeMob;
import com.nox.hzcode.entities.EntityOrder;
import com.nox.hzcode.entities.RecruitmentRules;
import com.nox.hzcode.sound.SoundCues;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

public final class OrderPacket {
    private final int entityId;
    private final String orderName;

    public OrderPacket(int entityId, String orderName) {
        this.entityId = entityId;
        this.orderName = orderName;
    }

    public static void encode(OrderPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.entityId);
        buffer.writeUtf(packet.orderName);
    }

    public static OrderPacket decode(FriendlyByteBuf buffer) {
        return new OrderPacket(buffer.readVarInt(), buffer.readUtf());
    }

    public static void handle(OrderPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender == null) return;
            Entity entity = sender.level().getEntity(packet.entityId);
            if (!(entity instanceof AbstractHordeMob mob) || entity.level() != sender.level()) return;
            if (!mob.isTamed() || !RecruitmentRules.isOwner(mob.getOwnerUUID(), sender.getUUID())) return;
            EntityOrder order = EntityOrder.parse(packet.orderName);
            if (order == null) return;
            mob.setOrder(order);
            SoundCues.command(mob);
            sender.displayClientMessage(Component.literal("Order: " + order.name()), true);
        });
        context.setPacketHandled(true);
    }
}
