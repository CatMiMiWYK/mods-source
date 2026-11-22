package com.gametechbc.traveloptics.shaders;

import com.gametechbc.traveloptics.TravelopticsMod;
import com.gametechbc.traveloptics.api.client.shader.DirectPostShaderRenderer;
import com.gametechbc.traveloptics.config.ClientConfig;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT}
)
@OnlyIn(Dist.CLIENT)
public class BossBreakHandler {
   private static DirectPostShaderRenderer shaderRenderer;
   private static float effectStrength = 0.0F;
   private static float effectProgress = 0.0F;
   private static float effectIntensity = 1.0F;
   private static long triggerTime = 0L;
   private static final long EFFECT_DURATION = 900L;
   private static final long IMPACT_DURATION = 190L;
   private static final float HOLD_FRACTION = 0.26F;
   private static final float PEAK_STRENGTH = 1.0F;
   private static boolean loggedNullRenderer = false;

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void onRenderLevel(RenderLevelStageEvent event) {
      if ((Boolean)ClientConfig.enableParryImpact.get()) {
         if (event.getStage() == Stage.AFTER_LEVEL) {
            if (shaderRenderer == null) {
               if (!loggedNullRenderer) {
                  TravelopticsMod.LOGGER.warn("Boss break shader renderer is null!");
                  loggedNullRenderer = true;
               }
            } else if (!(effectStrength <= 0.001F)) {
               Minecraft mc = Minecraft.getInstance();
               if (mc.player != null && !mc.isPaused()) {
                  shaderRenderer.setUniform("Strength", effectStrength);
                  shaderRenderer.setUniform("Progress", effectProgress);
                  shaderRenderer.setUniform("Impact", calculateImpact());
                  shaderRenderer.renderToScreen();
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      if (!Minecraft.getInstance().isPaused()) {
         updateEffect();
      }
   }

   private static void updateEffect() {
      if (effectStrength > 0.001F) {
         long elapsed = System.currentTimeMillis() - triggerTime;
         float progress = Math.min(1.0F, (float)elapsed / 900.0F);
         effectProgress = progress;
         if (progress < 0.26F) {
            effectStrength = 1.0F * effectIntensity;
         } else {
            float decay = 1.0F - (progress - 0.26F) / 0.74F;
            effectStrength = 1.0F * effectIntensity * decay * decay;
         }

         if (progress >= 1.0F) {
            effectStrength = 0.0F;
            effectProgress = 0.0F;
         }
      }
   }

   private static float calculateImpact() {
      long elapsed = System.currentTimeMillis() - triggerTime;
      if (elapsed > 190L) {
         return 0.0F;
      } else {
         float impactProgress = (float)elapsed / 190.0F;
         float inverted = 1.0F - impactProgress;
         return inverted * inverted * inverted * effectIntensity;
      }
   }

   public static void triggerBreakEffect(float intensity) {
      effectIntensity = Mth.clamp(intensity, 0.1F, 2.0F);
      effectStrength = 1.0F * effectIntensity;
      effectProgress = 0.0F;
      triggerTime = System.currentTimeMillis();
   }

   public static void initializeShader(ResourceManager resourceManager) throws IOException {
      if (shaderRenderer != null) {
         shaderRenderer.close();
      }

      shaderRenderer = new DirectPostShaderRenderer(ResourceLocation.fromNamespaceAndPath("traveloptics", "shaders/post/boss_break.json"));
      shaderRenderer.initialize(resourceManager);
   }

   public static void close() {
      if (shaderRenderer != null) {
         shaderRenderer.close();
         shaderRenderer = null;
      }
   }
}
