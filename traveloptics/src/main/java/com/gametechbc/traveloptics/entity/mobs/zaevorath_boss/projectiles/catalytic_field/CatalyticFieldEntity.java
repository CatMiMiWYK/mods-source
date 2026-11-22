package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_field;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions;
import io.redspace.ironsspellbooks.entity.spells.AoeEntity;
import io.redspace.ironsspellbooks.entity.spells.target_area.TargetedAreaEntity;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class CatalyticFieldEntity extends AoeEntity implements IZaevorathDiscardable {
   private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(CatalyticFieldEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> HPDAMAGE = SynchedEntityData.defineId(CatalyticFieldEntity.class, EntityDataSerializers.FLOAT);
   private static final int WINDUP_DURATION = 20;
   private boolean visualSpawned = false;
   private boolean windupEffectSpawned = false;
   private boolean hasDealtDamage = false;

   public CatalyticFieldEntity(EntityType<CatalyticFieldEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public CatalyticFieldEntity(Level level) {
      this(TravelopticsEntities.CATALYTIC_FIELD_AOE.get(), level);
      this.setCircular();
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ELEMENT, 0);
      builder.define(HPDAMAGE, 0.0F);
   }

   protected void addAdditionalSaveData(CompoundTag pCompound) {
      super.addAdditionalSaveData(pCompound);
      pCompound.putInt("Element", this.getElement());
      pCompound.putBoolean("VisualSpawned", this.visualSpawned);
      pCompound.putBoolean("HasDealtDamage", this.hasDealtDamage);
      pCompound.putBoolean("WindupEffectSpawned", this.windupEffectSpawned);
   }

   protected void readAdditionalSaveData(CompoundTag pCompound) {
      super.readAdditionalSaveData(pCompound);
      if (pCompound.contains("Element")) {
         this.setElement(pCompound.getInt("Element"));
      }

      if (pCompound.contains("VisualSpawned")) {
         this.visualSpawned = pCompound.getBoolean("VisualSpawned");
      }

      if (pCompound.contains("HasDealtDamage")) {
         this.hasDealtDamage = pCompound.getBoolean("HasDealtDamage");
      }

      if (pCompound.contains("WindupEffectSpawned")) {
         this.windupEffectSpawned = pCompound.getBoolean("WindupEffectSpawned");
      }
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.tickCount == 1 && !this.visualSpawned) {
         this.spawnVisualTargetArea();
         this.visualSpawned = true;
      }

      if (!this.level().isClientSide && this.tickCount == 1 && !this.windupEffectSpawned) {
         this.spawnWindupEffect();
         this.windupEffectSpawned = true;
      }

      if (this.level().isClientSide && this.tickCount < 20) {
         this.spawnWindupParticles();
      }

      if (this.tickCount == 20 && !this.hasDealtDamage && !this.level().isClientSide) {
         this.dealDamageToEntitiesInRadius();
         this.spawnFlyingBlocks();
         this.hasDealtDamage = true;
         this.spawnBlastParticles();
         TravelopticsMessages.sendExplosionBurstToRange(
            this.level(),
            this.position(),
            32.0,
            this.getRadius() * 1.35F,
            10,
            this.getElementHexColor(),
            true,
            this.getRadius() * 2.0F,
            this.getElementHexColor()
         );
         this.discard();
      }
   }

   private void dealDamageToEntitiesInRadius() {
      List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.0, 2.0, 0.0));
      float radiusSqr = this.getRadius() * this.getRadius();
      DamageSource damageSource = TravelopticsDamageTypes.causeZaevorathMagicDamage(this, this.getOwner());

      for (LivingEntity target : targets) {
         if (this.canHitEntity(target) && target.distanceToSqr(this) < (double)radiusSqr) {
            target.hurt(damageSource, this.getDamage() + target.getMaxHealth() * this.getHpDamage());
            this.applyElementEffects(target);
         }
      }
      SoundEvent blastSound = switch (this.getElement()) {
         case 0 -> (SoundEvent)TravelopticsSounds.ZAEVORATH_CATALYTIC_BLAST_NATURE.get();
         case 1 -> (SoundEvent)TravelopticsSounds.ZAEVORATH_CATALYTIC_BLAST_FIRE.get();
         case 2 -> (SoundEvent)TravelopticsSounds.ZAEVORATH_CATALYTIC_BLAST_AQUA.get();
         default -> (SoundEvent)TravelopticsSounds.ZAEVORATH_CATALYTIC_BLAST_FIRE.get();
      };
      this.playSound(blastSound, 3.0F, 1.2F);
      TOScreenShakeEntity.createScreenShake(this.level(), this.position(), this.getRadius() * 2.0F, 0.045F, 8, 0, 4, false);
   }

   private void applyElementEffects(LivingEntity target) {
      switch (this.getElement()) {
         case 0:
            target.addEffect(new MobEffectInstance(TravelopticsEffects.LESSER_IRRADIATED, 1200, 2, false, true, true));
            break;
         case 1:
            target.igniteForSeconds(6);
            target.addEffect(new MobEffectInstance(MobEffectRegistry.REND, 600, 9, false, true, true));
            break;
         case 2:
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 1, false, true, true));
            target.addEffect(new MobEffectInstance(TravelopticsEffects.MANA_WITHER, 600, 4, false, true, true));
      }
   }

   private void spawnFlyingBlocks() {
      List<BlockState> nearbyBlocks = new ArrayList<>();
      BlockPos centerPos = this.blockPosition().below();
      int searchRadius = (int)Math.ceil((double)this.getRadius());

      for (int x = -searchRadius; x <= searchRadius; x++) {
         for (int z = -searchRadius; z <= searchRadius; z++) {
            for (int y = -1; y <= 1; y++) {
               BlockPos checkPos = centerPos.offset(x, y, z);
               BlockState blockState = this.level().getBlockState(checkPos);
               if (!blockState.isAir() && !blockState.liquid()) {
                  nearbyBlocks.add(blockState);
               }
            }
         }
      }

      if (!nearbyBlocks.isEmpty()) {
         int baseBlockCount = (int)(this.getRadius() * 2.0F);
         int blockCount = baseBlockCount + this.random.nextInt(baseBlockCount / 2 + 1);
         Vec3 centerPos3 = this.position();

         for (int i = 0; i < blockCount; i++) {
            BlockState randomBlock = nearbyBlocks.get(this.random.nextInt(nearbyBlocks.size()));
            TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity(
               (EntityType<?>)TravelopticsEntities.FLYING_BLOCK.get(), this.level(), 30 + this.random.nextInt(20), randomBlock, true, 3, 0
            );
            double angle = this.random.nextDouble() * 2.0 * Math.PI;
            double roll = this.random.nextDouble();
            double distance;
            if (roll < 0.25) {
               distance = (double)this.getRadius() * this.random.nextDouble() * 0.4;
            } else if (roll < 0.6) {
               distance = (double)this.getRadius() * (0.4 + this.random.nextDouble() * 0.3);
            } else {
               distance = (double)this.getRadius() * (0.7 + this.random.nextDouble() * 0.3);
            }

            double spawnX = centerPos3.x + Math.cos(angle) * distance;
            double spawnZ = centerPos3.z + Math.sin(angle) * distance;
            flyingBlock.setPos(spawnX, centerPos3.y + 0.1, spawnZ);
            double velocityMultiplier = 0.5 + distance / (double)this.getRadius() * 0.5;
            double vx = Math.cos(angle) * (0.3 + this.random.nextDouble() * 0.4) * velocityMultiplier;
            double vz = Math.sin(angle) * (0.3 + this.random.nextDouble() * 0.4) * velocityMultiplier;
            double vy = 0.4 + this.random.nextDouble() * 0.5;
            vx += (this.random.nextDouble() - 0.5) * 0.3;
            vz += (this.random.nextDouble() - 0.5) * 0.3;
            vy += (this.random.nextDouble() - 0.5) * 0.2;
            flyingBlock.setDeltaMovement(vx, vy, vz);
            this.level().addFreshEntity(flyingBlock);
         }
      }
   }

   private void spawnVisualTargetArea() {
      int elementColor = this.getElementHexColor();
      TargetedAreaEntity visualEntity = TargetedAreaEntity.createTargetAreaEntity(this.level(), this.position(), this.getRadius(), elementColor);
      visualEntity.setDuration(40);
      visualEntity.setOwner(this);
      visualEntity.setShouldFade(true);
      this.level().addFreshEntity(visualEntity);
   }

   private void spawnWindupEffect() {
      switch (this.getElement()) {
         case 0:
            TravelopticsMessages.sendChromaticAberrationToRange(this, this.position(), this.getRadius() * 1.2F, 0.8F, 10, 20, 10, false);
            break;
         case 1:
            TravelopticsMessages.sendHeatHazeToRange(this, this.position(), this.getRadius() * 1.2F, 0.8F, 10, 20, 10, false);
            break;
         case 2:
            TravelopticsMessages.sendWaterDistortionToRange(this, this.position(), this.getRadius() * 1.2F, 0.8F, 10, 20, 10, false);
      }
   }

   private int getElementHexColor() {
      float[] rgb = this.getElementRGB();
      int r = (int)(rgb[0] * 255.0F);
      int g = (int)(rgb[1] * 255.0F);
      int b = (int)(rgb[2] * 255.0F);
      return r << 16 | g << 8 | b;
   }

   float[] getElementRGB() {
      return switch (this.getElement()) {
         case 1 -> new float[]{1.0F, 0.53F, 0.11F};
         case 2 -> new float[]{0.46F, 0.83F, 0.96F};
         default -> new float[]{0.55F, 1.0F, 0.03F};
      };
   }

   public int getElement() {
      return (Integer)this.entityData.get(ELEMENT);
   }

   public void setElement(int element) {
      this.entityData.set(ELEMENT, element);
   }

   public float getHpDamage() {
      return (Float)this.entityData.get(HPDAMAGE);
   }

   public void setHpDamage(float damage) {
      this.entityData.set(HPDAMAGE, damage);
   }

   private void spawnWindupParticles() {
      if (this.level().isClientSide) {
         float radius = this.getRadius();
         float[] rgb = this.getElementRGB();
         int natureBubbleCount = Math.max(1, Math.round(radius * 0.4F));
         int natureFoamCount = Math.max(1, Math.round(radius * 0.3F));
         int fireEmberCount = Math.max(1, Math.round(radius * 0.4F));
         int aquaBubbleCount = Math.max(1, Math.round(radius * 0.4F));
         int aquaFoamCount = Math.max(1, Math.round(radius * 0.3F));
         switch (this.getElement()) {
            case 0:
               for (int i = 0; i < natureBubbleCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)radius;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.1 + this.random.nextDouble() * 0.2;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionY = 0.1 + this.random.nextDouble() * 0.15;
                  this.level()
                     .addParticle((ParticleOptions)TravelopticsParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), particleX, particleY, particleZ, 0.0, motionY, 0.0);
               }

               for (int i = 0; i < natureFoamCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)radius;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.1;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  int rand = this.random.nextInt(20) - 10;
                  int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0F) + rand));
                  int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0F) + rand));
                  int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0F) + rand));
                  this.level().addParticle(new CustomPoofParticleOptions(r, g, b, 0.08F), particleX, particleY, particleZ, 0.0, -0.01, 0.0);
               }
               break;
            case 1:
               for (int i = 0; i < fireEmberCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)radius;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.05;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionY = 0.08 + this.random.nextDouble() * 0.12;
                  this.level().addParticle(ParticleHelper.EMBERS, particleX, particleY, particleZ, 0.0, motionY, 0.0);
               }
               break;
            case 2:
               for (int i = 0; i < aquaBubbleCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)radius;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.1 + this.random.nextDouble() * 0.2;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionY = 0.1 + this.random.nextDouble() * 0.15;
                  this.level()
                     .addParticle((ParticleOptions)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), particleX, particleY, particleZ, 0.0, motionY, 0.0);
               }

               for (int i = 0; i < aquaFoamCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)radius;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.1;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  int rand = this.random.nextInt(20) - 10;
                  int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0F) + rand));
                  int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0F) + rand));
                  int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0F) + rand));
                  this.level().addParticle(new CustomPoofParticleOptions(r, g, b, 0.08F), particleX, particleY, particleZ, 0.0, -0.01, 0.0);
               }
         }
      }
   }

   private void spawnBlastParticles() {
      if (this.level() instanceof ServerLevel serverLevel) {
         float var34 = this.getRadius();
         float[] rgb = this.getElementRGB();
         int natureSplashCount = 8 + (int)(var34 * 1.5F);
         int bubbleCount = Math.round(var34 * 3.0F);
         int foamCount = Math.round(var34 * 2.5F);
         int poisonCount = Math.round(var34 * 2.2F);
         int lavaCount = Math.round(var34 * 2.5F);
         int smokeCount = Math.round(var34 * 4.0F);
         int burstCount = Math.round(var34 * 1.5F);
         int aquaSplashCount = 8 + (int)(var34 * 1.5F);
         int fogCount = Math.round(var34 * 2.2F);
         switch (this.getElement()) {
            case 0:
               for (int i = 0; i < natureSplashCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double spawnDistance = (double)var34 * (0.5 + this.random.nextDouble() * 0.5);
                  double spawnX = this.getX() + Math.cos(angle) * spawnDistance;
                  double spawnY = this.getY() + 0.1;
                  double spawnZ = this.getZ() + Math.sin(angle) * spawnDistance;
                  float velocity = 1.2F + this.random.nextFloat() * 1.0F;
                  double extraX = spawnX + (double)velocity * Math.cos(angle);
                  double extraY = spawnY + 0.8F + (double)(this.random.nextFloat() * 1.2F);
                  double extraZ = spawnZ + (double)velocity * Math.sin(angle);
                  serverLevel.sendParticles(
                     new NotSpinTrailParticleOptions(rgb[0], rgb[1], rgb[2], 0.04F, 0.6F, 0.75F, 0.0, 50 + this.random.nextInt(30)),
                     spawnX,
                     spawnY,
                     spawnZ,
                     0,
                     extraX,
                     extraY,
                     extraZ,
                     1.0
                  );
               }

               for (int i = 0; i < bubbleCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var34 * 0.8;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.1;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionX = (this.random.nextDouble() - 0.5) * 0.15;
                  double motionY = 0.3 + this.random.nextDouble() * 0.4;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.15;
                  serverLevel.sendParticles(
                     (SimpleParticleType)TravelopticsParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(),
                     particleX,
                     particleY,
                     particleZ,
                     0,
                     motionX,
                     motionY,
                     motionZ,
                     1.0
                  );
               }

               for (int i = 0; i < burstCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var34 * 0.6;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.2;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionX = (this.random.nextDouble() - 0.5) * 0.3;
                  double motionY = 0.25 + this.random.nextDouble() * 0.2;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.3;
                  serverLevel.sendParticles(
                     (SimpleParticleType)TravelopticsParticles.ACIDIC_SMOKE_PARTICLE.get(), particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0
                  );
               }

               for (int i = 0; i < poisonCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var34 * 0.85;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.15 + this.random.nextDouble() * 0.5;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionX = (this.random.nextDouble() - 0.5) * 0.08;
                  double motionY = 0.06 + this.random.nextDouble() * 0.04;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.08;
                  serverLevel.sendParticles(ParticleHelper.POISON_CLOUD, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
               }
               break;
            case 1:
               for (int i = 0; i < lavaCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var34 * 0.8;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.1;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  serverLevel.sendParticles(ParticleTypes.LAVA, particleX, particleY, particleZ, 1, 0.0, 0.0, 0.0, 0.0);
               }

               for (int i = 0; i < smokeCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var34 * 0.9;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.3 + this.random.nextDouble() * 0.8;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionX = (this.random.nextDouble() - 0.5) * 0.2;
                  double motionY = 0.15 + this.random.nextDouble() * 0.15;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.2;
                  serverLevel.sendParticles(ParticleHelper.FIERY_SMOKE, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
               }

               for (int i = 0; i < burstCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var34 * 0.6;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.2;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionX = (this.random.nextDouble() - 0.5) * 0.3;
                  double motionY = 0.25 + this.random.nextDouble() * 0.2;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.3;
                  serverLevel.sendParticles(ParticleHelper.FIERY_SMOKE, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
               }
               break;
            case 2:
               for (int i = 0; i < aquaSplashCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double spawnDistance = (double)var34 * (0.5 + this.random.nextDouble() * 0.5);
                  double spawnX = this.getX() + Math.cos(angle) * spawnDistance;
                  double spawnY = this.getY() + 0.1;
                  double spawnZ = this.getZ() + Math.sin(angle) * spawnDistance;
                  float velocity = 1.2F + this.random.nextFloat() * 1.0F;
                  double extraX = spawnX + (double)velocity * Math.cos(angle);
                  double extraY = spawnY + 0.8F + (double)(this.random.nextFloat() * 1.2F);
                  double extraZ = spawnZ + (double)velocity * Math.sin(angle);
                  serverLevel.sendParticles(
                     new NotSpinTrailParticleOptions(rgb[0], rgb[1], rgb[2], 0.04F, 0.6F, 0.75F, 0.0, 50 + this.random.nextInt(30)),
                     spawnX,
                     spawnY,
                     spawnZ,
                     0,
                     extraX,
                     extraY,
                     extraZ,
                     1.0
                  );
               }

               for (int i = 0; i < bubbleCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var34 * 0.8;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.1;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionX = (this.random.nextDouble() - 0.5) * 0.15;
                  double motionY = 0.3 + this.random.nextDouble() * 0.4;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.15;
                  serverLevel.sendParticles(
                     (SimpleParticleType)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(),
                     particleX,
                     particleY,
                     particleZ,
                     0,
                     motionX,
                     motionY,
                     motionZ,
                     1.0
                  );
               }

               for (int i = 0; i < foamCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var34 * 0.7;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.2;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  int rand = this.random.nextInt(30) - 15;
                  int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0F) + rand));
                  int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0F) + rand));
                  int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0F) + rand));
                  double motionX = (this.random.nextDouble() - 0.5) * 0.3;
                  double motionY = 0.2 + this.random.nextDouble() * 0.3;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.3;
                  serverLevel.sendParticles(new CustomPoofParticleOptions(r, g, b, 0.15F), particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
               }

               for (int i = 0; i < fogCount; i++) {
                  double angle = this.random.nextDouble() * 2.0 * Math.PI;
                  double distance = this.random.nextDouble() * (double)var34 * 0.85;
                  double particleX = this.getX() + Math.cos(angle) * distance;
                  double particleY = this.getY() + 0.15 + this.random.nextDouble() * 0.5;
                  double particleZ = this.getZ() + Math.sin(angle) * distance;
                  double motionX = (this.random.nextDouble() - 0.5) * 0.08;
                  double motionY = 0.06 + this.random.nextDouble() * 0.04;
                  double motionZ = (this.random.nextDouble() - 0.5) * 0.08;
                  serverLevel.sendParticles(TravelopticsParticleHelper.WATER_FOG, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
               }
         }
      }
   }

   public void applyEffect(LivingEntity target) {
   }

   public float getParticleCount() {
      return 0.0F;
   }

   public Optional<ParticleOptions> getParticle() {
      return Optional.empty();
   }
}
