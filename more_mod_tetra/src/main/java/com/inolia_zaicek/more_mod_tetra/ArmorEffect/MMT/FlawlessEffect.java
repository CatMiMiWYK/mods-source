package com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;

public class FlawlessEffect {
   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity) {
         if (MMTEffectHelper.getInstance().getMainHandEffectLevel(livingEntity, EffectGuiStats.flawless_attack_Effect) > 0
            && livingEntity.getMainHandItem().getDamageValue() == 0) {
            event.addNormalMulti((float)MMTEffectHelper.getInstance().getMainHandEffectLevel(livingEntity, EffectGuiStats.flawless_attack_Effect) / 100.0F);
            int currentDamage = livingEntity.getMainHandItem().getDamageValue();
            int newDamage = currentDamage + 1;
            livingEntity.getMainHandItem().setDamageValue(Math.max(0, newDamage));
         } else if (MMTEffectHelper.getInstance().getOffHandEffectLevel(livingEntity, EffectGuiStats.flawless_attack_Effect) > 0
            && livingEntity.getOffhandItem().getDamageValue() == 0) {
            event.addNormalMulti((float)MMTEffectHelper.getInstance().getOffHandEffectLevel(livingEntity, EffectGuiStats.flawless_attack_Effect) / 200.0F);
            int currentDamage = livingEntity.getOffhandItem().getDamageValue();
            int newDamage = currentDamage + 1;
            livingEntity.getOffhandItem().setDamageValue(Math.max(0, newDamage));
         }
      }
   }
}
