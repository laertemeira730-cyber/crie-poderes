package com.vibe.abilitycraft.ability;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class AbilityExecutor {

    private AbilityExecutor() {
    }

    public static void execute(ServerPlayer player, AbilityDefinition ability) {
        if (ability.fundamentals().contains(Fundamental.ZONE)) {
            executeZone(player, ability);
            return;
        }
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
        AbilityFx.streak(level, player.position(), player.position().add(player.getLookAngle().scale(3.0)),
                AbilityFx.dust(ability, 1.0F));
        playSound(level, player.position(), SoundEvents.TRIDENT_THROW, ability);
        player.displayClientMessage(Component.translatable("message.abilitycraft.used",
                AbilityNames.displayName(ability)), true);
    }

    private static void executeBurst(ServerPlayer player, AbilityDefinition ability) {
        ServerLevel level = player.serverLevel();
        Vec3 center = player.position();
        level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y + 1.0, center.z,
                4, 1.0, 0.5, 1.0, 0.0);
        AbilityFx.ring(level, center, ability.radius(), AbilityFx.dust(ability, 1.4F));
        AbilityFx.impactBurst(level, center, ability);
        damageAround(player, ability, center);
        spawnImpactBlocks(level, center, ability);
        playSound(level, center, SoundEvents.GENERIC_EXPLODE, ability);
        player.displayClientMessage(Component.translatable("message.abilitycraft.used",
                AbilityNames.displayName(ability)), true);
    }

    private static void executeDash(ServerPlayer player, AbilityDefinition ability) {
        ServerLevel level = player.serverLevel();
        Vec3 from = player.position();
        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(look.scale(1.8).add(0.0, 0.2, 0.0));
        player.hurtMarked = true;
        AbilityFx.streak(level, from, from.add(look.scale(3.5)), AbilityFx.dust(ability, 1.1F));
        level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.5, player.getZ(),
                25, 0.5, 0.3, 0.5, 0.05);
        damageAround(player, ability, from);
        spawnImpactBlocks(level, from.add(look.scale(2.0)), ability);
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
        AbilityFx.column(level, player.position(), 1.0, AbilityFx.dust(ability, 1.0F), 40);
        AbilityFx.ring(level, player.position(), 1.5, AbilityFx.dust(ability, 1.2F));
        playSound(level, player.position(), SoundEvents.PLAYER_LEVELUP, ability);
        player.displayClientMessage(Component.translatable("message.abilitycraft.used",
                AbilityNames.displayName(ability)), true);
    }

    private static void executeZone(ServerPlayer player, AbilityDefinition ability) {
        ServerLevel level = player.serverLevel();
        Vec3 center = player.position();
        ZoneEffectEntity zone = ZoneEffectEntity.spawn(level, player, ability);
        AbilityFx.ring(level, center, zone.getRadius(), AbilityFx.dust(ability, 1.6F));
        AbilityFx.ring(level, center, zone.getRadius() * 0.6, AbilityFx.dust(ability, 1.2F));
        AbilityFx.column(level, center, ability.radius(), AbilityFx.dust(ability, 1.0F), 30);
        playSound(level, center, SoundEvents.BEACON_ACTIVATE, ability);
        player.displayClientMessage(Component.translatable("message.abilitycraft.used",
                AbilityNames.displayName(ability)), true);
    }

    public static void spawnImpactBlocks(ServerLevel level, Vec3 center, AbilityDefinition ability) {
        boolean ice = ability.fundamentals().contains(Fundamental.COLD);
        boolean stone = ability.fundamentals().contains(Fundamental.MASS);
        if (!ice && !stone) {
            return;
        }
        BlockState[] states = ice
                ? new BlockState[]{Blocks.PACKED_ICE.defaultBlockState(), Blocks.ICE.defaultBlockState(),
                        Blocks.BLUE_ICE.defaultBlockState()}
                : new BlockState[]{Blocks.STONE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(),
                        Blocks.ANDESITE.defaultBlockState()};
        int count = 4 + ability.fundamentals().size() * 2;
        for (int i = 0; i < count; i++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0;
            double distance = 0.5 + level.random.nextDouble() * Math.max(1.0, ability.radius() * 0.8);
            double x = center.x + Math.cos(angle) * distance;
            double z = center.z + Math.sin(angle) * distance;
            BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    BlockPos.containing(x, center.y, z));
            EffectBlockEntity.spawn(level,
                    new Vec3(x, ground.getY(), z),
                    states[level.random.nextInt(states.length)],
                    ability.durationTicks() + level.random.nextInt(20));
        }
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
