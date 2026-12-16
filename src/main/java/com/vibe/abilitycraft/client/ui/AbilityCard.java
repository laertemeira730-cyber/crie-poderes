package com.vibe.abilitycraft.client.ui;

import com.vibe.abilitycraft.ability.AbilityDefinition;
import com.vibe.abilitycraft.ability.AbilityNames;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class AbilityCard extends AbstractButton {

    private final AbilityDefinition ability;
    private final boolean equipped;
    private final Runnable onPressAction;

    public AbilityCard(AbilityDefinition ability, boolean equipped,
                       int x, int y, int width, int height, Runnable onPressAction) {
        super(x, y, width, height, Component.empty());
        this.ability = ability;
        this.equipped = equipped;
        this.onPressAction = onPressAction;
    }

    @Override
    public void onPress() {
        onPressAction.run();
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        UiRender.card(graphics, getX(), getY(), width, height, equipped);
        var font = Minecraft.getInstance().font;

        int iconX = getX() + 4;
        int iconY = getY() + (height - 16) / 2;
        UiRender.icon(graphics, UiRender.fundamentalIcon(ability.fundamentals().get(0).id()), iconX, iconY, 16);
        if (ability.fundamentals().size() > 1) {
            int badgeSize = 9;
            UiRender.icon(graphics,
                    UiRender.fundamentalIcon(ability.fundamentals().get(1).id()),
                    iconX + 16 - badgeSize, iconY + 16 - badgeSize, badgeSize);
        }

        int textX = iconX + 20;
        int nameWidth = width - 20 - 4 - 22;
        String name = font.plainSubstrByWidth(AbilityNames.displayName(ability).getString(), nameWidth);
        graphics.drawString(font, name, textX, getY() + 4, UiRender.TEXT, false);

        if (equipped) {
            Component tag = UiRender.styled(Component.translatable("screen.abilitycraft.equipped"));
            graphics.drawString(font, tag, getX() + width - 4 - font.width(tag), getY() + 4,
                    UiRender.GOLD, false);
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
