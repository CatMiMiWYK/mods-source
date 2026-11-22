package com.gametechbc.traveloptics.entity.extended_projectiles.extended_wave;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.github.alexmodguy.alexscaves.server.entity.item.WaveEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.DeepOneBaseEntity;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class ReturningWaveEntity extends WaveEntity {
   private static final EntityDataAccessor<Boolean> IS_RETURNING = SynchedEntityData.defineId(ReturningWaveEntity.class, EntityDataSerializers.BOOLEAN);
   private float damageAmount;
   private int wetAmplifier = 1;
   private boolean hasSpawnedReturn = false;

   public ReturningWaveEntity(EntityType<ReturningWaveEntity> entityType, Level level) {
      super(entityType, level);
   }

   public ReturningWaveEntity(Level level, LivingEntity shooter) {
      super(level, shooter);
   }

   public ReturningWaveEntity(Level level, LivingEntity shooter, boolean isReturning) {
      super(level, shooter);
      this.setReturning(isReturning);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(IS_RETURNING, false);
   }

   public void setDamageAmount(float damageAmount) {
      this.damageAmount = damageAmount;
   }

   public float getDamageAmount() {
      return this.damageAmount;
   }

   public int getWetAmplifier() {
      return this.wetAmplifier;
   }

   public void setWetAmplifier(int wetAmplifier) {
      this.wetAmplifier = wetAmplifier;
   }

   public boolean isReturning() {
      return (Boolean)this.entityData.get(IS_RETURNING);
   }

   public void setReturning(boolean returning) {
      this.entityData.set(IS_RETURNING, returning);
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         this.modifiedAttackEntities();
         if (!this.isReturning() && !this.hasSpawnedReturn && this.shouldSpawnReturnWave()) {
            this.spawnReturnWave();
            this.hasSpawnedReturn = true;
         }
      }
   }

   private boolean shouldSpawnReturnWave() {
      return this.activeWaveTicks > this.getLifespan() - 1 || this.activeWaveTicks > 9 && this.getDeltaMovement().horizontalDistance() < 0.04 || this.isSlamming();
   }

   private void spawnReturnWave() {
      if (!this.level().isClientSide && this.getOwner() != null) {
         ReturningWaveEntity returnWave = new ReturningWaveEntity(this.level(), this.getOwner(), true);
         returnWave.setPos(this.getX(), this.getY(), this.getZ());
         float reverseYaw = this.getYRot() + 180.0F;
         returnWave.setYRot(reverseYaw);
         returnWave.setDamageAmount(this.getDamageAmount());
         returnWave.setWetAmplifier(this.getWetAmplifier());
         returnWave.setWaveScale(this.getWaveScale());
         returnWave.setLifespan(this.getLifespan());
         this.level().addFreshEntity(returnWave);
      }
   }

   private void modifiedAttackEntities() {
      AABB bashBox = this.getBoundingBox().inflate(0.5, 0.5, 0.5);

      for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, bashBox)) {
         if (!this.isAlliedTo(entity)
            && !(entity instanceof DeepOneBaseEntity)
            && (this.getOwner() == null || !this.getOwner().equals(entity) && !this.getOwner().isAlliedTo(entity))) {
            DamageSources.applyDamage(
               entity, this.getDamageAmount(), ((AbstractSpell)TravelopticsSpells.TSUNAMI_SPELL.get()).getDamageSource(this, this.getOwner())
            );
            if (this.isReturning()) {
               entity.addEffect(new MobEffectInstance(TravelopticsEffects.WET, 400, this.getWetAmplifier(), false, false, true));
            } else {
               entity.addEffect(new MobEffectInstance(TravelopticsEffects.WET, 200, this.getWetAmplifier(), false, false, true));
            }
         }
      }
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("DamageAmount")) {
         this.damageAmount = tag.getFloat("DamageAmount");
      }

      if (tag.contains("WetAmplifier", 3)) {
         this.wetAmplifier = tag.getInt("WetAmplifier");
      }

      if (tag.contains("IsReturning")) {
         this.setReturning(tag.getBoolean("IsReturning"));
      }

      if (tag.contains("HasSpawnedReturn")) {
         this.hasSpawnedReturn = tag.getBoolean("HasSpawnedReturn");
      }
   }

   protected void addAdditionalSaveData(CompoundTag compoundTag) {
      super.addAdditionalSaveData(compoundTag);
      compoundTag.putFloat("DamageAmount", this.damageAmount);
      compoundTag.putInt("WetAmplifier", this.wetAmplifier);
      compoundTag.putBoolean("IsReturning", this.isReturning());
      compoundTag.putBoolean("HasSpawnedReturn", this.hasSpawnedReturn);
   }
}
