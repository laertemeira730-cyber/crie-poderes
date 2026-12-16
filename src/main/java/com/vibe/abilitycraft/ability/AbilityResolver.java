package com.vibe.abilitycraft.ability;

import com.vibe.abilitycraft.Config;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class AbilityResolver {

    private AbilityResolver() {
    }

    public static String comboId(List<Fundamental> fundamentals) {
        StringBuilder builder = new StringBuilder();
        for (Fundamental fundamental : fundamentals) {
            if (builder.length() > 0) {
                builder.append('+');
            }
            builder.append(fundamental.id());
        }
        return builder.toString();
    }

    public static Optional<List<Fundamental>> parse(String comboId) {
        if (comboId == null || comboId.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(java.util.Arrays.stream(comboId.split("[|+]"))
                    .map(Fundamental::byId)
                    .map(optional -> optional.orElseThrow(() -> new IllegalArgumentException(comboId)))
                    .toList());
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }

    public static Optional<AbilityDefinition> resolve(String comboId) {
        return parse(comboId).map(AbilityResolver::resolve);
    }

    public static AbilityDefinition resolve(List<Fundamental> fundamentals) {
        if (fundamentals.isEmpty() || fundamentals.size() > 3) {
            throw new IllegalArgumentException("Ability needs 1 to 3 fundamentals");
        }
        List<Fundamental> distinct = fundamentals.stream().distinct()
                .sorted(Comparator.comparing(Fundamental::id)).toList();
        Fundamental primary = fundamentals.get(0);
        int extras = distinct.size() - 1;

        AbilityRecipes.Recipe recipe = null;
        if (distinct.size() >= 2) {
            recipe = AbilityRecipes.get(comboId(distinct));
        }

        AbilityForm form = recipe != null ? recipe.form() : primary.form();
        String displayName = recipe != null ? recipe.name() : null;
        String description = recipe != null ? recipe.description() : null;

        float damage = primary.damage() + (float) distinct.stream().skip(1).mapToDouble(Fundamental::damage).sum() * 0.5F;
        float radius = 3.0F + 0.75F * extras;
        float knockback = (float) distinct.stream().mapToDouble(Fundamental::knockback).max().orElse(0.0);
        double cooldownScale = distinct.stream().mapToDouble(Fundamental::cooldownScale).average().orElse(1.0);
        float projectileSpeed = primary.projectileSpeed() + 0.15F * extras;

        int cooldown = Math.round(Config.BASE_COOLDOWN_TICKS.get() * (float) cooldownScale) + 20 * extras;
        int cost = Config.CRAFT_BASE_COST_LEVELS.get() + Config.CRAFT_EXTRA_COST_LEVELS.get() * extras;

        return new AbilityDefinition(comboId(distinct), List.copyOf(distinct), form,
                damage, radius, knockback, projectileSpeed, 120 + 40 * extras, cooldown, cost,
                primary.color(), displayName, description);
    }
}
