package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.network.AcidicExplosionParticlesPacket;
import com.gametechbc.traveloptics.network.AquaExplosionParticlesPacket;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import io.redspace.ironsspellbooks.network.particles.FieryExplosionParticlesPacket;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import com.gametechbc.traveloptics.network.compat.PacketDistributor;
import io.redspace.ironsspellbooks.util.ParticleHelper;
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
import net.minecraft.util.Mth;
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

public class CatalyticBoltHomingEntity extends AbstractMagicProjectile implements GeoEntity, IZaevorathDiscardable {
   private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(CatalyticBoltHomingEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> MAX_AGE = SynchedEntityData.defineId(CatalyticBoltHomingEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> TARGET_X = SynchedEntityData.defineId(CatalyticBoltHomingEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> TARGET_Y = SynchedEntityData.defineId(CatalyticBoltHomingEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> TARGET_Z = SynchedEntityData.defineId(CatalyticBoltHomingEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> HAS_TARGET = SynchedEntityData.defineId(CatalyticBoltHomingEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> HIT_ENTITY = SynchedEntityData.defineId(CatalyticBoltHomingEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> HP_DAMAGE = SynchedEntityData.defineId(CatalyticBoltHomingEntity.class, EntityDataSerializers.FLOAT);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public float homingStrength = 0.22F;
   private boolean hasReachedTarget = false;
   private static final RawAnimation ANIMATION_LOOP = RawAnimation.begin().thenLoop("idle");

   public CatalyticBoltHomingEntity(EntityType<CatalyticBoltHomingEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.setNoGravity(true);
   }

   public CatalyticBoltHomingEntity(Level pLevel, LivingEntity pShooter) {
      this(TravelopticsEntities.CATALYTIC_BOLT_HOMING.get(), pLevel);
      this.setOwner(pShooter);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ELEMENT, 0);
      builder.define(MAX_AGE, -1);
      builder.define(TARGET_X, 0.0F);
      builder.define(TARGET_Y, 0.0F);
      builder.define(TARGET_Z, 0.0F);
      builder.define(HAS_TARGET, false);
      builder.define(HIT_ENTITY, true);
      builder.define(HP_DAMAGE, 0.0F);
   }

   public int getElement() {
      return (Integer)this.entityData.get(ELEMENT);
   }

   public void setElement(int element) {
      this.entityData.set(ELEMENT, element);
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
      this.entityData.set(HP_DAMAGE, Math.max(0.0F, hpDamage));
   }

   private float computeDamageFor(LivingEntity target) {
      return this.damage + target.getMaxHealth() * this.getHpDamage();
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

   public boolean hasTarget() {
      return (Boolean)this.entityData.get(HAS_TARGET);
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
               double distToTarget = this.position().distanceTo(targetPos);
               if (distToTarget < 1.0) {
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
      double d0 = this.getX() - vec3.x;
      double d1 = this.getY() - vec3.y;
      double d2 = this.getZ() - vec3.z;
      int count = Mth.clamp((int)(vec3.lengthSqr() * 2.0), 1, 4);
      switch (this.getElement()) {
         case 0:
            for (int ix = 0; ix < count; ix++) {
               Vec3 random = Utils.getRandomVec3((double)(this.getBbHeight() * 0.2F));
               float f = (float)ix / (float)count;
               double x = Mth.lerp((double)f, d0, this.getX() + vec3.x);
               double y = Mth.lerp((double)f, d1, this.getY() + vec3.y);
               double z = Mth.lerp((double)f, d2, this.getZ() + vec3.z);
               this.level()
                  .addParticle(
                     (ParticleOptions)TravelopticsParticles.ACIDIC_SMOKE_PARTICLE.get(),
                     true,
                     x - random.x,
                     y + (double)(this.getBbHeight() * 0.5F) - random.y,
                     z - random.z,
                     0.0,
                     0.0,
                     0.0
                  );
            }
            break;
         case 1:
            for (int ix = 0; ix < count; ix++) {
               Vec3 random = Utils.getRandomVec3((double)(this.getBbHeight() * 0.2F));
               float f = (float)ix / (float)count;
               double x = Mth.lerp((double)f, d0, this.getX() + vec3.x);
               double y = Mth.lerp((double)f, d1, this.getY() + vec3.y);
               double z = Mth.lerp((double)f, d2, this.getZ() + vec3.z);
               this.level()
                  .addParticle(
                     ParticleHelper.FIERY_SMOKE,
                     true,
                     x - random.x,
                     y + (double)(this.getBbHeight() * 0.5F) - random.y,
                     z - random.z,
                     0.0,
                     0.0,
                     0.0
                  );
            }
            break;
         case 2:
            float yHeading = -((float)(Mth.atan2(this.getDeltaMovement().z, this.getDeltaMovement().x) * 180.0F / (float)Math.PI) + 90.0F);
            float radius = 0.4F;
            int spiralSteps = 8;

            for (int j = 0; j < spiralSteps; j++) {
               float offset = 1.0F / (float)spiralSteps * (float)j;
               double radians = (double)(((float)this.tickCount + offset) / 7.5F * 360.0F * (float) (Math.PI / 180.0));
               Vec3 swirl = new Vec3(Math.cos(radians) * (double)radius, Math.sin(radians) * (double)radius, 0.0)
                  .yRot(yHeading * (float) (Math.PI / 180.0));
               double sx = this.getX() + swirl.x;
               double sy = this.getY() + swirl.y + (double)(this.getBbHeight() / 2.0F);
               double sz = this.getZ() + swirl.z;
               Vec3 jitter = Utils.getRandomVec3(0.05F);
               this.level()
                  .addAlwaysVisibleParticle(
                     (ParticleOptions)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(),
                     true,
                     sx,
                     sy,
                     sz,
                     jitter.x,
                     jitter.y,
                     jitter.z
                  );
            }

            int foamCount = Mth.clamp((int)(vec3.lengthSqr() * 3.0), 2, 6);

            for (int i = 0; i < foamCount; i++) {
               Vec3 random = Utils.getRandomVec3((double)(this.getBbHeight() * 0.2F));
               float f = (float)i / (float)foamCount;
               double x = Mth.lerp((double)f, d0, this.getX() + vec3.x);
               double y = Mth.lerp((double)f, d1, this.getY() + vec3.y);
               double z = Mth.lerp((double)f, d2, this.getZ() + vec3.z);
               if (this.random.nextFloat() < 0.5F) {
                  float[] rgb = new float[]{0.46F, 0.83F, 0.96F};
                  int rand = this.random.nextInt(20) - 10;
                  int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0F) + rand));
                  int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0F) + rand));
                  int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0F) + rand));
                  this.level()
                     .addParticle(
                        new CustomPoofParticleOptions(r, g, b, 0.05F),
                        x - random.x,
                        y + (double)(this.getBbHeight() * 0.5F) - random.y,
                        z - random.z,
                        0.0,
                        -0.01,
                        0.0
                     );
               }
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
         if (hitResult.getType() == Type.ENTITY && !this.canHitEntities()) {
            return;
         }

         this.explodeAtTarget();
         this.discardHelper(hitResult);
      }
   }

   private void explodeAtTarget() {
      if (!this.level().isClientSide) {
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

         for (Entity entity : this.level().getEntities(this, searchBox, entityx -> entityx instanceof LivingEntity)) {
            if (this.canHitEntity(entity)) {
               double distanceSqr = entity.distanceToSqr(explosionPos);
               if (distanceSqr < (double)explosionRadiusSqr) {
                  Vec3 entityCenter = entity.getBoundingBox().getCenter();
                  if (Utils.hasLineOfSight(this.level(), explosionPos, entityCenter, true) && entity instanceof LivingEntity livingEntity) {
                     livingEntity.hurt(TravelopticsDamageTypes.causeZaevorathMagicDamage(this, this.getOwner()), this.computeDamageFor(livingEntity));
                  }
               }
            }
         }

         this.level()
            .playSound(
               null,
               explosionPos.x,
               explosionPos.y,
               explosionPos.z,
               this.getExplosionSound(),
               SoundSource.NEUTRAL,
               1.2F,
               (1.0F + (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.2F) * 0.7F
            );
         this.spawnExplosionParticles();
      }
   }

   private SoundEvent getExplosionSound() {
      return switch (this.getElement()) {
         case 0 -> (SoundEvent)SoundRegistry.ACID_ORB_IMPACT.get();
         case 1 -> SoundEvents.GENERIC_EXPLODE.value();
         case 2 -> (SoundEvent)TravelopticsSounds.HYDROSHOT_IMPACT.get();
         default -> SoundEvents.GENERIC_EXPLODE.value();
      };
   }

   private void spawnExplosionParticles() {
      Vec3 impactPos = this.position();
      float radius = this.getExplosionRadius();
      switch (this.getElement()) {
         case 0:
            TravelopticsMessages.sendToPlayersTrackingEntity(this, new AcidicExplosionParticlesPacket(impactPos, radius));
            break;
         case 1:
            PacketDistributor.sendToPlayersTrackingEntity(this, new FieryExplosionParticlesPacket(impactPos, radius));
            break;
         case 2:
            TravelopticsMessages.sendToPlayersTrackingEntity(this, new AquaExplosionParticlesPacket(impactPos, radius));
      }
   }

   public float[] getElementRGB() {
      return switch (this.getElement()) {
         case 1 -> new float[]{1.0F, 0.53F, 0.11F};
         case 2 -> new float[]{0.46F, 0.83F, 0.96F};
         default -> new float[]{0.55F, 1.0F, 0.03F};
      };
   }

   protected void addAdditionalSaveData(CompoundTag pCompound) {
      super.addAdditionalSaveData(pCompound);
      pCompound.putInt("Element", this.getElement());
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
      if (pCompound.contains("Element")) {
         this.setElement(pCompound.getInt("Element"));
      }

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
         Vec3 target = new Vec3(pCompound.getDouble("TargetX"), pCompound.getDouble("TargetY"), pCompound.getDouble("TargetZ"));
         this.setTargetPosition(target);
      }
   }

   private PlayState animationPredicate(AnimationState<CatalyticBoltHomingEntity> event) {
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
