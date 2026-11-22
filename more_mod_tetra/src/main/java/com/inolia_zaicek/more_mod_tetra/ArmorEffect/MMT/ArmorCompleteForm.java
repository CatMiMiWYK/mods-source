package com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;

public class ArmorCompleteForm {
   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      LivingEntity livingEntity = event.getAttacker();
      float effectLevel = (float)MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(livingEntity, EffectGuiStats.armor_complete_form_Effect);
      float mhp = livingEntity.getMaxHealth();
      float hp = livingEntity.getHealth();
      float dhp = (mhp - hp) / mhp;
      if (effectLevel > 0.0F && hp > 0.0F) {
         event.addNormalMulti(dhp * (effectLevel / 100.0F));
      }
   }
}
