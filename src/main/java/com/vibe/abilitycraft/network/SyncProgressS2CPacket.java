package com.vibe.abilitycraft.network;

import com.vibe.abilitycraft.client.ClientProgress;
import com.vibe.abilitycraft.PlayerProgress;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record SyncProgressS2CPacket(String unlocked, String abilities,
                                    String equipped0, String equipped1, String equipped2,
                                    long cooldown0, long cooldown1, long cooldown2) {

    public static SyncProgressS2CPacket of(ServerPlayer player) {
        PlayerProgress progress = PlayerProgress.load(player);
        long now = player.level().getGameTime();
        long[] remaining = new long[PlayerProgress.SLOTS];
        String[] equipped = new String[PlayerProgress.SLOTS];
        for (int i = 0; i < PlayerProgress.SLOTS; i++) {
            equipped[i] = progress.getEquippedSlot(i);
            remaining[i] = equipped[i].isEmpty() ? 0
                    : Math.max(0, progress.getCooldownEnd(equipped[i]) - now);
        }
        return new SyncProgressS2CPacket(
                String.join(",", progress.getUnlocked()),
                String.join(",", progress.getAbilities()),
                equipped[0], equipped[1], equipped[2],
                remaining[0], remaining[1], remaining[2]);
    }

    public static void encode(SyncProgressS2CPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.unlocked());
        buf.writeUtf(packet.abilities());
        buf.writeUtf(packet.equipped0());
        buf.writeUtf(packet.equipped1());
        buf.writeUtf(packet.equipped2());
        buf.writeVarLong(packet.cooldown0());
        buf.writeVarLong(packet.cooldown1());
        buf.writeVarLong(packet.cooldown2());
    }

    public static SyncProgressS2CPacket decode(FriendlyByteBuf buf) {
        return new SyncProgressS2CPacket(buf.readUtf(), buf.readUtf(),
                buf.readUtf(), buf.readUtf(), buf.readUtf(),
                buf.readVarLong(), buf.readVarLong(), buf.readVarLong());
    }

    public static void handle(SyncProgressS2CPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientProgress.update(packet)));
        ctx.setPacketHandled(true);
    }
}
