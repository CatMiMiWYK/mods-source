package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_slam_clone;

import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.misc.NightwardenScytheSlamAnimatedParticle;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.NightwardenCloneBase;
import com.gametechbc.traveloptics.entity.projectiles.dimensional_spike.DimensionalSpikeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class NightwardenSlamCloneEntity extends NightwardenCloneBase implements GeoEntity, AntiMagicSusceptible {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Float> DATA_LINES = SynchedEntityData.defineId(NightwardenSlamCloneEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(NightwardenSlamCloneEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> DATA_SPAWNS_RUNES = SynchedEntityData.defineId(
      NightwardenSlamCloneEntity.class, EntityDataSerializers.BOOLEAN
   );
   private boolean playSoundOnRuneSpawn = false;
   private final RawAnimation EXPLODE_ANIMATION = RawAnimation.begin().thenPlay("nightwarden_clone_scythe_slam");
   private final AnimationController<NightwardenSlamCloneEntity> controller = new AnimationController(
      this, "nightwarden_clone_slam_controller", 0, this::animationPredicate
   );

   public NightwardenSlamCloneEntity(EntityType<NightwardenSlamCloneEntity> pEntityType, Level pLevel) {
      super((EntityType<NightwardenCloneBase>)(EntityType<?>)pEntityType, pLevel);
   }

   public NightwardenSlamCloneEntity(Level level, LivingEntity entityToCopy) {
      this(TravelopticsEntities.NIGHTWARDEN_SLAM_CLONE.get(), level);
      this.moveTo(entityToCopy.getX(), entityToCopy.getY(), entityToCopy.getZ(), entityToCopy.getYRot(), entityToCopy.getXRot());
      this.setYBodyRot(entityToCopy.yBodyRot);
      this.yBodyRotO = this.yBodyRot;
      this.setYHeadRot(entityToCopy.getYHeadRot());
      this.yHeadRotO = this.yHeadRot;
      this.setSummoner(entityToCopy);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_LINES, 10.0F);
      builder.define(DATA_DAMAGE, 5.0F);
      builder.define(DATA_SPAWNS_RUNES, false);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putFloat("Lines", this.getLines());
      tag.putFloat("Damage", this.getDamage());
      tag.putBoolean("SpawnsRunes", this.doesSpawnRunes());
      tag.putBoolean("PlaySoundOnRuneSpawn", this.playSoundOnRuneSpawn);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("Lines")) {
         this.setLines(tag.getFloat("Lines"));
      }

      if (tag.contains("Damage")) {
         this.setDamage(tag.getFloat("Damage"));
      }

      if (tag.contains("SpawnsRunes")) {
         this.setSpawnsRunes(tag.getBoolean("SpawnsRunes"));
      }

      if (tag.contains("PlaySoundOnRuneSpawn")) {
         this.playSoundOnRuneSpawn = tag.getBoolean("PlaySoundOnRuneSpawn");
      }
   }

   public void setPlaySoundOnRuneSpawn(boolean play) {
      this.playSoundOnRuneSpawn = play;
   }

   public boolean shouldPlaySoundOnRuneSpawn() {
      return this.playSoundOnRuneSpawn;
   }

   public void setSpawnsRunes(boolean spawns) {
      this.entityData.set(DATA_SPAWNS_RUNES, spawns);
   }

   public boolean doesSpawnRunes() {
      return (Boolean)this.entityData.get(DATA_SPAWNS_RUNES);
   }

   public void setLines(float lines) {
      this.entityData.set(DATA_LINES, lines);
   }

   public float getLines() {
      return (Float)this.entityData.get(DATA_LINES);
   }

   public void setDamage(float damage) {
      this.entityData.set(DATA_DAMAGE, damage);
   }

   public float getDamage() {
      return (Float)this.entityData.get(DATA_DAMAGE);
   }

   public void tick() {
      super.tick();
      NightwardenScytheSlamAnimatedParticle.spawnScytheSwingParticles(this, this.tickCount, 26, 33);
      if (this.tickCount == 33 && this.doesSpawnRunes()) {
         LivingEntity summoner = this.getSummoner();
         if (this.shouldPlaySoundOnRuneSpawn()) {
            this.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_BIG_SLAM_CLONES.get(), 1.0F, 1.0F);
         }

         if (!this.level().isClientSide()) {
            int runeCount = Mth.floor(this.getLines());
            float spacing = 1.2F;
            float initialOffset = 8.0F;
            float yawRad = (float)Math.toRadians((double)this.getYRot());
            double dx = (double)(-Mth.sin(yawRad));
            double dz = (double)Mth.cos(yawRad);

            for (int i = 0; i < runeCount; i++) {
               double distance = (double)(initialOffset + (float)i * spacing);
               double x = this.getX() + dx * distance;
               double z = this.getZ() + dz * distance;
               double y = this.getY();
               int warmup = i * 2;
               this.spawnDimensionalSpike(x, y, z, this.getYRot(), warmup, this.level(), summoner, this.getDamage());
            }
         }
      }

      if (this.tickCount >= 50) {
         this.discard();
      }
   }

   private boolean spawnDimensionalSpike(double x, double y, double z, float yRot, int warmupDelayTicks, Level world, LivingEntity summoner, float damage) {
      BlockPos blockpos = BlockPos.containing(x, y, z);
      boolean foundGround = false;
      double surfaceY = 0.0;

      while (blockpos.getY() > world.getMinBuildHeight()) {
         BlockPos below = blockpos.below();
         BlockState stateBelow = world.getBlockState(below);
         if (stateBelow.isFaceSturdy(world, below, Direction.UP)) {
            if (!world.isEmptyBlock(blockpos)) {
               BlockState stateAt = world.getBlockState(blockpos);
               VoxelShape shape = stateAt.getCollisionShape(world, blockpos);
               if (!shape.isEmpty()) {
                  surfaceY = shape.max(Axis.Y);
               }
            }

            foundGround = true;
            break;
         }

         blockpos = below;
      }

      if (foundGround) {
         double finalY = (double)blockpos.getY() + surfaceY;
         DimensionalSpikeEntity spike = new DimensionalSpikeEntity(world, x, finalY, z, yRot, warmupDelayTicks, damage, summoner);
         world.addFreshEntity(spike);
         return true;
      } else {
         return false;
      }
   }

   public void onAntiMagic(MagicData playerMagicData) {
      this.discard();
   }

   @Nullable
   protected SoundEvent getHurtSound(DamageSource pDamageSource) {
      return (SoundEvent)TravelopticsSounds.CRIMSON_DESCEND_IMPACT.get();
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return (SoundEvent)TravelopticsSounds.CRIMSON_DESCEND_IMPACT.get();
   }

   public boolean hurt(DamageSource pSource, float pAmount) {
      return false;
   }

   private PlayState animationPredicate(AnimationState<NightwardenSlamCloneEntity> event) {
      event.getController().setAnimation(this.EXPLODE_ANIMATION);
      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{this.controller});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
