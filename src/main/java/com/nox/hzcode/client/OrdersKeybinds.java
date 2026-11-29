package com.nox.hzcode.client;

import com.nox.hzcode.entities.AbstractHordeMob;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;

public final class OrdersKeybinds {
    public static final KeyMapping ORDERS_KEY = new KeyMapping("key.hzcode.orders", 71, "key.categories.hzcode");

    private OrdersKeybinds() {}

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(ORDERS_KEY);
    }

    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null || minecraft.player == null || !ORDERS_KEY.consumeClick()) return;
        if (!(minecraft.hitResult instanceof EntityHitResult hitResult)) return;
        if (!(hitResult.getEntity() instanceof AbstractHordeMob mob)) return;
        if (!mob.isTamed() || minecraft.player.getUUID() == null || !minecraft.player.getUUID().equals(mob.getOwnerUUID())) return;
        if (minecraft.hitResult.getLocation().distanceToSqr(minecraft.player.getEyePosition()) > 36.0) return;
        minecraft.setScreen(new OrdersScreen(mob.getId(), mob.getName().getString(), mob.getOrder()));
    }
}
