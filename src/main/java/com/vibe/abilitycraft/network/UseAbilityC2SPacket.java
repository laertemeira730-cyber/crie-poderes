package com.vibe.abilitycraft.network;

import com.vibe.abilitycraft.ability.AbilityDefinition;
import com.vibe.abilitycraft.ability.AbilityExecutor;
import com.vibe.abilitycraft.ability.AbilityNames;
import com.vibe.abilitycraft.ability.AbilityResolver;
import com.vibe.abilitycraft.PlayerProgress;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record UseAbilityC2SPacket(int slot) {

    public static void encode(UseAbilityC2SPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.slot());
    }

    public static UseAbilityC2SPacket decode(FriendlyByteBuf buf) {
        return new UseAbilityC2SPacket(buf.readVarInt());
    }

    public static void handle(UseAbilityC2SPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ModNetwork.handle(ctx, "use", () -> {
            ServerPlayer player = ctx.getSender();
            if (player == null || packet.slot() < 0 || packet.slot() >= PlayerProgress.SLOTS) {
                return;
            }
            PlayerProgress progress = PlayerProgress.load(player);
            String equipped = progress.getEquippedSlot(packet.slot());
            if (equipped.isEmpty()) {
                player.displayClientMessage(Component.translatable("message.abilitycraft.none_equipped"), true);
                return;
            }
            AbilityDefinition ability = AbilityResolver.resolve(equipped).orElse(null);
            if (ability == null || !progress.getAbilities().contains(equipped)) {
                player.displayClientMessage(Component.translatable("message.abilitycraft.none_equipped"), true);
                return;
            }
            long now = player.level().getGameTime();
            long cooldownEnd = progress.getCooldownEnd(equipped);
            if (now < cooldownEnd) {
                long seconds = (cooldownEnd - now) / 20 + 1;
                player.displayClientMessage(Component.translatable("message.abilitycraft.cooldown", seconds), true);
                return;
            }
            progress.putCooldown(equipped, now + ability.cooldownTicks());
            progress.save(player);
            AbilityExecutor.execute(player, ability);
            ModNetwork.syncTo(player);
        });
        ctx.setPacketHandled(true);
    }
}
