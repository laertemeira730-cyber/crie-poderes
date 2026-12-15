package com.vibe.abilitycraft.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class AbilityExecutor {

    private AbilityExecutor() {
    }

    public static void execute(ServerPlayer player, AbilityDefinition ability) {
        switch (ability.form()) {
            case PROJECTILE -> executeProjectile(player, ability);
            case BURST -> executeBurst(player, ability);
            case DASH -> executeDash(player, ability);
            case AURA -> executeAura(player, ability);
        }
    }

    private static void executeProjectile(ServerPlayer player, AbilityDefinition ability) {
        ServerLevel level = player.serverLevel();
        AbilityProjectile projectile = new AbilityProjectile(level, player, ability);
        projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, ability.projectileSpeed() * 0.5F, 1.0F);
        level.addFreshEntity(projectile);
        playSound(level, player.position(), SoundEvents.TRIDENT_THROW, ability);
        player.displayClientMessage(Component.translatable("message.abilitycraft.used",
                AbilityNames.displayName(ability)), true);
    }

    private static void executeBurst(ServerPlayer player, AbilityDefinition ability) {
        ServerLevel level = player.serverLevel();
        Vec3 center = player.position();
        level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y + 1.0, center.z,
                4, 1.0, 0.5, 1.0, 0.0);
        level.sendParticles(ParticleTypes.POOF, center.x, center.y + 1.0, center.z,
                40, ability.radius() * 0.5, 0.5, ability.radius() * 0.5, 0.05);
        damageAround(player, ability, center);
        playSound(level, center, SoundEvents.GENERIC_EXPLODE, ability);
        player.displayClientMessage(Component.translatable("message.abilitycraft.used",
                AbilityNames.displayName(ability)), true);
    }

    private static void executeDash(ServerPlayer player, AbilityDefinition ability) {
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(look.scale(1.8).add(0.0, 0.2, 0.0));
        player.hurtMarked = true;
        level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.5, player.getZ(),
                25, 0.5, 0.3, 0.5, 0.05);
        damageAround(player, ability, player.position());
        playSound(level, player.position(), SoundEvents.ELYTRA_FLYING, ability);
        player.displayClientMessage(Component.translatable("message.abilitycraft.used",
                AbilityNames.displayName(ability)), true);
    }

    private static void executeAura(ServerPlayer player, AbilityDefinition ability) {
        ServerLevel level = player.serverLevel();
        Set<MobEffect> effects = new LinkedHashSet<>();
        for (Fundamental fundamental : ability.fundamentals()) {
            effects.addAll(fundamental.selfEffects());
        }
        for (MobEffect effect : effects) {
            player.addEffect(new MobEffectInstance(effect, ability.durationTicks(), 1));
        }
        level.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.0, player.getZ(),
                60, 0.7, 1.0, 0.7, 1.0);
        playSound(level, player.position(), SoundEvents.PLAYER_LEVELUP, ability);
        player.displayClientMessage(Component.translatable("message.abilitycraft.used",
                AbilityNames.displayName(ability)), true);
    }

    private static void damageAround(ServerPlayer player, AbilityDefinition ability, Vec3 center) {
        ServerLevel level = player.serverLevel();
        AABB box = new AABB(center, center).inflate(ability.radius());
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box,
                entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player));
        DamageSource source = player.damageSources().playerAttack(player);
        for (LivingEntity target : targets) {
            target.hurt(source, ability.damage());
            target.knockback(ability.knockback() * 0.5,
                    center.x - target.getX(), center.z - target.getZ());
            applyEnemyEffects(ability, target);
        }
    }

    private static void applyEnemyEffects(AbilityDefinition ability, LivingEntity target) {
        Set<MobEffect> effects = new LinkedHashSet<>();
        for (Fundamental fundamental : ability.fundamentals()) {
            effects.addAll(fundamental.enemyEffects());
        }
        for (MobEffect effect : effects) {
            target.addEffect(new MobEffectInstance(effect, 100, 0));
        }
    }

    private static void playSound(ServerLevel level, Vec3 pos,
                                  net.minecraft.sounds.SoundEvent sound, AbilityDefinition ability) {
        level.playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.PLAYERS, 1.0F,
                1.0F + (ability.fundamentals().size() - 1) * 0.1F);
    }
}
