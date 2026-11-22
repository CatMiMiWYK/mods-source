package com.gametechbc.traveloptics.effects.casting;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT}
)
public class CastingClientHandler {
   @SubscribeEvent
   public static void onFovModifierEvent(ComputeFovModifierEvent event) {
      Player entity = event.getPlayer();
      if (entity.hasEffect(TravelopticsEffects.CASTING)) {
         event.setNewFovModifier(1.0F);
      }
   }
}
