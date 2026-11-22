package com.gametechbc.traveloptics.effects.nullflare;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class NullflareIceEffect extends MobEffect {
   public NullflareIceEffect() {
      super(MobEffectCategory.HARMFUL, 65535);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level().isClientSide() && entity.canFreeze()) {
         int freezeIncrease = (amplifier + 1) * 2;
         entity.setTicksFrozen(entity.getTicksFrozen() + freezeIncrease);
      }
      return true;
   }

   public void removeAttributeModifiers(LivingEntity entity) {
      super.removeAttributeModifiers(entity.getAttributes());
      if (!entity.level().isClientSide()) {
         entity.setTicksFrozen(0);
      }
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
