package com.vibe.abilitycraft.network;

import com.vibe.abilitycraft.PlayerProgress;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record EquipAbilityC2SPacket(String comboId) {

    public static void encode(EquipAbilityC2SPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.comboId);
    }

    public static EquipAbilityC2SPacket decode(FriendlyByteBuf buf) {
        return new EquipAbilityC2SPacket(buf.readUtf());
    }

    public static void handle(EquipAbilityC2SPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) {
                return;
            }
            PlayerProgress progress = PlayerProgress.load(player);
            if (packet.comboId().isEmpty() || progress.getAbilities().contains(packet.comboId())) {
                progress.setEquipped(packet.comboId());
                progress.save(player);
                ModNetwork.syncTo(player);
            }
        });
        ctx.setPacketHandled(true);
    }
}
