package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_spin_clone;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import java.util.Collections;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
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

public class NightwardenSpinCloneEntity extends LivingEntity implements GeoEntity, AntiMagicSusceptible {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private float hpBasedDamagePercent = 0.0F;
   private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(NightwardenSpinCloneEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(NightwardenSpinCloneEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> MAGIC_DAMAGE_MODE = SynchedEntityData.defineId(
      NightwardenSpinCloneEntity.class, EntityDataSerializers.BOOLEAN
   );
   private int age = 0;
   private int maxAge = 100;
   private boolean playedSqueezeAnimation = false;
   private float forwardSpeed = 0.25F;
   private boolean shouldMoveForward = true;
   private UUID summonerUUID;
   private LivingEntity cachedSummoner;
   private final RawAnimation SPIN_ANIMATION = RawAnimation.begin().thenLoop("nightwarden_clone_spin");
   private final AnimationController<NightwardenSpinCloneEntity> controller = new AnimationController(
      this, "nightwarden_clone_spin_controller", 0, this::animationPredicate
   );
   private final RawAnimation SQUEEZE_ANIMATION = RawAnimation.begin().thenPlay("nightwarden_clone_disappear_squeeze");
   private final AnimationController<NightwardenSpinCloneEntity> squeezeController = new AnimationController(
      this, "nightwarden_clone_squeeze_controller", 0, this::squeezeAnimationPredicate
   );

   public NightwardenSpinCloneEntity(EntityType<NightwardenSpinCloneEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public NightwardenSpinCloneEntity(Level level, LivingEntity entityToCopy, float yawOffset) {
      this(TravelopticsEntities.NIGHTWARDEN_SPIN_CLONE.get(), level);
      float baseYaw = entityToCopy.getYRot();
      float adjustedYaw = baseYaw + yawOffset;
      this.moveTo(entityToCopy.getX(), entityToCopy.getY(), entityToCopy.getZ(), adjustedYaw, entityToCopy.getXRot());
      this.setYBodyRot(adjustedYaw);
      this.yBodyRotO = adjustedYaw;
      this.setYHeadRot(adjustedYaw);
      this.yHeadRotO = adjustedYaw;
      this.setSummoner(entityToCopy);
   }

   public void setMovementSpeed(float speed) {
      this.forwardSpeed = speed;
   }

   public float getMovementSpeed() {
      return this.forwardSpeed;
   }

   public void setShouldMoveForward(boolean shouldMove) {
      this.shouldMoveForward = shouldMove;
   }

   public boolean shouldMoveForward() {
      return this.shouldMoveForward;
   }

   public int getAge() {
      return this.age;
   }

   public void setAge(int age) {
      this.age = age;
   }

   public int getMaxAge() {
      return this.maxAge;
   }

   public void setMaxAge(int maxAge) {
      this.maxAge = maxAge;
   }

   public void setHpBasedDamagePercent(float percent) {
      this.hpBasedDamagePercent = percent;
   }

   public float getHpBasedDamagePercent() {
      return this.hpBasedDamagePercent;
   }

   public void setRadius(float radius) {
      this.entityData.set(DATA_RADIUS, radius);
   }

   public float getRadius() {
      return (Float)this.entityData.get(DATA_RADIUS);
   }

   public boolean isMagicDamageMode() {
      return (Boolean)this.entityData.get(MAGIC_DAMAGE_MODE);
   }

   public void setMagicDamageMode(boolean value) {
      this.entityData.set(MAGIC_DAMAGE_MODE, value);
   }

   public void setDamage(float damage) {
      this.entityData.set(DATA_DAMAGE, damage);
   }

   public float getDamage() {
      return (Float)this.entityData.get(DATA_DAMAGE);
   }

   public void setSummoner(@Nullable LivingEntity owner) {
      if (owner != null) {
         this.summonerUUID = owner.getUUID();
         this.cachedSummoner = owner;
      }
   }

   public LivingEntity getSummoner() {
      if (this.cachedSummoner != null && this.cachedSummoner.isAlive()) {
         return this.cachedSummoner;
      } else if (this.summonerUUID != null && this.level() instanceof ServerLevel) {
         if (((ServerLevel)this.level()).getEntity(this.summonerUUID) instanceof LivingEntity livingEntity) {
            this.cachedSummoner = livingEntity;
         }

         return this.cachedSummoner;
      } else {
         return null;
      }
   }

   public void tick() {
      super.tick();
      this.age++;
      if (this.shouldMoveForward) {
         Vec3 forward = this.getLookAngle().normalize().scale((double)this.forwardSpeed);
         this.setDeltaMovement(forward.x, this.getDeltaMovement().y, forward.z);
         this.hasImpulse = true;
      }

      if (this.tickCount % 5 == 0) {
         LivingEntity owner = this.getSummoner();
         double radius = (double)this.getRadius();
         AABB region = new AABB(
            this.getX() - radius,
            this.getY() - radius,
            this.getZ() - radius,
            this.getX() + radius,
            this.getY() + radius,
            this.getZ() + radius
         );
         this.level()
            .getEntitiesOfClass(LivingEntity.class, region)
            .stream()
            .filter(entity -> entity.isAlive() && entity != this && entity != owner)
            .filter(entity -> owner == null || !this.isAlly(owner, entity) && !this.isTamed(entity))
            .forEach(entity -> {
               float baseDamage = this.getDamage();
               float bonusDamage = entity.getMaxHealth() * this.getHpBasedDamagePercent();
               float totalDamage = baseDamage + bonusDamage;
               DamageSource source;
               if (this.isMagicDamageMode()) {
                  source = owner != null ? this.damageSources().indirectMagic(this, owner) : this.damageSources().magic();
               } else {
                  source = this.damageSources().mobAttack(this);
               }

               entity.hurt(source, totalDamage);
            });
         if (!this.level().isClientSide) {
            MagicManager.spawnParticles(
               this.level(),
               new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.ENDER.get()).getTargetingColor(), this.getRadius()),
               this.getX(),
               this.getY() + 0.165F,
               this.getZ(),
               1,
               0.0,
               0.0,
               0.0,
               0.0,
               false
            );
         }

         this.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_SWING.get(), 1.0F, 1.0F);
      }

      if (!this.playedSqueezeAnimation && this.age >= this.maxAge - 5) {
         this.playedSqueezeAnimation = true;
      }

      if (this.age >= this.maxAge) {
         this.discard();
      }
   }

   public Iterable<ItemStack> getArmorSlots() {
      return Collections.singleton(ItemStack.EMPTY);
   }

   public ItemStack getItemBySlot(EquipmentSlot pSlot) {
      return ItemStack.EMPTY;
   }

   public void setItemSlot(EquipmentSlot pSlot, ItemStack pStack) {
   }

   public HumanoidArm getMainArm() {
      return HumanoidArm.RIGHT;
   }

   public void onAntiMagic(MagicData playerMagicData) {
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public boolean isPickable() {
      return true;
   }

   public boolean canBeAffected(MobEffectInstance effect) {
      return false;
   }

   public boolean shouldShowName() {
      return false;
   }

   @Nullable
   protected SoundEvent getHurtSound(DamageSource pDamageSource) {
      return (SoundEvent)TravelopticsSounds.CRIMSON_DESCEND_IMPACT.get();
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return (SoundEvent)TravelopticsSounds.CRIMSON_DESCEND_IMPACT.get();
   }

   public boolean hurt(DamageSource pSource, float pAmount) {
      if (!this.level().isClientSide && !this.isInvulnerableTo(pSource)) {
         this.discard();
         return true;
      } else {
         return false;
      }
   }

   private boolean isAlly(LivingEntity owner, LivingEntity target) {
      return owner.getTeam() != null && owner.getTeam().isAlliedTo(target.getTeam());
   }

   private boolean isTamed(LivingEntity target) {
      return target instanceof TamableAnimal tamableAnimal ? tamableAnimal.isTame() : false;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_RADIUS, 4.0F);
      builder.define(DATA_DAMAGE, 5.0F);
      builder.define(MAGIC_DAMAGE_MODE, false);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putFloat("HpBonusPercent", this.hpBasedDamagePercent);
      tag.putFloat("Radius", this.getRadius());
      tag.putFloat("Damage", this.getDamage());
      tag.putInt("Age", this.getAge());
      tag.putInt("MaxAge", this.getMaxAge());
      tag.putFloat("ForwardSpeed", this.forwardSpeed);
      tag.putBoolean("ShouldMoveForward", this.shouldMoveForward);
      if (this.summonerUUID != null) {
         tag.putUUID("Summoner", this.summonerUUID);
      }

      tag.putBoolean("MagicDamageMode", this.isMagicDamageMode());
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.hpBasedDamagePercent = tag.getFloat("HpBonusPercent");
      if (tag.contains("Age")) {
         this.age = tag.getInt("Age");
      }

      if (tag.contains("MaxAge")) {
         this.maxAge = tag.getInt("MaxAge");
      }

      if (tag.contains("ForwardSpeed")) {
         this.forwardSpeed = tag.getFloat("ForwardSpeed");
      }

      if (tag.contains("ShouldMoveForward")) {
         this.shouldMoveForward = tag.getBoolean("ShouldMoveForward");
      }

      if (tag.contains("Radius")) {
         this.setRadius(tag.getFloat("Radius"));
      }

      if (tag.contains("Damage")) {
         this.setDamage(tag.getFloat("Damage"));
      }

      if (tag.hasUUID("Summoner")) {
         this.summonerUUID = tag.getUUID("Summoner");
      }

      if (tag.contains("MagicDamageMode")) {
         this.setMagicDamageMode(tag.getBoolean("MagicDamageMode"));
      }
   }

   public static Builder prepareAttributes() {
      return LivingEntity.createLivingAttributes()
         .add(Attributes.ATTACK_DAMAGE, 0.0)
         .add(Attributes.MAX_HEALTH, 1.0)
         .add(Attributes.FOLLOW_RANGE, 0.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 100.0)
         .add(Attributes.MOVEMENT_SPEED, 0.0);
   }

   private PlayState animationPredicate(AnimationState<NightwardenSpinCloneEntity> event) {
      event.getController().setAnimation(this.SPIN_ANIMATION);
      return PlayState.CONTINUE;
   }

   private PlayState squeezeAnimationPredicate(AnimationState<NightwardenSpinCloneEntity> event) {
      if (this.playedSqueezeAnimation) {
         event.getController().setAnimation(this.SQUEEZE_ANIMATION);
         return PlayState.CONTINUE;
      } else {
         return PlayState.STOP;
      }
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{this.controller});
      controllerRegistrar.add(new AnimationController[]{this.squeezeController});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
