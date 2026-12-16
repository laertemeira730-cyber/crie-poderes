package com.vibe.abilitycraft.client;

import com.vibe.abilitycraft.AbilityCraft;
import com.vibe.abilitycraft.ability.AbilityDefinition;
import com.vibe.abilitycraft.ability.AbilityNames;
import com.vibe.abilitycraft.ability.AbilityResolver;
import com.vibe.abilitycraft.ability.Fundamental;
import com.vibe.abilitycraft.client.ui.AbilityCard;
import com.vibe.abilitycraft.client.ui.FundamentalCard;
import com.vibe.abilitycraft.client.ui.SimpleButton;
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

    private enum Tab {
        CRAFT, INVENTORY
    }

    private static final int COLUMNS = 3;
    private static final int CARD_WIDTH = 70;
    private static final int CARD_HEIGHT = 24;
    private static final int CARD_GAP = 3;
    private static final int PANEL_WIDTH = COLUMNS * CARD_WIDTH + (COLUMNS - 1) * CARD_GAP + 12;
    private static final int PANEL_HEIGHT = 250;
    private static final int LIST_Y = 30;
    private static final int LIST_ROW_HEIGHT = 28;
    private static final int VISIBLE_ROWS = 7;

    private final List<Fundamental> selected = new ArrayList<>();
    private int leftPos;
    private int topPos;
    private Tab tab = Tab.CRAFT;
    private int scrollOffset;
    private List<String> lastAbilities = List.of();
    private int lastUnlockedCount = -1;

    public AbilityCraftScreen() {
        super(Component.translatable("screen.abilitycraft.craft"));
    }

    @Override
    protected void init() {
        this.leftPos = (this.width - PANEL_WIDTH) / 2;
        this.topPos = (this.height - PANEL_HEIGHT) / 2;
        this.lastAbilities = List.copyOf(ClientProgress.getAbilities());
        this.lastUnlockedCount = ClientProgress.getUnlocked().size();
        clampScroll();

        addTabButtons();
        if (tab == Tab.CRAFT) {
            initCraftTab();
        } else {
            initInventoryTab();
        }

        addRenderableWidget(new SimpleButton(
                UiRender.styled(Component.translatable("gui.done")),
                this.leftPos + PANEL_WIDTH - 50, this.topPos + PANEL_HEIGHT - 20, 44, 14, false, this::onClose));
    }

    private void addTabButtons() {
        addRenderableWidget(new SimpleButton(
                UiRender.styled(Component.translatable("screen.abilitycraft.tab_craft")),
                this.leftPos + 6, this.topPos + 4, 70, 14, tab == Tab.CRAFT, () -> switchTab(Tab.CRAFT)));
        addRenderableWidget(new SimpleButton(
                UiRender.styled(Component.translatable("screen.abilitycraft.tab_inventory")),
                this.leftPos + 79, this.topPos + 4, 92, 14, tab == Tab.INVENTORY, () -> switchTab(Tab.INVENTORY)));
    }

    private void switchTab(Tab newTab) {
        if (tab == newTab) {
            return;
        }
        tab = newTab;
        scrollOffset = 0;
        rebuildWidgets();
    }

    private void initCraftTab() {
        Fundamental[] fundamentals = Fundamental.values();
        for (int i = 0; i < fundamentals.length; i++) {
            int column = i % COLUMNS;
            int row = i / COLUMNS;
            int x = this.leftPos + 6 + column * (CARD_WIDTH + CARD_GAP);
            int y = this.topPos + 32 + row * (CARD_HEIGHT + CARD_GAP);
            Fundamental fundamental = fundamentals[i];
            boolean unlocked = ClientProgress.getUnlocked().contains(fundamental.id());
            addRenderableWidget(new FundamentalCard(fundamental, unlocked, selected.contains(fundamental),
                    fundamental.xpCost(), x, y, CARD_WIDTH, CARD_HEIGHT,
                    () -> onClick(fundamental)));
        }

        int craftCost = craftCost();
        addRenderableWidget(new SimpleButton(
                UiRender.styled(Component.translatable("screen.abilitycraft.craft_button", craftCost)),
                this.leftPos + 6, this.topPos + 172, 70, 16, true, this::craft));
    }

    private void initInventoryTab() {
        List<String> abilities = ClientProgress.getAbilities();
        for (int row = 0; row < VISIBLE_ROWS; row++) {
            int index = scrollOffset + row;
            if (index >= abilities.size()) {
                break;
            }
            String combo = abilities.get(index);
            AbilityDefinition ability = AbilityResolver.resolve(combo).orElse(null);
            if (ability == null) {
                continue;
            }
            int y = this.topPos + LIST_Y + row * LIST_ROW_HEIGHT;
            addRenderableWidget(new AbilityCard(ability, isEquippedAnywhere(combo),
                    this.leftPos + 6, y, 156, CARD_HEIGHT, () -> {
            }));
            for (int slot = 0; slot < ClientProgress.SLOTS; slot++) {
                int slotIndex = slot;
                boolean equippedHere = ClientProgress.getEquippedSlot(slot).equals(combo);
                addRenderableWidget(new SimpleButton(
                        UiRender.styled(Component.literal(String.valueOf(slot + 1))),
                        this.leftPos + 168 + slot * 19, y + 4, 17, 16, equippedHere,
                        () -> equip(combo, slotIndex)));
            }
        }
    }

    @Override
    public void tick() {
        if (!lastAbilities.equals(ClientProgress.getAbilities())
                || lastUnlockedCount != ClientProgress.getUnlocked().size()) {
            this.rebuildWidgets();
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (tab == Tab.INVENTORY && !ClientProgress.getAbilities().isEmpty()) {
            int old = scrollOffset;
            scrollOffset -= (int) Math.signum(delta) * 2;
            clampScroll();
            if (scrollOffset != old) {
                rebuildWidgets();
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private void clampScroll() {
        int max = Math.max(0, ClientProgress.getAbilities().size() - VISIBLE_ROWS);
        scrollOffset = Math.max(0, Math.min(max, scrollOffset));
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
        String newCombo = ClientProgress.getEquippedSlot(slot).equals(comboId) ? "" : comboId;
        ModNetwork.CHANNEL.sendToServer(new EquipAbilityC2SPacket(newCombo, slot));
    }

    private boolean isEquippedAnywhere(String comboId) {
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

        UiRender.panel(graphics, this.leftPos, this.topPos, PANEL_WIDTH, PANEL_HEIGHT);

        Component title = UiRender.styled(Component.translatable("screen.abilitycraft.craft"));
        graphics.drawString(font, title, this.leftPos + 8, this.topPos + 21, UiRender.TEXT, false);

        String pillText = Component.translatable("screen.abilitycraft.xp_pill",
                Minecraft.getInstance().player != null ? Minecraft.getInstance().player.experienceLevel : 0).getString();
        int pillWidth = Math.max(48, font.width(pillText) + 26);
        int pillX = this.leftPos + PANEL_WIDTH - pillWidth - 8;
        UiRender.pill(graphics, pillX, this.topPos + 6, pillWidth, 14);
        graphics.blit(XP_ICON, pillX + 4, this.topPos + 7, 12, 12, 0, 0, 32, 32, 32, 32);
        graphics.drawString(font, pillText, pillX + 18, this.topPos + 10, UiRender.GOLD, false);

        if (tab == Tab.CRAFT) {
            renderCraftTab(graphics, font);
        } else {
            renderInventoryTab(graphics, font);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderCraftTab(GuiGraphics graphics, net.minecraft.client.gui.Font font) {
        StringBuilder selection = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            if (i > 0) {
                selection.append(" + ");
            }
            if (i < selected.size()) {
                selection.append(font.plainSubstrByWidth(AbilityNames.fundamental(selected.get(i)).getString(), 40));
            } else {
                selection.append("—");
            }
        }
        graphics.drawString(font, UiRender.styled(Component.literal(selection.toString())),
                this.leftPos + 82, this.topPos + 177, UiRender.TEXT_DIM, false);
    }

    private void renderInventoryTab(GuiGraphics graphics, net.minecraft.client.gui.Font font) {
        List<String> abilities = ClientProgress.getAbilities();
        if (abilities.isEmpty()) {
            graphics.drawString(font, UiRender.styled(Component.translatable("screen.abilitycraft.inv_empty")),
                    this.leftPos + 8, this.topPos + LIST_Y + 4, UiRender.TEXT_DIM, false);
            return;
        }

        graphics.drawString(font, UiRender.styled(Component.translatable("screen.abilitycraft.slots_hint")),
                this.leftPos + 8, this.topPos + PANEL_HEIGHT - 20, UiRender.TEXT_DIM, false);

        int max = Math.max(0, abilities.size() - VISIBLE_ROWS);
        if (max > 0) {
            int trackX = this.leftPos + PANEL_WIDTH - 8;
            int trackY = this.topPos + LIST_Y;
            int trackHeight = VISIBLE_ROWS * LIST_ROW_HEIGHT;
            graphics.fill(trackX, trackY, trackX + 2, trackY + trackHeight, 0xFF3A3A4A);
            int thumbHeight = Math.max(16, trackHeight * VISIBLE_ROWS / abilities.size());
            int thumbY = trackY + (trackHeight - thumbHeight) * scrollOffset / max;
            graphics.fill(trackX, thumbY, trackX + 2, thumbY + thumbHeight, UiRender.GOLD);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static final ResourceLocation XP_ICON =
            new ResourceLocation(AbilityCraft.MOD_ID, "textures/gui/icons/xp.png");
}
