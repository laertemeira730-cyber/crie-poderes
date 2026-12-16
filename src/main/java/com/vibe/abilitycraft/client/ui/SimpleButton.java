package com.vibe.abilitycraft.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class SimpleButton extends AbstractButton {

    private final Component label;
    private final boolean green;
    private final Runnable action;

    public SimpleButton(Component label, int x, int y, int width, int height, boolean green, Runnable action) {
        super(x, y, width, height, Component.empty());
        this.label = label;
        this.green = green;
        this.action = action;
    }

    @Override
    public void onPress() {
        action.run();
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        UiRender.button(graphics, getX(), getY(), width, height, isHoveredOrFocused(), green);
        var font = Minecraft.getInstance().font;
        Component rendered = UiRender.styled(label);
        int color = green ? 0xFFFFFF : UiRender.TEXT;
        if (!active) {
            color = UiRender.TEXT_DIM;
        }
        graphics.drawCenteredString(font, rendered, getX() + width / 2,
                getY() + (height - 8) / 2, color);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
