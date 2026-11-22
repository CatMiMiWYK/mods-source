package com.gametechbc.traveloptics.api.entity;

import io.redspace.ironsspellbooks.api.entity.NoKnockbackProjectile;
import io.redspace.ironsspellbooks.api.util.Utils;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;

public abstract class SyncedAoeEntity extends Projectile implements NoKnockbackProjectile {
   private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(SyncedAoeEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> DATA_CIRCULAR = SynchedEntityData.defineId(SyncedAoeEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(SyncedAoeEntity.class, EntityDataSerializers.INT);
   protected float damage;
   protected int reapplicationDelay = 10;
   protected int durationOnUse;
   protected float radiusOnUse;
   protected float radiusPerTick;
   protected int effectDuration;

   public SyncedAoeEntity(EntityType<SyncedAoeEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.noPhysics = true;
      this.blocksBuilding = false;
   }

   protected float particleYOffset() {
      return 0.0F;
   }

   public void setDamage(float damage) {
      this.damage = damage;
   }

   public float getDamage() {
      return this.damage;
   }

   public void setEffectDuration(int effectDuration) {
      this.effectDuration = effectDuration;
   }

   public int getEffectDuration() {
      return this.effectDuration;
   }

   public void tick() {
      super.tick();
      if (this.tickCount > this.getDuration()) {
         this.discard();
      } else {
         if (!this.level().isClientSide) {
            if (this.tickCount % this.reapplicationDelay == 1) {
               this.checkHits();
            }

            if (this.tickCount % 5 == 0) {
               this.setRadius(this.getRadius() + this.radiusPerTick);
            }
         } else {
            this.ambientParticles();
         }

         this.setPos(this.position().add(this.getDeltaMovement()));
      }
   }

   protected void checkHits() {
      if (!this.level().isClientSide) {
         List<LivingEntity> targets = this.level()
            .getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(this.getInflation().x, this.getInflation().y, this.getInflation().z));
         boolean hit = false;
         float radiusSqr = this.getRadius();
         radiusSqr *= radiusSqr;

         for (LivingEntity target : targets) {
            if (this.canHitEntity(target) && (!this.isCircular() || target.distanceToSqr(this) < (double)radiusSqr) && this.canHitTargetForGroundContext(target)) {
               this.applyEffect(target);
               hit = true;
            }
         }

         if (hit) {
            this.setRadius(this.getRadius() + this.radiusOnUse);
            this.setDuration(this.getDuration() + this.durationOnUse);
            this.onPostHit();
         }
      }
   }

   protected Vec3 getInflation() {
      return Vec3.ZERO;
   }

   protected boolean canHitTargetForGroundContext(LivingEntity target) {
      return target.onGround() || target.getY() - this.getY() < 0.5;
   }

   protected boolean canHitEntity(Entity pTarget) {
      return this.getOwner() != null && pTarget != this.getOwner() && !this.getOwner().isAlliedTo(pTarget) && super.canHitEntity(pTarget);
   }

   public void onPostHit() {
   }

   public abstract void applyEffect(LivingEntity var1);

   public void ambientParticles() {
      if (this.level().isClientSide) {
         this.getParticle()
            .ifPresent(
               particle -> {
                  float f = this.getParticleCount();
                  f = Mth.clamp(f * this.getRadius(), f / 4.0F, f * 10.0F);

                  for (int i = 0; (float)i < f; i++) {
                     if (f - (float)i < 1.0F && this.random.nextFloat() > f - (float)i) {
                        return;
                     }

                     float r = this.getRadius();
                     Vec3 pos;
                     if (this.isCircular()) {
                        float distance = r * (1.0F - this.random.nextFloat() * this.random.nextFloat());
                        float theta = this.random.nextFloat() * 6.282F;
                        pos = new Vec3((double)(distance * Mth.cos(theta)), 0.2F, (double)(distance * Mth.sin(theta)));
                     } else {
                        pos = new Vec3(Utils.getRandomScaled((double)(r * 0.85F)), 0.2F, Utils.getRandomScaled((double)(r * 0.85F)));
                     }

                     Vec3 motion = new Vec3(Utils.getRandomScaled(0.03F), this.random.nextDouble() * 0.01F, Utils.getRandomScaled(0.03F))
                        .scale((double)this.getParticleSpeedModifier());
                     this.level()
                        .addParticle(
                           particle,
                           this.getX() + pos.x,
                           this.getY() + pos.y + (double)this.particleYOffset(),
                           this.getZ() + pos.z,
                           motion.x,
                           motion.y,
                           motion.z
                        );
                  }
               }
            );
      }
   }

   protected float getParticleSpeedModifier() {
      return 1.0F;
   }

   public boolean isPushedByFluid(FluidType type) {
      return false;
   }

   public boolean isOnFire() {
      return false;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DATA_RADIUS, 2.0F);
      builder.define(DATA_CIRCULAR, false);
      builder.define(DATA_DURATION, 600);
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> pKey) {
      if (DATA_RADIUS.equals(pKey)) {
         this.refreshDimensions();
         if (this.getRadius() < 0.1F) {
            this.discard();
         }
      }

      super.onSyncedDataUpdated(pKey);
   }

   public void setRadius(float pRadius) {
      if (!this.level().isClientSide) {
         this.getEntityData().set(DATA_RADIUS, Mth.clamp(pRadius, 0.0F, 32.0F));
      }
   }

   public void setDuration(int duration) {
      if (!this.level().isClientSide) {
         this.getEntityData().set(DATA_DURATION, duration);
      }
   }

   public int getDuration() {
      return (Integer)this.getEntityData().get(DATA_DURATION);
   }

   public void refreshDimensions() {
      double d0 = this.getX();
      double d1 = this.getY();
      double d2 = this.getZ();
      super.refreshDimensions();
      this.setPos(d0, d1, d2);
   }

   public float getRadius() {
      return (Float)this.getEntityData().get(DATA_RADIUS);
   }

   public Boolean isCircular() {
      return (Boolean)this.getEntityData().get(DATA_CIRCULAR);
   }

   public void setCircular() {
      this.getEntityData().set(DATA_CIRCULAR, true);
   }

   public abstract float getParticleCount();

   public abstract Optional<ParticleOptions> getParticle();

   public EntityDimensions getDimensions(Pose pPose) {
      return EntityDimensions.scalable(this.getRadius() * 2.0F, 0.8F);
   }

   protected void addAdditionalSaveData(CompoundTag pCompound) {
      pCompound.putInt("Age", this.tickCount);
      pCompound.putInt("Duration", this.getDuration());
      pCompound.putInt("ReapplicationDelay", this.reapplicationDelay);
      pCompound.putInt("DurationOnUse", this.durationOnUse);
      pCompound.putFloat("RadiusOnUse", this.radiusOnUse);
      pCompound.putFloat("RadiusPerTick", this.radiusPerTick);
      pCompound.putFloat("Radius", this.getRadius());
      pCompound.putFloat("Damage", this.getDamage());
      pCompound.putBoolean("Circular", this.isCircular());
      pCompound.putInt("EffectDuration", this.effectDuration);
      super.addAdditionalSaveData(pCompound);
   }

   protected void readAdditionalSaveData(CompoundTag pCompound) {
      this.tickCount = pCompound.getInt("Age");
      if (pCompound.contains("Duration")) {
         this.setDuration(pCompound.getInt("Duration"));
      }

      if (pCompound.getInt("ReapplicationDelay") > 0) {
         this.reapplicationDelay = pCompound.getInt("ReapplicationDelay");
      }

      if (pCompound.getInt("Radius") > 0) {
         this.setRadius(pCompound.getFloat("Radius"));
      }

      if (pCompound.getInt("DurationOnUse") > 0) {
         this.durationOnUse = pCompound.getInt("DurationOnUse");
      }

      if (pCompound.getInt("RadiusOnUse") > 0) {
         this.radiusOnUse = pCompound.getFloat("RadiusOnUse");
      }

      if (pCompound.getInt("RadiusPerTick") > 0) {
         this.radiusPerTick = pCompound.getFloat("RadiusPerTick");
      }

      if (pCompound.getInt("EffectDuration") > 0) {
         this.effectDuration = pCompound.getInt("EffectDuration");
      }

      this.setDamage(pCompound.getFloat("Damage"));
      if (pCompound.getBoolean("Circular")) {
         this.setCircular();
      }

      super.readAdditionalSaveData(pCompound);
   }

   public boolean ignoreExplosion() {
      return true;
   }
}
