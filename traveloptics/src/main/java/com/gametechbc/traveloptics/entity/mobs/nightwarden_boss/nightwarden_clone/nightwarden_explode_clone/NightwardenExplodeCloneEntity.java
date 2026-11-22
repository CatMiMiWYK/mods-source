package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_explode_clone;

import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.NightwardenCloneBase;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.init.ModEffect;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.api.util.CameraShakeData;
import io.redspace.ironsspellbooks.api.util.CameraShakeManager;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class NightwardenExplodeCloneEntity extends NightwardenCloneBase implements GeoEntity, AntiMagicSusceptible {
   private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(
      NightwardenExplodeCloneEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(
      NightwardenExplodeCloneEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Boolean> IS_SPIN_CLONE = SynchedEntityData.defineId(
      NightwardenExplodeCloneEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Integer> EXPLODE_DELAY_TICKS = SynchedEntityData.defineId(
      NightwardenExplodeCloneEntity.class, EntityDataSerializers.INT
   );
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private float hpBasedDamagePercent = 0.0F;
   private int disappearAnimTick = -1;
   private boolean useMagicDamage = false;
   private final RawAnimation BASIC_ANIMATION = RawAnimation.begin().thenPlay("nightwarden_clone_basic");
   private final RawAnimation SPIN_ANIMATION = RawAnimation.begin().thenPlay("nightwarden_clone_spin_pose");
   private final RawAnimation DISAPPEAR_ANIMATION = RawAnimation.begin().thenPlay("nightwarden_clone_disappear_poof");
   private final AnimationController<NightwardenExplodeCloneEntity> controller = new AnimationController(
      this, "nightwarden_clone_explode_controller", 0, this::animationPredicate
   );
   private final AnimationController<NightwardenExplodeCloneEntity> squeezeController = new AnimationController(this, "disappear", 0, this::disappearPredicate);

   public NightwardenExplodeCloneEntity(EntityType<NightwardenExplodeCloneEntity> pEntityType, Level pLevel) {
      super((EntityType<NightwardenCloneBase>)(EntityType<?>)pEntityType, pLevel);
   }

   public NightwardenExplodeCloneEntity(Level level, LivingEntity entityToCopy, float yawOffset) {
      this(TravelopticsEntities.NIGHTWARDEN_EXPLODE_CLONE.get(), level);
      float baseYaw = entityToCopy.getYRot();
      float adjustedYaw = baseYaw + yawOffset;
      this.moveTo(entityToCopy.getX(), entityToCopy.getY(), entityToCopy.getZ(), adjustedYaw, entityToCopy.getXRot());
      this.setYBodyRot(adjustedYaw);
      this.yBodyRotO = adjustedYaw;
      this.setYHeadRot(adjustedYaw);
      this.yHeadRotO = adjustedYaw;
      this.setSummoner(entityToCopy);
   }

   public void setExplodeDelayTicks(int ticks) {
      this.entityData.set(EXPLODE_DELAY_TICKS, ticks);
   }

   public int getExplodeDelayTicks() {
      return (Integer)this.entityData.get(EXPLODE_DELAY_TICKS);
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

   public void setSpinClone(boolean spin) {
      this.entityData.set(IS_SPIN_CLONE, spin);
   }

   public boolean isSpinClone() {
      return (Boolean)this.entityData.get(IS_SPIN_CLONE);
   }

   public void setMagicDamage(boolean useMagic) {
      this.useMagicDamage = useMagic;
   }

   public boolean isMagicDamage() {
      return this.useMagicDamage;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_RADIUS, 2.0F);
      builder.define(DATA_DAMAGE, 5.0F);
      builder.define(IS_SPIN_CLONE, false);
      builder.define(EXPLODE_DELAY_TICKS, 20);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putFloat("HpBonusPercent", this.hpBasedDamagePercent);
      tag.putFloat("Radius", this.getRadius());
      tag.putFloat("Damage", this.getDamage());
      tag.putBoolean("SpinClone", this.isSpinClone());
      tag.putInt("ExplodeDelay", this.getExplodeDelayTicks());
      tag.putBoolean("UseMagicDamage", this.useMagicDamage);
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

      if (tag.contains("SpinClone")) {
         this.setSpinClone(tag.getBoolean("SpinClone"));
      }

      if (tag.contains("ExplodeDelay")) {
         this.setExplodeDelayTicks(tag.getInt("ExplodeDelay"));
      }

      if (tag.contains("UseMagicDamage")) {
         this.useMagicDamage = tag.getBoolean("UseMagicDamage");
      }
   }

   public void tick() {
      super.tick();
      int explodeDelay = this.getExplodeDelayTicks();
      if (this.tickCount == explodeDelay - 5) {
         this.disappearAnimTick = 0;
      }

      if (this.tickCount == explodeDelay - 1) {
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
            .filter(entity -> entity.isAlive() && entity != owner)
            .filter(entity -> owner == null || !this.isAlly(owner, entity) && !this.isTamed(entity))
            .forEach(
               entity -> {
                  float baseDamage = this.getDamage();
                  float bonusDamage = entity.getMaxHealth() * this.getHpBasedDamagePercent();
                  float totalDamage = baseDamage + bonusDamage;
                  DamageSource source = this.useMagicDamage
                     ? this.damageSources().indirectMagic(this, (Entity)(this.getSummoner() != null ? this.getSummoner() : this))
                     : this.damageSources().mobAttack(this);
                  entity.hurt(source, totalDamage);
                  entity.addEffect(new MobEffectInstance(ModEffect.EFFECTABYSSAL_FEAR, 200, 0, false, false, true));
               }
            );
         if (!this.level().isClientSide) {
            MagicManager.spawnParticles(
               this.level(),
               new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.ENDER.get()).getTargetingColor(), this.getRadius() + 1.5F),
               this.getX(),
               this.getY() + 1.2F,
               this.getZ(),
               1,
               0.0,
               0.0,
               0.0,
               0.0,
               false
            );
            MagicManager.spawnParticles(
               this.level(),
               TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE,
               this.getX(),
               this.getY(),
               this.getZ(),
               50,
               0.4,
               0.8,
               0.4,
               0.03,
               false
            );
            CameraShakeManager.addCameraShake(new CameraShakeData(this.level(), 20, this.position(), this.getRadius()));
         }

         this.playSound((SoundEvent)TravelopticsSounds.ORBITAL_VOID_PULSE.get());
      }

      if (this.tickCount >= explodeDelay) {
         this.discard();
      }
   }

   public void onAntiMagic(MagicData playerMagicData) {
      this.discard();
   }

   @Nullable
   protected SoundEvent getHurtSound(DamageSource pDamageSource) {
      return null;
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return null;
   }

   public boolean hurt(DamageSource pSource, float pAmount) {
      return false;
   }

   private PlayState animationPredicate(AnimationState<NightwardenExplodeCloneEntity> event) {
      event.getController().setAnimation(this.isSpinClone() ? this.SPIN_ANIMATION : this.BASIC_ANIMATION);
      return PlayState.CONTINUE;
   }

   private PlayState disappearPredicate(AnimationState<NightwardenExplodeCloneEntity> event) {
      if (this.disappearAnimTick >= 0) {
         event.getController().setAnimation(this.DISAPPEAR_ANIMATION);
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
