package com.vibe.abilitycraft.ability;

import com.vibe.abilitycraft.AbilityCraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class AbilityProjectile extends ThrowableProjectile {

    private static final EntityDataAccessor<Integer> DATA_COLOR =
            SynchedEntityData.defineId(AbilityProjectile.class, EntityDataSerializers.INT);
    private static final String TAG_ABILITY = "Ability";

    private AbilityDefinition ability;

    public AbilityProjectile(EntityType<? extends AbilityProjectile> type, Level level) {
        super(type, level);
        this.ability = AbilityResolver.resolve(List.of(Fundamental.HEAT));
        this.entityData.set(DATA_COLOR, ability.color());
    }

    public AbilityProjectile(ServerLevel level, LivingEntity owner, AbilityDefinition ability) {
        super(AbilityCraft.ABILITY_PROJECTILE.get(), owner, level);
        this.ability = ability;
        this.entityData.set(DATA_COLOR, ability.color());
        this.setPos(owner.getX(), owner.getEyeY() - 0.1, owner.getZ());
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_COLOR, 0xFF6A00);
    }

    public int getColor() {
        return this.entityData.get(DATA_COLOR);
    }

    public AbilityDefinition getAbility() {
        return ability;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel level && this.ability != null) {
            Vec3 center = this.position();
            AbilityFx.impactBurst(level, center, this.ability);
            AbilityFx.ring(level, center, this.ability.radius() * 0.5, AbilityFx.dust(this.ability, 1.1F));
            AbilityExecutor.spawnImpactBlocks(level, center, this.ability);
            damageAround();
        }
        this.discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level() instanceof ServerLevel level && this.ability != null
                && result.getEntity() instanceof LivingEntity target && target != this.getOwner()) {
            DamageSource source = attackSource(result.getEntity().damageSources());
            target.hurt(source, this.ability.damage());
            target.knockback(this.ability.knockback() * 0.5,
                    this.getX() - target.getX(), this.getZ() - target.getZ());
            applyEnemyEffects(target);
            level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() * 0.5,
                    target.getZ(), 15, 0.3, 0.3, 0.3, 0.1);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
    }

    private void damageAround() {
        if (this.ability == null || !(this.getOwner() instanceof LivingEntity owner)) {
            return;
        }
        ServerLevel level = (ServerLevel) level();
        var targets = level.getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(this.ability.radius() * 0.5),
                entity -> entity != owner && entity.isAlive() && !entity.isAlliedTo(owner));
        DamageSource source = attackSource(level.damageSources());
        for (LivingEntity target : targets) {
            target.hurt(source, this.ability.damage() * 0.5F);
            applyEnemyEffects(target);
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
            target.addEffect(new MobEffectInstance(effect, 100, 0));
        }
    }

    private DamageSource attackSource(net.minecraft.world.damagesource.DamageSources sources) {
        if (this.getOwner() instanceof Player player) {
            return sources.playerAttack(player);
        }
        if (this.getOwner() instanceof Mob mob) {
            return sources.mobAttack(mob);
        }
        return sources.magic();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && this.ability != null) {
            Vec3 delta = this.getDeltaMovement();
            this.level().addParticle(new DustParticleOptions(AbilityFx.rgb(getColor()), 1.0F),
                    this.getX() - delta.x * 0.25, this.getY() - delta.y * 0.25, this.getZ() - delta.z * 0.25,
                    0.0, 0.0, 0.0);
        }
        if (this.tickCount > 100) {
            this.discard();
        }
    }

    @Override
    protected float getGravity() {
        return 0.0F;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.ability != null) {
            tag.putString(TAG_ABILITY, this.ability.comboId());
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        AbilityResolver.resolve(tag.getString(TAG_ABILITY)).ifPresent(resolved -> this.ability = resolved);
        this.entityData.set(DATA_COLOR, this.ability.color());
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }
}
