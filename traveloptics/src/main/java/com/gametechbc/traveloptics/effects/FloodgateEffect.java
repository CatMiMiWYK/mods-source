package com.gametechbc.traveloptics.effects;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class FloodgateEffect extends MobEffect {
   public FloodgateEffect() {
      super(MobEffectCategory.BENEFICIAL, 65280);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      return true;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return false;
   }

   public static float applyDamageCap(LivingEntity entity, float originalDamage) {
      if (entity.hasEffect(TravelopticsEffects.FLOODGATE_EFFECT)) {
         double maxHealth = (double)entity.getMaxHealth();
         double damageCap = maxHealth * 0.3;
         if ((double)originalDamage > damageCap) {
            return (float)damageCap;
         }
      }

      return originalDamage;
   }
}
