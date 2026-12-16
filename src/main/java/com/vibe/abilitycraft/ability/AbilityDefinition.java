package com.vibe.abilitycraft.ability;

import java.util.List;

public record AbilityDefinition(String comboId, List<Fundamental> fundamentals, AbilityForm form,
                                float damage, float radius, float knockback, float projectileSpeed,
                                int durationTicks, int cooldownTicks, int xpCost, int color,
                                String displayName, String description) {
}
