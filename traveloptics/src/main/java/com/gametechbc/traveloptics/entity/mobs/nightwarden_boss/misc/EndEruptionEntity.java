package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.misc;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import io.redspace.ironsspellbooks.entity.spells.AoeEntity;
import java.util.Optional;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EndEruptionEntity extends AoeEntity {
   private static final EntityDataAccessor<Integer> WINDUP = SynchedEntityData.defineId(EndEruptionEntity.class, EntityDataSerializers.INT);
   private boolean triggered = false;
   private boolean eruptionStarted = false;

   public EndEruptionEntity(EntityType<EndEruptionEntity> type, Level level) {
      super(type, level);
   }

   public EndEruptionEntity(Level level) {
      this(TravelopticsEntities.END_ERUPTION.get(), level);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(WINDUP, 60);
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("WindupDuration", this.getWindupDuration());
      tag.putBoolean("Triggered", this.triggered);
      tag.putBoolean("EruptionStarted", this.eruptionStarted);
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("WindupDuration")) {
         this.setWindupDuration(tag.getInt("WindupDuration"));
      }

      if (tag.contains("Triggered")) {
         this.triggered = tag.getBoolean("Triggered");
      }

      if (tag.contains("EruptionStarted")) {
         this.eruptionStarted = tag.getBoolean("EruptionStarted");
      }
   }

   public void setWindupDuration(int ticks) {
      this.entityData.set(WINDUP, ticks);
   }

   public int getWindupDuration() {
      return (Integer)this.entityData.get(WINDUP);
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         this.handleClientParticles();
      }

      if (!this.eruptionStarted && this.tickCount >= this.getWindupDuration() - 5) {
         this.eruptionStarted = true;
      }

      if (!this.triggered && this.tickCount >= this.getWindupDuration()) {
         this.triggerEruption();
         this.playSound((SoundEvent)TravelopticsSounds.END_ERUPTION_AMBIENT.get(), 1.0F, 1.0F);
         this.playSound((SoundEvent)TravelopticsSounds.END_ERUPTION_BLAST.get(), 1.0F, 1.0F);
      } else if (this.triggered && this.tickCount >= this.getWindupDuration() + 20) {
         this.playSound((SoundEvent)TravelopticsSounds.END_ERUPTION_BLAST.get(), 1.0F, 1.0F);
         this.triggerEruption();
         this.discard();
      }
   }

   private void handleClientParticles() {
      double radius = (double)this.getRadius();
      Vec3 center = this.position();
      if (this.tickCount < this.getWindupDuration() - 5) {
         if ((double)this.tickCount < (double)this.getWindupDuration() * 0.3) {
            this.createMagicCircleFormation(center, radius);
         } else if ((double)this.tickCount < (double)this.getWindupDuration() * 0.7) {
            this.createEnergyGathering(center, radius);
         } else {
            this.createIntenseBuildup(center, radius);
         }
      } else if (this.tickCount < this.getWindupDuration()) {
         this.createPreEruptionParticles(center, radius);
      } else if (this.tickCount < this.getWindupDuration() + 20) {
         this.createEruptionParticles(center, radius);
      }
   }

   private void createMagicCircleFormation(Vec3 center, double radius) {
      float progress = (float)this.tickCount / ((float)this.getWindupDuration() * 0.3F);
      int circleCount = 3;

      for (int circle = 0; circle < circleCount; circle++) {
         double circleRadius = radius * (0.4 + (double)circle * 0.3);
         int particlesPerCircle = 20 * (circle + 1);
         double rotationSpeed = 0.08 * (double)(circle + 1);

         for (int i = 0; i < particlesPerCircle; i++) {
            double angleStep = (Math.PI * 2) * (double)i / (double)particlesPerCircle;
            double angle = angleStep + (double)this.tickCount * rotationSpeed;
            double x = center.x + Math.cos(angle) * circleRadius;
            double z = center.z + Math.sin(angle) * circleRadius;
            double waveOffset = Math.sin(angleStep * 3.0 + (double)this.tickCount * 0.15) * 0.08;
            double y = center.y + 0.15 + waveOffset;
            if (this.random.nextFloat() < progress) {
               this.level().addParticle(TravelopticsParticleHelper.VERY_SHORT_LIGHT_PURPLE_GLOWING_ENCHANT, x, y, z, 0.0, 0.015, 0.0);
            }
         }
      }

      if (this.tickCount % 4 == 0) {
         int runeCount = 6;

         for (int ix = 0; ix < runeCount; ix++) {
            double angle = (Math.PI * 2) * (double)ix / (double)runeCount + (double)this.tickCount * 0.03;
            double runeRadius = radius * 0.2;
            double x = center.x + Math.cos(angle) * runeRadius;
            double z = center.z + Math.sin(angle) * runeRadius;
            this.level().addParticle(TravelopticsParticleHelper.VERY_SHORT_LIGHT_PURPLE_GLOWING_ENCHANT, x, center.y + 0.25, z, 0.0, 0.025, 0.0);
         }
      }
   }

   private void createEnergyGathering(Vec3 center, double radius) {
      double gatherProgress = ((double)this.tickCount - (double)this.getWindupDuration() * 0.3) / ((double)this.getWindupDuration() * 0.4);
      int spiralCount = 12;

      for (int i = 0; i < spiralCount; i++) {
         double spiralAngle = (double)this.tickCount * 0.2 + (double)i * Math.PI * 2.0 / (double)spiralCount;
         double spiralRadius = radius * 1.8 * (1.0 - gatherProgress * 0.85);
         double x = center.x + Math.cos(spiralAngle) * spiralRadius;
         double z = center.z + Math.sin(spiralAngle) * spiralRadius;
         double heightOffset = Math.sin(spiralAngle * 2.0 + (double)this.tickCount * 0.12) * 0.6;
         double y = center.y + 0.8 + heightOffset;
         double velX = (center.x - x) * 0.08;
         double velZ = (center.z - z) * 0.08;
         double velY = (center.y - y) * 0.03;
         this.level().addParticle((ParticleOptions)TravelopticsParticles.PURPLE_STAR_INWARD_PARTICLE.get(), x, y, z, velX, velY, velZ);
      }

      if (this.tickCount % 8 == 0) {
         int pulseCount = 10;

         for (int i = 0; i < pulseCount; i++) {
            double angle = (Math.PI * 2) * (double)i / (double)pulseCount + this.random.nextDouble() * 0.3;
            double distance = this.random.nextDouble() * radius * 0.25;
            double x = center.x + Math.cos(angle) * distance;
            double z = center.z + Math.sin(angle) * distance;
            this.level().addParticle(ParticleTypes.END_ROD, x, center.y + 0.2, z, 0.0, 0.08, 0.0);
         }
      }

      if (this.tickCount % 2 == 0) {
         this.createMagicCircleFormation(center, radius);
      }
   }

   private void createIntenseBuildup(Vec3 center, double radius) {
      float intensity = (float)(((double)this.tickCount - (double)this.getWindupDuration() * 0.7) / ((double)this.getWindupDuration() * 0.3));
      int convergenceCount = 15 + (int)(intensity * 10.0F);

      for (int i = 0; i < convergenceCount; i++) {
         double angle = this.random.nextDouble() * 2.0 * Math.PI;
         double pitch = this.random.nextDouble() * Math.PI * 0.5;
         double distance = radius * 2.5 * (1.0 - (double)intensity * 0.8);
         double x = center.x + Math.cos(angle) * Math.sin(pitch) * distance;
         double z = center.z + Math.sin(angle) * Math.sin(pitch) * distance;
         double y = center.y + Math.cos(pitch) * distance * 0.6 + 0.5;
         double velX = (center.x - x) * (0.12 + (double)intensity * 0.05);
         double velZ = (center.z - z) * (0.12 + (double)intensity * 0.05);
         double velY = (center.y + 0.3 - y) * (0.08 + (double)intensity * 0.04);
         this.level().addParticle((ParticleOptions)TravelopticsParticles.PURPLE_STAR_INWARD_PARTICLE.get(), x, y, z, velX, velY, velZ);
      }

      if (this.tickCount % 2 == 0) {
         this.createMagicCircleFormation(center, radius * (1.0 + (double)intensity * 0.3));
      }

      int coreCount = (int)(intensity * 15.0F);

      for (int i = 0; i < coreCount; i++) {
         double coreRadius = radius * 0.4 * (1.0 - (double)intensity * 0.5);
         double angle = this.random.nextDouble() * 2.0 * Math.PI;
         double x = center.x + Math.cos(angle) * coreRadius;
         double z = center.z + Math.sin(angle) * coreRadius;
         double y = center.y + this.random.nextDouble() * 0.6;
         this.level().addParticle(TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT, x, y, z, 0.0, 0.03 + (double)intensity * 0.08, 0.0);
      }

      if (this.tickCount % 3 == 0) {
         int pillarCount = (int)(intensity * 12.0F);

         for (int i = 0; i < pillarCount; i++) {
            double angle = (Math.PI * 2) * (double)i / (double)Math.max(pillarCount, 1) + this.random.nextDouble() * 0.4;
            double distance = this.random.nextDouble() * radius * 0.5;
            double x = center.x + Math.cos(angle) * distance;
            double z = center.z + Math.sin(angle) * distance;
            this.level().addParticle(ParticleTypes.END_ROD, x, center.y + 0.1, z, 0.0, 0.05 + (double)intensity * 0.08, 0.0);
         }
      }
   }

   private void createPreEruptionParticles(Vec3 center, double radius) {
      for (int i = 0; i < 35; i++) {
         double angle = this.random.nextDouble() * 2.0 * Math.PI;
         double distance = this.random.nextDouble() * radius * 0.8;
         double x = center.x + Math.cos(angle) * distance;
         double z = center.z + Math.sin(angle) * distance;
         double y = center.y + 1.5 + this.random.nextDouble() * 2.5;
         this.level().addParticle(TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT, x, y, z, 0.0, -0.25, 0.0);
         if (i % 2 == 0) {
            this.level().addParticle(TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE, x, y, z, 0.0, -0.18, 0.0);
         }
      }

      int rippleCount = 40;

      for (int ix = 0; ix < rippleCount; ix++) {
         double angle = (Math.PI * 2) * (double)ix / (double)rippleCount + this.random.nextDouble() * 0.2;
         double distance = this.random.nextDouble() * radius * 1.3;
         double x = center.x + Math.cos(angle) * distance;
         double z = center.z + Math.sin(angle) * distance;
         this.level().addParticle(TravelopticsParticleHelper.VERY_SHORT_LIGHT_PURPLE_GLOWING_ENCHANT, x, center.y + 0.05, z, 0.0, 0.08, 0.0);
      }

      for (int ix = 0; ix < 12; ix++) {
         double x = center.x + (this.random.nextDouble() - 0.5) * 0.4;
         double z = center.z + (this.random.nextDouble() - 0.5) * 0.4;
         this.level()
            .addParticle(
               ParticleTypes.END_ROD, x, center.y + 0.1, z, (this.random.nextDouble() - 0.5) * 0.1, 0.15, (this.random.nextDouble() - 0.5) * 0.1
            );
      }
   }

   private void createEruptionParticles(Vec3 center, double radius) {
      int eruptionTick = this.tickCount - this.getWindupDuration();
      int beamDensity = 50;

      for (int i = 0; i < beamDensity; i++) {
         double coreRadius = radius * 0.6;
         double angle = this.random.nextDouble() * 2.0 * Math.PI;
         double distance = this.random.nextDouble() * coreRadius;
         double x = center.x + Math.cos(angle) * distance;
         double z = center.z + Math.sin(angle) * distance;
         double velX = (this.random.nextDouble() - 0.5) * 0.08;
         double velZ = (this.random.nextDouble() - 0.5) * 0.08;
         double velY = 1.0 + this.random.nextDouble() * 1.5;
         this.level().addParticle(TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE, x, center.y, z, velX, velY, velZ);
      }

      int burstCount = 10;

      for (int i = 0; i < burstCount; i++) {
         double angle = (Math.PI * 2) * (double)i / (double)burstCount + this.random.nextDouble() * 0.3;
         double pitch = 0.47123889803846897 + this.random.nextDouble() * Math.PI * 0.35;
         double speed = 0.8 + this.random.nextDouble() * 0.7;
         double velX = Math.cos(angle) * Math.sin(pitch) * speed;
         double velY = Math.cos(pitch) * speed * 1.2;
         double velZ = Math.sin(angle) * Math.sin(pitch) * speed;
         this.level()
            .addParticle(
               (ParticleOptions)TravelopticsParticles.PURPLE_STAR_OUTWARD_PARTICLE.get(),
               center.x,
               center.y + 0.5,
               center.z,
               velX,
               velY,
               velZ
            );
      }

      if (eruptionTick < 15) {
         for (int ring = 0; ring < 4; ring++) {
            double ringRadius = radius * (0.25 + (double)ring * 0.25);
            int spikesInRing = 10 + ring * 5;
            if (eruptionTick > ring * 2) {
               for (int i = 0; i < spikesInRing; i++) {
                  double angle = (Math.PI * 2) * (double)i / (double)spikesInRing + this.random.nextDouble() * 0.25;
                  double x = center.x + Math.cos(angle) * ringRadius;
                  double z = center.z + Math.sin(angle) * ringRadius;
                  double velY = 0.9 - (double)ring * 0.15 + this.random.nextDouble() * 0.4;
                  double spread = 0.03 * (double)(ring + 1);
                  double velX = (this.random.nextDouble() - 0.5) * spread;
                  double velZ = (this.random.nextDouble() - 0.5) * spread;
                  this.level().addParticle(TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE, x, center.y, z, velX, velY, velZ);
               }
            }
         }
      }

      int debrisCount = 25;

      for (int i = 0; i < debrisCount; i++) {
         double angle = this.random.nextDouble() * 2.0 * Math.PI;
         double distance = this.random.nextDouble() * radius * 1.5;
         double x = center.x + Math.cos(angle) * distance;
         double z = center.z + Math.sin(angle) * distance;
         double outwardVel = 0.15 + this.random.nextDouble() * 0.1;
         this.level()
            .addParticle(
               TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT,
               x,
               center.y + 0.1,
               z,
               Math.cos(angle) * outwardVel,
               0.25 + this.random.nextDouble() * 0.35,
               Math.sin(angle) * outwardVel
            );
      }

      if (eruptionTick > 5) {
         int wispCount = 15;

         for (int i = 0; i < wispCount; i++) {
            double angle = this.random.nextDouble() * 2.0 * Math.PI;
            double distance = this.random.nextDouble() * radius * 1.2;
            double x = center.x + Math.cos(angle) * distance;
            double z = center.z + Math.sin(angle) * distance;
            double y = center.y + this.random.nextDouble() * 5.0;
            this.level()
               .addParticle(
                  ParticleTypes.END_ROD,
                  x,
                  y,
                  z,
                  (this.random.nextDouble() - 0.5) * 0.04,
                  -0.02 - this.random.nextDouble() * 0.02,
                  (this.random.nextDouble() - 0.5) * 0.04
               );
         }
      }
   }

   private void triggerEruption() {
      this.triggered = true;
      double radius = (double)this.getRadius();
      double maxY = this.getY() + 4.0;
      double minY = this.getY() - 1.0;
      AABB searchBox = new AABB(this.getX() - radius, minY, this.getZ() - radius, this.getX() + radius, maxY, this.getZ() + radius);

      for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, searchBox, entity -> entity.isAlive() && entity != this.getOwner())) {
         double dx = target.getX() - this.getX();
         double dz = target.getZ() - this.getZ();
         double horizontalDistanceSq = dx * dx + dz * dz;
         if (horizontalDistanceSq <= radius * radius) {
            DamageSource damageSource = this.damageSources().indirectMagic(this, this.getOwner());
            target.hurt(damageSource, this.getDamage());
         }
      }

      ScreenShake_Entity.ScreenShake(this.level(), this.position(), (float)(radius + 10.0), 0.05F, 8, 10);
      TravelopticsMessages.sendExplosionBurstToRange(this.level(), this.position(), 24.0, 6.5F, 8, 6619356);
   }

   public void applyEffect(LivingEntity target) {
   }

   public float getParticleCount() {
      return 0.15F;
   }

   public Optional<ParticleOptions> getParticle() {
      return Optional.empty();
   }
}
