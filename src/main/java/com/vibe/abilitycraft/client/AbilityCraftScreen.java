package com.vibe.abilitycraft.client;

import com.vibe.abilitycraft.ability.AbilityNames;
import com.vibe.abilitycraft.ability.AbilityResolver;
import com.vibe.abilitycraft.ability.Fundamental;
import com.vibe.abilitycraft.network.CraftAbilityC2SPacket;
import com.vibe.abilitycraft.network.EquipAbilityC2SPacket;
import com.vibe.abilitycraft.network.ModNetwork;
import com.vibe.abilitycraft.network.UnlockFundamentalC2SPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.util.ArrayList;
import java.util.List;

public class AbilityCraftScreen extends Screen {

    private static final int GRID_COLUMNS = 5;
    private static final int BUTTON_WIDTH = 92;
    private static final int BUTTON_HEIGHT = 20;
    private static final int PANEL_WIDTH = 5 * (BUTTON_WIDTH + 4) + 8;
    private static final int PANEL_HEIGHT = 210;

    private final List<Fundamental> selected = new ArrayList<>();
    private int leftPos;
    private int topPos;
    private List<String> lastAbilities = List.of();
    private int lastPoints = -1;

    public AbilityCraftScreen() {
        super(Component.translatable("screen.abilitycraft.craft"));
    }

    @Override
    protected void init() {
        this.leftPos = (this.width - PANEL_WIDTH) / 2;
        this.topPos = (this.height - PANEL_HEIGHT) / 2;
        this.lastAbilities = List.copyOf(ClientProgress.getAbilities());
        this.lastPoints = ClientProgress.getPoints();

        Fundamental[] fundamentals = Fundamental.values();
        for (int i = 0; i < fundamentals.length; i++) {
            int column = i % GRID_COLUMNS;
            int row = i / GRID_COLUMNS;
            int x = this.leftPos + 4 + column * (BUTTON_WIDTH + 4);
            int y = this.topPos + 34 + row * (BUTTON_HEIGHT + 4);
            Fundamental fundamental = fundamentals[i];
            addRenderableWidget(Button.builder(fundamentalLabel(fundamental), button -> onClick(fundamental))
                    .bounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT)
                    .build());
        }

        int abilitiesY = this.topPos + PANEL_HEIGHT - 66;
        List<String> abilities = ClientProgress.getAbilities();
        for (int i = 0; i < Math.min(abilities.size(), 2); i++) {
            String combo = abilities.get(i);
            String name = AbilityResolver.resolve(combo)
                    .map(ability -> AbilityNames.displayName(ability).getString())
                    .orElse(combo);
            boolean equipped = combo.equals(ClientProgress.getEquipped());
            int x = this.leftPos + 4 + i * (BUTTON_WIDTH + 4);
            addRenderableWidget(Button.builder(Component.literal((equipped ? "> " : "") + name), b -> equip(combo))
                    .bounds(x, abilitiesY, BUTTON_WIDTH, 20).build());
        }

        addRenderableWidget(Button.builder(Component.translatable("screen.abilitycraft.craft_button"),
                        button -> craft()).bounds(this.leftPos + 4, this.topPos + PANEL_HEIGHT - 24, 70, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"),
                        button -> onClose()).bounds(this.leftPos + PANEL_WIDTH - 54, this.topPos + PANEL_HEIGHT - 24, 50, 20).build());
    }

    @Override
    public void tick() {
        if (!lastAbilities.equals(ClientProgress.getAbilities()) || lastPoints != ClientProgress.getPoints()) {
            this.rebuildWidgets();
        }
    }

    private MutableComponent fundamentalLabel(Fundamental fundamental) {
        MutableComponent label = AbilityNames.fundamental(fundamental);
        Style style = Style.EMPTY.withColor(TextColor.fromRgb(fundamental.color()));
        if (!ClientProgress.getUnlocked().contains(fundamental.id())) {
            style = style.withStrikethrough(true);
        }
        return label.withStyle(style);
    }

    private void onClick(Fundamental fundamental) {
        if (!ClientProgress.getUnlocked().contains(fundamental.id())) {
            ModNetwork.CHANNEL.sendToServer(new UnlockFundamentalC2SPacket(fundamental.id()));
            return;
        }
        if (selected.contains(fundamental)) {
            selected.remove(fundamental);
        } else if (selected.size() < 3) {
            selected.add(fundamental);
        }
    }

    private void craft() {
        if (selected.isEmpty()) {
            return;
        }
        List<String> ids = selected.stream().map(Fundamental::id).toList();
        ModNetwork.CHANNEL.sendToServer(new CraftAbilityC2SPacket(ids));
        selected.clear();
    }

    private void equip(String comboId) {
        ModNetwork.CHANNEL.sendToServer(new EquipAbilityC2SPacket(comboId));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(this.leftPos, this.topPos, this.leftPos + PANEL_WIDTH, this.topPos + PANEL_HEIGHT, 0xC0101018);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.topPos + 10, 0xFFFFFF);

        graphics.drawString(this.font,
                Component.translatable("screen.abilitycraft.points", ClientProgress.getPoints()),
                this.leftPos + 4, this.topPos + 24, 0xFFD75E);

        StringBuilder selection = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            if (i > 0) {
                selection.append(" + ");
            }
            if (i < selected.size()) {
                selection.append(this.font.plainSubstrByWidth(AbilityNames.fundamental(selected.get(i)).getString(), 70));
            } else {
                selection.append("___");
            }
        }
        graphics.drawString(this.font, Component.literal(selection.toString()),
                this.leftPos + 84, this.topPos + PANEL_HEIGHT - 19, 0xE0E0E0);

        int abilitiesY = this.topPos + PANEL_HEIGHT - 66;
        graphics.drawString(this.font, Component.translatable("screen.abilitycraft.abilities"),
                this.leftPos + 4, abilitiesY - 12, 0xA0A0A0);
        List<String> abilities = ClientProgress.getAbilities();
        if (abilities.size() > 2) {
            graphics.drawString(this.font,
                    Component.translatable("screen.abilitycraft.more", abilities.size() - 2),
                    this.leftPos + 4 + 2 * (BUTTON_WIDTH + 4), abilitiesY + 6, 0xA0A0A0);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
