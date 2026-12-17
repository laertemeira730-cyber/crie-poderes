package com.vibe.abilitycraft.client;

import com.vibe.abilitycraft.AbilityCraft;
import com.vibe.abilitycraft.ability.AbilityResolver;
import com.vibe.abilitycraft.ability.Fundamental;
import com.vibe.abilitycraft.ability.AbilityProjectile;
import com.vibe.abilitycraft.client.ui.UiRender;
import com.vibe.abilitycraft.network.ModNetwork;
import com.vibe.abilitycraft.network.SyncProgressS2CPacket;
import com.vibe.abilitycraft.network.UseAbilityC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AbilityCraft.MOD_ID, value = Dist.CLIENT)
public final class ClientSetup {

    private static final ResourceLocation SLOT_TEXTURE =
            new ResourceLocation(AbilityCraft.MOD_ID, "textures/gui/slot.png");

    private ClientSetup() {
    }

    @Mod.EventBusSubscriber(modid = AbilityCraft.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBusEvents {

        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            event.register(KeyBindings.OPEN_CRAFT_SCREEN);
            event.register(KeyBindings.USE_ABILITY_1);
            event.register(KeyBindings.USE_ABILITY_2);
            event.register(KeyBindings.USE_ABILITY_3);
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(AbilityCraft.ABILITY_PROJECTILE.get(), AbilityProjectileRenderer::new);
            event.registerEntityRenderer(AbilityCraft.EFFECT_BLOCK.get(), EffectBlockRenderer::new);
            event.registerEntityRenderer(AbilityCraft.ZONE_EFFECT.get(), ZoneEffectRenderer::new);
            event.registerEntityRenderer(AbilityCraft.ABILITY_NPC.get(), AbilityNpcRenderer::new);
        }

        @SubscribeEvent
        public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("ability_slots", ABILITY_SLOTS_OVERLAY);
        }
    }

    private static final IGuiOverlay ABILITY_SLOTS_OVERLAY = (gui, graphics, partialTick, width, height) -> {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }
        var font = minecraft.font;
        int x0 = width / 2 + 91 + 2;
        int y = height - 22;
        for (int slot = 0; slot < ClientProgress.SLOTS; slot++) {
            int x = x0 + slot * 22;
            graphics.blit(SLOT_TEXTURE, x, y, 0, 0, 20, 20, 20, 20);

            String combo = ClientProgress.getEquippedSlot(slot);
            if (!combo.isEmpty()) {
                int slotIndex = slot;
                AbilityResolver.resolve(combo).ifPresent(ability -> {
                    Fundamental primary = ability.fundamentals().get(0);
                    UiRender.icon(graphics, UiRender.fundamentalIcon(primary.id()), x + 2, y + 2, 16);

                    long remaining = ClientProgress.getCooldownRemaining(slotIndex);
                    long total = ability.cooldownTicks();
                    if (remaining > 0 && total > 0) {
                        int shadeHeight = (int) Math.min(20, 20.0 * remaining / total);
                        graphics.fill(x, y, x + 20, y + shadeHeight, 0x88000000);
                        String seconds = String.valueOf(remaining / 20 + 1);
                        graphics.drawCenteredString(font, seconds, x + 10, y + 6, 0xFFFFFF);
                    }
                });
            }
            graphics.drawString(font, String.valueOf(slot + 1), x + 2, y + 2, 0x808A93B5, false);
        }
    };

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        ClientProgress.tickCooldowns();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) {
            return;
        }
        while (KeyBindings.OPEN_CRAFT_SCREEN.consumeClick()) {
            minecraft.setScreen(new AbilityCraftScreen());
        }
        while (KeyBindings.USE_ABILITY_1.consumeClick()) {
            ModNetwork.CHANNEL.sendToServer(new UseAbilityC2SPacket(0));
        }
        while (KeyBindings.USE_ABILITY_2.consumeClick()) {
            ModNetwork.CHANNEL.sendToServer(new UseAbilityC2SPacket(1));
        }
        while (KeyBindings.USE_ABILITY_3.consumeClick()) {
            ModNetwork.CHANNEL.sendToServer(new UseAbilityC2SPacket(2));
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientProgress.update(new SyncProgressS2CPacket("", "", "", "", "", 0, 0, 0));
    }
}
