package com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;

public class ArmorHealAndRevival {
   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      LivingEntity livingEntity = event.getAttacked();
      float percentage = (float)MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(livingEntity, EffectGuiStats.armor_heal_Effect);
      float fixedValue = (float)MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(livingEntity, EffectGuiStats.armor_revival_Effect);
      if (percentage > 0.0F || fixedValue > 0.0F) {
         livingEntity.heal(fixedValue + livingEntity.getMaxHealth() * percentage / 100.0F);
      }
   }
}
