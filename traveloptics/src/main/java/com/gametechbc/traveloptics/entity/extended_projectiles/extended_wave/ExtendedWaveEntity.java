package com.gametechbc.traveloptics.entity.extended_projectiles.extended_wave;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.github.alexmodguy.alexscaves.server.entity.item.WaveEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.DeepOneBaseEntity;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class ExtendedWaveEntity extends WaveEntity {
   private float damageAmount;
   private int wetAmplifier = 1;

   public ExtendedWaveEntity(EntityType<ExtendedWaveEntity> entityType, Level level) {
      super(entityType, level);
   }

   public ExtendedWaveEntity(Level level, LivingEntity shooter) {
      super(level, shooter);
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

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         this.modifiedAttackEntities();
      }
   }

   private void modifiedAttackEntities() {
      AABB bashBox = this.getBoundingBox().inflate(0.5, 0.5, 0.5);
      LivingEntity owner = this.getOwner();
      DamageSource damageSource = (DamageSource)(owner instanceof Player
         ? ((AbstractSpell)TravelopticsSpells.TSUNAMI_SPELL.get()).getDamageSource(this, owner)
         : this.damageSources().indirectMagic(this, owner));

      for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, bashBox)) {
         if (!this.isAlliedTo(entity) && !(entity instanceof DeepOneBaseEntity) && (owner == null || !owner.equals(entity) && !owner.isAlliedTo(entity))) {
            DamageSources.applyDamage(entity, this.getDamageAmount(), damageSource);
            entity.addEffect(new MobEffectInstance(TravelopticsEffects.WET, 200, this.getWetAmplifier()));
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
   }

   protected void addAdditionalSaveData(CompoundTag compoundTag) {
      super.addAdditionalSaveData(compoundTag);
      compoundTag.putFloat("DamageAmount", this.damageAmount);
      compoundTag.putInt("WetAmplifier", this.wetAmplifier);
   }
}
