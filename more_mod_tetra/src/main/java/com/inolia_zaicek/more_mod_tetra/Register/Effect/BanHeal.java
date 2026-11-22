package com.inolia_zaicek.more_mod_tetra.Register.Effect;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;

public class BanHeal extends MobEffect {
   public BanHeal() {
      super(MobEffectCategory.NEUTRAL, 0);
   }

   public List<ItemStack> getCurativeItems() {
      return new ArrayList<>();
   }
}
