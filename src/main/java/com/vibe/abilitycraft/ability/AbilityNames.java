package com.vibe.abilitycraft.ability;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;

public final class AbilityNames {

    private AbilityNames() {
    }

    public static MutableComponent fundamental(Fundamental fundamental) {
        return Component.translatable("fundamental.abilitycraft." + fundamental.id());
    }

    public static MutableComponent displayName(AbilityDefinition ability) {
        if (ability.displayName() != null) {
            return Component.literal(ability.displayName());
        }
        List<Fundamental> fundamentals = ability.fundamentals();
        return switch (fundamentals.size()) {
            case 1 -> Component.translatable("ability.abilitycraft.name1", fundamental(fundamentals.get(0)));
            case 2 -> Component.translatable("ability.abilitycraft.name2",
                    fundamental(fundamentals.get(0)), fundamental(fundamentals.get(1)));
            default -> Component.translatable("ability.abilitycraft.name3",
                    fundamental(fundamentals.get(0)), fundamental(fundamentals.get(1)),
                    fundamental(fundamentals.get(2)));
        };
    }
}
