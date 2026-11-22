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
public class GradientCinematicHandler {
   private static final long EPOCH = Util.getMillis();
   private static final List<GradientCinematicHandler.ActiveCinematic> activeCinematics = new ArrayList<>();
   private static int nextSequence = 0;
   private static DirectPostShaderRenderer shaderRenderer;

   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public static void onRenderLevel(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_LEVEL && shaderRenderer != null && !activeCinematics.isEmpty()) {
         Minecraft mc = Minecraft.getInstance();
         Player player = mc.player;
         if (player != null && !mc.isPaused()) {
            float delta = event.getPartialTick().getGameTimeDeltaPartialTick(false);
            GradientCinematicHandler.ActiveCinematic dominant = null;

            for (GradientCinematicHandler.ActiveCinematic cinematic : activeCinematics) {
               if (cinematic.position.distanceTo(player.getEyePosition(delta)) <= (double)cinematic.radius
                  && (dominant == null || cinematic.sequence < dominant.sequence)) {
                  dominant = cinematic;
               }
            }

            if (dominant != null) {
               float[] state = dominant.state(delta);
               float currentStrength = Math.min(state[0], 1.0F);
               float currentReveal = state[1];
               float currentFringe = state[2];
               if (currentReveal > 0.001F) {
                  shaderRenderer.setUniform("Strength", currentStrength);
                  shaderRenderer.setUniform("EffectTime", (float)(Util.getMillis() - EPOCH) / 1000.0F);
                  shaderRenderer.setUniform("RevealProgress", currentReveal);
                  shaderRenderer.setUniform("FringeStrength", currentFringe);
                  shaderRenderer.renderToScreen();
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      if (!Minecraft.getInstance().isPaused()) {
         Iterator<GradientCinematicHandler.ActiveCinematic> iterator = activeCinematics.iterator();

         while (iterator.hasNext()) {
            GradientCinematicHandler.ActiveCinematic cinematic = iterator.next();
            cinematic.ticks++;
            if (cinematic.ticks > cinematic.totalDuration()) {
               iterator.remove();
            }
         }
      }
   }

   public static void trigger(Vec3 position, float radius, float intensity, int introDuration, int peakDuration, int outroDuration) {
      activeCinematics.add(
         new GradientCinematicHandler.ActiveCinematic(nextSequence++, position, radius, intensity, introDuration, peakDuration, outroDuration)
      );
   }

   public static void clear() {
      activeCinematics.clear();
   }

   public static void initializeShader(ResourceManager resourceManager) throws IOException {
      if (shaderRenderer != null) {
         shaderRenderer.close();
      }

      shaderRenderer = new DirectPostShaderRenderer(ResourceLocation.fromNamespaceAndPath("traveloptics", "shaders/post/gradient_cinematic.json"));
      shaderRenderer.initialize(resourceManager);
   }

   public static void close() {
      if (shaderRenderer != null) {
         shaderRenderer.close();
         shaderRenderer = null;
      }
   }

   private static class ActiveCinematic {
      final int sequence;
      final Vec3 position;
      final float radius;
      final float intensity;
      final int introDuration;
      final int peakDuration;
      final int outroDuration;
      int ticks = 0;

      ActiveCinematic(int sequence, Vec3 position, float radius, float intensity, int introDuration, int peakDuration, int outroDuration) {
         this.sequence = sequence;
         this.position = position;
         this.radius = radius;
         this.intensity = intensity;
         this.introDuration = introDuration;
         this.peakDuration = peakDuration;
         this.outroDuration = outroDuration;
      }

      int totalDuration() {
         return this.introDuration + this.peakDuration + this.outroDuration;
      }

      float[] state(float delta) {
         float ticksElapsed = (float)this.ticks + delta;
         if (ticksElapsed < (float)this.introDuration) {
            float t = this.introDuration == 0 ? 1.0F : ticksElapsed / (float)this.introDuration;
            float eased = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
            return new float[]{this.intensity * eased, eased, 0.0F};
         } else if (ticksElapsed < (float)(this.introDuration + this.peakDuration)) {
            return new float[]{this.intensity, 1.0F, this.intensity};
         } else if (ticksElapsed < (float)(this.introDuration + this.peakDuration + this.outroDuration)) {
            float t = this.outroDuration == 0 ? 1.0F : (ticksElapsed - (float)(this.introDuration + this.peakDuration)) / (float)this.outroDuration;
            float eased = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
            float revealProgress = 1.0F - eased;
            return new float[]{this.intensity * revealProgress, revealProgress, 0.0F};
         } else {
            return new float[]{0.0F, 0.0F, 0.0F};
         }
      }
   }
}
