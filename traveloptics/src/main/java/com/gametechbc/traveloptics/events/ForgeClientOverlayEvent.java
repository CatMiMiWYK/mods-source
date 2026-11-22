package com.gametechbc.traveloptics.events;

import com.gametechbc.traveloptics.config.ClientConfig;
import com.gametechbc.traveloptics.entity.visual.TOScreenFlashEntity;
import com.gametechbc.traveloptics.overlay.ReversalOverlay;
import com.gametechbc.traveloptics.overlay.ScreenEffectOverlayHelper;
import com.gametechbc.traveloptics.overlay.SpectralBlinkActivationOverlay;
import com.gametechbc.traveloptics.overlay.SpectralBlinkOverlay;
import com.gametechbc.traveloptics.overlay.armor_overlay.AbyssalHideOverlay;
import com.gametechbc.traveloptics.overlay.armor_overlay.DarknessOverlay;
import com.gametechbc.traveloptics.overlay.armor_overlay.PhantomRageOverlay;
import com.gametechbc.traveloptics.overlay.armor_overlay.PlasmaFuelOverlay;
import com.gametechbc.traveloptics.overlay.armor_overlay.PrimordialCrestOverlay;
import com.gametechbc.traveloptics.overlay.armor_overlay.RiptideSovereignOverlay;
import com.gametechbc.traveloptics.overlay.armor_overlay.TectonicCrestOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Post;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT}
)
public class ForgeClientOverlayEvent {
   @SubscribeEvent
   @OnlyIn(Dist.CLIENT)
   public static void onRenderOverlay(Post event) {
      Player player = Minecraft.getInstance().player;
      if (player != null && !Minecraft.getInstance().isPaused()) {
         GuiGraphics guiGraphics = event.getGuiGraphics();
         if (event.getName() == VanillaGuiLayers.CROSSHAIR && (Boolean)ClientConfig.activateScreenFlash.get()) {
            float delta = Minecraft.getInstance().getTimer().getGameTimeDeltaTicks();
            processScreenFlashEffects(player, delta, guiGraphics);
         }

         int screenWidth = net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScaledWidth();
         int screenHeight = net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScaledHeight();
         DarknessOverlay.render(guiGraphics, player, screenWidth, screenHeight);
         TectonicCrestOverlay.render(guiGraphics, player, screenWidth, screenHeight);
         PrimordialCrestOverlay.render(guiGraphics, player, screenWidth, screenHeight);
         PlasmaFuelOverlay.render(guiGraphics, player, screenWidth, screenHeight);
         AbyssalHideOverlay.render(guiGraphics, player, screenWidth, screenHeight);
         PhantomRageOverlay.render(guiGraphics, player, screenWidth, screenHeight);
         RiptideSovereignOverlay.render(guiGraphics, player, screenWidth, screenHeight);
         SpectralBlinkOverlay.renderOverlay(guiGraphics, player, screenWidth, screenHeight);
         SpectralBlinkActivationOverlay.renderOverlay(guiGraphics, player, screenWidth, screenHeight);
         ReversalOverlay.renderOverlay(guiGraphics, player, screenWidth, screenHeight);
      }
   }

   @SubscribeEvent
   @OnlyIn(Dist.CLIENT)
   public static void onRenderArmorXpBars(Pre event) {
      if (event.getName() == VanillaGuiLayers.EXPERIENCE_BAR) {
         Player player = Minecraft.getInstance().player;
         if (player != null) {
            if (DarknessOverlay.shouldCancelXpBar(player)
               || TectonicCrestOverlay.shouldCancelXpBar(player)
               || PrimordialCrestOverlay.shouldCancelXpBar(player)
               || PlasmaFuelOverlay.shouldCancelXpBar(player)
               || AbyssalHideOverlay.shouldCancelXpBar(player)
               || RiptideSovereignOverlay.shouldCancelXpBar(player)
               || PhantomRageOverlay.shouldCancelXpBar(player)) {
               event.setCanceled(true);
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   private static void processScreenFlashEffects(Player player, float delta, GuiGraphics guiGraphics) {
      float totalFlashAlpha = 0.0F;
      int flashColor = 16777215;

      for (TOScreenFlashEntity flash : player.level().getEntitiesOfClass(TOScreenFlashEntity.class, player.getBoundingBox().inflate(50.0, 50.0, 50.0))) {
         if (flash.distanceTo(player) <= flash.getRadius()) {
            float alpha = flash.getFlashAlpha(player, delta);
            if (alpha > totalFlashAlpha) {
               totalFlashAlpha = alpha;
               flashColor = flash.getFlashColor();
            }
         }
      }

      if (totalFlashAlpha > 1.0F) {
         totalFlashAlpha = 1.0F;
      }

      if (totalFlashAlpha > 0.0F) {
         ScreenEffectOverlayHelper.renderFlashOverlay(guiGraphics, totalFlashAlpha, flashColor);
      }
   }
}
