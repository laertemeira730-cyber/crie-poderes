package com.vibe.abilitycraft.network;

import com.vibe.abilitycraft.client.ClientProgress;
import com.vibe.abilitycraft.PlayerProgress;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import java.util.function.Supplier;

public record SyncProgressS2CPacket(int points, String unlocked, String abilities, String equipped, long cooldownEnd) {

    public static SyncProgressS2CPacket of(ServerPlayer player) {
        PlayerProgress progress = PlayerProgress.load(player);
        long now = player.level().getGameTime();
        long end = progress.getEquipped().isEmpty() ? 0 : progress.getCooldownEnd(progress.getEquipped());
        return new SyncProgressS2CPacket(progress.getPoints(),
                String.join(",", progress.getUnlocked()),
                String.join(",", progress.getAbilities()),
                progress.getEquipped(),
                Math.max(0, end - now));
    }

    public static void encode(SyncProgressS2CPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.points);
        buf.writeUtf(packet.unlocked);
        buf.writeUtf(packet.abilities);
        buf.writeUtf(packet.equipped);
        buf.writeVarLong(packet.cooldownEnd);
    }

    public static SyncProgressS2CPacket decode(FriendlyByteBuf buf) {
        return new SyncProgressS2CPacket(buf.readVarInt(), buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readVarLong());
    }

    public static void handle(SyncProgressS2CPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientProgress.update(packet)));
        ctx.setPacketHandled(true);
    }
}
