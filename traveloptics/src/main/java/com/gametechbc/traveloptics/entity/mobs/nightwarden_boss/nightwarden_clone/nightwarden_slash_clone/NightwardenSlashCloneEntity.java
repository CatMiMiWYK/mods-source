package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_slash_clone;

import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.NightwardenCloneBase;
import com.gametechbc.traveloptics.entity.projectiles.void_slash.VoidSlashProjectile;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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

public class NightwardenSlashCloneEntity extends NightwardenCloneBase implements GeoEntity, AntiMagicSusceptible {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private float hpBasedDamagePercent = 0.0F;
   private float lifestealPercent = 1.0F;
   private static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(NightwardenSlashCloneEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> IS_LEFT_SLASH = SynchedEntityData.defineId(
      NightwardenSlashCloneEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Boolean> MAGIC_DAMAGE_MODE = SynchedEntityData.defineId(
      NightwardenSlashCloneEntity.class, EntityDataSerializers.BOOLEAN
   );
   private final RawAnimation LEFT_ANIMATION = RawAnimation.begin().thenPlay("nightwarden_clone_left_swing");
   private final RawAnimation RIGHT_ANIMATION = RawAnimation.begin().thenPlay("nightwarden_clone_right_swing");
   private final AnimationController<NightwardenSlashCloneEntity> controller = new AnimationController(
      this, "nightwarden_slash_controller", 0, this::animationPredicate
   );

   public NightwardenSlashCloneEntity(EntityType<NightwardenSlashCloneEntity> type, Level level) {
      super((EntityType<NightwardenCloneBase>)(EntityType<?>)type, level);
   }

   public NightwardenSlashCloneEntity(Level level, LivingEntity entityToCopy, boolean isLeftSlash, float yawOffset) {
      this(TravelopticsEntities.NIGHTWARDEN_SLASH_CLONE.get(), level);
      float baseYaw = entityToCopy.getYRot();
      float adjustedYaw = baseYaw + yawOffset;
      this.moveTo(entityToCopy.getX(), entityToCopy.getY(), entityToCopy.getZ(), adjustedYaw, entityToCopy.getXRot());
      this.setYBodyRot(adjustedYaw);
      this.yBodyRotO = adjustedYaw;
      this.setYHeadRot(adjustedYaw);
      this.yHeadRotO = adjustedYaw;
      this.setSummoner(entityToCopy);
      this.setLeftSlash(isLeftSlash);
   }

   public void setHpBasedDamagePercent(float percent) {
      this.hpBasedDamagePercent = percent;
   }

   public float getHpBasedDamagePercent() {
      return this.hpBasedDamagePercent;
   }

   public void setDamage(float damage) {
      this.entityData.set(DATA_DAMAGE, damage);
   }

   public float getDamage() {
      return (Float)this.entityData.get(DATA_DAMAGE);
   }

   public void setLifestealPercent(float percent) {
      this.lifestealPercent = percent;
   }

   public float getLifestealPercent() {
      return this.lifestealPercent;
   }

   public void setLeftSlash(boolean left) {
      this.entityData.set(IS_LEFT_SLASH, left);
   }

   public boolean isLeftSlash() {
      return (Boolean)this.entityData.get(IS_LEFT_SLASH);
   }

   public boolean isMagicDamageMode() {
      return (Boolean)this.entityData.get(MAGIC_DAMAGE_MODE);
   }

   public void setMagicDamageMode(boolean value) {
      this.entityData.set(MAGIC_DAMAGE_MODE, value);
   }

   public void tick() {
      super.tick();
      if (this.tickCount == 2) {
         LivingEntity summoner = this.getSummoner();
         if (summoner != null) {
            VoidSlashProjectile slash = new VoidSlashProjectile(this.level(), summoner);
            Vec3 origin = this.getEyePosition();
            slash.setPos(origin);
            Vec3 look = this.getLookAngle();
            Vec3 modifiedLook = new Vec3(look.x, look.y - 0.05, look.z).normalize();
            slash.shoot(modifiedLook.x, modifiedLook.y, modifiedLook.z, 1.2F, 0.0F);
            slash.setMagicDamageMode(this.isMagicDamageMode());
            slash.setDamage(this.getDamage());
            slash.setLifestealPercent(this.getLifestealPercent());
            this.level().addFreshEntity(slash);
         }
      }

      if (this.tickCount >= 17) {
         this.discard();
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

   public boolean hurt(DamageSource pSource, float pAmount) {
      return false;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_DAMAGE, 5.0F);
      builder.define(IS_LEFT_SLASH, false);
      builder.define(MAGIC_DAMAGE_MODE, false);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putFloat("HpBonusPercent", this.hpBasedDamagePercent);
      tag.putFloat("Damage", this.getDamage());
      tag.putBoolean("IsLeftSlash", this.isLeftSlash());
      tag.putBoolean("MagicDamageMode", this.isMagicDamageMode());
      tag.putFloat("LifestealPercent", this.lifestealPercent);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.hpBasedDamagePercent = tag.getFloat("HpBonusPercent");
      if (tag.contains("Damage")) {
         this.setDamage(tag.getFloat("Damage"));
      }

      if (tag.contains("IsLeftSlash")) {
         this.setLeftSlash(tag.getBoolean("IsLeftSlash"));
      }

      if (tag.contains("MagicDamageMode")) {
         this.setMagicDamageMode(tag.getBoolean("MagicDamageMode"));
      }

      if (tag.contains("LifestealPercent")) {
         this.lifestealPercent = tag.getFloat("LifestealPercent");
      }
   }

   private PlayState animationPredicate(AnimationState<NightwardenSlashCloneEntity> event) {
      event.getController().setAnimation(this.isLeftSlash() ? this.LEFT_ANIMATION : this.RIGHT_ANIMATION);
      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar registrar) {
      registrar.add(new AnimationController[]{this.controller});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
