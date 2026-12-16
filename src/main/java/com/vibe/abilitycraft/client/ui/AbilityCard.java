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
        Component name = UiRender.styled(AbilityNames.displayName(ability));
        graphics.drawString(font, name, getX() + 6, getY() + 4, UiRender.TEXT, false);

        StringBuilder forms = new StringBuilder();
        for (int i = 0; i < ability.fundamentals().size(); i++) {
            if (i > 0) {
                forms.append(" + ");
            }
            forms.append(font.plainSubstrByWidth(
                    AbilityNames.fundamental(ability.fundamentals().get(i)).getString(), 40));
        }
        graphics.drawString(font, UiRender.styled(Component.literal(forms.toString())),
                getX() + 6, getY() + height - 12, UiRender.TEXT_DIM, false);

        Component tag = UiRender.styled(Component.translatable(
                equipped ? "screen.abilitycraft.equipped" : "screen.abilitycraft.tap_equip"));
        graphics.drawString(font, tag, getX() + width - 6 - font.width(tag), getY() + 4,
                equipped ? UiRender.GOLD : UiRender.TEXT_DIM, false);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
