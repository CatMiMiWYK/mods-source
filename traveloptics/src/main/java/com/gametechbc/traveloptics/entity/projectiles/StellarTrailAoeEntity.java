package com.gametechbc.traveloptics.entity.projectiles;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import io.redspace.ironsspellbooks.entity.spells.AoeEntity;
import java.util.Optional;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;

public class StellarTrailAoeEntity extends AoeEntity {
   private DamageSource damageSource;

   public StellarTrailAoeEntity(EntityType<StellarTrailAoeEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public StellarTrailAoeEntity(Level level) {
      this(TravelopticsEntities.STELLAR_TRAIL_AOE.get(), level);
   }

   public EntityDimensions getDimensions(Pose pPose) {
      return EntityDimensions.scalable(this.getRadius() * 2.0F, this.getRadius() * 1.2F);
   }

   public void applyEffect(LivingEntity target) {
      if (this.damageSource == null) {
         this.damageSource = new DamageSource(DamageSources.getHolderFromResource(target, ISSDamageTypes.ENDER_MAGIC), this, this.getOwner());
      }

      DamageSources.ignoreNextKnockback(target);
      target.hurt(this.damageSource, this.getDamage());
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         this.createStellarTrailParticles();
      }
   }

   private void createStellarTrailParticles() {
      float radius = this.getRadius();
      int age = this.tickCount;
      this.createConstellationStars(radius, age);
      this.createStellarDust(radius, age);
      this.createShootingStars(radius, age);
   }

   private void createConstellationStars(float radius, int age) {
      if (age % 5 == 0) {
         for (int i = 0; i < 9; i++) {
            float x = (float)this.getX() + (this.random.nextFloat() - 0.5F) * radius * 2.0F;
            float y = (float)this.getY() + (this.random.nextFloat() - 0.5F) * radius * 2.0F;
            float z = (float)this.getZ() + (this.random.nextFloat() - 0.5F) * radius * 2.0F;
            float twinkle = 0.6F + 0.4F * Mth.sin((float)age * 0.1F + (float)i * 0.8F);
            if (twinkle > 0.8F) {
               ParticleOptions particle = i % 3 == 0
                  ? TravelopticsParticleHelper.LIGHT_GOLD_GLOWING_ENCHANT
                  : TravelopticsParticleHelper.LIGHT_PURPLE_GLOWING_ENCHANT;
               this.level().addParticle(particle, (double)x, (double)y, (double)z, 0.0, 0.0, 0.0);
            }
         }
      }
   }

   private void createStellarDust(float radius, int age) {
      if (age % 3 == 0) {
         for (int i = 0; i < 6; i++) {
            float x = (float)this.getX() + (this.random.nextFloat() - 0.5F) * radius * 1.8F;
            float y = (float)this.getY() + (this.random.nextFloat() - 0.5F) * radius * 1.8F;
            float z = (float)this.getZ() + (this.random.nextFloat() - 0.5F) * radius * 1.8F;
            float driftX = (this.random.nextFloat() - 0.5F) * 0.01F;
            float driftY = this.random.nextFloat() * 0.008F;
            float driftZ = (this.random.nextFloat() - 0.5F) * 0.01F;
            ParticleOptions particle = this.random.nextBoolean()
               ? TravelopticsParticleHelper.LIGHT_PURPLE_GLOWING_ENCHANT
               : TravelopticsParticleHelper.LIGHT_GOLD_GLOWING_ENCHANT;
            this.level().addParticle(particle, (double)x, (double)y, (double)z, (double)driftX, (double)driftY, (double)driftZ);
         }
      }
   }

   private void createShootingStars(float radius, int age) {
      if (age % 20 == 0) {
         for (int streak = 0; streak < 2; streak++) {
            float startX = (float)(this.getX() + (double)((this.random.nextFloat() - 0.5F) * radius * 2.0F));
            float startY = (float)this.getY() + (this.random.nextFloat() - 0.5F) * radius * 2.0F;
            float startZ = (float)this.getZ() + (this.random.nextFloat() - 0.5F) * radius * 2.0F;
            float dirX = (this.random.nextFloat() - 0.5F) * 0.4F;
            float dirY = (this.random.nextFloat() - 0.5F) * 0.2F;
            float dirZ = (this.random.nextFloat() - 0.5F) * 0.4F;

            for (int i = 0; i < 4; i++) {
               float trailX = startX + dirX * (float)i * 0.5F;
               float trailY = startY + dirY * (float)i * 0.5F;
               float trailZ = startZ + dirZ * (float)i * 0.5F;
               ParticleOptions particle = streak == 0
                  ? TravelopticsParticleHelper.LIGHT_GOLD_GLOWING_ENCHANT
                  : TravelopticsParticleHelper.LIGHT_PURPLE_GLOWING_ENCHANT;
               this.level().addParticle(particle, (double)trailX, (double)trailY, (double)trailZ, (double)dirX, (double)dirY, (double)dirZ);
            }
         }
      }
   }

   public float getParticleCount() {
      return 1.2F * this.getRadius();
   }

   protected float particleYOffset() {
      return 0.25F;
   }

   protected float getParticleSpeedModifier() {
      return 1.4F;
   }

   public Optional<ParticleOptions> getParticle() {
      return Optional.empty();
   }
}
