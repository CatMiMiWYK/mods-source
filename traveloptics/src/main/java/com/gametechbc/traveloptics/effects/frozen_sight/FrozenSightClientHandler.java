package com.gametechbc.traveloptics.effects.frozen_sight;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT}
)
public class FrozenSightClientHandler {
   private static float lockedYaw;
   private static float lockedPitch;
   private static boolean isLocked = false;

   @SubscribeEvent
   public static void onRenderLevelStage(RenderLevelStageEvent event) {
      Minecraft minecraft = Minecraft.getInstance();
      Player player = minecraft.player;
      if (player != null) {
         MobEffectInstance effectInstance = player.getEffect(TravelopticsEffects.FROZEN_SIGHT);
         if (effectInstance != null) {
            if (!isLocked) {
               lockedYaw = player.getYRot();
               lockedPitch = player.getXRot();
               isLocked = true;
            }

            player.setYRot(lockedYaw);
            player.setXRot(lockedPitch);
         } else {
            isLocked = false;
         }
      }
   }
}
