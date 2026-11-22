package com.gametechbc.traveloptics.api.client;

import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface ScreenBackdrop {
   void render(GuiGraphics var1, int var2, int var3, int var4, int var5, float var6);

   default float scrimStrength() {
      return 0.45F;
   }

   default boolean replacesSurfaceWash() {
      return true;
   }

   default boolean keepEdgeVignette() {
      return true;
   }
}
