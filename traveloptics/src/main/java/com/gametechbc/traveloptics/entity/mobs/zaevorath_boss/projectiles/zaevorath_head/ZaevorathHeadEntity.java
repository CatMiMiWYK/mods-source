package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.zaevorath_head;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.gametechbc.traveloptics.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.particle.custom_cozy_smoke.CustomCozySmokeParticleOptions;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ZaevorathHeadEntity extends Entity implements GeoEntity, IZaevorathDiscardable {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(ZaevorathHeadEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> DAMAGE_RADIUS = SynchedEntityData.defineId(ZaevorathHeadEntity.class, EntityDataSerializers.FLOAT);
   private static final int WINDUP_TICKS = 25;
   private static final int LIFETIME_TICKS = 55;
   private static final int DAMAGE_TICK = 25;
   private static final int VULNERABLE_START = 21;
   private static final int VULNERABLE_END = 50;
   private static final float TAUNT_RADIUS = 16.0F;
   private float damage;
   private float hpDamage;
   private LivingEntity owner;
   private UUID ownerUuid;
   private boolean hasDamaged = false;
   private boolean hasSpawnedIndicator = false;
   private boolean hasSpawnedFlyingBlocks = false;
   private static final RawAnimation HEAD_BITE_ANIM = RawAnimation.begin().thenPlayAndHold("head_bite");

   public ZaevorathHeadEntity(EntityType<ZaevorathHeadEntity> entityType, Level level) {
      super(entityType, level);
      this.noPhysics = true;
      this.noCulling = true;
   }

   public ZaevorathHeadEntity(
      Level level, double x, double y, double z, float yRot, LivingEntity owner, float damage, float hpDamage, float damageRadius, int element
   ) {
      this(TravelopticsEntities.ZAEVORATH_HEAD.get(), level);
      this.setPos(x, y, z);
      this.setYRot(yRot);
      this.setOwner(owner);
      this.damage = damage;
      this.hpDamage = hpDamage;
      this.setDamageRadius(damageRadius);
      this.setElement(element);
      this.noPhysics = true;
      this.noCulling = true;
   }

   public RandomSource getRandom() {
      return this.random;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(ELEMENT, 0);
      builder.define(DAMAGE_RADIUS, 3.0F);
   }

   public void setOwner(@Nullable LivingEntity owner) {
      this.owner = owner;
      this.ownerUuid = owner == null ? null : owner.getUUID();
   }

   @Nullable
   public LivingEntity getOwner() {
      if (this.owner == null && this.ownerUuid != null && this.level() instanceof ServerLevel) {
         Entity entity = ((ServerLevel)this.level()).getEntity(this.ownerUuid);
         if (entity instanceof LivingEntity) {
            this.owner = (LivingEntity)entity;
         }
      }

      return this.owner;
   }

   public int getElement() {
      return (Integer)this.entityData.get(ELEMENT);
   }

   public void setElement(int element) {
      this.entityData.set(ELEMENT, element);
   }

   public float getDamageRadius() {
      return (Float)this.entityData.get(DAMAGE_RADIUS);
   }

   public void setDamageRadius(float radius) {
      this.entityData.set(DAMAGE_RADIUS, radius);
   }

   public void tick() {
      super.tick();
      if (this.tickCount == 1 && !this.hasSpawnedIndicator) {
         this.spawnAttackIndicator();
         this.hasSpawnedIndicator = true;
         if (!this.level().isClientSide) {
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), this.getDamageRadius() * 2.0F, 0.008F, 5, 20, 5, false);
         }
      }

      if (this.tickCount == 20 && !this.hasSpawnedFlyingBlocks) {
         this.spawnFlyingBlocks();
         this.hasSpawnedFlyingBlocks = true;
      }

      if (this.tickCount >= 20 && this.tickCount <= 25) {
         this.spawnGroundSmokeEffect();
      }

      if (this.tickCount >= 23 && this.tickCount <= 26) {
         this.spawnEnergyDropParticles();
      }

      if (this.tickCount == 25 && !this.hasDamaged) {
         this.dealDamage();
         this.playBiteSound();
         this.hasDamaged = true;
         if (!this.level().isClientSide) {
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), this.getDamageRadius() * 2.0F, 0.015F, 10, 0, 20, false);
         }
      }

      if (this.tickCount >= 55) {
         this.discard();
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.isInvulnerableTo(source)) {
         return false;
      } else if (this.tickCount >= 21 && this.tickCount <= 50) {
         Entity attacker = source.getEntity();
         if (attacker != null && attacker.equals(this.getOwner())) {
            return false;
         } else if (!this.level().isClientSide && this.getOwner() instanceof ZaevorathBossEntity zaevorath) {
            DamageSource headDamageSource = new DamageSource(source.typeHolder(), this, source.getEntity());
            boolean damaged = zaevorath.hurt(headDamageSource, amount * 1.4F);
            if (damaged) {
               Vec3 hitPos = this.position().add(0.0, (double)this.getBbHeight() * 0.5, 0.0);
               MagicManager.spawnParticles(
                  this.level(), ParticleHelper.BLOOD, hitPos.x, hitPos.y, hitPos.z, 30, 0.2, 0.2, 0.2, 0.1, false
               );
            }

            return damaged;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean isPickable() {
      return true;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   private void spawnAttackIndicator() {
      if (!this.level().isClientSide) {
         int color = this.getElementColor();
         AttackIndicatorRadiusEntity indicator = AttackIndicatorRadiusEntity.createIndicator(
            this.level(), this.getX(), this.getY(), this.getZ(), null, this.getDamageRadius(), 20, color
         );
         indicator.setFading(true, true);
         indicator.setFollowOwner(false);
      }
   }

   private void spawnGroundSmokeEffect() {
      if (!this.level().isClientSide) {
         Vec3 centerPos = this.position();
         int ringCount = 3;

         for (int ring = 0; ring < ringCount; ring++) {
            float currentRadius = 4.0F + (float)ring * 1.0F;
            float sizeMultiplier = 1.0F - (float)ring * 0.25F;
            int particlesInRing = (int)(currentRadius * 8.0F);

            for (int i = 0; i < particlesInRing; i++) {
               double angle = (Math.PI * 2) * (double)i / (double)particlesInRing;
               double offsetX = Math.cos(angle) * (double)currentRadius;
               double offsetZ = Math.sin(angle) * (double)currentRadius;
               Vec3 spawnPos = centerPos.add(offsetX, 0.2, offsetZ);
               float size = (2.0F + this.random.nextFloat() * 1.5F) * sizeMultiplier;
               float gravity = 0.01F + this.random.nextFloat() * 0.02F;
               int age = 25 + this.random.nextInt(20);
               double velX = (this.random.nextDouble() - 0.5) * 0.05;
               double velY = 0.04 + this.random.nextDouble() * 0.08;
               double velZ = (this.random.nextDouble() - 0.5) * 0.05;
               CustomCozySmokeParticleOptions smokeOptions = new CustomCozySmokeParticleOptions(size, gravity, age);
               MagicManager.spawnParticles(
                  this.level(), smokeOptions, spawnPos.x, spawnPos.y, spawnPos.z, 1, velX, velY, velZ, 0.0, false
               );
            }
         }
      }
   }

   private void spawnFlyingBlocks() {
      if (!this.level().isClientSide) {
         Vec3 centerPos = this.position();
         List<BlockState> nearbyBlocks = new ArrayList<>();
         BlockPos centerBlockPos = new BlockPos((int)centerPos.x, (int)centerPos.y - 1, (int)centerPos.z);
         int searchRadius = 3;

         for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int z = -searchRadius; z <= searchRadius; z++) {
               for (int y = -1; y <= 1; y++) {
                  BlockPos checkPos = centerBlockPos.offset(x, y, z);
                  BlockState blockState = this.level().getBlockState(checkPos);
                  if (!blockState.isAir() && !blockState.liquid()) {
                     nearbyBlocks.add(blockState);
                  }
               }
            }
         }

         if (!nearbyBlocks.isEmpty()) {
            int blockCount = 20 + this.random.nextInt(10);

            for (int i = 0; i < blockCount; i++) {
               BlockState randomBlock = nearbyBlocks.get(this.random.nextInt(nearbyBlocks.size()));
               TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity(
                  (EntityType<?>)TravelopticsEntities.FLYING_BLOCK.get(), this.level(), 35 + this.random.nextInt(25), randomBlock, true, 3, 2
               );
               double spawnOffsetX = (this.random.nextDouble() - 0.5) * 2.0;
               double spawnOffsetZ = (this.random.nextDouble() - 0.5) * 2.0;
               flyingBlock.setPos(centerPos.x + spawnOffsetX, centerPos.y, centerPos.z + spawnOffsetZ);
               double angle = this.random.nextDouble() * 2.0 * Math.PI;
               double horizontalSpeed = 0.5 + this.random.nextDouble() * 0.7;
               double upwardSpeed = 0.6 + this.random.nextDouble() * 0.5;
               double vx = Math.cos(angle) * horizontalSpeed;
               double vz = Math.sin(angle) * horizontalSpeed;
               vx += (this.random.nextDouble() - 0.5) * 0.3;
               vz += (this.random.nextDouble() - 0.5) * 0.3;
               double vy = upwardSpeed + (this.random.nextDouble() - 0.5) * 0.25;
               flyingBlock.setDeltaMovement(vx, vy, vz);
               this.level().addFreshEntity(flyingBlock);
            }
         }
      }
   }

   private void spawnEnergyDropParticles() {
      if (!this.level().isClientSide) {
         Vec3 centerPos = this.position();
         int element = this.getElement();
         int particleCount = 10 + this.random.nextInt(5);

         for (int i = 0; i < particleCount; i++) {
            double angle = this.random.nextDouble() * 2.0 * Math.PI;
            double radius = this.random.nextDouble() * (double)this.getDamageRadius();
            double offsetX = Math.cos(angle) * radius;
            double offsetZ = Math.sin(angle) * radius;
            Vec3 spawnPos = centerPos.add(offsetX, 0.5 + this.random.nextDouble() * 1.5, offsetZ);
            Vec3 motion = new Vec3((this.random.nextDouble() - 0.5) * 0.6, 0.4 + this.random.nextDouble() * 0.8, (this.random.nextDouble() - 0.5) * 0.6);
            switch (element) {
               case 0:
                  this.level()
                     .addParticle(
                        (ParticleOptions)TravelopticsParticles.ACID_DROP_ENERGY_PARTICLE.get(),
                        spawnPos.x,
                        spawnPos.y,
                        spawnPos.z,
                        motion.x,
                        motion.y,
                        motion.z
                     );
                  break;
               case 1:
                  this.level()
                     .addParticle(
                        (ParticleOptions)TravelopticsParticles.LAVA_DROP_ENERGY_PARTICLE.get(),
                        spawnPos.x,
                        spawnPos.y,
                        spawnPos.z,
                        motion.x,
                        motion.y,
                        motion.z
                     );
                  break;
               case 2:
                  this.level()
                     .addParticle(
                        (ParticleOptions)TravelopticsParticles.WATER_DROP_ENERGY_PARTICLE.get(),
                        spawnPos.x,
                        spawnPos.y,
                        spawnPos.z,
                        motion.x,
                        motion.y,
                        motion.z
                     );
            }
         }
      }
   }

   private void playBiteSound() {
      this.level()
         .playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)TravelopticsSounds.ZAEVORATH_BITE.get(), this.getSoundSource(), 3.0F, 1.0F);
   }

   private void dealDamage() {
      if (!this.level().isClientSide) {
         Vec3 centerPos = this.position();
         float radius = this.getDamageRadius();
         AABB damageBox = new AABB(
            centerPos.x - (double)radius,
            centerPos.y - 6.0,
            centerPos.z - (double)radius,
            centerPos.x + (double)radius,
            centerPos.y + 10.0,
            centerPos.z + (double)radius
         );

         for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, damageBox)) {
            if (target != this.getOwner() && (this.getOwner() == null || !target.isAlliedTo(this.getOwner()))) {
               double distanceSqr = target.distanceToSqr(centerPos);
               double radiusSqr = (double)(radius * radius);
               if (distanceSqr <= radiusSqr) {
                  Vec3 targetCenter = target.getBoundingBox().getCenter();
                  if (Utils.hasLineOfSight(this.level(), centerPos, targetCenter, true)) {
                     float totalDamage = this.damage;
                     if (this.hpDamage > 0.0F) {
                        float maxHealthDamage = target.getMaxHealth() * this.hpDamage;
                        totalDamage += maxHealthDamage;
                     }

                     boolean hurt = target.hurt(TravelopticsDamageTypes.causeZaevorathMagicDamage(this, this.getOwner()), totalDamage);
                     if (hurt && this.getOwner() instanceof ZaevorathBossEntity zaevorath) {
                        zaevorath.healShield(zaevorath.getMaxShieldValue() * 0.15F);
                     }
                  }
               }
            }
         }
      }
   }

   private int getElementColor() {
      return switch (this.getElement()) {
         case 1 -> 16729344;
         case 2 -> 49151;
         default -> 2263842;
      };
   }

   public boolean isInvulnerableTo(DamageSource source) {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean ignoreExplosion() {
      return true;
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putFloat("Damage", this.damage);
      tag.putFloat("HpDamage", this.hpDamage);
      tag.putFloat("DamageRadius", this.getDamageRadius());
      tag.putInt("Element", this.getElement());
      tag.putBoolean("HasDamaged", this.hasDamaged);
      tag.putBoolean("HasSpawnedIndicator", this.hasSpawnedIndicator);
      tag.putBoolean("HasSpawnedFlyingBlocks", this.hasSpawnedFlyingBlocks);
      if (this.ownerUuid != null) {
         tag.putUUID("Owner", this.ownerUuid);
      }
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.damage = tag.getFloat("Damage");
      this.hpDamage = tag.getFloat("HpDamage");
      this.setDamageRadius(tag.getFloat("DamageRadius"));
      this.setElement(tag.getInt("Element"));
      this.hasDamaged = tag.getBoolean("HasDamaged");
      this.hasSpawnedIndicator = tag.getBoolean("HasSpawnedIndicator");
      this.hasSpawnedFlyingBlocks = tag.getBoolean("HasSpawnedFlyingBlocks");
      if (tag.hasUUID("Owner")) {
         this.ownerUuid = tag.getUUID("Owner");
      }
   }

   private PlayState animationPredicate(AnimationState<ZaevorathHeadEntity> state) {
      state.getController().setAnimation(HEAD_BITE_ANIM);
      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "head_controller", 0, this::animationPredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
