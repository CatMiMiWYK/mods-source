package com.gametechbc.traveloptics.entity.mobs.voidshelf_golem;

import com.gametechbc.traveloptics.entity.mobs.void_tome.VoidTomeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class VoidshelfGolemEntity extends AbstractSpellCastingMob implements Enemy {
   private static final EntityDataAccessor<Boolean> SUMMONED_ENTITY = SynchedEntityData.defineId(VoidshelfGolemEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> CAMOUFLAGE_ENTITY = SynchedEntityData.defineId(VoidshelfGolemEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> ACTIVATED = SynchedEntityData.defineId(VoidshelfGolemEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> SHOW_CANDLE = SynchedEntityData.defineId(VoidshelfGolemEntity.class, EntityDataSerializers.BOOLEAN);
   private int deactivationDelay = 0;
   private boolean hasPlayedFallSound = false;
   private int tomeSpawnCooldown = 200;
   private int tomeSpawnWindup = -1;
   private static final int MAX_VOID_TOMES = 5;
   private static final int VOID_TOME_DETECTION_RADIUS = 28;
   private static final double TOME_LAUNCH_SPEED = 0.4;
   private int totalVoidTomesSpawned = 0;
   private int selfDestructDelay = -1;
   private static final int MAX_VOID_TOMES_SUMMONED = 5;
   private boolean earlySpawnDone = false;
   private int earlySpawnTimer = -1;
   private boolean allowEarlyFirstSpawn = false;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final AnimationController<VoidshelfGolemEntity> animationController = new AnimationController(this, "controller", 10, this::predicate);
   private final RawAnimation idle = RawAnimation.begin().thenLoop("blank");
   private final RawAnimation spawnVoidTome = RawAnimation.begin().thenPlay("spawn_void_tomes");
   private final RawAnimation death = RawAnimation.begin().thenPlay("flying_book_death");
   private RawAnimation animationToPlay = null;

   public VoidshelfGolemEntity(Level pLevel) {
      this(TravelopticsEntities.VOIDSHELF_GOLEM_ENTITY.get(), pLevel);
      this.setPersistenceRequired();
   }

   public VoidshelfGolemEntity(EntityType<VoidshelfGolemEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.setPersistenceRequired();
      this.xpReward = 10;
   }

   public void initiateCastSpell(AbstractSpell spell, int spellLevel) {
   }

   public boolean isSummonedEntity() {
      return (Boolean)this.entityData.get(SUMMONED_ENTITY);
   }

   public void setIsSummoned() {
      this.entityData.set(SUMMONED_ENTITY, true);
   }

   public boolean isCamouflage() {
      return (Boolean)this.entityData.get(CAMOUFLAGE_ENTITY);
   }

   public void setCamouflage(boolean value) {
      this.entityData.set(CAMOUFLAGE_ENTITY, value);
   }

   public boolean isActivated() {
      return (Boolean)this.entityData.get(ACTIVATED);
   }

   public void setActivated(boolean value) {
      this.entityData.set(ACTIVATED, value);
   }

   public boolean shouldShowCandle() {
      return (Boolean)this.entityData.get(SHOW_CANDLE);
   }

   public void setShouldShowCandle(boolean value) {
      this.entityData.set(SHOW_CANDLE, value);
   }

   public void setAllowEarlyFirstSpawn(boolean value) {
      this.allowEarlyFirstSpawn = value;
   }

   public boolean isEarlyFirstSpawnAllowed() {
      return this.allowEarlyFirstSpawn;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(SUMMONED_ENTITY, false);
      builder.define(CAMOUFLAGE_ENTITY, true);
      builder.define(ACTIVATED, false);
      builder.define(SHOW_CANDLE, true);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("TomeCooldown", this.tomeSpawnCooldown);
      tag.putInt("TomeWindup", this.tomeSpawnWindup);
      tag.putBoolean("HasPlayedFallSound", this.hasPlayedFallSound);
      if (this.isSummonedEntity()) {
         tag.putBoolean("summoned", true);
      }

      tag.putBoolean("camouflage", this.isCamouflage());
      tag.putBoolean("ShowCandle", this.shouldShowCandle());
      tag.putInt("TotalVoidTomes", this.totalVoidTomesSpawned);
      tag.putInt("SelfDestructDelay", this.selfDestructDelay);
      tag.putBoolean("Activated", this.isActivated());
      tag.putBoolean("AllowEarlyFirstSpawn", this.allowEarlyFirstSpawn);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.tomeSpawnCooldown = tag.getInt("TomeCooldown");
      this.tomeSpawnWindup = tag.getInt("TomeWindup");
      this.hasPlayedFallSound = tag.getBoolean("HasPlayedFallSound");
      if (tag.getBoolean("summoned")) {
         this.setIsSummoned();
      }

      if (tag.contains("camouflage")) {
         this.setCamouflage(tag.getBoolean("camouflage"));
      }

      if (tag.contains("ShowCandle")) {
         this.setShouldShowCandle(tag.getBoolean("ShowCandle"));
      }

      this.totalVoidTomesSpawned = tag.getInt("TotalVoidTomes");
      this.selfDestructDelay = tag.getInt("SelfDestructDelay");
      this.setActivated(tag.getBoolean("Activated"));
      if (tag.contains("AllowEarlyFirstSpawn")) {
         this.allowEarlyFirstSpawn = tag.getBoolean("AllowEarlyFirstSpawn");
      }
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public static Builder prepareAttributes() {
      return LivingEntity.createLivingAttributes()
         .add(Attributes.ATTACK_DAMAGE, 3.0)
         .add(Attributes.ATTACK_KNOCKBACK, 0.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 100.0)
         .add(Attributes.MAX_HEALTH, 60.0)
         .add(Attributes.FOLLOW_RANGE, 18.0)
         .add(Attributes.MOVEMENT_SPEED, 0.25)
         .add(Attributes.FLYING_SPEED, 0.3)
         .add(AttributeRegistry.SPELL_POWER, 1.0)
         .add(AttributeRegistry.SPELL_RESIST, 1.0);
   }

   private AABB createVoidTomeDetectionAABB() {
      Vec3 pos = this.position();
      double halfSize = 14.0;
      return new AABB(
         pos.x - halfSize, pos.y - halfSize, pos.z - halfSize, pos.x + halfSize, pos.y + halfSize, pos.z + halfSize
      );
   }

   public void tick() {
      super.tick();
      if (this.tickCount % 3 == 0) {
         this.spawnCandleFlames();
      }

      LivingEntity target = this.getTarget();
      boolean hasValidTarget = target != null && target.isAlive();
      if (hasValidTarget) {
         if (!this.earlySpawnDone) {
            if (this.allowEarlyFirstSpawn) {
               if (this.earlySpawnTimer < 0) {
                  this.earlySpawnTimer = 60;
               } else {
                  this.earlySpawnTimer--;
                  if (this.earlySpawnTimer == 0) {
                     this.triggerAnim("shelf_casting", "spawn_void_tomes");
                     this.tomeSpawnWindup = 15;
                     this.earlySpawnDone = true;
                  }
               }
            } else {
               this.earlySpawnDone = true;
            }
         }

         long tomeCount = this.level()
            .getEntitiesOfClass(VoidTomeEntity.class, this.createVoidTomeDetectionAABB())
            .stream()
            .filter(LivingEntity::isAlive)
            .filter(tome -> tome.getClass() == VoidTomeEntity.class)
            .count();
         if (this.isSummonedEntity() && this.totalVoidTomesSpawned >= 5 && this.selfDestructDelay < 0) {
            this.selfDestructDelay = 60;
         }

         if (tomeCount < 5L) {
            if (this.tomeSpawnWindup >= 0) {
               this.tomeSpawnWindup--;
               if (this.tomeSpawnWindup == 0) {
                  this.spawnVoidTome(new Vec3(0.0, 1.45, 1.5));
                  if (this.isSummonedEntity()) {
                     this.totalVoidTomesSpawned++;
                     if (this.totalVoidTomesSpawned >= 5) {
                        this.selfDestructDelay = 60;
                     }
                  }
               }
            } else if (this.earlySpawnDone) {
               this.tomeSpawnCooldown--;
               if (this.tomeSpawnCooldown <= 0) {
                  this.triggerAnim("shelf_casting", "spawn_void_tomes");
                  this.tomeSpawnWindup = 15;
                  int nearbyPlayers = this.getNearbyPlayerCount();
                  int extraPlayers = Math.max(0, nearbyPlayers - 1);
                  int cooldownReduction = extraPlayers * 20;
                  int scaledCooldown = 200 - cooldownReduction;
                  this.tomeSpawnCooldown = Math.max(40, scaledCooldown);
               }
            }
         }
      }

      if (this.isSummonedEntity() && this.selfDestructDelay >= 0) {
         this.selfDestructDelay--;
         if (this.selfDestructDelay == 0) {
            this.discard();
         }
      }
   }

   protected void customServerAiStep() {
      super.customServerAiStep();
      LivingEntity target = this.getTarget();
      boolean hasValidTarget = target != null && target.isAlive();
      if (hasValidTarget) {
         this.deactivationDelay = 10;
         if (!this.isActivated()) {
            this.setActivated(true);
         }
      } else if (this.deactivationDelay > 0) {
         this.deactivationDelay--;
      } else if (this.isActivated()) {
         this.setActivated(false);
         this.earlySpawnDone = false;
         this.earlySpawnTimer = -1;
      }
   }

   private void spawnVoidTome(Vec3 localOffset) {
      VoidTomeEntity tome = new VoidTomeEntity(this.level());
      Vec3 forward = this.getLookAngle().normalize();
      Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
      Vec3 up = new Vec3(0.0, 1.0, 0.0);
      Vec3 worldOffset = forward.scale(localOffset.z).add(right.scale(localOffset.x)).add(up.scale(localOffset.y));
      Vec3 spawnPos = this.position().add(worldOffset);
      tome.setPos(spawnPos);
      tome.setDeltaMovement(forward.scale(0.4));
      if (this.isSummonedEntity()) {
         tome.setIsSummoned();
         tome.setTarget(this.getTarget());
      }

      this.level().addFreshEntity(tome);
   }

   public void spawnCandleFlames() {
      if (this.shouldShowCandle()) {
         Vec3 rootOffset = new Vec3(-0.2, 0.0, 0.0);
         double[][] candleOffsets = new double[][]{{0.25, 2.3, -0.1}, {-0.25, 2.33, -0.1}, {0.2, 2.36, 0.25}, {-0.2, 2.39, 0.25}};
         int index = this.tickCount / 2 % candleOffsets.length;
         double[] offset = candleOffsets[index];
         Vec3 pos = this.position()
            .add(this.getLookAngle().yRot((float) Math.PI).normalize().scale(-0.1))
            .add(rootOffset)
            .add(offset[0], offset[1], offset[2]);
         ParticleOptions particle = this.isCamouflage() ? ParticleHelper.EMBERS : TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE;
         this.level().addParticle(particle, true, pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, amount);
   }

   private int getNearbyPlayerCount() {
      double radius = this.getAttributeValue(Attributes.FOLLOW_RANGE);
      return this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(radius), player -> player.isAlive() && !player.isSpectator()).size();
   }

   protected boolean shouldDropLoot() {
      return super.shouldDropLoot() && !this.isSummonedEntity();
   }

   public boolean shouldDropExperience() {
      return super.shouldDropExperience() && !this.isSummonedEntity();
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return true;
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

   protected void playStepSound(BlockPos pos, BlockState state) {
   }

   @Nullable
   protected SoundEvent getHurtSound(DamageSource p_21239_) {
      return SoundEvents.WOOD_HIT;
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return SoundEvents.WOOD_BREAK;
   }

   public boolean isDrinkingPotion() {
      return false;
   }

   public void startDrinkingPotion() {
   }

   public boolean causeFallDamage(float pFallDistance, float pMultiplier, DamageSource pSource) {
      return false;
   }

   public boolean removeWhenFarAway(double p_21542_) {
      return false;
   }

   public boolean isAlliedTo(Entity pEntity) {
      return super.isAlliedTo(pEntity) || pEntity.getType().is(TravelopticsTags.TEAM_THE_NIGHTWARDEN);
   }

   private PlayState predicate(AnimationState<VoidshelfGolemEntity> event) {
      if (this.animationToPlay != null) {
         event.getController().forceAnimationReset();
         event.getController().setAnimation(this.animationToPlay);
         this.animationToPlay = null;
      }

      if (this.isDeadOrDying()) {
         event.getController().setAnimation(this.death);
      } else {
         event.getController().setAnimation(this.idle);
      }

      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{this.animationController});
      controllers.add(
         new AnimationController[]{
            new AnimationController(this, "shelf_casting", 5, state -> PlayState.STOP).triggerableAnim("spawn_void_tomes", this.spawnVoidTome)
         }
      );
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
