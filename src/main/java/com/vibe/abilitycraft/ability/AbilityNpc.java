package com.vibe.abilitycraft.ability;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;

public class AbilityNpc extends PathfinderMob {

    private static final EntityDataAccessor<Integer> DATA_CAST_COOLDOWN =
            SynchedEntityData.defineId(AbilityNpc.class, EntityDataSerializers.INT);
    private static final String TAG_CAST_COOLDOWN = "CastCooldown";

    private static final float MAX_CAST_RANGE_SQR = 20.0F * 20.0F;
    private static final int MIN_COOLDOWN_TICKS = 80;
    private static final int COOLDOWN_VARIATION_TICKS = 80;
    private static final int XP_LEVELS_ON_KILL = 15;

    public AbilityNpc(EntityType<? extends AbilityNpc> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level() instanceof ServerLevel level) {
            int cooldown = this.entityData.get(DATA_CAST_COOLDOWN);
            if (cooldown > 0) {
                this.entityData.set(DATA_CAST_COOLDOWN, cooldown - 1);
            } else {
                tryCastRandomAbility(level);
            }
        }
    }

    private void tryCastRandomAbility(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.distanceToSqr(target) > MAX_CAST_RANGE_SQR) {
            this.entityData.set(DATA_CAST_COOLDOWN, 20);
            return;
        }
        this.entityData.set(DATA_CAST_COOLDOWN,
                MIN_COOLDOWN_TICKS + this.random.nextInt(COOLDOWN_VARIATION_TICKS));
        this.getLookControl().setLookAt(target);
        AbilityDefinition ability = randomAbility(this.random);
        AbilityExecutor.execute(this, ability);
        this.swing(this.getUsedItemHand());
    }

    public static AbilityDefinition randomAbility(RandomSource random) {
        Fundamental[] values = Fundamental.values();
        int count = 1 + random.nextInt(3);
        List<Fundamental> picked = new ArrayList<>();
        while (picked.size() < count) {
            Fundamental fundamental = values[random.nextInt(values.length)];
            if (!picked.contains(fundamental)) {
                picked.add(fundamental);
            }
        }
        return AbilityResolver.resolve(picked);
    }

    public int getCastCooldown() {
        return this.entityData.get(DATA_CAST_COOLDOWN);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_CAST_COOLDOWN, 60);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt(TAG_CAST_COOLDOWN, this.entityData.get(DATA_CAST_COOLDOWN));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_CAST_COOLDOWN, tag.getInt(TAG_CAST_COOLDOWN));
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer player) {
            player.giveExperienceLevels(XP_LEVELS_ON_KILL);
            player.displayClientMessage(Component.translatable("message.abilitycraft.npc_killed",
                    XP_LEVELS_ON_KILL), true);
        }
    }

    public static boolean checkAbilityNpcSpawnRules(EntityType<? extends PathfinderMob> type, LevelAccessor level,
                                                    MobSpawnType reason, BlockPos pos, RandomSource random) {
        return level.dayTime() % 24000L < 12000L
                && level.canSeeSky(pos.above())
                && level.getBrightness(LightLayer.SKY, pos) > 8;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return distance > 128.0D;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean isAlliedTo(net.minecraft.world.entity.Entity other) {
        return other instanceof AbilityNpc;
    }
}
