package com.gametechbc.traveloptics.effects;

import com.github.alexmodguy.alexscaves.server.entity.item.DinosaurSpiritEntity;
import com.github.alexmodguy.alexscaves.server.entity.item.DinosaurSpiritEntity.DinosaurType;
import com.github.alexmodguy.alexscaves.server.misc.ACDamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class SpiritDamageHelperEffect extends MobEffect {
   public SpiritDamageHelperEffect() {
      super(MobEffectCategory.BENEFICIAL, 16777215);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      MobEffectInstance effectInstance = entity.getEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this));
      if (effectInstance != null) {
         int duration = effectInstance.getDuration();
         if (duration == 2) {
            this.findAndDamageTremorsaurus(entity, amplifier);
         }
      }
      return true;
   }

   private void findAndDamageTremorsaurus(LivingEntity entity, int amplifier) {
      Level level = entity.level();

      for (DinosaurSpiritEntity dinosaurSpirit : level.getEntitiesOfClass(DinosaurSpiritEntity.class, entity.getBoundingBox().inflate(12.0))) {
         if (dinosaurSpirit.getDinosaurType() == DinosaurType.TREMORSAURUS) {
            for (Entity nearbyEntity : level.getEntitiesOfClass(Entity.class, dinosaurSpirit.getBoundingBox().inflate(3.0))) {
               if (nearbyEntity instanceof LivingEntity && nearbyEntity != entity) {
                  DamageSource damageSource = ACDamageTypes.causeSpiritDinosaurDamage(entity.level().registryAccess(), entity);
                  nearbyEntity.hurt(damageSource, (float)amplifier);
               }
            }
         }
      }
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
