package com.vibe.abilitycraft.network;

import com.vibe.abilitycraft.ability.AbilityDefinition;
import com.vibe.abilitycraft.ability.AbilityNames;
import com.vibe.abilitycraft.ability.AbilityResolver;
import com.vibe.abilitycraft.ability.Fundamental;
import com.vibe.abilitycraft.PlayerProgress;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record CraftAbilityC2SPacket(List<String> fundamentalIds) {

    public static void encode(CraftAbilityC2SPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.fundamentalIds.size());
        packet.fundamentalIds.forEach(buf::writeUtf);
    }

    public static CraftAbilityC2SPacket decode(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            ids.add(buf.readUtf());
        }
        return new CraftAbilityC2SPacket(ids);
    }

    public static void handle(CraftAbilityC2SPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ModNetwork.handle(ctx, "craft", () -> {
            ServerPlayer player = ctx.getSender();
            if (player == null || packet.fundamentalIds.isEmpty() || packet.fundamentalIds.size() > 3) {
                return;
            }
            List<Fundamental> fundamentals = new ArrayList<>();
            for (String id : packet.fundamentalIds) {
                Fundamental.byId(id).ifPresent(fundamentals::add);
            }
            if (fundamentals.size() != packet.fundamentalIds.size()) {
                return;
            }
            PlayerProgress progress = PlayerProgress.load(player);
            for (Fundamental fundamental : fundamentals) {
                if (!progress.isUnlocked(fundamental)) {
                    player.displayClientMessage(Component.translatable("message.abilitycraft.locked",
                            AbilityNames.fundamental(fundamental)), true);
                    return;
                }
            }
            AbilityDefinition ability = AbilityResolver.resolve(fundamentals);
            int cost = ability.xpCost();
            if (player.experienceLevel < cost) {
                player.displayClientMessage(Component.translatable("message.abilitycraft.no_levels",
                        cost), true);
                return;
            }
            player.giveExperienceLevels(-cost);
            progress.addAbility(ability.comboId());
            int slot = progress.firstEmptySlot();
            if (slot >= 0) {
                progress.setEquippedSlot(slot, ability.comboId());
            }
            progress.save(player);
            player.displayClientMessage(Component.translatable("message.abilitycraft.crafted",
                    AbilityNames.displayName(ability)), false);
            ModNetwork.syncTo(player);
        });
        ctx.setPacketHandled(true);
    }
}
