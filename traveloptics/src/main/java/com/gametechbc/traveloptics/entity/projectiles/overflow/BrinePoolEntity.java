package com.gametechbc.traveloptics.entity.projectiles.overflow;

import com.gametechbc.traveloptics.api.entity.SyncedAoeEntity;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.client.particle.Options.CircleLightningParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class BrinePoolEntity extends SyncedAoeEntity implements AntiMagicSusceptible {
   private static final EntityDataAccessor<Float> DATA_FOG_HEIGHT = SynchedEntityData.defineId(BrinePoolEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DATA_STAGE = SynchedEntityData.defineId(BrinePoolEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_ELECTRIFIED = SynchedEntityData.defineId(BrinePoolEntity.class, EntityDataSerializers.BOOLEAN);
   private DamageSource damageSource;
   private static final int STAGE_WINDUP = 0;
   private static final int STAGE_ACTIVE = 1;
   private static final int STAGE_GROWING = 2;
   private static final int WINDUP_DURATION = 100;
   private static final int ACTIVE_DURATION = 80;
   private static final int GROWTH_START = 180;
   private static final float FOG_HEIGHT_INCREMENT = 0.5F;
   private static final float MAX_FOG_HEIGHT = 1.5F;
   private float currentFogHeight = 0.5F;
   private List<Vec3> eruptionPoints = new ArrayList<>();
   private static final String BRINE_COLOR = "#3d5a6b";
   private int minWetAmplifier = 0;
   private int maxWetAmplifier = 3;
   private int frozenWetAmplifier = -1;
   private UUID ownerUUID;
   private boolean shockwaveComplete = false;

   public BrinePoolEntity(EntityType<BrinePoolEntity> entityType, Level level) {
      super((EntityType<SyncedAoeEntity>)(EntityType<?>)entityType, level);
      this.setCircular();
      this.noPhysics = true;
      this.blocksBuilding = false;
      this.reapplicationDelay = 30;
   }

   public BrinePoolEntity(Level level) {
      this(TravelopticsEntities.BRINE_POOL_ENTITY.get(), level);
      this.reapplicationDelay = 30;
   }

   @Override
   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_FOG_HEIGHT, 0.5F);
      builder.define(DATA_STAGE, 0);
      builder.define(DATA_ELECTRIFIED, false);
   }

   public void onAddedToLevel() {
      super.onAddedToLevel();
      if (!this.level().isClientSide) {
         this.initializeEruptionPoints();
         if (this.getOwner() != null) {
            this.ownerUUID = this.getOwner().getUUID();
         }
      }
   }

   private void initializeEruptionPoints() {
      float radius = this.getRadius();
      int pointCount = Math.max(1, (int)(radius / 2.0F));

      for (int i = 0; i < pointCount; i++) {
         float distance = radius * (0.2F + this.random.nextFloat() * 0.8F);
         float angle = this.random.nextFloat() * 6.283185F;
         double offsetX = (double)(distance * Mth.cos(angle));
         double offsetZ = (double)(distance * Mth.sin(angle));
         Vec3 point = new Vec3(this.getX() + offsetX, this.getY(), this.getZ() + offsetZ);
         this.eruptionPoints.add(point);
      }
   }

   public void setFogHeight(float fogHeight) {
      if (!this.level().isClientSide) {
         this.getEntityData().set(DATA_FOG_HEIGHT, Mth.clamp(fogHeight, 0.5F, 1.5F));
      }
   }

   public float getFogHeight() {
      return (Float)this.getEntityData().get(DATA_FOG_HEIGHT);
   }

   private void setStage(int stage) {
      if (!this.level().isClientSide) {
         this.getEntityData().set(DATA_STAGE, stage);
      }
   }

   public int getStage() {
      return (Integer)this.getEntityData().get(DATA_STAGE);
   }

   public void setElectrified(boolean electrified) {
      if (!this.level().isClientSide) {
         if (electrified && !this.isElectrified()) {
            this.frozenWetAmplifier = this.calculateWetAmplifier();
         }

         this.getEntityData().set(DATA_ELECTRIFIED, electrified);
      }
   }

   public boolean isElectrified() {
      return (Boolean)this.getEntityData().get(DATA_ELECTRIFIED);
   }

   public UUID getOwnerUUID() {
      return this.ownerUUID;
   }

   public int getMinWetAmplifier() {
      return this.minWetAmplifier;
   }

   public void setMinWetAmplifier(int minWetAmplifier) {
      this.minWetAmplifier = minWetAmplifier;
   }

   public int getMaxWetAmplifier() {
      return this.maxWetAmplifier;
   }

   public void setMaxWetAmplifier(int maxWetAmplifier) {
      this.maxWetAmplifier = maxWetAmplifier;
   }

   private int calculateWetAmplifier() {
      if (this.frozenWetAmplifier >= 0) {
         return this.frozenWetAmplifier;
      } else {
         int duration = this.getDuration();
         if (duration <= 0) {
            return this.minWetAmplifier;
         } else {
            float progress = (float)this.tickCount / (float)duration;
            progress = Mth.clamp(progress, 0.0F, 1.0F);
            return this.minWetAmplifier + Math.round((float)(this.maxWetAmplifier - this.minWetAmplifier) * progress);
         }
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         if (this.tickCount == 100) {
            this.setStage(1);
         } else if (this.tickCount == 180) {
            this.setStage(2);
         }

         if (this.getStage() == 2 && !this.isElectrified()) {
            int growthTicks = this.tickCount - 180;
            if (growthTicks % 40 == 0 && this.currentFogHeight < 1.5F) {
               this.currentFogHeight = Math.min(this.currentFogHeight + 0.5F, 1.5F);
               this.setFogHeight(this.currentFogHeight);
            }
         }

         if (!this.shockwaveComplete && this.tickCount == 1) {
            this.spawnInwardShockwave();
            this.shockwaveComplete = true;
         }
      } else {
         int stage = this.getStage();
         if (!this.isElectrified()) {
            this.spawnEruptionEffects();
         }

         if (stage != 0) {
            this.spawnFloodFogParticles();
         }

         if (this.isElectrified()) {
            if (this.tickCount % 2 == 0) {
               this.spawnLightningEffects();
            }

            this.spawnElectricSparks();
         }
      }
   }

   private void spawnInwardShockwave() {
      float radius = this.getRadius();
      Vec3 center = this.position();
      int ringCount = Math.max(5, (int)(radius / 1.5F));

      for (int ring = 0; ring < ringCount; ring++) {
         float ringRadius = radius - (float)ring * (radius / (float)ringCount);
         if (!(ringRadius < 0.5F)) {
            this.spawnShockwaveRing(center, ringRadius);
         }
      }
   }

   private void spawnShockwaveRing(Vec3 center, float ringRadius) {
      float circumference = ringRadius * 2.0F * (float) Math.PI;
      int blockCount = Mth.clamp((int)(circumference / 1.5F), 6, 40);
      float anglePerBlock = (float) (Math.PI * 2) / (float)blockCount;

      for (int i = 0; i < blockCount; i++) {
         Vec3 offset = new Vec3(
            (double)(ringRadius * Mth.cos(anglePerBlock * (float)i)), 0.0, (double)(ringRadius * Mth.sin(anglePerBlock * (float)i))
         );
         BlockPos blockPos = BlockPos.containing(Utils.moveToRelativeGroundLevel(this.level(), center.add(offset), 3)).below();
         if (this.level().getBlockState(blockPos).isFaceSturdy(this.level(), blockPos, Direction.UP)) {
            float velocity = 0.12F + this.random.nextFloat() * 0.08F;
            Utils.createTremorBlock(this.level(), blockPos, velocity);
         }
      }
   }

   @Override
   protected Vec3 getInflation() {
      return new Vec3(0.0, 1.5, 0.0);
   }

   @Override
   protected boolean canHitTargetForGroundContext(LivingEntity target) {
      if (this.getStage() == 0) {
         return false;
      } else {
         double targetHeightDiff = target.getY() - this.getY();
         return targetHeightDiff >= 0.0 && targetHeightDiff <= 1.5;
      }
   }

   @Override
   public void applyEffect(LivingEntity target) {
      if (this.getStage() != 0) {
         int wetAmplifier = this.calculateWetAmplifier();
         target.addEffect(new MobEffectInstance(TravelopticsEffects.WET, 100, wetAmplifier, false, false, true));
         if (this.isElectrified()) {
            if (this.damageSource == null) {
               this.damageSource = new DamageSource(DamageSources.getHolderFromResource(target, ISSDamageTypes.LIGHTNING_MAGIC), this, this.getOwner());
            }

            DamageSources.ignoreNextKnockback(target);
            target.hurt(this.damageSource, this.getDamage());
         }
      }
   }

   private void spawnEruptionEffects() {
      if (this.eruptionPoints.isEmpty()) {
         this.initializeEruptionPointsClient();
      }

      boolean isGrowing = this.getStage() == 2;
      float durationProgress = (float)this.tickCount / (float)this.getDuration();
      float intensityMultiplier = isGrowing ? 1.0F + durationProgress * 1.5F : 1.0F;

      for (Vec3 point : this.eruptionPoints) {
         float spawnChance = isGrowing ? 0.85F : 0.75F;
         if (this.random.nextFloat() < spawnChance) {
            this.spawnGroundEruption(point, intensityMultiplier, isGrowing);
         }
      }
   }

   private void initializeEruptionPointsClient() {
      float radius = this.getRadius();
      int pointCount = Math.max(1, (int)(radius / 2.0F));

      for (int i = 0; i < pointCount; i++) {
         float distance = radius * (0.2F + this.random.nextFloat() * 0.8F);
         float angle = this.random.nextFloat() * 6.283185F;
         double offsetX = (double)(distance * Mth.cos(angle));
         double offsetZ = (double)(distance * Mth.sin(angle));
         Vec3 point = new Vec3(this.getX() + offsetX, this.getY(), this.getZ() + offsetZ);
         this.eruptionPoints.add(point);
      }
   }

   private void spawnGroundEruption(Vec3 point, float intensityMultiplier, boolean isGrowing) {
      if (!isGrowing) {
         int trailCount = Math.round((1.5F + (float)this.random.nextInt(2)) * intensityMultiplier);

         for (int i = 0; i < trailCount; i++) {
            float angle = this.random.nextFloat() * 6.283185F;
            float velocity = (0.9F + this.random.nextFloat() * 0.7F) * intensityMultiplier;
            double extraX = point.x + (double)velocity * 0.3 * (double)Mth.cos(angle);
            double extraY = point.y + (double)((1.2F + this.random.nextFloat() * 1.4F) * intensityMultiplier);
            double extraZ = point.z + (double)velocity * 0.3 * (double)Mth.sin(angle);
            float red = (float)TOGeneralUtils.hexToRed("#3d5a6b") / 255.0F;
            float green = (float)TOGeneralUtils.hexToGreen("#3d5a6b") / 255.0F;
            float blue = (float)TOGeneralUtils.hexToBlue("#3d5a6b") / 255.0F;
            this.level()
               .addParticle(
                  new NotSpinTrailParticleOptions(red, green, blue, 0.05F, 0.75F, 0.5F, 0.0, 45 + this.random.nextInt(25)),
                  point.x,
                  point.y + 0.1,
                  point.z,
                  extraX,
                  extraY,
                  extraZ
               );
         }
      }

      if (this.random.nextFloat() < (isGrowing ? 0.4F : 0.35F)) {
         int bubbleCount = Math.round((isGrowing ? 2.0F : 1.2F) + (float)this.random.nextInt(isGrowing ? 3 : 2)) * (int)intensityMultiplier;

         for (int i = 0; i < bubbleCount; i++) {
            double particleX = point.x + (this.random.nextDouble() - 0.5) * 0.6;
            double particleY = point.y + 0.1 + this.random.nextDouble() * 0.3;
            double particleZ = point.z + (this.random.nextDouble() - 0.5) * 0.6;
            double motionX = (this.random.nextDouble() - 0.5) * 0.2;
            double motionY = (0.2 + this.random.nextDouble() * 0.35) * (double)intensityMultiplier;
            double motionZ = (this.random.nextDouble() - 0.5) * 0.2;
            this.level().addParticle(TravelopticsParticleHelper.OVERFLOW_OCEAN_WATER_BUBBLE, particleX, particleY, particleZ, motionX, motionY, motionZ);
         }
      }

      if (!isGrowing && this.random.nextFloat() < 0.28F) {
         int sparkCount = Math.round((0.8F + (float)this.random.nextInt(2)) * intensityMultiplier);

         for (int i = 0; i < sparkCount; i++) {
            double particleX = point.x + (this.random.nextDouble() - 0.5) * 0.4;
            double particleY = point.y + 0.2 + this.random.nextDouble() * 0.35;
            double particleZ = point.z + (this.random.nextDouble() - 0.5) * 0.4;
            double motionX = (this.random.nextDouble() - 0.5) * 0.25;
            double motionY = (0.25 + this.random.nextDouble() * 0.35) * (double)intensityMultiplier;
            double motionZ = (this.random.nextDouble() - 0.5) * 0.25;
            this.level().addParticle(TravelopticsParticleHelper.OVERFLOW_OCEAN_WATER_SPARKS, particleX, particleY, particleZ, motionX, motionY, motionZ);
         }
      }

      if (this.random.nextFloat() < (isGrowing ? 0.32F : 0.24F)) {
         int foamCount = Math.round((isGrowing ? 1.5F : 1.2F) + (float)this.random.nextInt(isGrowing ? 2 : 2)) * (int)intensityMultiplier;

         for (int i = 0; i < foamCount; i++) {
            double particleX = point.x + (this.random.nextDouble() - 0.5) * 0.7;
            double particleY = point.y + 0.15 + this.random.nextDouble() * 0.35;
            double particleZ = point.z + (this.random.nextDouble() - 0.5) * 0.7;
            int rand = this.random.nextInt(30) - 15;
            int r = Math.max(0, Math.min(255, TOGeneralUtils.hexToRed("#3d5a6b") + rand));
            int g = Math.max(0, Math.min(255, TOGeneralUtils.hexToGreen("#3d5a6b") + rand));
            int b = Math.max(0, Math.min(255, TOGeneralUtils.hexToBlue("#3d5a6b") + rand));
            double motionX = (this.random.nextDouble() - 0.5) * 0.4;
            double motionY = (0.12 + this.random.nextDouble() * 0.25) * (double)intensityMultiplier;
            double motionZ = (this.random.nextDouble() - 0.5) * 0.4;
            this.level().addParticle(new CustomPoofParticleOptions(r, g, b, 0.3F), particleX, particleY, particleZ, motionX, motionY, motionZ);
         }
      }
   }

   private void spawnLightningEffects() {
      float radius = this.getRadius();
      Vec3 center = new Vec3(this.getX(), this.getY(), this.getZ());
      int lightningCount = 3 + this.random.nextInt(3);

      for (int i = 0; i < lightningCount; i++) {
         double angle = this.random.nextDouble() * Math.PI * 2.0;
         double distance = this.random.nextDouble() * (double)radius;
         double startX = center.x + distance * Math.cos(angle);
         double startY = center.y + this.random.nextDouble() * 1.5;
         double startZ = center.z + distance * Math.sin(angle);
         double targetX;
         double targetY;
         double targetZ;
         if (this.random.nextFloat() < 0.5F) {
            targetX = center.x + (this.random.nextDouble() - 0.5) * (double)radius * 0.4;
            targetY = center.y + 1.5 * (0.3 + this.random.nextDouble() * 0.4);
            targetZ = center.z + (this.random.nextDouble() - 0.5) * (double)radius * 0.4;
         } else {
            double targetAngle = this.random.nextDouble() * Math.PI * 2.0;
            double targetDistance = this.random.nextDouble() * (double)radius * 0.8;
            targetX = center.x + targetDistance * Math.cos(targetAngle);
            targetY = center.y + this.random.nextDouble() * 1.5;
            targetZ = center.z + targetDistance * Math.sin(targetAngle);
         }

         this.level().addParticle(new CircleLightningParticleOptions(0.1F, 99, 194, 224), startX, startY, startZ, targetX, targetY, targetZ);
      }
   }

   private void spawnElectricSparks() {
      float radius = this.getRadius();
      int sparkCount = Math.max(2, (int)(radius * 1.5F));

      for (int i = 0; i < sparkCount; i++) {
         float distance = radius * (1.0F - this.random.nextFloat() * this.random.nextFloat());
         float theta = this.random.nextFloat() * 6.283185F;
         double particleX = this.getX() + (double)(distance * Mth.cos(theta));
         double particleY = this.getY() + this.random.nextDouble() * 1.5;
         double particleZ = this.getZ() + (double)(distance * Mth.sin(theta));
         double motionX = (this.random.nextDouble() - 0.5) * 0.02;
         double motionY = this.random.nextDouble() * 0.05;
         double motionZ = (this.random.nextDouble() - 0.5) * 0.02;
         this.level().addParticle(ParticleHelper.ELECTRICITY, particleX, particleY, particleZ, motionX, motionY, motionZ);
      }
   }

   private void spawnFloodFogParticles() {
      float radius = this.getRadius();
      int particleCount = Math.max(1, (int)(radius / 4.5F));
      float fogHeight = this.getFogHeight();
      float effectiveFogHeight = fogHeight >= 1.5F ? fogHeight * 0.75F : fogHeight;

      for (int i = 0; i < particleCount; i++) {
         float distance = radius * (1.0F - this.random.nextFloat() * this.random.nextFloat());
         float theta = this.random.nextFloat() * 6.283185F;
         double offsetX = (double)(distance * Mth.cos(theta));
         double offsetZ = (double)(distance * Mth.sin(theta));
         double offsetY = this.random.nextDouble() * (double)effectiveFogHeight;
         this.level()
            .addParticle(
               TravelopticsParticleHelper.OVERFLOW_BRINE_FOG, this.getX() + offsetX, this.getY() + offsetY, this.getZ() + offsetZ, 0.0, 0.0, 0.0
            );
      }
   }

   public void onAntiMagic(MagicData playerMagicData) {
      this.discard();
   }

   @Override
   public float getParticleCount() {
      return 0.0F;
   }

   @Override
   public Optional<ParticleOptions> getParticle() {
      return Optional.empty();
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("CurrentFogHeight", this.currentFogHeight);
      compound.putFloat("FogHeight", this.getFogHeight());
      compound.putInt("Stage", this.getStage());
      compound.putInt("MinWetAmplifier", this.minWetAmplifier);
      compound.putInt("MaxWetAmplifier", this.maxWetAmplifier);
      compound.putBoolean("Electrified", this.isElectrified());
      compound.putBoolean("ShockwaveComplete", this.shockwaveComplete);
      compound.putInt("FrozenWetAmplifier", this.frozenWetAmplifier);
      if (this.ownerUUID != null) {
         compound.putUUID("OwnerUUID", this.ownerUUID);
      }
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("CurrentFogHeight")) {
         this.currentFogHeight = compound.getFloat("CurrentFogHeight");
      }

      if (compound.contains("FogHeight")) {
         this.setFogHeight(compound.getFloat("FogHeight"));
      }

      if (compound.contains("Stage")) {
         this.setStage(compound.getInt("Stage"));
      }

      if (compound.contains("MinWetAmplifier")) {
         this.minWetAmplifier = compound.getInt("MinWetAmplifier");
      }

      if (compound.contains("MaxWetAmplifier")) {
         this.maxWetAmplifier = compound.getInt("MaxWetAmplifier");
      }

      if (compound.contains("Electrified")) {
         this.setElectrified(compound.getBoolean("Electrified"));
      }

      if (compound.contains("ShockwaveComplete")) {
         this.shockwaveComplete = compound.getBoolean("ShockwaveComplete");
      }

      if (compound.contains("FrozenWetAmplifier")) {
         this.frozenWetAmplifier = compound.getInt("FrozenWetAmplifier");
      }

      if (compound.hasUUID("OwnerUUID")) {
         this.ownerUUID = compound.getUUID("OwnerUUID");
      }
   }
}
