package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_drop_slam_clone;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.api.particle.AdvancedSphereParticleManager;
import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.NightwardenCloneBase;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.github.L_Ender.cataclysm.init.ModEffect;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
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

public class NightwardenDropSlamCloneEntity extends NightwardenCloneBase implements GeoEntity, AntiMagicSusceptible {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private float hpBasedDamagePercent = 0.0F;
   private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(
      NightwardenDropSlamCloneEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(
      NightwardenDropSlamCloneEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Boolean> MAGIC_DAMAGE_MODE = SynchedEntityData.defineId(
      NightwardenDropSlamCloneEntity.class, EntityDataSerializers.BOOLEAN
   );
   private boolean shouldApplyEffect = false;
   private float downwardSpeed = -0.35F;
   private final RawAnimation SPIN_ANIMATION = RawAnimation.begin().thenLoop("nightwarden_clone_ground_slam");
   private final AnimationController<NightwardenDropSlamCloneEntity> controller = new AnimationController(
      this, "nightwarden_clone_spin_controller", 0, this::animationPredicate
   );

   public NightwardenDropSlamCloneEntity(EntityType<NightwardenDropSlamCloneEntity> pEntityType, Level pLevel) {
      super((EntityType<NightwardenCloneBase>)(EntityType<?>)pEntityType, pLevel);
      this.setNoGravity(true);
   }

   public NightwardenDropSlamCloneEntity(Level level, LivingEntity entityToCopy) {
      this(TravelopticsEntities.NIGHTWARDEN_DROP_SLAM_CLONE.get(), level);
      this.moveTo(entityToCopy.getX(), entityToCopy.getY(), entityToCopy.getZ(), entityToCopy.getYRot(), entityToCopy.getXRot());
      this.setYBodyRot(entityToCopy.yBodyRot);
      this.yBodyRotO = this.yBodyRot;
      this.setYHeadRot(entityToCopy.getYHeadRot());
      this.yHeadRotO = this.yHeadRot;
      this.setSummoner(entityToCopy);
      this.setNoGravity(true);
   }

   public void setShouldApplyEffect(boolean applyEffect) {
      this.shouldApplyEffect = applyEffect;
   }

   public boolean shouldApplyEffect() {
      return this.shouldApplyEffect;
   }

   public void setDownwardSpeed(float speed) {
      this.downwardSpeed = speed;
   }

   public float getDownwardSpeed() {
      return this.downwardSpeed;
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

   public void setDamage(float damage) {
      this.entityData.set(DATA_DAMAGE, damage);
   }

   public float getDamage() {
      return (Float)this.entityData.get(DATA_DAMAGE);
   }

   public boolean isMagicDamageMode() {
      return (Boolean)this.entityData.get(MAGIC_DAMAGE_MODE);
   }

   public void setMagicDamageMode(boolean value) {
      this.entityData.set(MAGIC_DAMAGE_MODE, value);
   }

   public void tick() {
      super.tick();
      Vec3 currentMotion = this.getDeltaMovement();
      this.setDeltaMovement(currentMotion.x, (double)this.downwardSpeed, currentMotion.z);
      this.hasImpulse = true;
      if (this.onGround()) {
         this.triggerImpactLogic();
      }

      if (this.tickCount >= 200) {
         this.discard();
      }
   }

   private void triggerImpactLogic() {
      if (!this.level().isClientSide) {
         LivingEntity owner = this.getSummoner();
         double radius = (double)this.getRadius();
         AABB region = new AABB(
            this.getX() - radius,
            this.getY() - 1.0,
            this.getZ() - radius,
            this.getX() + radius,
            this.getY() + 2.0,
            this.getZ() + radius
         );
         this.level()
            .getEntitiesOfClass(LivingEntity.class, region)
            .stream()
            .filter(entity -> entity.isAlive() && entity != this && entity != owner)
            .filter(entity -> owner == null || !this.isAlly(owner, entity) && !this.isTamed(entity))
            .forEach(
               entity -> {
                  float baseDamage = this.getDamage();
                  float bonusDamage = entity.getMaxHealth() * this.getHpBasedDamagePercent();
                  float totalDamage = baseDamage + bonusDamage;
                  DamageSource source = this.isMagicDamageMode()
                     ? (owner != null ? this.damageSources().indirectMagic(this, owner) : this.damageSources().magic())
                     : this.damageSources().mobAttack(this);
                  entity.hurt(source, totalDamage);
                  if (entity instanceof LivingEntity) {
                     boolean cleansed = this.cleanseBeneficialEffects(entity);
                     if (this.shouldApplyEffect && cleansed) {
                        entity.addEffect(new MobEffectInstance(ModEffect.EFFECTABYSSAL_FEAR, 60, 1));
                     }
                  }
               }
            );
         MagicManager.spawnParticles(
            this.level(),
            new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.ENDER.get()).getTargetingColor(), this.getRadius()),
            this.getX(),
            this.getY() + 0.15F,
            this.getZ(),
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            false
         );
         AdvancedSphereParticleManager.spawnParticles(
            this.level(),
            this.getX(),
            this.getY() + 0.5,
            this.getZ(),
            50,
            (ParticleOptions)TravelopticsParticles.PURPLE_STAR_OUTWARD_PARTICLE.get(),
            ParticleDirection.OUTWARD,
            5.0,
            false
         );
      }

      this.playSound((SoundEvent)TravelopticsSounds.CRIMSON_DESCEND_IMPACT.get(), 0.8F, 1.0F);
      this.discard();
   }

   private boolean cleanseBeneficialEffects(LivingEntity entity) {
      List<Holder<MobEffect>> beneficialEffects = entity.getActiveEffects()
         .stream()
         .map(MobEffectInstance::getEffect)
         .filter(effect -> effect.value().getCategory() == MobEffectCategory.BENEFICIAL)
         .toList();
      if (!beneficialEffects.isEmpty()) {
         Holder<MobEffect> randomEffect = beneficialEffects.get(this.random.nextInt(beneficialEffects.size()));
         entity.removeEffect(randomEffect);
         return true;
      } else {
         return false;
      }
   }

   public void onAntiMagic(MagicData playerMagicData) {
      this.discard();
   }

   @Nullable
   protected SoundEvent getHurtSound(DamageSource pDamageSource) {
      return (SoundEvent)TravelopticsSounds.CRIMSON_DESCEND_IMPACT.get();
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return (SoundEvent)TravelopticsSounds.CRIMSON_DESCEND_IMPACT.get();
   }

   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_RADIUS, 4.0F);
      builder.define(DATA_DAMAGE, 5.0F);
      builder.define(MAGIC_DAMAGE_MODE, false);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putFloat("HpBonusPercent", this.hpBasedDamagePercent);
      tag.putFloat("Radius", this.getRadius());
      tag.putFloat("Damage", this.getDamage());
      tag.putFloat("DownwardSpeed", this.downwardSpeed);
      tag.putBoolean("ShouldApplyEffect", this.shouldApplyEffect);
      tag.putBoolean("MagicDamageMode", this.isMagicDamageMode());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.hpBasedDamagePercent = tag.getFloat("HpBonusPercent");
      if (tag.contains("Radius")) {
         this.setRadius(tag.getFloat("Radius"));
      }

      if (tag.contains("Damage")) {
         this.setDamage(tag.getFloat("Damage"));
      }

      if (tag.contains("DownwardSpeed")) {
         this.downwardSpeed = tag.getFloat("DownwardSpeed");
      }

      if (tag.contains("ShouldApplyEffect")) {
         this.shouldApplyEffect = tag.getBoolean("ShouldApplyEffect");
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

   private PlayState animationPredicate(AnimationState<NightwardenDropSlamCloneEntity> event) {
      event.getController().setAnimation(this.SPIN_ANIMATION);
      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{this.controller});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
