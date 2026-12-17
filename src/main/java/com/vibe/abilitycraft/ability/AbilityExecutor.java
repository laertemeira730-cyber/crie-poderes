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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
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

    public static void execute(LivingEntity caster, AbilityDefinition ability) {
        if (ability.fundamentals().contains(Fundamental.ZONE)) {
            executeZone(caster, ability);
            return;
        }
        switch (ability.form()) {
            case PROJECTILE -> executeProjectile(caster, ability);
            case BURST -> executeBurst(caster, ability);
            case DASH -> executeDash(caster, ability);
            case AURA -> executeAura(caster, ability);
        }
    }

    private static void executeProjectile(LivingEntity caster, AbilityDefinition ability) {
        ServerLevel level = serverLevel(caster);
        AbilityProjectile projectile = new AbilityProjectile(level, caster, ability);
        projectile.shootFromRotation(caster, caster.getXRot(), caster.getYRot(), 0.0F,
                ability.projectileSpeed() * 0.5F, 1.0F);
        level.addFreshEntity(projectile);
        AbilityFx.streak(level, caster.position(), caster.position().add(caster.getLookAngle().scale(3.0)),
                AbilityFx.dust(ability, 1.0F));
        playSound(level, caster.position(), SoundEvents.TRIDENT_THROW, ability);
        announceUse(caster, ability);
    }

    private static void executeBurst(LivingEntity caster, AbilityDefinition ability) {
        ServerLevel level = serverLevel(caster);
        Vec3 center = caster.position();
        level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y + 1.0, center.z,
                4, 1.0, 0.5, 1.0, 0.0);
        AbilityFx.ring(level, center, ability.radius(), AbilityFx.dust(ability, 1.4F));
        AbilityFx.impactBurst(level, center, ability);
        damageAround(caster, ability, center);
        spawnImpactBlocks(level, center, ability);
        playSound(level, center, SoundEvents.GENERIC_EXPLODE, ability);
        announceUse(caster, ability);
    }

    private static void executeDash(LivingEntity caster, AbilityDefinition ability) {
        ServerLevel level = serverLevel(caster);
        Vec3 from = caster.position();
        Vec3 look = caster.getLookAngle();
        caster.setDeltaMovement(look.scale(1.8).add(0.0, 0.2, 0.0));
        caster.hurtMarked = true;
        AbilityFx.streak(level, from, from.add(look.scale(3.5)), AbilityFx.dust(ability, 1.1F));
        level.sendParticles(ParticleTypes.CLOUD, caster.getX(), caster.getY() + 0.5, caster.getZ(),
                25, 0.5, 0.3, 0.5, 0.05);
        damageAround(caster, ability, from);
        spawnImpactBlocks(level, from.add(look.scale(2.0)), ability);
        playSound(level, caster.position(), SoundEvents.ELYTRA_FLYING, ability);
        announceUse(caster, ability);
    }

    private static void executeAura(LivingEntity caster, AbilityDefinition ability) {
        ServerLevel level = serverLevel(caster);
        Set<MobEffect> effects = new LinkedHashSet<>();
        for (Fundamental fundamental : ability.fundamentals()) {
            effects.addAll(fundamental.selfEffects());
        }
        for (MobEffect effect : effects) {
            caster.addEffect(new MobEffectInstance(effect, ability.durationTicks(), 1));
        }
        AbilityFx.column(level, caster.position(), 1.0, AbilityFx.dust(ability, 1.0F), 40);
        AbilityFx.ring(level, caster.position(), 1.5, AbilityFx.dust(ability, 1.2F));
        playSound(level, caster.position(), SoundEvents.PLAYER_LEVELUP, ability);
        announceUse(caster, ability);
    }

    private static void executeZone(LivingEntity caster, AbilityDefinition ability) {
        ServerLevel level = serverLevel(caster);
        Vec3 center = caster.position();
        ZoneEffectEntity zone = ZoneEffectEntity.spawn(level, caster, ability);
        AbilityFx.ring(level, center, zone.getRadius(), AbilityFx.dust(ability, 1.6F));
        AbilityFx.ring(level, center, zone.getRadius() * 0.6, AbilityFx.dust(ability, 1.2F));
        AbilityFx.column(level, center, ability.radius(), AbilityFx.dust(ability, 1.0F), 30);
        playSound(level, center, SoundEvents.BEACON_ACTIVATE, ability);
        announceUse(caster, ability);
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

    private static void damageAround(LivingEntity caster, AbilityDefinition ability, Vec3 center) {
        ServerLevel level = serverLevel(caster);
        AABB box = new AABB(center, center).inflate(ability.radius());
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box,
                entity -> entity != caster && entity.isAlive() && !entity.isAlliedTo(caster));
        DamageSource source = attackSource(level, caster);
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

    private static ServerLevel serverLevel(LivingEntity entity) {
        if (entity.level() instanceof ServerLevel level) {
            return level;
        }
        throw new IllegalStateException("Ability executed off the server");
    }

    private static DamageSource attackSource(ServerLevel level, LivingEntity caster) {
        if (caster instanceof Player player) {
            return level.damageSources().playerAttack(player);
        }
        if (caster instanceof Mob mob) {
            return level.damageSources().mobAttack(mob);
        }
        return level.damageSources().magic();
    }

    private static void announceUse(LivingEntity caster, AbilityDefinition ability) {
        if (caster instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("message.abilitycraft.used",
                    AbilityNames.displayName(ability)), true);
        }
    }

    private static void playSound(ServerLevel level, Vec3 pos,
                                  net.minecraft.sounds.SoundEvent sound, AbilityDefinition ability) {
        level.playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.PLAYERS, 1.0F,
                1.0F + (ability.fundamentals().size() - 1) * 0.1F);
    }
}
