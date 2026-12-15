package com.vibe.abilitycraft.client;

import com.vibe.abilitycraft.AbilityCraft;
import com.vibe.abilitycraft.ability.AbilityProjectile;
import com.vibe.abilitycraft.network.ModNetwork;
import com.vibe.abilitycraft.network.SyncProgressS2CPacket;
import com.vibe.abilitycraft.network.UseAbilityC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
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

    private ClientSetup() {
    }

    @Mod.EventBusSubscriber(modid = AbilityCraft.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBusEvents {

        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            event.register(KeyBindings.OPEN_CRAFT_SCREEN);
            event.register(KeyBindings.USE_ABILITY);
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(AbilityCraft.ABILITY_PROJECTILE.get(), AbilityProjectileRenderer::new);
        }

        @SubscribeEvent
        public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("ability_cooldown", COOLDOWN_OVERLAY);
            event.registerAboveAll("ability_points", POINTS_OVERLAY);
        }
    }

    private static final IGuiOverlay COOLDOWN_OVERLAY = (gui, graphics, partialTick, width, height) -> {
        long remaining = ClientProgress.getCooldownRemaining();
        if (remaining <= 0 || Minecraft.getInstance().player == null) {
            return;
        }
        String text = Component.translatable("hud.abilitycraft.cooldown", remaining / 20 + 1).getString();
        graphics.drawCenteredString(Minecraft.getInstance().font, text, width / 2, height - 59, 0xFFFFFF);
    };

    private static final IGuiOverlay POINTS_OVERLAY = (gui, graphics, partialTick, width, height) -> {
        if (Minecraft.getInstance().player == null || Minecraft.getInstance().options.hideGui) {
            return;
        }
        String text = Component.translatable("hud.abilitycraft.points", ClientProgress.getPoints()).getString();
        graphics.drawString(Minecraft.getInstance().font, text, 6, 6, 0xFFD75E);
    };

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        ClientProgress.tickCooldown();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) {
            return;
        }
        while (KeyBindings.OPEN_CRAFT_SCREEN.consumeClick()) {
            minecraft.setScreen(new AbilityCraftScreen());
        }
        while (KeyBindings.USE_ABILITY.consumeClick()) {
            ModNetwork.CHANNEL.sendToServer(new UseAbilityC2SPacket());
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientProgress.update(new SyncProgressS2CPacket(0, "", "", "", 0));
    }
}
