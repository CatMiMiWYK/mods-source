package com.gametechbc.traveloptics.entity.summons;

import com.gametechbc.traveloptics.api.entity.mobs.MagicForlornSummon;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.entity.living.ForsakenEntity;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericCopyOwnerTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericFollowOwnerGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericHurtByTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericOwnerHurtByTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericOwnerHurtTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericProtectOwnerTargetGoal;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SummonedForsaken extends ForsakenEntity implements MagicForlornSummon {
   private float riddenSpeed;

   public SummonedForsaken(EntityType<SummonedForsaken> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.xpReward = 0;
      this.riddenSpeed = 1.5F;
   }

   public SummonedForsaken(Level level, LivingEntity owner) {
      this(TravelopticsEntities.SUMMONED_FORSAKEN.get(), level);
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
      this.goalSelector.addGoal(7, new GenericFollowOwnerGoal(this, this::getSummoner, 0.9F, 15.0F, 5.0F, false, 25.0F));
      this.goalSelector.addGoal(0, new FloatGoal(this));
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
   }

   protected Vec3 getRiddenInput(Player player, Vec3 playerMovementInput) {
      float strafe = player.xxa * 0.5F;
      float forward = player.zza;
      if (forward <= 0.0F) {
         forward *= 0.25F;
      }

      if (this.isInWater()) {
         strafe *= 0.3F;
         forward *= 0.3F;
      }

      return new Vec3((double)strafe, 0.0, (double)forward);
   }

   protected float getRiddenSpeed(Player player) {
      return (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED) * this.riddenSpeed;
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

   public void readAdditionalSaveData(CompoundTag compoundTag) {
      super.readAdditionalSaveData(compoundTag);
      this.riddenSpeed = compoundTag.getFloat("RiddenSpeed");
   }

   public void addAdditionalSaveData(CompoundTag compoundTag) {
      super.addAdditionalSaveData(compoundTag);
      compoundTag.putFloat("RiddenSpeed", this.riddenSpeed);
   }

   public boolean doHurtTarget(Entity pEntity) {
      return Utils.doMeleeAttack(this, pEntity, ((AbstractSpell)TravelopticsSpells.THE_FORGOTTEN_BEAST_SPELL.get()).getDamageSource(this, this.getSummoner()));
   }

   public boolean isAlliedTo(Entity pEntity) {
      return super.isAlliedTo(pEntity) || this.isAlliedHelper(pEntity);
   }

   public void onUnSummon() {
      if (!this.level().isClientSide) {
         MagicManager.spawnParticles(
            this.level(),
            (ParticleOptions)ACParticleRegistry.UNDERZEALOT_EXPLOSION.get(),
            this.getX(),
            this.getY() + 1.5,
            this.getZ(),
            10,
            0.4,
            0.8,
            0.4,
            0.03,
            false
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
}
