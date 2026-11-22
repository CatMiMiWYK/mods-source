package com.gametechbc.traveloptics.entity.projectiles.dimensional_spike;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class DimensionalSpikeEntity extends Entity implements GeoEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Boolean> ACTIVATE = SynchedEntityData.defineId(DimensionalSpikeEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(DimensionalSpikeEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> WARMUP_TICKS = SynchedEntityData.defineId(DimensionalSpikeEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> IS_RISING = SynchedEntityData.defineId(DimensionalSpikeEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> IS_GOING_DOWN = SynchedEntityData.defineId(DimensionalSpikeEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> IS_END_STONE = SynchedEntityData.defineId(DimensionalSpikeEntity.class, EntityDataSerializers.BOOLEAN);
   private int warmupDelayTicks;
   private LivingEntity caster;
   private UUID casterUuid;
   private boolean hasDamaged = false;
   private int riseTickCount = 0;
   private boolean hasDetectedBlock = false;
   private static final RawAnimation BLANK_ANIM = RawAnimation.begin().thenLoop("blank");
   private static final RawAnimation SPIKE_RISE_ANIM = RawAnimation.begin().thenPlay("spike_rise");
   private final AnimationController<DimensionalSpikeEntity> controller = new AnimationController(this, "spike_controller", 0, this::animationPredicate);

   public DimensionalSpikeEntity(EntityType<DimensionalSpikeEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public DimensionalSpikeEntity(Level worldIn, double x, double y, double z, float yRot, int warmupDelay, float damage, LivingEntity casterIn) {
      this(TravelopticsEntities.DIMENSIONAL_SPIKE.get(), worldIn);
      this.warmupDelayTicks = warmupDelay;
      this.setCaster(casterIn);
      this.setDamage(damage);
      this.setWarmupTicks(warmupDelay);
      this.setYRot(yRot);
      this.setPos(x, y, z);
      this.detectBlockBeneath();
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(ACTIVATE, false);
      builder.define(DAMAGE, 0.0F);
      builder.define(WARMUP_TICKS, 0);
      builder.define(IS_RISING, false);
      builder.define(IS_GOING_DOWN, false);
      builder.define(IS_END_STONE, false);
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putInt("Warmup", this.warmupDelayTicks);
      if (this.casterUuid != null) {
         tag.putUUID("Owner", this.casterUuid);
      }

      tag.putFloat("damage", this.getDamage());
      tag.putBoolean("isEndStone", this.isEndStone());
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.warmupDelayTicks = tag.getInt("Warmup");
      if (tag.hasUUID("Owner")) {
         this.casterUuid = tag.getUUID("Owner");
      }

      this.setDamage(tag.getFloat("damage"));
      if (tag.contains("isEndStone")) {
         this.setEndStone(tag.getBoolean("isEndStone"));
      }
   }

   public float getDamage() {
      return (Float)this.entityData.get(DAMAGE);
   }

   public void setDamage(float damage) {
      this.entityData.set(DAMAGE, damage);
   }

   public int getWarmupTicks() {
      return (Integer)this.entityData.get(WARMUP_TICKS);
   }

   public void setWarmupTicks(int ticks) {
      this.entityData.set(WARMUP_TICKS, ticks);
   }

   public void setCaster(@Nullable LivingEntity caster) {
      this.caster = caster;
      this.casterUuid = caster == null ? null : caster.getUUID();
   }

   @Nullable
   public LivingEntity getCaster() {
      if (this.caster == null && this.casterUuid != null && this.level() instanceof ServerLevel) {
         Entity entity = ((ServerLevel)this.level()).getEntity(this.casterUuid);
         if (entity instanceof LivingEntity) {
            this.caster = (LivingEntity)entity;
         }
      }

      return this.caster;
   }

   public boolean isActivate() {
      return (Boolean)this.entityData.get(ACTIVATE);
   }

   public void setActivate(boolean activate) {
      this.entityData.set(ACTIVATE, activate);
   }

   public boolean isRising() {
      return (Boolean)this.entityData.get(IS_RISING);
   }

   public void setRising(boolean rising) {
      this.entityData.set(IS_RISING, rising);
   }

   public boolean isGoingDown() {
      return (Boolean)this.entityData.get(IS_GOING_DOWN);
   }

   public void setGoingDown(boolean goingDown) {
      this.entityData.set(IS_GOING_DOWN, goingDown);
   }

   public boolean isEndStone() {
      return (Boolean)this.entityData.get(IS_END_STONE);
   }

   public void setEndStone(boolean endStone) {
      this.entityData.set(IS_END_STONE, endStone);
   }

   private void detectBlockBeneath() {
      BlockPos posBelow = this.blockPosition().below();
      BlockState blockBelow = this.level().getBlockState(posBelow);
      boolean isEndStoneBlock = blockBelow.is(TravelopticsTags.IS_ENDSTONE_CATEGORY);
      this.setEndStone(isEndStoneBlock);
      this.hasDetectedBlock = true;
   }

   public void tick() {
      super.tick();
      if (this.tickCount == 1 && !this.hasDetectedBlock && !this.level().isClientSide) {
         this.detectBlockBeneath();
      }

      if (this.level().isClientSide) {
         if (this.isRising()) {
            this.spawnBlockDiggingParticles();
         }

         if (this.isGoingDown()) {
            this.spawnReversePortalParticles();
         }
      } else {
         int currentWarmup = this.getWarmupTicks();
         if (currentWarmup > 0) {
            this.setWarmupTicks(currentWarmup - 1);
         } else if (!this.isActivate()) {
            this.setActivate(true);
            this.setRising(true);
         }

         if (this.isActivate()) {
            this.riseTickCount++;
            if (this.riseTickCount == 7) {
               this.setRising(false);
               if (!this.hasDamaged) {
                  this.dealDamageOnce();
                  this.hasDamaged = true;
               }

               this.setGoingDown(true);
            }

            if (this.riseTickCount >= 20) {
               this.discard();
            }
         }
      }
   }

   private void dealDamageOnce() {
      for (LivingEntity livingentity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.2, 0.0, 0.2))) {
         this.damage(livingentity);
      }
   }

   private void damage(LivingEntity hitEntity) {
      LivingEntity livingentity = this.getCaster();
      if (hitEntity.isAlive() && !hitEntity.isInvulnerable() && hitEntity != livingentity) {
         if (livingentity == null) {
            hitEntity.hurt(this.damageSources().magic(), this.getDamage());
         } else if (!livingentity.isAlliedTo(hitEntity) && !hitEntity.isAlliedTo(livingentity)) {
            hitEntity.hurt(this.damageSources().indirectMagic(this, livingentity), this.getDamage());
         }
      }
   }

   private void spawnBlockDiggingParticles() {
      for (int i = 0; i < 4; i++) {
         BlockState block = this.level().getBlockState(this.blockPosition().below());
         double d0 = this.getX() + (this.random.nextDouble() * 2.0 - 1.0) * (double)this.getBbWidth() * 0.5;
         double d1 = this.getY() + 0.03;
         double d2 = this.getZ() + (this.random.nextDouble() * 2.0 - 1.0) * (double)this.getBbWidth() * 0.5;
         double d3 = this.random.nextGaussian() * 0.07;
         double d4 = this.random.nextGaussian() * 0.07;
         double d5 = this.random.nextGaussian() * 0.07;
         if (block.getRenderShape() != RenderShape.INVISIBLE) {
            this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, block), d0, d1, d2, d3, d4, d5);
         }
      }
   }

   private void spawnReversePortalParticles() {
      for (int i = 0; i < 3; i++) {
         double d0 = this.getX() + (this.random.nextDouble() * 2.0 - 1.0) * (double)this.getBbWidth() * 0.5;
         double d1 = this.getY() + 0.05 + this.random.nextDouble();
         double d2 = this.getZ() + (this.random.nextDouble() * 2.0 - 1.0) * (double)this.getBbWidth() * 0.5;
         double d3 = (this.random.nextDouble() * 2.0 - 1.0) * 0.3;
         double d4 = 0.3 + this.random.nextDouble() * 0.3;
         double d5 = (this.random.nextDouble() * 2.0 - 1.0) * 0.3;
         this.level().addParticle(ParticleTypes.REVERSE_PORTAL, d0, d1, d2, d3, d4, d5);
      }
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{this.controller});
   }

   private PlayState animationPredicate(AnimationState<DimensionalSpikeEntity> state) {
      if (this.isActivate()) {
         state.getController().setAnimation(SPIKE_RISE_ANIM);
      } else {
         state.getController().setAnimation(BLANK_ANIM);
      }

      return PlayState.CONTINUE;
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
