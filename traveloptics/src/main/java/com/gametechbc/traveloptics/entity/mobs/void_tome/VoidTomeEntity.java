package com.gametechbc.traveloptics.entity.mobs.void_tome;

import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.api.particle.SphereParticleManager;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class VoidTomeEntity extends AbstractSpellCastingMob implements Enemy {
   private int castingAnimationTimer = 0;
   private boolean hasPlayedFallSound = false;
   private static final EntityDataAccessor<Boolean> SUMMONED_ENTITY = SynchedEntityData.defineId(VoidTomeEntity.class, EntityDataSerializers.BOOLEAN);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final AnimationController<VoidTomeEntity> animationController = new AnimationController(this, "controller", 10, this::predicate);
   private final RawAnimation casting = RawAnimation.begin().thenPlay("flying_book_cast");
   private final RawAnimation casting_1 = RawAnimation.begin().thenPlay("flying_book_cast_1");
   private final RawAnimation casting_2 = RawAnimation.begin().thenPlay("flying_book_cast_2");
   private final RawAnimation casting_3 = RawAnimation.begin().thenPlay("flying_book_cast_3");
   private final RawAnimation death = RawAnimation.begin().thenPlay("flying_book_death");
   private RawAnimation animationToPlay = null;

   public VoidTomeEntity(Level pLevel) {
      this(TravelopticsEntities.VOID_TOME_ENTITY.get(), pLevel);
   }

   public VoidTomeEntity(EntityType<VoidTomeEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.xpReward = 10;
      this.lookControl = this.createLookControl();
      this.moveControl = this.createMoveControl();
   }

   protected void registerGoals() {
      this.goalSelector
         .addGoal(
            1,
            new VoidTomeComboGoal(this, 1.25, 40, 40)
               .addCombo(
                  1,
                  List.of(
                     (AbstractSpell)SpellRegistry.MAGIC_MISSILE_SPELL.get(),
                     (AbstractSpell)SpellRegistry.MAGIC_MISSILE_SPELL.get(),
                     (AbstractSpell)SpellRegistry.MAGIC_ARROW_SPELL.get()
                  )
               )
               .setComboCooldown(80, 80)
               .setSpellQuality(0.6F, 0.8F)
               .setSingleUseSpell((AbstractSpell)TravelopticsSpells.ORBITAL_VOID_SPELL.get(), 200, 400, 1, 1)
         );
      this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 0.75));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public static Builder prepareAttributes() {
      return LivingEntity.createLivingAttributes()
         .add(Attributes.ATTACK_DAMAGE, 3.0)
         .add(Attributes.ATTACK_KNOCKBACK, 0.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
         .add(Attributes.MAX_HEALTH, 40.0)
         .add(Attributes.FOLLOW_RANGE, 32.0)
         .add(Attributes.MOVEMENT_SPEED, 0.25)
         .add(Attributes.FLYING_SPEED, 0.3)
         .add(AttributeRegistry.SPELL_POWER, 1.0)
         .add(AttributeRegistry.SPELL_RESIST, 1.0);
   }

   @Nullable
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor pLevel, DifficultyInstance pDifficulty, MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData) {
      this.setNoGravity(true);
      return super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData);
   }

   public void tick() {
      super.tick();
      if (this.castingAnimationTimer > 0) {
         this.castingAnimationTimer--;
      }

      if (this.level().isClientSide) {
         if (this.isDeadOrDying()) {
            this.spawnAdditionalParticles(0);
         } else if (this.isCasting()) {
            this.spawnAdditionalParticles(1);
         } else {
            this.spawnPassiveMagicParticles();
         }
      }
   }

   private void spawnPassiveMagicParticles() {
      float time = (float)(this.level().getGameTime() % 360L);
      float rotationSpeed = 6.0F;
      float radius = 1.5F;
      double extraYOffset = 0.5;
      float angle = time * rotationSpeed * (float) (Math.PI / 180.0);
      double offsetX = Math.cos((double)angle) * (double)radius;
      double offsetZ = Math.sin((double)angle) * (double)radius;
      double posY = this.getY() + extraYOffset;
      this.level()
         .addParticle(TravelopticsParticleHelper.LIGHT_PURPLE_GLOWING_ENCHANT, this.getX() + offsetX, posY, this.getZ() + offsetZ, 0.0, 0.0, 0.0);
   }

   private void spawnAdditionalParticles(int type) {
      double radius = 2.5;
      double height = 1.2;
      double angle = Math.random() * 2.0 * Math.PI;
      double distance = Math.random() * radius;
      double xOffset = Math.cos(angle) * distance;
      double zOffset = Math.sin(angle) * distance;
      double yOffset = (Math.random() - 0.5) * height;
      double fromX = this.getX() + xOffset;
      double fromY = this.getY() + 0.5 + yOffset;
      double fromZ = this.getZ() + zOffset;
      double toX = this.getX() - fromX;
      double toY = this.getY() + 0.5 - fromY;
      double toZ = this.getZ() - fromZ;
      double length = Math.sqrt(toX * toX + toY * toY + toZ * toZ);
      double speed = 0.15;
      toX = toX / length * speed;
      toY = toY / length * speed;
      toZ = toZ / length * speed;
      if (type == 0) {
         this.level().addParticle(TravelopticsParticleHelper.LIGHT_PURPLE_GLOWING_ENCHANT, fromX, fromY, fromZ, toX, toY, toZ);
      }

      if (type == 1) {
         this.level().addParticle(TravelopticsParticleHelper.LIGHT_RED_GLOWING_ENCHANT, fromX, fromY, fromZ, toX, toY, toZ);
      }
   }

   protected void customServerAiStep() {
      super.customServerAiStep();
      LivingEntity target = this.getTarget();
      if (target != null) {
         Vec3 direction = target.position().subtract(this.position()).normalize();
         float targetYaw = (float)(Mth.atan2(direction.z, direction.x) * (180.0 / Math.PI)) - 90.0F;
         this.setYRot(Mth.approachDegrees(this.getYRot(), targetYaw, 15.0F));
         this.yBodyRot = this.getYRot();
         this.yHeadRot = this.getYRot();
      }

      if (!this.isInWaterOrBubble()) {
         BlockPos groundPos = this.blockPosition().below();

         while (this.level().isEmptyBlock(groundPos) && groundPos.getY() > this.level().getMinBuildHeight()) {
            groundPos = groundPos.below();
         }

         double groundY = (double)(groundPos.getY() + 1);
         double baseHoverOffset = 3.5;
         double hoverTargetY = groundY + baseHoverOffset;
         double amplitude = 0.25;
         double speed = 0.05;
         double phaseOffset = (double)this.getId() * 7.3;
         hoverTargetY += amplitude * Math.sin(((double)this.tickCount + phaseOffset) * speed);
         double deltaY = hoverTargetY - this.getY();
         if (Math.abs(deltaY) > 0.05) {
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, deltaY * 0.2, motion.z);
         }

         double maxVerticalSpeed = 0.08;
         this.setDeltaMovement(this.getDeltaMovement().x, Mth.clamp(this.getDeltaMovement().y, -maxVerticalSpeed, maxVerticalSpeed), this.getDeltaMovement().z);
      }
   }

   protected void tickDeath() {
      this.deathTime++;
      if (!this.onGround()) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.9, 1.0).add(0.0, -0.4, 0.0));
      } else if (!this.hasPlayedFallSound) {
         this.playSound((SoundEvent)TravelopticsSounds.FLYING_BOOK_DEATH_FALL.get(), 0.6F, 0.8F + this.random.nextFloat() * 0.3F);
         this.hasPlayedFallSound = true;
      }

      switch (this.deathTime) {
         case 50:
            this.playSound((SoundEvent)TravelopticsSounds.FLYING_BOOK_PAGE_TURN.get(), 0.4F, 0.8F + this.random.nextFloat() * 0.3F);
            break;
         case 56:
            this.playSound((SoundEvent)TravelopticsSounds.FLYING_BOOK_PAGE_TURN.get(), 0.4F, 0.8F + this.random.nextFloat() * 0.3F);
            break;
         case 61:
            this.playSound((SoundEvent)TravelopticsSounds.FLYING_BOOK_PAGE_TURN.get(), 0.4F, 0.8F + this.random.nextFloat() * 0.3F);
            break;
         case 68:
            this.playSound((SoundEvent)TravelopticsSounds.FLYING_BOOK_BOOK_CLOSE.get(), 0.7F, 0.8F + this.random.nextFloat() * 0.3F);
      }

      if (this.deathTime == 78) {
         this.remove(RemovalReason.KILLED);
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      boolean result = super.hurt(source, amount);
      if (result && this.isAlive() && Math.random() < 0.4) {
         this.playSound((SoundEvent)TravelopticsSounds.FLYING_BOOK_HURT.get(), 0.6F, 0.8F + this.random.nextFloat() * 0.3F);
      }

      return result;
   }

   protected PathNavigation createNavigation(Level pLevel) {
      FlyingPathNavigation flyingpathnavigation = new FlyingPathNavigation(this, pLevel);
      flyingpathnavigation.setCanOpenDoors(false);
      flyingpathnavigation.setCanFloat(true);
      flyingpathnavigation.setCanPassDoors(true);
      return flyingpathnavigation;
   }

   protected LookControl createLookControl() {
      return new LookControl(this) {
         protected float rotateTowards(float pFrom, float pTo, float pMaxDelta) {
            return super.rotateTowards(pFrom, pTo, pMaxDelta * 2.5F);
         }

         protected boolean resetXRotOnTick() {
            return !VoidTomeEntity.this.isCasting();
         }
      };
   }

   protected FlyingMoveControl createMoveControl() {
      return new FlyingMoveControl(this, 20, true) {
         protected float rotlerp(float sourceAngle, float targetAngle, float maxChange) {
            double dx = this.wantedX - this.mob.getX();
            double dz = this.wantedZ - this.mob.getZ();
            return dx * dx + dz * dz < 0.5 ? sourceAngle : super.rotlerp(sourceAngle, targetAngle, maxChange * 0.25F);
         }
      };
   }

   public void castComplete() {
      super.castComplete();
      int animIndex = this.getRandom().nextInt(4);

      String spellAnim = switch (animIndex) {
         case 1 -> "casting_1";
         case 2 -> "casting_2";
         case 3 -> "casting_3";
         default -> "casting";
      };
      this.triggerAnim("book_casting", spellAnim);
      this.castingAnimationTimer = 10;
      SphereParticleManager.spawnParticles(this.level(), this, 10, ParticleTypes.END_ROD, ParticleDirection.OUTWARD, 3.5);
   }

   public boolean isSummonedEntity() {
      return (Boolean)this.entityData.get(SUMMONED_ENTITY);
   }

   public void setIsSummoned() {
      this.entityData.set(SUMMONED_ENTITY, true);
   }

   protected boolean shouldDropLoot() {
      return super.shouldDropLoot() && !this.isSummonedEntity();
   }

   public boolean shouldDropExperience() {
      return super.shouldDropExperience() && !this.isSummonedEntity();
   }

   public boolean canFreeze() {
      return false;
   }

   public boolean fireImmune() {
      return false;
   }

   public boolean canBeAffected(MobEffectInstance pEffectInstance) {
      return false;
   }

   public boolean dampensVibrations() {
      return true;
   }

   protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
   }

   public boolean isDrinkingPotion() {
      return false;
   }

   public void startDrinkingPotion() {
   }

   public boolean isAlliedTo(Entity entityIn) {
      if (entityIn == this) {
         return true;
      } else if (super.isAlliedTo(entityIn)) {
         return true;
      } else {
         return !entityIn.getType().is(TravelopticsTags.TEAM_THE_NIGHTWARDEN) ? false : this.getTeam() == null && entityIn.getTeam() == null;
      }
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(SUMMONED_ENTITY, false);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("HasPlayedFallSound", this.hasPlayedFallSound);
      if (this.isSummonedEntity()) {
         tag.putBoolean("summoned", true);
      }
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.hasPlayedFallSound = tag.getBoolean("HasPlayedFallSound");
      if (tag.getBoolean("summoned")) {
         this.setIsSummoned();
      }
   }

   private PlayState predicate(AnimationState<VoidTomeEntity> event) {
      if (this.animationToPlay != null) {
         event.getController().forceAnimationReset();
         event.getController().setAnimation(this.animationToPlay);
         this.animationToPlay = null;
      }

      if (this.isDeadOrDying()) {
         event.getController().setAnimation(this.death);
      } else if (event.isMoving()) {
         event.getController().setAnimation(RawAnimation.begin().thenLoop("flying_book_move"));
      } else {
         event.getController().setAnimation(RawAnimation.begin().thenLoop("flying_book_idle"));
      }

      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{this.animationController});
      controllers.add(
         new AnimationController[]{
            new AnimationController(this, "book_casting", 0, state -> PlayState.STOP)
               .triggerableAnim("casting", this.casting)
               .triggerableAnim("casting_1", this.casting_1)
               .triggerableAnim("casting_2", this.casting_2)
               .triggerableAnim("casting_3", this.casting_3)
         }
      );
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
