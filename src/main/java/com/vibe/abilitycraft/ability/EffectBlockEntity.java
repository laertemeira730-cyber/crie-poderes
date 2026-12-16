package com.vibe.abilitycraft.ability;

import com.vibe.abilitycraft.AbilityCraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.phys.Vec3;

public class EffectBlockEntity extends Entity {

    private static final EntityDataAccessor<Integer> DATA_BLOCK_STATE =
            SynchedEntityData.defineId(EffectBlockEntity.class, EntityDataSerializers.INT);
    private static final String TAG_LIFE = "AbilityLife";
    private static final String TAG_STATE = "AbilityBlockState";

    private int lifeTicks;

    public EffectBlockEntity(EntityType<? extends EffectBlockEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static EffectBlockEntity spawn(ServerLevel level, Vec3 pos, BlockState state, int lifeTicks) {
        EffectBlockEntity entity = new EffectBlockEntity(AbilityCraft.EFFECT_BLOCK.get(), level);
        entity.setPos(pos.x, pos.y, pos.z);
        entity.setBlockState(state);
        entity.lifeTicks = lifeTicks;
        level.addFreshEntity(entity);
        return entity;
    }

    public void setBlockState(BlockState state) {
        this.entityData.set(DATA_BLOCK_STATE, Block.getId(state));
    }

    public BlockState getRenderState() {
        return Block.stateById(this.entityData.get(DATA_BLOCK_STATE));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel level && --this.lifeTicks <= 0) {
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.5, this.getZ(),
                    8, 0.3, 0.4, 0.3, 0.02);
            this.discard();
        }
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
        this.entityData.define(DATA_BLOCK_STATE, Block.getId(Blocks.PACKED_ICE.defaultBlockState()));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt(TAG_LIFE, this.lifeTicks);
        tag.putInt(TAG_STATE, this.entityData.get(DATA_BLOCK_STATE));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.lifeTicks = tag.getInt(TAG_LIFE);
        this.entityData.set(DATA_BLOCK_STATE, tag.getInt(TAG_STATE));
    }
}
