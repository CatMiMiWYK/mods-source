package com.gametechbc.traveloptics.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class ZaevorathDevourEffect extends MobEffect {
   public ZaevorathDevourEffect() {
      super(MobEffectCategory.HARMFUL, 8388736);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      entity.setOnGround(false);
      return true;
   }
}
