package com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

public class ArmorLastAndFinalStand {
   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity) {
         float effectLevelN = (float)MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(livingEntity, EffectGuiStats.armor_final_stand_Effect);
         float effectLevelD = MMTEffectHelper.getInstance().getAllArmorSumEffectEfficiency(livingEntity, EffectGuiStats.armor_final_stand_Effect);
         float mhp = livingEntity.getMaxHealth();
         float hp = livingEntity.getHealth();
         float dhp = (mhp - hp) / mhp;
         float dEffect = 1.0F - effectLevelD / 100.0F;
         float finalDhp = Math.min(1.0F, (dhp - dEffect) / dEffect);
         if (effectLevelN > 0.0F && hp > 0.0F) {
            event.addNormalMulti(finalDhp * (effectLevelN / 100.0F));
         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGH
   )
   public static void hurt(LivingIncomingDamageEvent event) {
      if (event.getEntity() != null) {
         LivingEntity livingEntity = event.getEntity();
         float effectLevel = (float)MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(livingEntity, EffectGuiStats.armor_last_stand_Effect);
         float effectEfficiency = MMTEffectHelper.getInstance().getAllArmorSumEffectEfficiency(livingEntity, EffectGuiStats.armor_last_stand_Effect);
         float mhp = livingEntity.getMaxHealth();
         float hp = livingEntity.getHealth();
         float dhp = (mhp - hp) / mhp;
         float dEffect = 1.0F - effectEfficiency / 100.0F;
         float finalDhp = Math.min(1.0F, (dhp - dEffect) / dEffect);
         if (effectLevel > 0.0F && hp > 0.0F) {
            event.setAmount(event.getAmount() * (1.0F - finalDhp * (effectLevel / 100.0F)));
         }
      }
   }
}
