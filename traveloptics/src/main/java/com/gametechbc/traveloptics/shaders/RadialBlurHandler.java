package com.gametechbc.traveloptics.shaders;

import com.gametechbc.traveloptics.api.client.shader.DirectPostShaderRenderer;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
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
public class RadialBlurHandler {
   private static final long EPOCH = Util.getMillis();
   private static final List<RadialBlurHandler.ActiveBlur> activeBlurs = new ArrayList<>();
   private static DirectPostShaderRenderer shaderRenderer;
   private static float currentWaveSpeed = 0.4F;
   private static float currentWaveCount = 3.0F;

   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public static void onRenderLevel(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_LEVEL && shaderRenderer != null) {
         Minecraft mc = Minecraft.getInstance();
         Player player = mc.player;
         if (player != null && !mc.isPaused()) {
            float delta = event.getPartialTick().getGameTimeDeltaPartialTick(false);
            RadialBlurHandler.ActiveBlur dominantBlur = null;
            float dominantStrength = 0.0F;

            for (RadialBlurHandler.ActiveBlur blur : activeBlurs) {
               float strength = blur.strength(player, delta);
               if (strength > dominantStrength) {
                  dominantStrength = strength;
                  dominantBlur = blur;
               }
            }

            float currentStrength = Math.min(dominantStrength, 1.0F);
            if (dominantBlur != null) {
               currentWaveSpeed = dominantBlur.waveSpeed;
               currentWaveCount = dominantBlur.waveCount;
            }

            if (currentStrength > 0.001F) {
               shaderRenderer.setUniform("Strength", currentStrength);
               shaderRenderer.setUniform("EffectTime", (float)(Util.getMillis() - EPOCH) / 1000.0F);
               shaderRenderer.setUniform("CenterRadius", 0.3F);
               shaderRenderer.setUniform("WaveSpeed", currentWaveSpeed);
               shaderRenderer.setUniform("WaveCount", currentWaveCount);
               shaderRenderer.renderToScreen();
            }
         }
      }
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      if (!Minecraft.getInstance().isPaused()) {
         Iterator<RadialBlurHandler.ActiveBlur> iterator = activeBlurs.iterator();

         while (iterator.hasNext()) {
            RadialBlurHandler.ActiveBlur blur = iterator.next();
            blur.ticks++;
            if (blur.ticks > blur.totalDuration()) {
               iterator.remove();
            }
         }
      }
   }

   public static void trigger(
      Vec3 position,
      float radius,
      float intensity,
      int fadeInDuration,
      int peakDuration,
      int fadeOutDuration,
      boolean distanceFalloff,
      float waveSpeed,
      float waveCount
   ) {
      activeBlurs.add(
         new RadialBlurHandler.ActiveBlur(position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff, waveSpeed, waveCount)
      );
   }

   public static void trigger(Vec3 position, float radius, float intensity, int fadeInDuration, int peakDuration, int fadeOutDuration, boolean distanceFalloff) {
      trigger(position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff, 2.5F, 3.0F);
   }

   public static void clear() {
      activeBlurs.clear();
   }

   public static void initializeShader(ResourceManager resourceManager) throws IOException {
      if (shaderRenderer != null) {
         shaderRenderer.close();
      }

      shaderRenderer = new DirectPostShaderRenderer(ResourceLocation.fromNamespaceAndPath("traveloptics", "shaders/post/radial_blur.json"));
      shaderRenderer.initialize(resourceManager);
   }

   public static void close() {
      if (shaderRenderer != null) {
         shaderRenderer.close();
         shaderRenderer = null;
      }
   }

   private static class ActiveBlur {
      final Vec3 position;
      final float radius;
      final float intensity;
      final int fadeInDuration;
      final int peakDuration;
      final int fadeOutDuration;
      final boolean distanceFalloff;
      final float waveSpeed;
      final float waveCount;
      int ticks = 0;

      ActiveBlur(
         Vec3 position,
         float radius,
         float intensity,
         int fadeInDuration,
         int peakDuration,
         int fadeOutDuration,
         boolean distanceFalloff,
         float waveSpeed,
         float waveCount
      ) {
         this.position = position;
         this.radius = radius;
         this.intensity = intensity;
         this.fadeInDuration = fadeInDuration;
         this.peakDuration = peakDuration;
         this.fadeOutDuration = fadeOutDuration;
         this.distanceFalloff = distanceFalloff;
         this.waveSpeed = waveSpeed;
         this.waveCount = waveCount;
      }

      int totalDuration() {
         return this.fadeInDuration + this.peakDuration + this.fadeOutDuration;
      }

      float strength(Player player, float delta) {
         double distance = this.position.distanceTo(player.getEyePosition(delta));
         if (distance > (double)this.radius) {
            return 0.0F;
         } else {
            float baseIntensity = this.intensity;
            if (this.distanceFalloff) {
               baseIntensity *= (float)Math.max(0.0, 1.0 - distance / (double)this.radius);
            }

            float ticksElapsed = (float)this.ticks + delta;
            if (ticksElapsed < (float)this.fadeInDuration) {
               return this.fadeInDuration == 0 ? baseIntensity : baseIntensity * (ticksElapsed / (float)this.fadeInDuration);
            } else if (ticksElapsed < (float)(this.fadeInDuration + this.peakDuration)) {
               return baseIntensity;
            } else if (ticksElapsed < (float)(this.fadeInDuration + this.peakDuration + this.fadeOutDuration)) {
               if (this.fadeOutDuration == 0) {
                  return 0.0F;
               } else {
                  float timeInFadeOut = ticksElapsed - (float)(this.fadeInDuration + this.peakDuration);
                  return baseIntensity * (1.0F - timeInFadeOut / (float)this.fadeOutDuration);
               }
            } else {
               return 0.0F;
            }
         }
      }
   }
}
