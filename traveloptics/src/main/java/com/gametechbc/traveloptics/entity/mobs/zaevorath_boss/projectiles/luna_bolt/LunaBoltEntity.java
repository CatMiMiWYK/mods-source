package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.luna_bolt;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.CircleLightningParticleOptions;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import java.util.Optional;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class LunaBoltEntity extends AbstractMagicProjectile implements GeoEntity, IZaevorathDiscardable {
   private static final EntityDataAccessor<Integer> MAX_AGE = SynchedEntityData.defineId(LunaBoltEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> TARGET_X = SynchedEntityData.defineId(LunaBoltEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> TARGET_Y = SynchedEntityData.defineId(LunaBoltEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> TARGET_Z = SynchedEntityData.defineId(LunaBoltEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> HAS_TARGET = SynchedEntityData.defineId(LunaBoltEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> HIT_ENTITY = SynchedEntityData.defineId(LunaBoltEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> HP_DAMAGE = SynchedEntityData.defineId(LunaBoltEntity.class, EntityDataSerializers.FLOAT);
   private static final RawAnimation ANIMATION_LOOP = RawAnimation.begin().thenLoop("idle");
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public float homingStrength = 0.22F;
   private boolean hasReachedTarget = false;

   public LunaBoltEntity(EntityType<LunaBoltEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.setNoGravity(true);
      this.noPhysics = true;
   }

   public LunaBoltEntity(Level pLevel, LivingEntity pShooter) {
      this(TravelopticsEntities.LUNA_BOLT.get(), pLevel);
      this.setOwner(pShooter);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(MAX_AGE, -1);
      builder.define(TARGET_X, 0.0F);
      builder.define(TARGET_Y, 0.0F);
      builder.define(TARGET_Z, 0.0F);
      builder.define(HAS_TARGET, false);
      builder.define(HIT_ENTITY, true);
      builder.define(HP_DAMAGE, 0.0F);
   }

   public int getMaxAge() {
      return (Integer)this.entityData.get(MAX_AGE);
   }

   public void setMaxAge(int age) {
      this.entityData.set(MAX_AGE, age);
   }

   public boolean canHitEntities() {
      return (Boolean)this.entityData.get(HIT_ENTITY);
   }

   public void setHitEntity(boolean hitEntity) {
      this.entityData.set(HIT_ENTITY, hitEntity);
   }

   public float getHpDamage() {
      return (Float)this.entityData.get(HP_DAMAGE);
   }

   public void setHpDamage(float hpDamage) {
      this.entityData.set(HP_DAMAGE, hpDamage);
   }

   private float computeDamageFor(LivingEntity target) {
      return this.damage + target.getMaxHealth() * this.getHpDamage();
   }

   public boolean hasTarget() {
      return (Boolean)this.entityData.get(HAS_TARGET);
   }

   public void setTargetPosition(Vec3 target) {
      if (target != null) {
         this.entityData.set(TARGET_X, (float)target.x);
         this.entityData.set(TARGET_Y, (float)target.y);
         this.entityData.set(TARGET_Z, (float)target.z);
         this.entityData.set(HAS_TARGET, true);
      } else {
         this.entityData.set(HAS_TARGET, false);
      }
   }

   @Nullable
   public Vec3 getTargetPosition() {
      return !this.hasTarget()
         ? null
         : new Vec3(
            (double)((Float)this.entityData.get(TARGET_X)).floatValue(),
            (double)((Float)this.entityData.get(TARGET_Y)).floatValue(),
            (double)((Float)this.entityData.get(TARGET_Z)).floatValue()
         );
   }

   public void tick() {
      super.tick();
      if (this.getMaxAge() > 0 && this.tickCount >= this.getMaxAge()) {
         if (!this.level().isClientSide) {
            this.explodeAtTarget();
         }

         this.discard();
      } else {
         if (!this.level().isClientSide && this.hasTarget() && !this.hasReachedTarget) {
            Vec3 targetPos = this.getTargetPosition();
            if (targetPos != null) {
               double distSq = this.position().distanceToSqr(targetPos);
               if (distSq < 0.25 || this.getY() <= targetPos.y + 0.1) {
                  this.hasReachedTarget = true;
                  this.explodeAtTarget();
                  this.discard();
                  return;
               }

               this.homeTowards(targetPos, this.homingStrength);
            }
         }
      }
   }

   protected Vec3 homeTowards(Vec3 target, float strength) {
      double speed = this.getDeltaMovement().length();
      Vec3 currentMotion = this.getDeltaMovement().normalize();
      Vec3 wantedMotion = target.subtract(this.position()).normalize();
      Vec3 newMotion = Utils.slerp((double)strength, currentMotion, wantedMotion).scale(speed);
      this.setDeltaMovement(newMotion);
      return newMotion;
   }

   public void trailParticles() {
      Vec3 vec3 = this.getDeltaMovement();
      double movementLength = vec3.length();
      if (!(movementLength < 0.01)) {
         AABB bb = this.getBoundingBox();
         int lightningCount = 2;
         Vec3 backDir = vec3.normalize().scale(-1.0);

         for (int i = 0; i < lightningCount; i++) {
            double startX = bb.minX + this.random.nextDouble() * (bb.maxX - bb.minX);
            double startY = bb.minY + this.random.nextDouble() * (bb.maxY - bb.minY);
            double startZ = bb.minZ + this.random.nextDouble() * (bb.maxZ - bb.minZ);
            double trailDist = 0.6 + movementLength * 0.4;
            double endX = startX + backDir.x * trailDist;
            double endY = startY + backDir.y * trailDist;
            double endZ = startZ + backDir.z * trailDist;
            this.level().addParticle(new CircleLightningParticleOptions(0.1F, 175, 174, 215), startX, startY, startZ, endX, endY, endZ);
         }

         int spiralSteps = 6;
         float yHeading = -((float)(Math.atan2(vec3.z, vec3.x) * (180.0 / Math.PI)) + 90.0F);
         float swirlRadius = 0.35F;

         for (int j = 0; j < spiralSteps; j++) {
            float offset = 1.0F / (float)spiralSteps * (float)j;
            double radians = (double)(((float)this.tickCount + offset) / 7.5F * 360.0F * (float) (Math.PI / 180.0));
            Vec3 swirl = new Vec3(Math.cos(radians) * (double)swirlRadius, Math.sin(radians) * (double)swirlRadius, 0.0)
               .yRot(yHeading * (float) (Math.PI / 180.0));
            Vec3 jitter = Utils.getRandomVec3(0.04F);
            this.level()
               .addAlwaysVisibleParticle(
                  (ParticleOptions)TravelopticsParticles.MOON_BUBBLE_ENERGY.get(),
                  true,
                  this.getX() + swirl.x,
                  this.getY() + swirl.y + (double)(this.getBbHeight() / 2.0F),
                  this.getZ() + swirl.z,
                  jitter.x,
                  jitter.y,
                  jitter.z
               );
         }
      }
   }

   public void impactParticles(double x, double y, double z) {
   }

   public float getSpeed() {
      return 1.0F;
   }

   public Optional<Holder<SoundEvent>> getImpactSound() {
      return Optional.empty();
   }

   protected void onHit(HitResult hitResult) {
      if (!this.level().isClientSide) {
         if (hitResult.getType() == Type.BLOCK) {
            return;
         }

         if (hitResult.getType() == Type.ENTITY && !this.canHitEntities()) {
            return;
         }

         this.explodeAtTarget();
         this.discardHelper(hitResult);
      }
   }

   private void explodeAtTarget() {
      Vec3 explosionPos = this.position();
      float explosionRadius = this.getExplosionRadius();
      float explosionRadiusSqr = explosionRadius * explosionRadius;
      AABB searchBox = new AABB(
         explosionPos.x - (double)explosionRadius,
         explosionPos.y - (double)explosionRadius,
         explosionPos.z - (double)explosionRadius,
         explosionPos.x + (double)explosionRadius,
         explosionPos.y + (double)explosionRadius,
         explosionPos.z + (double)explosionRadius
      );

      for (Entity entity : this.level().getEntities(this, searchBox, e -> e instanceof LivingEntity)) {
         if (this.canHitEntity(entity) && entity.distanceToSqr(explosionPos) < (double)explosionRadiusSqr && entity instanceof LivingEntity living) {
            living.hurt(TravelopticsDamageTypes.causeZaevorathMagicDamage(this, this.getOwner()), this.computeDamageFor(living));
         }
      }

      this.level()
         .playSound(
            null,
            explosionPos.x,
            explosionPos.y,
            explosionPos.z,
            SoundEvents.LARGE_AMETHYST_BUD_BREAK,
            SoundSource.NEUTRAL,
            2.0F,
            (1.0F + (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.2F) * 0.7F
         );
      TravelopticsMessages.sendExplosionBurstToRange(
         this.level(), this.position(), 32.0, explosionRadius * 1.35F, 10, 12172772, true, explosionRadius * 2.0F, 12172772
      );
   }

   protected void addAdditionalSaveData(CompoundTag pCompound) {
      super.addAdditionalSaveData(pCompound);
      pCompound.putInt("MaxAge", this.getMaxAge());
      pCompound.putFloat("HomingStrength", this.homingStrength);
      pCompound.putBoolean("HasReachedTarget", this.hasReachedTarget);
      pCompound.putBoolean("HitEntity", this.canHitEntities());
      pCompound.putFloat("HpDamage", this.getHpDamage());
      Vec3 target = this.getTargetPosition();
      if (target != null) {
         pCompound.putDouble("TargetX", target.x);
         pCompound.putDouble("TargetY", target.y);
         pCompound.putDouble("TargetZ", target.z);
      }
   }

   protected void readAdditionalSaveData(CompoundTag pCompound) {
      super.readAdditionalSaveData(pCompound);
      if (pCompound.contains("MaxAge")) {
         this.setMaxAge(pCompound.getInt("MaxAge"));
      }

      if (pCompound.contains("HomingStrength")) {
         this.homingStrength = pCompound.getFloat("HomingStrength");
      }

      if (pCompound.contains("HasReachedTarget")) {
         this.hasReachedTarget = pCompound.getBoolean("HasReachedTarget");
      }

      if (pCompound.contains("HitEntity")) {
         this.setHitEntity(pCompound.getBoolean("HitEntity"));
      }

      if (pCompound.contains("HpDamage")) {
         this.setHpDamage(pCompound.getFloat("HpDamage"));
      }

      if (pCompound.contains("TargetX")) {
         this.setTargetPosition(new Vec3(pCompound.getDouble("TargetX"), pCompound.getDouble("TargetY"), pCompound.getDouble("TargetZ")));
      }
   }

   private PlayState animationPredicate(AnimationState<LunaBoltEntity> event) {
      event.getController().setAnimation(ANIMATION_LOOP);
      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "controller", 0, this::animationPredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
