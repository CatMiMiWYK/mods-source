package com.gametechbc.traveloptics.effects;

import java.util.Collections;
import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class OverloadedEffect extends MobEffect {
   public OverloadedEffect() {
      super(MobEffectCategory.HARMFUL, 0);
   }

   public boolean applyEffectTick(LivingEntity LivingEntityIn, int amplifier) {
      return true;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   public List<ItemStack> getCurativeItems() {
      return Collections.emptyList();
   }
}
