package com.vibe.abilitycraft.event;

import com.vibe.abilitycraft.AbilityCraft;
import com.vibe.abilitycraft.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AbilityCraft.MOD_ID)
public final class ProgressEvents {

    private ProgressEvents() {
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetwork.syncTo(player);
        }
    }
}
