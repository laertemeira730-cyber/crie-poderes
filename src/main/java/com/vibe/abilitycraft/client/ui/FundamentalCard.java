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

    private static final String MOD_ID = com.vibe.abilitycraft.AbilityCraft.MOD_ID;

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
        int iconX = getX() + 5;
        int iconY = getY() + (height - 16) / 2;
        graphics.blit(new ResourceLocation(MOD_ID, "textures/gui/icons/" + fundamental.id() + ".png"),
                iconX, iconY, 0, 0, 16, 16, 16, 16);

        var font = Minecraft.getInstance().font;
        int textX = iconX + 20;
        Component name = UiRender.styled(AbilityNames.fundamental(fundamental));
        graphics.drawString(font, name, textX, getY() + 5, UiRender.TEXT, false);

        int rightX = getX() + width - 5;
        if (!unlocked) {
            Component unlock = UiRender.styled(Component.translatable("screen.abilitycraft.unlock"));
            graphics.drawString(font, unlock, rightX - font.width(unlock), getY() + 5,
                    UiRender.GREEN, false);
            Component cost = UiRender.styled(Component.translatable("screen.abilitycraft.levels_short", xpLevels));
            graphics.drawString(font, cost, rightX - font.width(cost), getY() + height - 13,
                    UiRender.GOLD, false);
        } else if (selected) {
            Component chosen = UiRender.styled(Component.translatable("screen.abilitycraft.selected"));
            graphics.drawString(font, chosen, rightX - font.width(chosen), getY() + 5, UiRender.TEXT_DIM, false);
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
