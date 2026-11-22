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
import net.minecraft.util.Mth;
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
public class ElectricalGlitchHandler {
   private static final long EPOCH = Util.getMillis();
   private static final List<ElectricalGlitchHandler.ActiveGlitch> activeGlitches = new ArrayList<>();
   private static DirectPostShaderRenderer shaderRenderer;

   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public static void onRenderLevel(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_LEVEL && shaderRenderer != null) {
         Minecraft mc = Minecraft.getInstance();
         Player player = mc.player;
         if (player != null && !mc.isPaused() && !activeGlitches.isEmpty()) {
            float delta = event.getPartialTick().getGameTimeDeltaPartialTick(false);
            float totalGlitch = 0.0F;
            float maxFlicker = 0.0F;

            for (ElectricalGlitchHandler.ActiveGlitch glitch : activeGlitches) {
               float strength = glitch.strength(player, delta);
               if (strength > totalGlitch) {
                  totalGlitch = strength;
                  maxFlicker = glitch.flickerIntensity;
               }
            }

            totalGlitch = Math.min(totalGlitch, 1.0F);
            if (totalGlitch > 0.001F) {
               shaderRenderer.setUniform("Strength", totalGlitch);
               shaderRenderer.setUniform("EffectTime", (float)(Util.getMillis() - EPOCH) / 1000.0F);
               shaderRenderer.setUniform("FlickerIntensity", maxFlicker);
               shaderRenderer.renderToScreen();
            }
         }
      }
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      if (!Minecraft.getInstance().isPaused()) {
         Iterator<ElectricalGlitchHandler.ActiveGlitch> iterator = activeGlitches.iterator();

         while (iterator.hasNext()) {
            ElectricalGlitchHandler.ActiveGlitch glitch = iterator.next();
            glitch.ticks++;
            if (glitch.ticks > glitch.totalDuration()) {
               iterator.remove();
            }
         }
      }
   }

   public static void trigger(
      Vec3 position, float radius, float intensity, int fadeInDuration, int peakDuration, int fadeOutDuration, boolean distanceFalloff, float flickerIntensity
   ) {
      activeGlitches.add(
         new ElectricalGlitchHandler.ActiveGlitch(position, radius, intensity, fadeInDuration, peakDuration, fadeOutDuration, distanceFalloff, flickerIntensity)
      );
   }

   public static void clear() {
      activeGlitches.clear();
   }

   public static void initializeShader(ResourceManager resourceManager) throws IOException {
      if (shaderRenderer != null) {
         shaderRenderer.close();
      }

      shaderRenderer = new DirectPostShaderRenderer(ResourceLocation.fromNamespaceAndPath("traveloptics", "shaders/post/electrical_glitch.json"));
      shaderRenderer.initialize(resourceManager);
   }

   public static void close() {
      if (shaderRenderer != null) {
         shaderRenderer.close();
         shaderRenderer = null;
      }
   }

   private static class ActiveGlitch {
      final Vec3 position;
      final float radius;
      final float intensity;
      final int fadeInDuration;
      final int peakDuration;
      final int fadeOutDuration;
      final boolean distanceFalloff;
      final float flickerIntensity;
      int ticks = 0;

      ActiveGlitch(
         Vec3 position,
         float radius,
         float intensity,
         int fadeInDuration,
         int peakDuration,
         int fadeOutDuration,
         boolean distanceFalloff,
         float flickerIntensity
      ) {
         this.position = position;
         this.radius = radius;
         this.intensity = intensity;
         this.fadeInDuration = fadeInDuration;
         this.peakDuration = peakDuration;
         this.fadeOutDuration = fadeOutDuration;
         this.distanceFalloff = distanceFalloff;
         this.flickerIntensity = Mth.clamp(flickerIntensity, 0.0F, 1.0F);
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
