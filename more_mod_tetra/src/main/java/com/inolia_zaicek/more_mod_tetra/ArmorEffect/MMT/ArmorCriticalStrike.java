package com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Random;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

public class ArmorCriticalStrike {
   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
         float chance = (float)MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(player, EffectGuiStats.curiosCriticalStrikeEffect);
         float damage = MMTEffectHelper.getInstance().getAllArmorSumEffectEfficiency(player, EffectGuiStats.curiosCriticalStrikeEffect);
         Random random = new Random();
         if (chance > 0.0F && (float)random.nextInt(100) <= chance) {
            event.addIndependentMulti(1.0F + damage / 100.0F);
         }
      } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity playerx) {
         float chance = (float)MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(playerx, EffectGuiStats.curiosCriticalStrikeEffect);
         float damage = MMTEffectHelper.getInstance().getAllArmorSumEffectEfficiency(playerx, EffectGuiStats.curiosCriticalStrikeEffect);
         Random random = new Random();
         if (chance > 0.0F && (float)random.nextInt(100) <= chance) {
            event.addIndependentMulti(1.0F + damage / 100.0F);
         }
      }
   }
}
