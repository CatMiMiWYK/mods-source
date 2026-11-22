package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.DamageUp.Iron;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;

public class TOCuriosMagicDamageUp {
   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (ModList.get().isLoaded("irons_spellbooks")) {
         if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
            float effectLevel = (float)MMTCuriosHelper.getInstance().getCuriosEffectLevel(player, EffectGuiStats.curiosMagicDamageUpEffect);
            if (effectLevel > 0.0F
               && event.hurtEvent.getSource().is(ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua_magic")))) {
               event.addIndependentMulti(1.0F + effectLevel / 100.0F);
            }
         } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity playerx) {
            float effectLevel = (float)MMTCuriosHelper.getInstance().getCuriosEffectLevel(playerx, EffectGuiStats.curiosMagicDamageUpEffect);
            if (effectLevel > 0.0F
               && event.hurtEvent.getSource().is(ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua_magic")))) {
               event.addIndependentMulti(1.0F + effectLevel / 100.0F);
            }
         }
      }
   }
}
