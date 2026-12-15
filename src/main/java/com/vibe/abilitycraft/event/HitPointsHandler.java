package com.vibe.abilitycraft.event;

import com.vibe.abilitycraft.Config;
import com.vibe.abilitycraft.PlayerProgress;
import com.vibe.abilitycraft.network.ModNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import com.vibe.abilitycraft.AbilityCraft;

@Mod.EventBusSubscriber(modid = AbilityCraft.MOD_ID)
public final class HitPointsHandler {

    private HitPointsHandler() {
    }

    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerProgress progress = PlayerProgress.load(player);
            if (progress.getPoints() == 0) {
                progress.addPoints(Config.STARTING_POINTS.get());
                progress.save(player);
            }
            ModNetwork.syncTo(player);
        }
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player
                && event.getEntity() != player
                && event.getAmount() > 0.0F) {
            PlayerProgress progress = PlayerProgress.load(player);
            int gained = Config.POINTS_PER_HIT.get();
            if (gained > 0) {
                progress.addPoints(gained);
                progress.save(player);
                player.displayClientMessage(Component.translatable("message.abilitycraft.points_gained",
                        gained, progress.getPoints()), true);
                ModNetwork.syncTo(player);
            }
        }
    }
}
