package com.vibe.abilitycraft.ability;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public enum Fundamental {
    HEAT("heat", 0xFF6A00, AbilityForm.PROJECTILE, 6.0F, 1.2F, 0.0F, 1.0F, List.of(), List.of()),
    LIGHTNING("lightning", 0xFFE95C, AbilityForm.PROJECTILE, 7.0F, 1.5F, 0.0F, 1.2F, List.of(), List.of()),
    FROST("frost", 0x9BD7FF, AbilityForm.PROJECTILE, 5.0F, 1.1F, 0.0F, 1.0F, List.of(), List.of(MobEffects.MOVEMENT_SLOWDOWN)),
    SOUND("sound", 0x36C2CE, AbilityForm.PROJECTILE, 5.0F, 1.3F, 1.5F, 1.0F, List.of(), List.of()),
    WIND("wind", 0xC8F0FF, AbilityForm.DASH, 3.0F, 1.0F, 1.0F, 0.8F, List.of(MobEffects.MOVEMENT_SPEED), List.of()),
    TIME("time", 0xC9A227, AbilityForm.AURA, 0.0F, 1.0F, 0.0F, 0.6F, List.of(MobEffects.MOVEMENT_SPEED, MobEffects.DIG_SPEED), List.of()),
    SHADOW("shadow", 0x3A2A55, AbilityForm.BURST, 8.0F, 1.0F, 0.0F, 1.1F, List.of(), List.of(MobEffects.WITHER)),
    VOID("void", 0x1B0B2A, AbilityForm.BURST, 6.0F, 1.0F, 0.0F, 1.0F, List.of(), List.of(MobEffects.LEVITATION)),
    BLOOD("blood", 0xB0182A, AbilityForm.BURST, 7.0F, 1.0F, 0.0F, 1.0F, List.of(), List.of()),
    STONE("stone", 0x8A8A8A, AbilityForm.BURST, 8.0F, 1.0F, 0.5F, 1.3F, List.of(MobEffects.DAMAGE_RESISTANCE), List.of(MobEffects.WEAKNESS)),
    LIGHT("light", 0xFFF1A8, AbilityForm.AURA, 2.0F, 1.0F, 0.0F, 0.7F, List.of(MobEffects.REGENERATION, MobEffects.GLOWING), List.of()),
    NATURE("nature", 0x54C24A, AbilityForm.AURA, 2.0F, 1.0F, 0.0F, 0.8F, List.of(MobEffects.REGENERATION, MobEffects.JUMP), List.of(MobEffects.POISON)),
    GRAVITY("gravity", 0x6B4FA0, AbilityForm.BURST, 4.0F, 1.0F, 2.0F, 1.0F, List.of(MobEffects.SLOW_FALLING), List.of());

    private final String id;
    private final int color;
    private final AbilityForm form;
    private final float damage;
    private final float projectileSpeed;
    private final float knockback;
    private final float cooldownScale;
    private final List<MobEffect> selfEffects;
    private final List<MobEffect> enemyEffects;

    Fundamental(String id, int color, AbilityForm form, float damage, float projectileSpeed,
                float knockback, float cooldownScale, List<MobEffect> selfEffects, List<MobEffect> enemyEffects) {
        this.id = id;
        this.color = color;
        this.form = form;
        this.damage = damage;
        this.projectileSpeed = projectileSpeed;
        this.knockback = knockback;
        this.cooldownScale = cooldownScale;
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
