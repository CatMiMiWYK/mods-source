package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_ball;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.network.AcidicExplosionParticlesPacket;
import com.gametechbc.traveloptics.network.AquaExplosionParticlesPacket;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import io.redspace.ironsspellbooks.network.particles.FieryExplosionParticlesPacket;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import com.gametechbc.traveloptics.network.compat.PacketDistributor;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class CatalyticBallEntity extends AbstractMagicProjectile implements IZaevorathDiscardable {
   private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(CatalyticBallEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> HP_DAMAGE = SynchedEntityData.defineId(CatalyticBallEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(CatalyticBallEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> SCREENSHAKE = SynchedEntityData.defineId(CatalyticBallEntity.class, EntityDataSerializers.BOOLEAN);

   public CatalyticBallEntity(EntityType<CatalyticBallEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.setNoGravity(true);
   }

   public CatalyticBallEntity(Level pLevel, LivingEntity pShooter) {
      this(TravelopticsEntities.CATALYTIC_BALL.get(), pLevel);
      this.setOwner(pShooter);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ELEMENT, 0);
      builder.define(HP_DAMAGE, 0.0F);
      builder.define(SCALE, 1.0F);
      builder.define(SCREENSHAKE, false);
   }

   protected void addAdditionalSaveData(CompoundTag pCompound) {
      super.addAdditionalSaveData(pCompound);
      pCompound.putInt("Element", this.getElement());
      pCompound.putFloat("HpDamage", this.getHpDamage());
      pCompound.putFloat("Scale", this.getScale());
      pCompound.putBoolean("Screenshake", this.isScreenshake());
   }

   protected void readAdditionalSaveData(CompoundTag pCompound) {
      super.readAdditionalSaveData(pCompound);
      if (pCompound.contains("Element")) {
         this.setElement(pCompound.getInt("Element"));
      }

      if (pCompound.contains("HpDamage")) {
         this.setHpDamage(pCompound.getFloat("HpDamage"));
      }

      if (pCompound.contains("Scale")) {
         this.setScale(pCompound.getFloat("Scale"));
      }

      if (pCompound.contains("Screenshake")) {
         this.setScreenshake(pCompound.getBoolean("Screenshake"));
      }
   }

   public int getElement() {
      return (Integer)this.entityData.get(ELEMENT);
   }

   public void setElement(int element) {
      this.entityData.set(ELEMENT, element);
   }

   public float getHpDamage() {
      return (Float)this.entityData.get(HP_DAMAGE);
   }

   public void setHpDamage(float hpDamage) {
      this.entityData.set(HP_DAMAGE, Math.max(0.0F, hpDamage));
   }

   public float getScale() {
      return (Float)this.entityData.get(SCALE);
   }

   public void setScale(float scale) {
      this.entityData.set(SCALE, Math.max(0.01F, scale));
   }

   private float computeDamageFor(LivingEntity target) {
      return this.damage + target.getMaxHealth() * this.getHpDamage();
   }

   public boolean isScreenshake() {
      return (Boolean)this.entityData.get(SCREENSHAKE);
   }

   public void setScreenshake(boolean screenshake) {
      this.entityData.set(SCREENSHAKE, screenshake);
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
      return switch (this.getElement()) {
         case 0 -> Optional.of(SoundEvents.GENERIC_EXPLODE);
         case 1 -> Optional.of(SoundEvents.GENERIC_EXPLODE);
         case 2 -> Optional.of(SoundEvents.GENERIC_EXPLODE);
         default -> Optional.of(SoundEvents.GENERIC_EXPLODE);
      };
   }

   protected void onHit(HitResult hitResult) {
      if (!this.level().isClientSide) {
         this.impactParticles(this.xOld, this.yOld, this.zOld);
         float explosionRadius = this.getExplosionRadius();
         float explosionRadiusSqr = explosionRadius * explosionRadius;
         List<Entity> entities = this.level().getEntities(this, this.getBoundingBox().inflate((double)explosionRadius));
         Vec3 losPoint = Utils.raycastForBlock(this.level(), this.position(), this.position().add(0.0, 2.0, 0.0), Fluid.NONE).getLocation();

         for (Entity entity : entities) {
            double distanceSqr = entity.distanceToSqr(hitResult.getLocation());
            if (distanceSqr < (double)explosionRadiusSqr
               && this.canHitEntity(entity)
               && Utils.hasLineOfSight(this.level(), losPoint, entity.getBoundingBox().getCenter(), true)) {
               double p = 1.0 - distanceSqr / (double)explosionRadiusSqr;
               if (entity instanceof LivingEntity livingEntity) {
                  float damage = (float)((double)this.computeDamageFor(livingEntity) * p);
                  livingEntity.hurt(TravelopticsDamageTypes.causeZaevorathMagicDamage(this, this.getOwner()), damage);
                  this.applyElementEffects(livingEntity);
               }
            }
         }

         this.spawnExplosionParticles(hitResult);
         this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 4.0F, (1.0F + (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.2F) * 0.7F);
         if (this.isScreenshake()) {
            TOScreenShakeEntity.createScreenShake(this.level(), hitResult.getLocation(), this.getExplosionRadius() * 2.0F, 0.035F, 5, 0, 5, false);
         }

         this.discardHelper(hitResult);
      }
   }

   private void applyElementEffects(LivingEntity target) {
      switch (this.getElement()) {
         case 0:
            target.addEffect(new MobEffectInstance(TravelopticsEffects.LESSER_IRRADIATED, 100, 4));
            break;
         case 1:
            target.addEffect(new MobEffectInstance(MobEffectRegistry.REND, 100, 9));
            break;
         case 2:
            target.addEffect(new MobEffectInstance(TravelopticsEffects.MANA_WITHER, 100, 4));
      }
   }

   private void spawnExplosionParticles(HitResult hitResult) {
      Vec3 impactPos = hitResult.getLocation().subtract(this.getDeltaMovement().scale(0.5));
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
}
