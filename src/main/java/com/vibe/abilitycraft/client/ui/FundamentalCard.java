package com.vibe.abilitycraft.client.ui;

import com.vibe.abilitycraft.Config;
import com.vibe.abilitycraft.ability.AbilityNames;
import com.vibe.abilitycraft.ability.Fundamental;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class FundamentalCard extends AbstractButton {

    private final Fundamental fundamental;
    private final boolean unlocked;
    private final boolean selected;
    private final int xpLevels;
    private final Runnable onPressAction;

    public FundamentalCard(Fundamental fundamental, boolean unlocked, boolean selected,
                           int xpLevels, int x, int y, int width, int height, Runnable onPressAction) {
        super(x, y, width, height, Component.empty());
        this.fundamental = fundamental;
        this.unlocked = unlocked;
        this.selected = selected;
        this.xpLevels = xpLevels;
        this.onPressAction = onPressAction;
    }

    @Override
    public void onPress() {
        onPressAction.run();
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        UiRender.card(graphics, getX(), getY(), width, height, selected);
        var font = Minecraft.getInstance().font;
        int iconX = getX() + 4;
        int iconY = getY() + (height - 16) / 2;
        UiRender.icon(graphics, UiRender.fundamentalIcon(fundamental.id()), iconX, iconY, 16);

        int textX = iconX + 19;
        int nameWidth = width - 19 - 4 - 30;
        String name = font.plainSubstrByWidth(AbilityNames.fundamental(fundamental).getString(), nameWidth);
        graphics.drawString(font, name, textX, getY() + 4, UiRender.TEXT, false);

        int rightX = getX() + width - 4;
        if (!unlocked) {
            graphics.blit(UiRender.fundamentalIcon("lock"), rightX - 22, getY() + 4, 8, 8, 0, 0, 16, 16, 16, 16);
            Component cost = UiRender.styled(Component.translatable("screen.abilitycraft.levels_short", xpLevels));
            graphics.drawString(font, cost, rightX - font.width(cost), getY() + 4, UiRender.GOLD, false);
        } else if (selected) {
            Component chosen = UiRender.styled(Component.translatable("screen.abilitycraft.selected"));
            graphics.drawString(font, chosen, rightX - font.width(chosen), getY() + 4, UiRender.GREEN, false);
        }
        if (isHoveredOrFocused()) {
            graphics.fill(getX(), getY(), getX() + width, getY() + height, 0x22FFFFFF);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
