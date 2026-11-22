package com.gametechbc.traveloptics.entity.extended_projectiles;

import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.github.L_Ender.cataclysm.entity.projectile.Wither_Homing_Missile_Entity;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class ExtendedWitherHomingMissileEntity extends Wither_Homing_Missile_Entity {
   private static final EntityDataAccessor<Float> EXTENDED_DAMAGE = SynchedEntityData.defineId(
      ExtendedWitherHomingMissileEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Boolean> USE_MAGIC_DAMAGE = SynchedEntityData.defineId(
      ExtendedWitherHomingMissileEntity.class, EntityDataSerializers.BOOLEAN
   );

   public ExtendedWitherHomingMissileEntity(EntityType<ExtendedWitherHomingMissileEntity> entityType, Level level) {
      super(entityType, level);
   }

   public ExtendedWitherHomingMissileEntity(EntityType<? extends Wither_Homing_Missile_Entity> type, double x, double y, double z, Vec3 vec3, Level level) {
      super(type, x, y, z, vec3, level);
   }

   public ExtendedWitherHomingMissileEntity(LivingEntity owner, Vec3 vec3, Level level, float damage, LivingEntity target) {
      super(owner, vec3, level, damage, target);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(EXTENDED_DAMAGE, 3.0F);
      builder.define(USE_MAGIC_DAMAGE, true);
   }

   public float getExtendedHomingMissilesDamage() {
      return (Float)this.entityData.get(EXTENDED_DAMAGE);
   }

   public void setExtendedHomingMissilesDamage(float damage) {
      this.entityData.set(EXTENDED_DAMAGE, damage);
   }

   public boolean shouldDealMagicDamage() {
      return (Boolean)this.entityData.get(USE_MAGIC_DAMAGE);
   }

   public void setShouldDealMagicDamage(boolean value) {
      this.entityData.set(USE_MAGIC_DAMAGE, value);
   }

   protected void onHitEntity(EntityHitResult result) {
      super.onHitEntity(result);
      if (!this.level().isClientSide) {
         Entity target = result.getEntity();
         float totalDamage = this.getExtendedHomingMissilesDamage();
         if (target instanceof LivingEntity livingTarget) {
            if (this.shouldDealMagicDamage()) {
               target.hurt(this.damageSources().magic(), totalDamage);
            } else {
               DamageSources.applyDamage(
                  livingTarget, totalDamage, ((AbstractSpell)TravelopticsSpells.RAPID_LASER_SPELL.get()).getDamageSource(this, this.getOwner())
               );
            }

            livingTarget.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0));
         }

         this.level().explode(this, this.getX(), this.getY(), this.getZ(), 1.0F, false, ExplosionInteraction.NONE);
         this.discard();
      }
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putFloat("ExtendedHomingMissilesDamage", this.getExtendedHomingMissilesDamage());
      tag.putBoolean("ShouldDealMagicDamage", this.shouldDealMagicDamage());
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("ExtendedHomingMissilesDamage")) {
         this.setExtendedHomingMissilesDamage(tag.getFloat("ExtendedHomingMissilesDamage"));
      }

      if (tag.contains("ShouldDealMagicDamage")) {
         this.setShouldDealMagicDamage(tag.getBoolean("ShouldDealMagicDamage"));
      }
   }
}
