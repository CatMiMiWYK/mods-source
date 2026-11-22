package com.gametechbc.traveloptics.entity.projectiles.lightning_sandstorm_projectile;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.github.L_Ender.cataclysm.client.particle.Options.CircleLightningParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.LightningZapParticleOptions;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.ArrayList;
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
import net.minecraft.world.phys.BlockHitResult;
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

public class LightningSandstormPierceProjectileEntity extends BaseLightningSandstormProjectile implements GeoEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(
      LightningSandstormPierceProjectileEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Integer> DATA_MAX_LIFE = SynchedEntityData.defineId(
      LightningSandstormPierceProjectileEntity.class, EntityDataSerializers.INT
   );
   private static final EntityDataAccessor<Boolean> DATA_HOMING_ENABLED = SynchedEntityData.defineId(
      LightningSandstormPierceProjectileEntity.class, EntityDataSerializers.BOOLEAN
   );
   private DamageSource damageSource;
   public double xPower;
   public double yPower;
   public double zPower;
   private LivingEntity cachedOwner;
   private UUID ownerUUID;
   private int lifeTicks = 0;
   private boolean hasPlayedSummon = false;
   private List<Entity> victims = new ArrayList<>();
   private int discardTimer = -1;
   private static final int DISCARD_DELAY = 10;
   @Nullable
   private LivingEntity homingTarget;
   @Nullable
   private UUID homingTargetId;
   private int homingDelayTimer = 0;
   private boolean homingActive = false;
   private static final RawAnimation IDLE_TRAVEL = RawAnimation.begin().thenLoop("idle_travel");
   private static final RawAnimation STORM_SUMMON = RawAnimation.begin().thenPlay("storm_summon");
   private static final RawAnimation DISCARD_ANIM = RawAnimation.begin().thenPlay("discard");
   private final AnimationController<LightningSandstormPierceProjectileEntity> idleController = new AnimationController(
      this, "idle_controller", 0, this::idleAnimationPredicate
   );
   private final AnimationController<LightningSandstormPierceProjectileEntity> summonController = new AnimationController(
      this, "summon_controller", 0, this::summonAnimationPredicate
   );
   private final AnimationController<LightningSandstormPierceProjectileEntity> discardController = new AnimationController(
         this, "discard_controller", 0, state -> PlayState.STOP
      )
      .triggerableAnim("discard_trigger", DISCARD_ANIM);

   public LightningSandstormPierceProjectileEntity(EntityType<LightningSandstormPierceProjectileEntity> entityType, Level level) {
      super((EntityType<BaseLightningSandstormProjectile>)(EntityType<?>)entityType, level);
      this.noCulling = true;
      this.setNoGravity(false);
   }

   public LightningSandstormPierceProjectileEntity(Level level, LivingEntity owner, double dirX, double dirY, double dirZ, float damage) {
      this(TravelopticsEntities.LIGHTNING_SANDSTORM_PIERCE_PROJECTILE.get(), level);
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
      builder.define(DATA_MAX_LIFE, 200);
      builder.define(DATA_HOMING_ENABLED, false);
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putFloat("Damage", this.getDamage());
      tag.putInt("MaxLife", this.getMaxLife());
      tag.putInt("LifeTicks", this.lifeTicks);
      tag.putBoolean("HasPlayedSummon", this.hasPlayedSummon);
      tag.putDouble("xPower", this.xPower);
      tag.putDouble("yPower", this.yPower);
      tag.putDouble("zPower", this.zPower);
      tag.putInt("DiscardTimer", this.discardTimer);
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

      if (tag.contains("DiscardTimer")) {
         this.discardTimer = tag.getInt("DiscardTimer");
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
         if (this.discardTimer >= 0) {
            this.discardTimer++;
            if (this.discardTimer >= 10) {
               this.discard();
               return;
            }
         }

         HitResult hitresult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
         if (hitresult.getType() == Type.BLOCK && !EventHooks.onProjectileImpact(this, hitresult)) {
            this.onHitBlock((BlockHitResult)hitresult);
            return;
         }

         if (this.lifeTicks >= this.getMaxLife() && this.discardTimer < 0) {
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

         for (Entity target : this.level().getEntities(this, this.getBoundingBox().inflate(0.5))) {
            if (this.canHitEntity(target) && !this.victims.contains(target)) {
               this.onHitEntity(new EntityHitResult(target));
            }
         }

         if (!this.level().isClientSide && this.isHomingEnabled() && this.discardTimer < 0) {
            if (this.homingDelayTimer > 0) {
               this.homingDelayTimer--;
               if (this.homingDelayTimer <= 0) {
                  this.homingActive = true;
               }
            }

            if (this.homingActive) {
               LivingEntity targetx = this.getHomingTarget();
               if (targetx != null && targetx.isAlive() && (!(targetx instanceof Player) || !targetx.isSpectator())) {
                  Vec3 targetPos = targetx.position().add(0.0, (double)targetx.getBbHeight() * 0.65, 0.0);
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

   protected void onHitBlock(BlockHitResult result) {
      super.onHitBlock(result);
      if (!this.level().isClientSide) {
         this.spawnImpactParticles(result.getLocation());
         this.discard();
      }
   }

   protected void onHitEntity(EntityHitResult result) {
      super.onHitEntity(result);
      if (!this.level().isClientSide) {
         Entity target = result.getEntity();
         if (this.victims.contains(target)) {
            return;
         }

         if (target instanceof LivingEntity livingTarget) {
            LivingEntity owner = this.getOwnerAsLiving();
            if (livingTarget == owner) {
               return;
            }

            if (owner != null && !owner.isAlliedTo(livingTarget)) {
               if (this.damageSource == null) {
                  this.damageSource = new DamageSource(DamageSources.getHolderFromResource(livingTarget, ISSDamageTypes.LIGHTNING_MAGIC), this, owner);
               }

               DamageSources.ignoreNextKnockback(livingTarget);
               boolean damaged = livingTarget.hurt(this.damageSource, this.getDamage());
               if (damaged) {
                  this.victims.add(target);
                  if (this.discardTimer < 0) {
                     this.discardTimer = 0;
                     this.triggerAnim("discard_controller", "discard_trigger");
                  }
               }

               this.spawnImpactParticles(livingTarget.getBoundingBox().getCenter());
            }
         }
      }
   }

   protected boolean canHitEntity(Entity target) {
      if (!target.canBeHitByProjectile()) {
         return false;
      } else {
         Entity owner = this.getOwner();
         return owner == null || !owner.equals(target) && !owner.isAlliedTo(target);
      }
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

   private void spawnImpactParticles(Vec3 hitPos) {
      if (!this.level().isClientSide) {
         MagicManager.spawnParticles(
            this.level(), ParticleHelper.ELECTRIC_SPARKS, hitPos.x, hitPos.y, hitPos.z, 10, 0.08, 0.08, 0.08, 0.3, false
         );

         for (int j = 0; j < 5 + this.random.nextInt(3); j++) {
            float angle = this.random.nextFloat() * (float) (Math.PI * 2);
            float distance = this.random.nextFloat() * 1.5F;
            double zapX = hitPos.x + Math.cos((double)angle) * (double)distance;
            double zapY = hitPos.y;
            double zapZ = hitPos.z + Math.sin((double)angle) * (double)distance;
            MagicManager.spawnParticles(
               this.level(), new LightningZapParticleOptions(130, 157, 239, 0.0F), zapX, zapY, zapZ, 1, 0.0, this.random.nextGaussian() * 0.08, 0.0, 0.0, true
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

   private PlayState idleAnimationPredicate(AnimationState<LightningSandstormPierceProjectileEntity> state) {
      if (this.discardTimer < 0) {
         state.getController().setAnimation(IDLE_TRAVEL);
         return PlayState.CONTINUE;
      } else {
         return PlayState.STOP;
      }
   }

   private PlayState summonAnimationPredicate(AnimationState<LightningSandstormPierceProjectileEntity> state) {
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
      controllers.add(new AnimationController[]{this.discardController});
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
