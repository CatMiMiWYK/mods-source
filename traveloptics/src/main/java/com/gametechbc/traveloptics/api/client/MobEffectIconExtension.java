package com.gametechbc.traveloptics.api.client;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;

@OnlyIn(Dist.CLIENT)
public class MobEffectIconExtension implements IClientMobEffectExtensions {
   private final ResourceLocation icon;

   public MobEffectIconExtension(ResourceLocation icon) {
      this.icon = icon;
   }

   public boolean renderInventoryIcon(
      MobEffectInstance instance, EffectRenderingInventoryScreen<?> screen, GuiGraphics guiGraphics, int x, int y, int blitOffset
   ) {
      guiGraphics.blit(this.icon, x, y + 7, 0.0F, 0.0F, 18, 18, 18, 18);
      return true;
   }

   public boolean renderGuiIcon(MobEffectInstance instance, Gui gui, GuiGraphics guiGraphics, int x, int y, float z, float alpha) {
      guiGraphics.blit(this.icon, x + 3, y + 3, 0.0F, 0.0F, 18, 18, 18, 18);
      return true;
   }
}
