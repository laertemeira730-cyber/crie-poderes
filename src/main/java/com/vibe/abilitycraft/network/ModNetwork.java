package com.vibe.abilitycraft.network;

import com.vibe.abilitycraft.AbilityCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {

    private static final String PROTOCOL = "1";
    private static int id = 0;

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AbilityCraft.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(id++, CraftAbilityC2SPacket.class,
                CraftAbilityC2SPacket::encode, CraftAbilityC2SPacket::decode, CraftAbilityC2SPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, UnlockFundamentalC2SPacket.class,
                UnlockFundamentalC2SPacket::encode, UnlockFundamentalC2SPacket::decode, UnlockFundamentalC2SPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, EquipAbilityC2SPacket.class,
                EquipAbilityC2SPacket::encode, EquipAbilityC2SPacket::decode, EquipAbilityC2SPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, UseAbilityC2SPacket.class,
                UseAbilityC2SPacket::encode, UseAbilityC2SPacket::decode, UseAbilityC2SPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, SyncProgressS2CPacket.class,
                SyncProgressS2CPacket::encode, SyncProgressS2CPacket::decode, SyncProgressS2CPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void syncTo(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), SyncProgressS2CPacket.of(player));
    }

    public static void ensureHandled(NetworkEvent.Context context) {
        context.enqueueWork(() -> {
        });
    }
}
