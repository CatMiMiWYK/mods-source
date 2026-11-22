package com.inolia_zaicek.more_mod_tetra.Register.Effect;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;

public class DamageBufferingBuff extends MobEffect {
   public DamageBufferingBuff() {
      super(MobEffectCategory.BENEFICIAL, 0);
   }

   public List<ItemStack> getCurativeItems() {
      return new ArrayList<>();
   }
}
