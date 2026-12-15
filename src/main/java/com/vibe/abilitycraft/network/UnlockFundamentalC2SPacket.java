package com.vibe.abilitycraft.network;

import com.vibe.abilitycraft.Config;
import com.vibe.abilitycraft.PlayerProgress;
import com.vibe.abilitycraft.ability.AbilityNames;
import com.vibe.abilitycraft.ability.Fundamental;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record UnlockFundamentalC2SPacket(String fundamentalId) {

    public static void encode(UnlockFundamentalC2SPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.fundamentalId);
    }

    public static UnlockFundamentalC2SPacket decode(FriendlyByteBuf buf) {
        return new UnlockFundamentalC2SPacket(buf.readUtf());
    }

    public static void handle(UnlockFundamentalC2SPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) {
                return;
            }
            Fundamental.byId(packet.fundamentalId).ifPresent(fundamental -> {
                PlayerProgress progress = PlayerProgress.load(player);
                int cost = Config.UNLOCK_COST.get();
                if (progress.isUnlocked(fundamental)) {
                    return;
                }
                if (progress.getPoints() < cost) {
                    player.displayClientMessage(Component.translatable("message.abilitycraft.no_points", cost), true);
                    return;
                }
                progress.setPoints(progress.getPoints() - cost);
                progress.unlock(fundamental);
                progress.save(player);
                player.displayClientMessage(Component.translatable("message.abilitycraft.unlocked",
                        AbilityNames.fundamental(fundamental)), false);
                ModNetwork.syncTo(player);
            });
        });
        ctx.setPacketHandled(true);
    }
}
