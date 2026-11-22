package com.inolia_zaicek.more_mod_tetra.Effect.MMT;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;

public class ReverseMirrorHurt {
   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.getAttacked() != null) {
         LivingEntity player = event.getAttacked();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.reverseMirrorEffect);
         if (effectLevel > 1 && event.hurtEvent.getSource().is(DamageTypeTags.WITCH_RESISTANT_TO)) {
            event.addIndependentMulti(1.0F - (float)effectLevel * 0.1F);
         }
      }
   }
}
