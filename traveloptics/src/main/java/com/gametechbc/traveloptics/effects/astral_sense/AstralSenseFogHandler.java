package com.gametechbc.traveloptics.effects.astral_sense;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import net.minecraft.client.renderer.FogRenderer.FogMode;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent.RenderFog;

@EventBusSubscriber(value = Dist.CLIENT, modid = "traveloptics")
public class AstralSenseFogHandler {
   @SubscribeEvent
   public static void onRenderFog(RenderFog event) {
      if (event.getCamera().getEntity() instanceof LivingEntity livingEntity
            && (livingEntity.hasEffect(TravelopticsEffects.ASTRAL_SENSE)
               || livingEntity.hasEffect(TravelopticsEffects.ASTRAL_SENSE_TREASURE))) {
         float f = 160.0F;
         if (event.getMode() == FogMode.FOG_SKY) {
            event.setNearPlaneDistance(0.0F);
            event.setFarPlaneDistance(f * 0.25F);
         } else {
            event.setNearPlaneDistance(-f * 0.5F);
            event.setFarPlaneDistance(f);
         }

         event.setCanceled(true);
      }
   }
}
