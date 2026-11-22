package com.gametechbc.traveloptics.entity.summons;

import com.gametechbc.traveloptics.api.entity.mobs.MagicForlornSummon;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.alexmodguy.alexscaves.server.entity.living.HullbreakerEntity;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericCopyOwnerTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericHurtByTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericOwnerHurtByTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericOwnerHurtTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericProtectOwnerTargetGoal;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity.MoveFunction;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SummonedHullbreaker extends HullbreakerEntity implements MagicForlornSummon {
   private float riddenSpeed;

   public SummonedHullbreaker(EntityType<SummonedHullbreaker> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.xpReward = 0;
      this.riddenSpeed = 1.5F;
   }

   public SummonedHullbreaker(Level level, LivingEntity owner) {
      this(TravelopticsEntities.SUMMONED_HULLBREAKER.get(), level);
      SummonManager.setOwner(this, owner);
   }

   public void registerGoals() {
      super.registerGoals();
      this.targetSelector.getAvailableGoals().removeIf(goal -> goal.getGoal() instanceof HurtByTargetGoal || goal.getGoal() instanceof NearestAttackableTargetGoal);
      this.targetSelector.addGoal(1, new GenericOwnerHurtByTargetGoal(this, this::getSummoner));
      this.targetSelector.addGoal(2, new GenericOwnerHurtTargetGoal(this, this::getSummoner));
      this.targetSelector.addGoal(3, new GenericCopyOwnerTargetGoal(this, this::getSummoner));
      this.targetSelector.addGoal(4, new GenericHurtByTargetGoal(this, entity -> entity == this.getSummoner()).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(5, new GenericProtectOwnerTargetGoal(this, this::getSummoner));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
   }

   public InteractionResult mobInteract(Player pPlayer, InteractionHand pHand) {
      if (this.isVehicle()) {
         return super.mobInteract(pPlayer, pHand);
      } else {
         if (pPlayer == this.getSummoner()) {
            this.doPlayerRide(pPlayer);
         }

         return InteractionResult.sidedSuccess(this.level().isClientSide);
      }
   }

   protected void doPlayerRide(Player pPlayer) {
      if (!this.level().isClientSide) {
         pPlayer.setYRot(this.getYRot());
         pPlayer.setXRot(this.getXRot());
         pPlayer.startRiding(this);
      }
   }

   @Nullable
   public LivingEntity getControllingPassenger() {
      Entity entity = this.getFirstPassenger();
      if (entity instanceof Mob) {
         return (Mob)entity;
      } else {
         entity = this.getFirstPassenger();
         return entity instanceof Player ? (Player)entity : null;
      }
   }

   protected void tickRidden(Player player, Vec3 movementVector) {
      super.tickRidden(player, movementVector);
      this.yRotO = this.getYRot();
      this.setYRot(player.getYRot());
      this.setXRot(player.getXRot());
      this.setRot(this.getYRot(), this.getXRot());
      this.yBodyRot = this.yRotO;
      this.yHeadRot = this.getYRot();
      if (this.isUnderWater()) {
         Vec3 riddenInput = this.getRiddenInput(player, movementVector);
         if (!riddenInput.equals(Vec3.ZERO)) {
            double speed = (double)this.getRiddenSpeed(player);
            Vec3 movement = riddenInput.normalize().scale(speed);
            this.setDeltaMovement(movement);
         } else {
            this.setDeltaMovement(Vec3.ZERO);
         }

         if (!player.hasEffect(MobEffects.WATER_BREATHING)) {
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, false, false, true));
         }
      } else {
         this.setDeltaMovement(Vec3.ZERO);
         if (player.hasEffect(MobEffects.WATER_BREATHING)) {
            player.removeEffect(MobEffects.WATER_BREATHING);
         }
      }
   }

   protected Vec3 getRiddenInput(Player player, Vec3 playerMovementInput) {
      float strafe = player.xxa * 0.5F;
      float forward = player.zza;
      if (forward <= 0.0F) {
         forward *= 0.25F;
      }

      if (this.isUnderWater()) {
         strafe *= 0.3F;
         forward *= 0.3F;
         Vec3 lookDirection = player.getLookAngle().normalize();
         return new Vec3(
            lookDirection.x * (double)forward + lookDirection.z * (double)strafe,
            lookDirection.y * (double)forward,
            lookDirection.z * (double)forward - lookDirection.x * (double)strafe
         );
      } else {
         return Vec3.ZERO;
      }
   }

   public void positionRider(Entity passenger, MoveFunction moveFunction) {
      if (this.isPassengerOfSameVehicle(passenger)) {
         float lowerSeatOffset = -0.3F;
         float forwardOffset = 2.2F;
         Vec3 offset = new Vec3(0.0, (double)lowerSeatOffset, (double)forwardOffset).yRot((float)Math.toRadians((double)(-this.yBodyRot)));
         moveFunction.accept(
            passenger, this.getX() + offset.x, this.getY() + offset.y, this.getZ() + offset.z
         );
      } else {
         super.positionRider(passenger, moveFunction);
      }
   }

   protected float getRiddenSpeed(Player player) {
      return this.isUnderWater() ? (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED) * this.riddenSpeed : 0.0F;
   }

   public boolean isRidingMode() {
      return this.isVehicle() && this.getControllingPassenger() != null;
   }

   public float getStepHeight() {
      return this.isRidingMode() ? 5.0F : super.maxUpStep();
   }

   public void remove(RemovalReason pReason) {
      super.remove(pReason);
   }

   public void die(DamageSource pDamageSource) {
      this.onDeathHelper();
      super.die(pDamageSource);
   }

   public boolean doHurtTarget(Entity pEntity) {
      return Utils.doMeleeAttack(this, pEntity, ((AbstractSpell)TravelopticsSpells.ECHO_OF_THE_ABYSS_SPELL.get()).getDamageSource(this, this.getSummoner()));
   }

   public boolean isAlliedTo(Entity pEntity) {
      return super.isAlliedTo(pEntity) || this.isAlliedHelper(pEntity);
   }

   public void onUnSummon() {
      if (!this.level().isClientSide) {
         MagicManager.spawnParticles(
            this.level(), TravelopticsParticleHelper.WATER_SPARKS, this.getX(), this.getY() + 1.5, this.getZ(), 30, 0.0, 0.0, 0.0, 0.05, false
         );
         this.discard();
      }
   }

   public boolean hurt(DamageSource pSource, float pAmount) {
      return !pSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && this.shouldIgnoreDamage(pSource) ? false : super.hurt(pSource, pAmount);
   }

   protected boolean shouldDespawnInPeaceful() {
      return false;
   }

   public void readAdditionalSaveData(CompoundTag compoundTag) {
      super.readAdditionalSaveData(compoundTag);
      this.riddenSpeed = compoundTag.getFloat("RiddenSpeed");
   }

   public void addAdditionalSaveData(CompoundTag compoundTag) {
      super.addAdditionalSaveData(compoundTag);
      compoundTag.putFloat("RiddenSpeed", this.riddenSpeed);
   }
}
