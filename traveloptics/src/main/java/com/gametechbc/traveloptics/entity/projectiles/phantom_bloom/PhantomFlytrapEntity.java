package com.gametechbc.traveloptics.entity.projectiles.phantom_bloom;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class PhantomFlytrapEntity extends Entity implements GeoEntity {
   private static final int INTRO_TICKS = 10;
   private static final int OUTRO_TICKS = 10;
   private static final int ATTACK_INTERVAL = 40;
   private static final int ATTACK_LENGTH = 25;
   private static final int ATTACK_RELEASE_TICK = 20;
   private static final EntityDataAccessor<Boolean> ATTACKING = SynchedEntityData.defineId(PhantomFlytrapEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(PhantomFlytrapEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> AGE_TICKS = SynchedEntityData.defineId(PhantomFlytrapEntity.class, EntityDataSerializers.INT);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private LivingEntity owner;
   private UUID ownerUuid;
   private LivingEntity target;
   private UUID targetUuid;
   private int attackTimer;
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
   private static final RawAnimation INTRO_ANIM = RawAnimation.begin().thenPlay("intro");
   private static final RawAnimation OUTRO_ANIM = RawAnimation.begin().thenPlay("outro");

   public PhantomFlytrapEntity(EntityType<PhantomFlytrapEntity> entityType, Level level) {
      super(entityType, level);
   }

   public PhantomFlytrapEntity(Level level, LivingEntity owner) {
      this(TravelopticsEntities.PHANTOM_FLYTRAP.get(), level);
      this.setOwner(owner);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(ATTACKING, false);
      builder.define(DAMAGE, 0.0F);
      builder.define(AGE_TICKS, 100);
   }

   public boolean isAttacking() {
      return (Boolean)this.entityData.get(ATTACKING);
   }

   public void setAttacking(boolean attacking) {
      this.entityData.set(ATTACKING, attacking);
   }

   public float getDamage() {
      return (Float)this.entityData.get(DAMAGE);
   }

   public void setDamage(float damage) {
      this.entityData.set(DAMAGE, damage);
   }

   public int getAgeTicks() {
      return (Integer)this.entityData.get(AGE_TICKS);
   }

   public void setAgeTicks(int ticks) {
      this.entityData.set(AGE_TICKS, Math.max(1, ticks));
   }

   public void setOwner(@Nullable LivingEntity owner) {
      this.owner = owner;
      this.ownerUuid = owner == null ? null : owner.getUUID();
   }

   @Nullable
   public LivingEntity getOwner() {
      if (this.owner == null
         && this.ownerUuid != null
         && this.level() instanceof ServerLevel serverLevel
         && serverLevel.getEntity(this.ownerUuid) instanceof LivingEntity living) {
         this.owner = living;
      }

      return this.owner;
   }

   public void setTarget(@Nullable LivingEntity target) {
      this.target = target;
      this.targetUuid = target == null ? null : target.getUUID();
   }

   @Nullable
   public LivingEntity getTarget() {
      if (this.target == null
         && this.targetUuid != null
         && this.level() instanceof ServerLevel serverLevel
         && serverLevel.getEntity(this.targetUuid) instanceof LivingEntity living) {
         this.target = living;
      }

      return this.target;
   }

   public void tick() {
      super.tick();
      if (!this.onGround()) {
         this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04, 0.0));
         this.move(MoverType.SELF, this.getDeltaMovement());
      } else {
         this.setDeltaMovement(Vec3.ZERO);
      }

      if (!this.level().isClientSide) {
         int activeEnd = 10 + this.getAgeTicks();
         if (this.tickCount >= activeEnd + 10) {
            this.discard();
         }

         if (this.tickCount > 10 && this.tickCount <= activeEnd) {
            this.tickAttackCycle();
         }

         if (this.tickCount > activeEnd && this.isAttacking()) {
            this.setAttacking(false);
         }
      }
   }

   private void tickAttackCycle() {
      this.attackTimer++;
      if (!this.isAttacking() && this.attackTimer >= 40) {
         this.setAttacking(true);
         this.attackTimer = 0;
      }

      if (this.isAttacking()) {
         if (this.attackTimer == 20) {
            this.releaseFly();
         }

         if (this.attackTimer >= 25) {
            this.setAttacking(false);
            this.attackTimer = 0;
         }
      }
   }

   private void releaseFly() {
      LivingEntity flyTarget = this.resolveTarget();
      if (flyTarget != null) {
         PhantomBloomFly fly = new PhantomBloomFly(this.level(), this.getOwner());
         fly.setPos(this.getX(), this.getY() + (double)this.getBbHeight(), this.getZ());
         fly.setDamage(this.getDamage());
         fly.setMaxAge(80);
         fly.setSpeed(0.55F);
         fly.setHomingTarget(flyTarget);
         float yaw = this.getYRot() * (float) (Math.PI / 180.0);
         fly.shoot(new Vec3((double)(-Mth.sin(yaw)), 2.2, (double)Mth.cos(yaw)).normalize());
         this.level().addFreshEntity(fly);
         this.playSound(SoundEvents.AZALEA_LEAVES_PLACE, 1.5F, 0.7F + this.random.nextFloat() * 0.2F);
      }
   }

   @Nullable
   private LivingEntity resolveTarget() {
      LivingEntity current = this.getTarget();
      if (current != null && current.isAlive()) {
         return current;
      } else {
         List<LivingEntity> candidates = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(15.0), this::isValidTarget);
         return candidates.isEmpty() ? null : candidates.get(this.random.nextInt(candidates.size()));
      }
   }

   private boolean isValidTarget(LivingEntity candidate) {
      LivingEntity flytrapOwner = this.getOwner();
      if (candidate.isAlive() && candidate != flytrapOwner) {
         if (candidate instanceof TamableAnimal tamable && tamable.isTame()) {
            return false;
         }

         return flytrapOwner == null || !candidate.isAlliedTo(flytrapOwner) && !flytrapOwner.isAlliedTo(candidate);
      } else {
         return false;
      }
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      if (this.ownerUuid != null) {
         tag.putUUID("Owner", this.ownerUuid);
      }

      if (this.targetUuid != null) {
         tag.putUUID("Target", this.targetUuid);
      }

      tag.putFloat("Damage", this.getDamage());
      tag.putInt("AgeTicks", this.getAgeTicks());
      tag.putInt("AttackTimer", this.attackTimer);
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      if (tag.hasUUID("Owner")) {
         this.ownerUuid = tag.getUUID("Owner");
      }

      if (tag.hasUUID("Target")) {
         this.targetUuid = tag.getUUID("Target");
      }

      this.setDamage(tag.getFloat("Damage"));
      this.setAgeTicks(tag.getInt("AgeTicks"));
      this.attackTimer = tag.getInt("AttackTimer");
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{new AnimationController(this, "action_controller", 5, this::actionPredicate)});
      controllerRegistrar.add(new AnimationController[]{new AnimationController(this, "transform_controller", 0, this::transformPredicate)});
   }

   private PlayState actionPredicate(AnimationState<PhantomFlytrapEntity> state) {
      if (this.isAttacking()) {
         state.getController().setAnimation(ATTACK_ANIM);
      } else {
         state.getController().setAnimation(IDLE_ANIM);
      }

      return PlayState.CONTINUE;
   }

   private PlayState transformPredicate(AnimationState<PhantomFlytrapEntity> state) {
      PlayState result = PlayState.STOP;
      if (this.tickCount <= 10) {
         state.getController().setAnimation(INTRO_ANIM);
         result = PlayState.CONTINUE;
      }

      if (this.tickCount > 10 + this.getAgeTicks()) {
         state.getController().setAnimation(OUTRO_ANIM);
         result = PlayState.CONTINUE;
      }

      return result;
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
