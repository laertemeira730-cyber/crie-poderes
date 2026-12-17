package com.vibe.abilitycraft.ability;

import com.vibe.abilitycraft.AbilityCraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.LinkedHashSet;

public class ZoneEffectEntity extends Entity {

    private static final String TAG_ABILITY = "Ability";
    private static final String TAG_OWNER = "Owner";
    private static final String TAG_LIFE = "Life";
    private static final String TAG_RADIUS = "Radius";

    private String comboId = "";
    private UUID ownerId;
    private double radius = 4.0;
    private int lifeTicks;
    private AbilityDefinition ability;

    public ZoneEffectEntity(EntityType<? extends ZoneEffectEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static ZoneEffectEntity spawn(ServerLevel level, LivingEntity owner, AbilityDefinition ability) {
        ZoneEffectEntity entity = new ZoneEffectEntity(AbilityCraft.ZONE_EFFECT.get(), level);
        entity.setPos(owner.getX(), owner.getY(), owner.getZ());
        entity.comboId = ability.comboId();
        entity.ability = ability;
        entity.ownerId = owner.getUUID();
        entity.radius = Math.max(3.0, ability.radius() + 1.5);
        entity.lifeTicks = ability.durationTicks() * 2;
        level.addFreshEntity(entity);
        return entity;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        if (this.ability == null) {
            this.ability = AbilityResolver.resolve(this.comboId).orElse(null);
        }
        if (this.ability == null || this.lifeTicks-- <= 0) {
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 1.0, this.getZ(),
                    20, this.radius * 0.5, 1.0, this.radius * 0.5, 0.02);
            this.discard();
            return;
        }

        Vec3 center = this.position();
        if (this.tickCount % 10 == 0) {
            AbilityFx.ring(level, center, this.radius, AbilityFx.dust(this.ability, 1.3F));
            if (this.tickCount % 40 == 0) {
                AbilityFx.column(level, center, this.radius, AbilityFx.dust(this.ability, 1.0F), 20);
            }
        }
        if (this.tickCount % 20 == 0) {
            damageInside(level, center);
        }
    }

    private void damageInside(ServerLevel level, Vec3 center) {
        Entity ownerEntity = this.ownerId != null ? level.getEntity(this.ownerId) : null;
        if (!(ownerEntity instanceof LivingEntity owner)) {
            return;
        }
        AABB box = new AABB(center, center).inflate(this.radius, 4.0, this.radius);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box,
                entity -> entity != owner && entity.isAlive() && !entity.isAlliedTo(owner));
        DamageSource source;
        if (owner instanceof Player player) {
            source = level.damageSources().playerAttack(player);
        } else if (owner instanceof Mob mob) {
            source = level.damageSources().mobAttack(mob);
        } else {
            source = level.damageSources().magic();
        }
        for (LivingEntity target : targets) {
            target.hurt(source, this.ability.damage() * 0.75F);
            applyEnemyEffects(target);
            Vec3 pull = new Vec3(center.x - target.getX(), 0.0, center.z - target.getZ());
            if (pull.lengthSqr() > 1.0E-4) {
                target.setDeltaMovement(target.getDeltaMovement().add(pull.normalize().scale(0.3)));
                target.hurtMarked = true;
            }
        }
    }

    private void applyEnemyEffects(LivingEntity target) {
        if (this.ability == null) {
            return;
        }
        Set<MobEffect> effects = new LinkedHashSet<>();
        for (Fundamental fundamental : this.ability.fundamentals()) {
            effects.addAll(fundamental.enemyEffects());
        }
        for (MobEffect effect : effects) {
            target.addEffect(new MobEffectInstance(effect, 60, 1));
        }
    }

    public double getRadius() {
        return this.radius;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString(TAG_ABILITY, this.comboId);
        if (this.ownerId != null) {
            tag.putUUID(TAG_OWNER, this.ownerId);
        }
        tag.putInt(TAG_LIFE, this.lifeTicks);
        tag.putDouble(TAG_RADIUS, this.radius);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.comboId = tag.getString(TAG_ABILITY);
        Optional<UUID> owner = tag.hasUUID(TAG_OWNER) ? Optional.of(tag.getUUID(TAG_OWNER)) : Optional.empty();
        owner.ifPresent(uuid -> this.ownerId = uuid);
        this.lifeTicks = tag.getInt(TAG_LIFE);
        this.radius = tag.getDouble(TAG_RADIUS);
    }
}
