package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.ItemModularHandheld;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class StarBurstStreamEventAndEclipseEvent {
   @SubscribeEvent
   public static void aaa(EntityInteract event) {
      Player player = event.getEntity();
      if (InteractionHand.OFF_HAND.equals(event.getHand()) && event.getTarget() instanceof LivingEntity livingEntity) {
         ItemStack offhandItem = player.getOffhandItem();
         if (offhandItem.getItem() instanceof ItemModularHandheld item) {
            int jabLevel = item.getEffectLevel(offhandItem, ItemEffect.jab);
            int starBurstStreamLevel = item.getEffectLevel(offhandItem, EffectGuiStats.starBurstStreamEffect);
            int eclipseLevel = item.getEffectLevel(offhandItem, EffectGuiStats.eclipseEffect);
            int eclipseStarBurstStreamLevel = item.getEffectLevel(offhandItem, EffectGuiStats.eclipseStarBurstStreamEffect);
            if (jabLevel > 0) {
               if (player.getCooldowns().isOnCooldown(offhandItem.getItem())) {
                  return;
               }

               if (starBurstStreamLevel <= 0 && eclipseLevel <= 0 && eclipseStarBurstStreamLevel > 0) {
               }
            }
         }
      }
   }
}
