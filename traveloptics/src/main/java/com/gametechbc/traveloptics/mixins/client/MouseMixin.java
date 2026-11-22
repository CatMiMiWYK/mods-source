package com.gametechbc.traveloptics.mixins.client;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.world.effect.MobEffect;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MouseHandler.class})
public class MouseMixin {
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   public double accumulatedDX;
   @Shadow
   public double accumulatedDY;

   @Inject(
      method = {"turnPlayer"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void traveloptics$blockDevourMouseInput(CallbackInfo ci) {
      if (this.minecraft.player != null && this.minecraft.player.hasEffect(TravelopticsEffects.ZAEVORATH_DEVOUR)) {
         this.accumulatedDX = 0.0;
         this.accumulatedDY = 0.0;
         ci.cancel();
      }
   }
}
