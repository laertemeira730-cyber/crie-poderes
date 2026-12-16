package com.vibe.abilitycraft.client.ui;

import com.vibe.abilitycraft.AbilityCraft;
import net.minecraft.client.gui.GuiGraphics;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

public final class UiRender {

    public static final ResourceLocation PANEL = new ResourceLocation(AbilityCraft.MOD_ID, "textures/gui/panel.png");
    public static final ResourceLocation CARD = new ResourceLocation(AbilityCraft.MOD_ID, "textures/gui/card.png");
    public static final ResourceLocation CARD_SELECTED = new ResourceLocation(AbilityCraft.MOD_ID, "textures/gui/card_selected.png");
    public static final ResourceLocation BUTTON_GREEN = new ResourceLocation(AbilityCraft.MOD_ID, "textures/gui/button_green.png");
    public static final ResourceLocation BUTTON_GREEN_HOVER = new ResourceLocation(AbilityCraft.MOD_ID, "textures/gui/button_green_hover.png");
    public static final ResourceLocation BUTTON_DARK = new ResourceLocation(AbilityCraft.MOD_ID, "textures/gui/button_dark.png");
    public static final ResourceLocation BUTTON_DARK_HOVER = new ResourceLocation(AbilityCraft.MOD_ID, "textures/gui/button_dark_hover.png");
    public static final ResourceLocation PILL = new ResourceLocation(AbilityCraft.MOD_ID, "textures/gui/pill.png");

    public static final Style UI_FONT = Style.EMPTY.withFont(new ResourceLocation(AbilityCraft.MOD_ID, "ui"));

    public static final int GOLD = 0xE8B93E;
    public static final int GREEN = 0x22C55E;
    public static final int TEXT = 0xE8ECFF;
    public static final int TEXT_DIM = 0x8A93B5;

    private UiRender() {
    }

    public static MutableComponent styled(Component component) {
        return component.copy().withStyle(UI_FONT);
    }

    public static void panel(GuiGraphics graphics, int x, int y, int width, int height) {
        nineSlice(graphics, PANEL, x, y, width, height, 14, 128);
    }

    public static void card(GuiGraphics graphics, int x, int y, int width, int height, boolean selected) {
        nineSlice(graphics, selected ? CARD_SELECTED : CARD, x, y, width, height, 6, 96);
    }

    public static void button(GuiGraphics graphics, int x, int y, int width, int height,
                              boolean hovered, boolean green) {
        ResourceLocation texture;
        if (green) {
            texture = hovered ? BUTTON_GREEN_HOVER : BUTTON_GREEN;
        } else {
            texture = hovered ? BUTTON_DARK_HOVER : BUTTON_DARK;
        }
        nineSlice(graphics, texture, x, y, width, height, 4, 64);
    }

    public static void pill(GuiGraphics graphics, int x, int y, int width, int height) {
        nineSlice(graphics, PILL, x, y, width, height, 8, 48);
    }

    private static void nineSlice(GuiGraphics graphics, ResourceLocation texture,
                                  int x, int y, int width, int height, int corner, int texSize) {
        graphics.blit(texture, x, y, width, height, 0, 0, texSize, texSize, texSize, texSize);
    }

    public static void icon(GuiGraphics graphics, ResourceLocation icon, int x, int y, int size) {
        graphics.blit(icon, x, y, size, size, 0, 0, 32, 32, 32, 32);
    }

    public static ResourceLocation fundamentalIcon(String fundamentalId) {
        return new ResourceLocation(AbilityCraft.MOD_ID, "textures/gui/icons/" + fundamentalId + ".png");
    }
}
