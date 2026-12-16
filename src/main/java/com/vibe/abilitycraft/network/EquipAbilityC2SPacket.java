package com.vibe.abilitycraft.network;

import com.vibe.abilitycraft.PlayerProgress;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record EquipAbilityC2SPacket(String comboId, int slot) {

    public static void encode(EquipAbilityC2SPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.comboId());
        buf.writeVarInt(packet.slot());
    }

    public static EquipAbilityC2SPacket decode(FriendlyByteBuf buf) {
        return new EquipAbilityC2SPacket(buf.readUtf(), buf.readVarInt());
    }

    public static void handle(EquipAbilityC2SPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ModNetwork.handle(ctx, "equip", () -> {
            ServerPlayer player = ctx.getSender();
            if (player == null || packet.slot() < 0 || packet.slot() >= PlayerProgress.SLOTS) {
                return;
            }
            PlayerProgress progress = PlayerProgress.load(player);
            String comboId = packet.comboId();
            if (comboId.isEmpty() || progress.getAbilities().contains(comboId)) {
                progress.setEquippedSlot(packet.slot(), comboId);
                progress.save(player);
                ModNetwork.syncTo(player);
            }
        });
        ctx.setPacketHandled(true);
    }
}
