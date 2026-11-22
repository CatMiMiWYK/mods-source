package com.gametechbc.traveloptics.entity.projectiles.lightning_sandstorm_projectile;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.github.L_Ender.cataclysm.client.particle.Options.CircleLightningParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.LightningZapParticleOptions;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.event.EventHooks;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class LightningSandstormAoeProjectileEntity extends BaseLightningSandstormProjectile implements GeoEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(
      LightningSandstormAoeProjectileEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Float> DATA_AOE_RADIUS = SynchedEntityData.defineId(
      LightningSandstormAoeProjectileEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Integer> DATA_MAX_LIFE = SynchedEntityData.defineId(
      LightningSandstormAoeProjectileEntity.class, EntityDataSerializers.INT
   );
   private static final EntityDataAccessor<Boolean> DATA_HOMING_ENABLED = SynchedEntityData.defineId(
      LightningSandstormAoeProjectileEntity.class, EntityDataSerializers.BOOLEAN
   );
   private DamageSource damageSource;
   public double xPower;
   public double yPower;
   public double zPower;
   private LivingEntity cachedOwner;
   private UUID ownerUUID;
   private int lifeTicks = 0;
   private boolean hasPlayedSummon = false;
   @Nullable
   private LivingEntity homingTarget;
   @Nullable
   private UUID homingTargetId;
   private int homingDelayTimer = 0;
   private boolean homingActive = false;
   private static final RawAnimation IDLE_TRAVEL = RawAnimation.begin().thenLoop("idle_travel");
   private static final RawAnimation STORM_SUMMON = RawAnimation.begin().thenPlay("storm_summon");
   private final AnimationController<LightningSandstormAoeProjectileEntity> idleController = new AnimationController(
      this, "idle_controller", 0, this::idleAnimationPredicate
   );
   private final AnimationController<LightningSandstormAoeProjectileEntity> summonController = new AnimationController(
      this, "summon_controller", 0, this::summonAnimationPredicate
   );

   public LightningSandstormAoeProjectileEntity(EntityType<LightningSandstormAoeProjectileEntity> entityType, Level level) {
      super((EntityType<BaseLightningSandstormProjectile>)(EntityType<?>)entityType, level);
      this.noCulling = true;
   }

   public LightningSandstormAoeProjectileEntity(Level level, LivingEntity owner, double dirX, double dirY, double dirZ, float damage) {
      this(TravelopticsEntities.LIGHTNING_SANDSTORM_PROJECTILE.get(), level);
      this.setOwner(owner);
      this.moveTo(owner.getX(), owner.getEyeY() - 0.1, owner.getZ(), this.getYRot(), this.getXRot());
      this.reapplyPosition();
      this.setDamage(damage);
      this.setRot(owner.getYRot(), owner.getXRot());
      double d0 = Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
      if (d0 != 0.0) {
         this.xPower = dirX / d0 * 0.1;
         this.yPower = dirY / d0 * 0.1;
         this.zPower = dirZ / d0 * 0.1;
      }
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DATA_DAMAGE, 5.0F);
      builder.define(DATA_AOE_RADIUS, 6.0F);
      builder.define(DATA_MAX_LIFE, 200);
      builder.define(DATA_HOMING_ENABLED, false);
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putFloat("Damage", this.getDamage());
      tag.putFloat("AoeRadius", this.getAoeRadius());
      tag.putInt("MaxLife", this.getMaxLife());
      tag.putInt("LifeTicks", this.lifeTicks);
      tag.putBoolean("HasPlayedSummon", this.hasPlayedSummon);
      tag.putDouble("xPower", this.xPower);
      tag.putDouble("yPower", this.yPower);
      tag.putDouble("zPower", this.zPower);
      tag.putBoolean("HomingEnabled", this.isHomingEnabled());
      tag.putInt("HomingDelayTimer", this.homingDelayTimer);
      tag.putBoolean("HomingActive", this.homingActive);
      if (this.ownerUUID != null) {
         tag.putUUID("OwnerUUID", this.ownerUUID);
      }

      if (this.homingTarget != null) {
         tag.putUUID("HomingTargetUUID", this.homingTarget.getUUID());
      }
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("Damage")) {
         this.setDamage(tag.getFloat("Damage"));
      }

      if (tag.contains("AoeRadius")) {
         this.setAoeRadius(tag.getFloat("AoeRadius"));
      }

      if (tag.contains("MaxLife")) {
         this.setMaxLife(tag.getInt("MaxLife"));
      }

      if (tag.contains("LifeTicks")) {
         this.lifeTicks = tag.getInt("LifeTicks");
      }

      if (tag.contains("HasPlayedSummon")) {
         this.hasPlayedSummon = tag.getBoolean("HasPlayedSummon");
      }

      if (tag.contains("xPower")) {
         this.xPower = tag.getDouble("xPower");
      }

      if (tag.contains("yPower")) {
         this.yPower = tag.getDouble("yPower");
      }

      if (tag.contains("zPower")) {
         this.zPower = tag.getDouble("zPower");
      }

      if (tag.contains("HomingEnabled")) {
         this.setHomingEnabled(tag.getBoolean("HomingEnabled"));
      }

      if (tag.contains("HomingDelayTimer")) {
         this.homingDelayTimer = tag.getInt("HomingDelayTimer");
      }

      if (tag.contains("HomingActive")) {
         this.homingActive = tag.getBoolean("HomingActive");
      }

      if (tag.hasUUID("OwnerUUID")) {
         this.ownerUUID = tag.getUUID("OwnerUUID");
      }

      if (tag.hasUUID("HomingTargetUUID")) {
         this.homingTargetId = tag.getUUID("HomingTargetUUID");
      }
   }

   public float getDamage() {
      return (Float)this.entityData.get(DATA_DAMAGE);
   }

   public void setDamage(float damage) {
      this.entityData.set(DATA_DAMAGE, damage);
   }

   public float getAoeRadius() {
      return (Float)this.entityData.get(DATA_AOE_RADIUS);
   }

   public void setAoeRadius(float radius) {
      this.entityData.set(DATA_AOE_RADIUS, radius);
   }

   public int getMaxLife() {
      return (Integer)this.entityData.get(DATA_MAX_LIFE);
   }

   public void setMaxLife(int ticks) {
      this.entityData.set(DATA_MAX_LIFE, ticks);
   }

   public boolean isHomingEnabled() {
      return (Boolean)this.entityData.get(DATA_HOMING_ENABLED);
   }

   public void setHomingEnabled(boolean enabled) {
      this.entityData.set(DATA_HOMING_ENABLED, enabled);
   }

   @Nullable
   public LivingEntity getOwnerAsLiving() {
      if (this.cachedOwner == null && this.ownerUUID != null && this.level() instanceof ServerLevel) {
         Entity entity = ((ServerLevel)this.level()).getEntity(this.ownerUUID);
         if (entity instanceof LivingEntity) {
            this.cachedOwner = (LivingEntity)entity;
         }
      }

      return this.cachedOwner;
   }

   public void setOwner(@Nullable LivingEntity owner) {
      if (owner != null) {
         this.cachedOwner = owner;
         this.ownerUUID = owner.getUUID();
         super.setOwner(owner);
      }
   }

   public void setHomingTarget(@Nullable LivingEntity target) {
      this.homingTarget = target;
      if (target != null) {
         this.homingTargetId = target.getUUID();
      }
   }

   public void setHomingDelay(int delay) {
      this.homingActive = false;
      this.homingDelayTimer = delay;
   }

   @Nullable
   private LivingEntity getHomingTarget() {
      if (this.homingTarget == null && this.homingTargetId != null && this.level() instanceof ServerLevel) {
         Entity entity = ((ServerLevel)this.level()).getEntity(this.homingTargetId);
         if (entity instanceof LivingEntity) {
            this.homingTarget = (LivingEntity)entity;
         }

         if (this.homingTarget == null) {
            this.homingTargetId = null;
         }
      }

      return this.homingTarget;
   }

   public void tick() {
      Entity entity = this.getOwner();
      if (this.level().isClientSide || (entity == null || !entity.isRemoved()) && this.level().hasChunkAt(this.blockPosition())) {
         super.tick();
         this.lifeTicks++;
         HitResult hitresult = ProjectileUtil.getHitResultOnMoveVector(this, x$0 -> this.canHitEntity(x$0));
         if (hitresult.getType() != Type.MISS && !EventHooks.onProjectileImpact(this, hitresult)) {
            this.onHit(hitresult);
         }

         if (this.lifeTicks >= this.getMaxLife()) {
            this.discard();
            return;
         }

         this.checkInsideBlocks();
         Vec3 vec3 = this.getDeltaMovement();
         double d0 = this.getX() + vec3.x;
         double d1 = this.getY() + vec3.y;
         double d2 = this.getZ() + vec3.z;
         ProjectileUtil.rotateTowardsMovement(this, 0.2F);
         this.spawnLightningTrailParticles();
         if (!this.level().isClientSide && this.isHomingEnabled()) {
            if (this.homingDelayTimer > 0) {
               this.homingDelayTimer--;
               if (this.homingDelayTimer <= 0) {
                  this.homingActive = true;
               }
            }

            if (this.homingActive) {
               LivingEntity target = this.getHomingTarget();
               if (target != null && target.isAlive() && (!(target instanceof Player) || !target.isSpectator())) {
                  Vec3 targetPos = target.position().add(0.0, (double)target.getBbHeight() * 0.65, 0.0);
                  Vec3 projectilePos = this.position();
                  Vec3 directionToTarget = targetPos.subtract(projectilePos);
                  double distance = directionToTarget.length();
                  if (distance > 0.1) {
                     directionToTarget = directionToTarget.normalize();
                     double homingStrength = 0.08;
                     this.xPower = this.xPower + directionToTarget.x * homingStrength;
                     this.yPower = this.yPower + directionToTarget.y * homingStrength;
                     this.zPower = this.zPower + directionToTarget.z * homingStrength;
                     this.xPower = Mth.clamp(this.xPower, -0.15, 0.15);
                     this.yPower = Mth.clamp(this.yPower, -0.15, 0.15);
                     this.zPower = Mth.clamp(this.zPower, -0.15, 0.15);
                  }
               }
            }
         }

         float inertia = this.getInertia();
         this.setDeltaMovement(vec3.add(this.xPower, this.yPower, this.zPower).scale((double)inertia));
         this.setPos(d0, d1, d2);
      } else {
         this.discard();
      }
   }

   protected float getInertia() {
      return 0.9F;
   }

   protected void onHit(HitResult result) {
      super.onHit(result);
      if (!this.level().isClientSide) {
         this.spawnImpactParticles(result.getLocation());
         this.performAoEDamage();
         this.discard();
      }
   }

   protected void onHitEntity(EntityHitResult result) {
      super.onHitEntity(result);
      if (!this.level().isClientSide) {
         this.spawnImpactParticles(result.getLocation());
         this.performAoEDamage();
         this.discard();
      }
   }

   private void performAoEDamage() {
      float radius = this.getAoeRadius();
      AABB aoeBox = this.getBoundingBox().inflate((double)radius);
      List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, aoeBox);
      LivingEntity owner = this.getOwnerAsLiving();

      for (LivingEntity target : targets) {
         if (target != owner && target.isAlive()) {
            double distance = (double)target.distanceTo(this);
            if (distance <= (double)radius) {
               if (owner != null) {
                  if (!owner.isAlliedTo(target)) {
                     if (this.damageSource == null) {
                        this.damageSource = new DamageSource(DamageSources.getHolderFromResource(target, ISSDamageTypes.LIGHTNING_MAGIC), this, owner);
                     }

                     DamageSources.ignoreNextKnockback(target);
                     target.hurt(this.damageSource, this.getDamage());
                  }
               } else {
                  if (this.damageSource == null) {
                     this.damageSource = new DamageSource(DamageSources.getHolderFromResource(target, ISSDamageTypes.LIGHTNING_MAGIC), this);
                  }

                  DamageSources.ignoreNextKnockback(target);
                  target.hurt(this.damageSource, this.getDamage());
               }
            }
         }
      }

      this.spawnLightningChainParticles(this.position(), targets);
   }

   private void spawnLightningTrailParticles() {
      if (this.level().isClientSide) {
         Vec3 movement = this.getDeltaMovement();
         double movementLength = movement.length();
         if (!(movementLength < 0.01)) {
            Vec3 backDirection = movement.normalize().scale(-1.0);
            AABB boundingBox = this.getBoundingBox();
            int particleCount = 3 + this.random.nextInt(2);

            for (int i = 0; i < particleCount; i++) {
               double startX = boundingBox.minX + this.random.nextDouble() * (boundingBox.maxX - boundingBox.minX);
               double startY = boundingBox.minY + this.random.nextDouble() * (boundingBox.maxY - boundingBox.minY);
               double startZ = boundingBox.minZ + this.random.nextDouble() * (boundingBox.maxZ - boundingBox.minZ);
               double trailDistance = 0.8 + movementLength * 0.5;
               double endX = startX + backDirection.x * trailDistance;
               double endY = startY + backDirection.y * trailDistance;
               double endZ = startZ + backDirection.z * trailDistance;
               this.level().addParticle(new CircleLightningParticleOptions(0.1F, 130, 157, 239), startX, startY, startZ, endX, endY, endZ);
            }
         }
      }
   }

   private void spawnLightningChainParticles(Vec3 hitPos, List<LivingEntity> aoeTargets) {
      if (!this.level().isClientSide) {
         LivingEntity owner = this.getOwnerAsLiving();

         for (LivingEntity livingTarget : aoeTargets) {
            if (livingTarget != owner) {
               Vec3 targetPos = livingTarget.getBoundingBox().getCenter();
               int chainCount = 1 + this.random.nextInt(1);

               for (int i = 0; i < chainCount; i++) {
                  double startOffsetX = (this.random.nextDouble() - 0.5) * 0.3;
                  double startOffsetY = (this.random.nextDouble() - 0.5) * 0.3;
                  double startOffsetZ = (this.random.nextDouble() - 0.5) * 0.3;
                  double endOffsetX = (this.random.nextDouble() - 0.5) * 0.3;
                  double endOffsetY = (this.random.nextDouble() - 0.5) * 0.3;
                  double endOffsetZ = (this.random.nextDouble() - 0.5) * 0.3;
                  MagicManager.spawnParticles(
                     this.level(),
                     new CircleLightningParticleOptions(0.1F, 130, 157, 239),
                     hitPos.x + startOffsetX,
                     hitPos.y + startOffsetY,
                     hitPos.z + startOffsetZ,
                     0,
                     targetPos.x + endOffsetX,
                     targetPos.y + endOffsetY,
                     targetPos.z + endOffsetZ,
                     1.0,
                     true
                  );
               }
            }
         }
      }
   }

   private void spawnImpactParticles(Vec3 hitPos) {
      if (!this.level().isClientSide) {
         MagicManager.spawnParticles(
            this.level(), ParticleHelper.ELECTRIC_SPARKS, hitPos.x, hitPos.y, hitPos.z, 15, 0.1, 0.1, 0.1, 0.4, false
         );

         for (int j = 0; j < 8 + this.random.nextInt(4); j++) {
            float angle = this.random.nextFloat() * (float) (Math.PI * 2);
            float distance = this.random.nextFloat() * this.getAoeRadius() * 0.5F;
            double zapX = hitPos.x + Math.cos((double)angle) * (double)distance;
            double zapY = hitPos.y;
            double zapZ = hitPos.z + Math.sin((double)angle) * (double)distance;
            MagicManager.spawnParticles(
               this.level(), new LightningZapParticleOptions(130, 157, 239, 0.0F), zapX, zapY, zapZ, 1, 0.0, this.random.nextGaussian() * 0.1, 0.0, 0.0, true
            );
         }
      }
   }

   public boolean shouldRenderAtSqrDistance(double distance) {
      double d0 = this.getBoundingBox().getSize() * 4.0;
      if (Double.isNaN(d0)) {
         d0 = 4.0;
      }

      d0 *= 64.0;
      return distance < d0 * d0;
   }

   private PlayState idleAnimationPredicate(AnimationState<LightningSandstormAoeProjectileEntity> state) {
      state.getController().setAnimation(IDLE_TRAVEL);
      return PlayState.CONTINUE;
   }

   private PlayState summonAnimationPredicate(AnimationState<LightningSandstormAoeProjectileEntity> state) {
      if (!this.hasPlayedSummon && this.lifeTicks <= 10) {
         state.getController().setAnimation(STORM_SUMMON);
         if (this.lifeTicks == 10) {
            this.hasPlayedSummon = true;
         }

         return PlayState.CONTINUE;
      } else {
         return PlayState.STOP;
      }
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{this.idleController});
      controllers.add(new AnimationController[]{this.summonController});
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
