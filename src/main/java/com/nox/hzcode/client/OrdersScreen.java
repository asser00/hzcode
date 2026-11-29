package com.nox.hzcode.client;

import com.nox.hzcode.entities.EntityOrder;
import com.nox.hzcode.network.ModNetwork;
import com.nox.hzcode.network.OrderPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Minimal three-button order picker for the raycast owned unit. */
public class OrdersScreen extends Screen {
    private final int entityId;
    private final String entityName;
    private final EntityOrder currentOrder;

    public OrdersScreen(int entityId, String entityName, EntityOrder currentOrder) {
        super(Component.translatable("screen.hzcode.orders"));
        this.entityId = entityId;
        this.entityName = entityName;
        this.currentOrder = currentOrder;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int top = this.height / 2 - 45;
        for (EntityOrder order : EntityOrder.values()) {
            Component label = Component.literal((order == currentOrder ? "[*] " : "") + order.name());
            Button button = Button.builder(label, pressed -> {
                ModNetwork.sendToServer(new OrderPacket(entityId, order.name()));
                this.onClose();
            }).bounds(centerX - 100, top, 200, 20).build();
            button.active = order != currentOrder;
            this.addRenderableWidget(button);
            top += 24;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 70, 0xFFFFFF);
        graphics.drawCenteredString(this.font, Component.literal(entityName), this.width / 2, this.height / 2 - 58, 0xA0A0A0);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
