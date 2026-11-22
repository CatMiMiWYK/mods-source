package com.gametechbc.traveloptics.shaders;

import com.gametechbc.traveloptics.TravelopticsMod;
import com.gametechbc.traveloptics.api.client.shader.DirectPostShaderRenderer;
import com.gametechbc.traveloptics.config.ClientConfig;
import com.gametechbc.traveloptics.effects.reversal.ReversalComboManager;
import com.gametechbc.traveloptics.network.ImpactFramePacket;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderGuiEvent.Pre;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT}
)
@OnlyIn(Dist.CLIENT)
public class ParryImpactHandler {
   private static DirectPostShaderRenderer shaderRenderer;
   private static float effectStrength = 0.0F;
   private static float effectProgress = 0.0F;
   private static float effectIntensity = 1.0F;
   private static long triggerTime = 0L;
   private static final long EFFECT_DURATION = 430L;
   private static final long FLASH_DURATION = 120L;
   private static final float PEAK_STRENGTH = 0.9F;
   private static boolean loggedNullRenderer = false;
   private static final List<ImpactFramePacket.Frame> MAX_STACK_FRAMES = List.of(
      ImpactFramePacket.Frame.of(10921638, 0).threshold(0.8F).effectMix(0.45F),
      ImpactFramePacket.Frame.of(10921638, 0).threshold(0.74F).effectMix(0.75F),
      ImpactFramePacket.Frame.of(10921638, 0).threshold(0.68F).softness(0.0F),
      ImpactFramePacket.Frame.of(10921638, 0).threshold(0.68F).softness(0.0F).aberration(0.1F),
      ImpactFramePacket.Frame.of(10921638, 0).threshold(0.68F).softness(0.0F).aberration(0.2F),
      ImpactFramePacket.Frame.of(0, 10921638).threshold(0.5F).softness(0.0F).streak(0.06F),
      ImpactFramePacket.Frame.of(0, 10921638).threshold(0.5F).softness(0.0F).streak(0.14F),
      ImpactFramePacket.Frame.of(0, 10921638).threshold(0.5F).softness(0.0F).streak(0.22F),
      ImpactFramePacket.Frame.of(10921638, 0).threshold(0.26F).softness(0.0F).streak(0.34F),
      ImpactFramePacket.Frame.of(10921638, 0).threshold(0.2F).streak(0.14F)
   );

   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public static void onRenderGui(Pre event) {
      if ((Boolean)ClientConfig.enableParryImpact.get()) {
         if (shaderRenderer == null) {
            if (!loggedNullRenderer) {
               TravelopticsMod.LOGGER.warn("Parry shader renderer is null!");
               loggedNullRenderer = true;
            }
         } else if (!(effectStrength <= 0.001F)) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && !mc.isPaused()) {
               shaderRenderer.setUniform("Strength", effectStrength);
               shaderRenderer.setUniform("Flash", calculateFlash());
               shaderRenderer.setUniform("Intensity", effectIntensity);
               shaderRenderer.setUniform("Progress", effectProgress);
               shaderRenderer.renderToScreen();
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
         float progress = Math.min(1.0F, (float)elapsed / 430.0F);
         effectProgress = progress;
         float inverted = 1.0F - progress;
         effectStrength = 0.9F * inverted * inverted * inverted;
         if (progress >= 1.0F) {
            effectStrength = 0.0F;
            effectProgress = 0.0F;
         }
      }
   }

   private static float calculateFlash() {
      long elapsed = System.currentTimeMillis() - triggerTime;
      if (elapsed > 120L) {
         return 0.0F;
      } else {
         float flashProgress = (float)elapsed / 120.0F;
         return (1.0F - flashProgress) * 0.55F * Mth.clamp(effectIntensity, 0.6F, 1.4F);
      }
   }

   public static void triggerParryEffect(int comboStacks, boolean maxStacks) {
      effectStrength = 0.9F;
      effectProgress = 0.0F;
      effectIntensity = 0.65F + (float)comboStacks / (float)ReversalComboManager.getMaxStacks();
      triggerTime = System.currentTimeMillis();
      if (maxStacks) {
         ImpactFrameHandler.trigger(MAX_STACK_FRAMES);
      }
   }

   public static void initializeShader(ResourceManager resourceManager) throws IOException {
      if (shaderRenderer != null) {
         shaderRenderer.close();
      }

      shaderRenderer = new DirectPostShaderRenderer(ResourceLocation.fromNamespaceAndPath("traveloptics", "shaders/post/parry_impact.json"));
      shaderRenderer.initialize(resourceManager);
   }

   public static void close() {
      if (shaderRenderer != null) {
         shaderRenderer.close();
         shaderRenderer = null;
      }
   }
}
