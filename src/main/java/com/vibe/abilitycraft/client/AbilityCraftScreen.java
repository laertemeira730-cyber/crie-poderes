package com.vibe.abilitycraft.client;

import com.vibe.abilitycraft.AbilityCraft;
import com.vibe.abilitycraft.Config;
import com.vibe.abilitycraft.ability.AbilityDefinition;
import com.vibe.abilitycraft.ability.AbilityNames;
import com.vibe.abilitycraft.ability.AbilityResolver;
import com.vibe.abilitycraft.ability.Fundamental;
import com.vibe.abilitycraft.client.ui.AbilityCard;
import com.vibe.abilitycraft.client.ui.FundamentalCard;
import com.vibe.abilitycraft.client.ui.UiRender;
import com.vibe.abilitycraft.network.CraftAbilityC2SPacket;
import com.vibe.abilitycraft.network.EquipAbilityC2SPacket;
import com.vibe.abilitycraft.network.ModNetwork;
import com.vibe.abilitycraft.network.UnlockFundamentalC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class AbilityCraftScreen extends Screen {

    private static final int COLUMNS = 3;
    private static final int CARD_WIDTH = 70;
    private static final int CARD_HEIGHT = 24;
    private static final int CARD_GAP = 3;
    private static final int PANEL_WIDTH = COLUMNS * CARD_WIDTH + (COLUMNS - 1) * CARD_GAP + 12;

    private final List<Fundamental> selected = new ArrayList<>();
    private int leftPos;
    private int topPos;
    private List<String> lastAbilities = List.of();
    private int lastUnlockedCount = -1;

    public AbilityCraftScreen() {
        super(Component.translatable("screen.abilitycraft.craft"));
    }

    @Override
    protected void init() {
        this.leftPos = (this.width - PANEL_WIDTH) / 2;
        this.topPos = (this.height - 250) / 2;
        this.lastAbilities = List.copyOf(ClientProgress.getAbilities());
        this.lastUnlockedCount = ClientProgress.getUnlocked().size();

        Fundamental[] fundamentals = Fundamental.values();
        for (int i = 0; i < fundamentals.length; i++) {
            int column = i % COLUMNS;
            int row = i / COLUMNS;
            int x = this.leftPos + 6 + column * (CARD_WIDTH + CARD_GAP);
            int y = this.topPos + 32 + row * (CARD_HEIGHT + CARD_GAP);
            Fundamental fundamental = fundamentals[i];
            boolean unlocked = ClientProgress.getUnlocked().contains(fundamental.id());
            addRenderableWidget(new FundamentalCard(fundamental, unlocked, selected.contains(fundamental),
                    Config.UNLOCK_COST_LEVELS.get(), x, y, CARD_WIDTH, CARD_HEIGHT,
                    () -> onClick(fundamental)));
        }

        int craftCost = craftCost();
        addRenderableWidget(new com.vibe.abilitycraft.client.ui.SimpleButton(
                UiRender.styled(Component.translatable("screen.abilitycraft.craft_button", craftCost)),
                this.leftPos + 6, this.topPos + 168, 70, 16, true, this::craft));

        List<String> abilities = ClientProgress.getAbilities();
        for (int i = 0; i < Math.min(abilities.size(), 3); i++) {
            String combo = abilities.get(i);
            AbilityDefinition ability = AbilityResolver.resolve(combo).orElse(null);
            if (ability == null) {
                continue;
            }
            int x = this.leftPos + 6 + i * (CARD_WIDTH + CARD_GAP);
            int cardY = this.topPos + 198;
            for (int slot = 0; slot < ClientProgress.SLOTS; slot++) {
                int slotIndex = slot;
                addRenderableWidget(new com.vibe.abilitycraft.client.ui.SimpleButton(
                        UiRender.styled(Component.literal(String.valueOf(slot + 1))),
                        x + CARD_WIDTH - 14 - slot * 13, cardY + CARD_HEIGHT - 14, 12, 12, false,
                        () -> equip(combo, slotIndex)));
            }
            addRenderableWidget(new AbilityCard(ability, isEquipped(combo),
                    x, cardY, CARD_WIDTH, CARD_HEIGHT, () -> {
            }));
        }

        addRenderableWidget(new com.vibe.abilitycraft.client.ui.SimpleButton(
                UiRender.styled(Component.translatable("gui.done")),
                this.leftPos + PANEL_WIDTH - 50, this.topPos + 230, 44, 14, false, this::onClose));
    }

    @Override
    public void tick() {
        if (!lastAbilities.equals(ClientProgress.getAbilities())
                || lastUnlockedCount != ClientProgress.getUnlocked().size()) {
            this.rebuildWidgets();
        }
    }

    private int craftCost() {
        if (selected.isEmpty()) {
            return 0;
        }
        return AbilityResolver.resolve(new ArrayList<>(selected)).xpCost();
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
        this.rebuildWidgets();
    }

    private void craft() {
        if (selected.isEmpty()) {
            return;
        }
        List<String> ids = selected.stream().map(Fundamental::id).toList();
        ModNetwork.CHANNEL.sendToServer(new CraftAbilityC2SPacket(ids));
        selected.clear();
    }

    private void equip(String comboId, int slot) {
        ModNetwork.CHANNEL.sendToServer(new EquipAbilityC2SPacket(comboId, slot));
    }

    private boolean isEquipped(String comboId) {
        for (int i = 0; i < ClientProgress.SLOTS; i++) {
            if (ClientProgress.getEquippedSlot(i).equals(comboId)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        var font = Minecraft.getInstance().font;

        UiRender.panel(graphics, this.leftPos, this.topPos, PANEL_WIDTH, 250);

        Component title = UiRender.styled(Component.translatable("screen.abilitycraft.craft"));
        graphics.drawString(font, title, this.leftPos + 8, this.topPos + 9, UiRender.TEXT, false);

        String pillText = Component.translatable("screen.abilitycraft.xp_pill",
                Minecraft.getInstance().player != null ? Minecraft.getInstance().player.experienceLevel : 0).getString();
        int pillWidth = Math.max(48, font.width(pillText) + 26);
        int pillX = this.leftPos + PANEL_WIDTH - pillWidth - 8;
        UiRender.pill(graphics, pillX, this.topPos + 6, pillWidth, 14);
        graphics.blit(XP_ICON, pillX + 4, this.topPos + 7, 12, 12, 0, 0, 32, 32, 32, 32);
        graphics.drawString(font, pillText, pillX + 18, this.topPos + 10, UiRender.GOLD, false);

        graphics.drawString(font, UiRender.styled(Component.translatable("screen.abilitycraft.fundamentals")),
                this.leftPos + 8, this.topPos + 25, UiRender.TEXT_DIM, false);

        StringBuilder selection = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            if (i > 0) {
                selection.append(" + ");
            }
            if (i < selected.size()) {
                selection.append(font.plainSubstrByWidth(AbilityNames.fundamental(selected.get(i)).getString(), 44));
            } else {
                selection.append("—");
            }
        }
        graphics.drawString(font, UiRender.styled(Component.literal(selection.toString())),
                this.leftPos + 84, this.topPos + 172, UiRender.TEXT_DIM, false);

        graphics.drawString(font, UiRender.styled(Component.translatable("screen.abilitycraft.abilities")),
                this.leftPos + 8, this.topPos + 190, UiRender.TEXT_DIM, false);
        List<String> abilities = ClientProgress.getAbilities();
        if (abilities.isEmpty()) {
            graphics.drawString(font, UiRender.styled(Component.translatable("screen.abilitycraft.empty")),
                    this.leftPos + 8, this.topPos + 204, UiRender.TEXT_DIM, false);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static final ResourceLocation XP_ICON =
            new ResourceLocation(AbilityCraft.MOD_ID, "textures/gui/icons/xp.png");
}
