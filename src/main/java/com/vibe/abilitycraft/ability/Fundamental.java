package com.vibe.abilitycraft.ability;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

import java.util.List;
import java.util.Optional;

public enum Fundamental {
    STRIKE("strike", 0xE8ECFF, AbilityForm.PROJECTILE, 6.0F, 1.2F, 0.5F, 1.0F, 1, List.of(), List.of()),
    PUSH("push", 0xFF5A5A, AbilityForm.BURST, 4.0F, 1.0F, 2.0F, 0.9F, 1, List.of(), List.of()),
    WIND("wind", 0x54C24A, AbilityForm.DASH, 3.0F, 1.0F, 1.0F, 0.7F, 2, List.of(MobEffects.MOVEMENT_SPEED), List.of()),
    HEAT("heat", 0xFF6A00, AbilityForm.PROJECTILE, 6.0F, 1.2F, 0.0F, 1.0F, 2, List.of(), List.of()),
    PULL("pull", 0xB06AE0, AbilityForm.PROJECTILE, 4.0F, 1.0F, 0.0F, 0.9F, 3, List.of(), List.of()),
    TIME("time", 0xC9A227, AbilityForm.AURA, 2.0F, 1.0F, 0.0F, 0.8F, 4, List.of(MobEffects.MOVEMENT_SPEED, MobEffects.DIG_SPEED), List.of()),
    COLD("cold", 0x9BD7FF, AbilityForm.PROJECTILE, 5.0F, 1.1F, 0.0F, 1.0F, 5, List.of(), List.of(MobEffects.MOVEMENT_SLOWDOWN)),
    CHARGE("charge", 0xFFE95C, AbilityForm.PROJECTILE, 6.0F, 1.5F, 0.0F, 1.0F, 7, List.of(), List.of()),
    MASS("mass", 0x8A8A8A, AbilityForm.BURST, 7.0F, 1.0F, 0.5F, 1.2F, 9, List.of(MobEffects.DAMAGE_RESISTANCE), List.of(MobEffects.WEAKNESS)),
    SELF("self", 0x66E0A0, AbilityForm.AURA, 2.0F, 1.0F, 0.0F, 0.8F, 12, List.of(MobEffects.REGENERATION), List.of()),
    ZONE("zone", 0xE05ABE, AbilityForm.BURST, 4.0F, 1.0F, 0.5F, 1.0F, 15, List.of(), List.of(MobEffects.MOVEMENT_SLOWDOWN)),
    SPACE("space", 0x7A6AFF, AbilityForm.DASH, 4.0F, 1.0F, 0.5F, 0.9F, 19, List.of(MobEffects.SLOW_FALLING), List.of()),
    SHADOW("shadow", 0x6A4A9A, AbilityForm.PROJECTILE, 7.0F, 1.3F, 0.0F, 1.1F, 24, List.of(), List.of(MobEffects.WITHER));

    private final String id;
    private final int color;
    private final AbilityForm form;
    private final float damage;
    private final float projectileSpeed;
    private final float knockback;
    private final float cooldownScale;
    private final int xpCost;
    private final List<MobEffect> selfEffects;
    private final List<MobEffect> enemyEffects;

    Fundamental(String id, int color, AbilityForm form, float damage, float projectileSpeed,
                float knockback, float cooldownScale, int xpCost,
                List<MobEffect> selfEffects, List<MobEffect> enemyEffects) {
        this.id = id;
        this.color = color;
        this.form = form;
        this.damage = damage;
        this.projectileSpeed = projectileSpeed;
        this.knockback = knockback;
        this.cooldownScale = cooldownScale;
        this.xpCost = xpCost;
        this.selfEffects = selfEffects;
        this.enemyEffects = enemyEffects;
    }

    public String id() {
        return id;
    }

    public int color() {
        return color;
    }

    public AbilityForm form() {
        return form;
    }

    public float damage() {
        return damage;
    }

    public float projectileSpeed() {
        return projectileSpeed;
    }

    public float knockback() {
        return knockback;
    }

    public float cooldownScale() {
        return cooldownScale;
    }

    public int xpCost() {
        return xpCost;
    }

    public List<MobEffect> selfEffects() {
        return selfEffects;
    }

    public List<MobEffect> enemyEffects() {
        return enemyEffects;
    }

    public static Optional<Fundamental> byId(String id) {
        for (Fundamental fundamental : values()) {
            if (fundamental.id.equals(id)) {
                return Optional.of(fundamental);
            }
        }
        return Optional.empty();
    }
}
