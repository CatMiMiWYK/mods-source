package com.gametechbc.traveloptics.shaders;

import com.gametechbc.traveloptics.api.client.shader.DirectCoreShaderRenderer;
import com.gametechbc.traveloptics.init.TravelopticsShaders;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT}
)
@OnlyIn(Dist.CLIENT)
public class ImplosionBurstHandler {
   private static final List<ImplosionBurstHandler.Burst> ACTIVE = new ArrayList<>();
   private static final DirectCoreShaderRenderer SHADER_RENDERER = new DirectCoreShaderRenderer(TravelopticsShaders::getImplosionBurst);
   private static final long FLASH_DURATION = 200L;

   public static void trigger(Vec3 position, float radius, int durationTicks, int color, boolean flash, float flashRadius, int flashColor) {
      long duration = Math.max((long)durationTicks * 50L, 200L);
      float seed = (float)(Math.random() * 100.0);
      ACTIVE.add(new ImplosionBurstHandler.Burst(position, radius, duration, color, flash, flashRadius, flashColor, seed, System.currentTimeMillis()));
   }

   public static void clear() {
      ACTIVE.clear();
   }

   private static void addVertex(BufferBuilder buffer, Matrix4f pose, Vector3f right, float half, float u, float v) {
      buffer.addVertex(pose, right.x * u * half, v * half, right.z * u * half).setUv(u, v);
   }

   private static void buildDisc(BufferBuilder buffer, Matrix4f pose, Vector3f right, float half) {
      addVertex(buffer, pose, right, half, -1.0F, -1.0F);
      addVertex(buffer, pose, right, half, 1.0F, -1.0F);
      addVertex(buffer, pose, right, half, 1.0F, 1.0F);
      addVertex(buffer, pose, right, half, -1.0F, -1.0F);
      addVertex(buffer, pose, right, half, 1.0F, 1.0F);
      addVertex(buffer, pose, right, half, -1.0F, 1.0F);
   }

   private static void renderBurst(ImplosionBurstHandler.Burst burst, long now, PoseStack poseStack, Vec3 camPos) {
      long elapsed = now - burst.triggerTime();
      float flashRadius = burst.flash() ? burst.flashRadius() : 0.0F;
      float half = Math.max(burst.radius(), flashRadius) * 1.6F;
      double dx = camPos.x - burst.position().x;
      double dz = camPos.z - burst.position().z;
      double flat = Math.sqrt(dx * dx + dz * dz);
      Vector3f right = flat > 1.0E-4 ? new Vector3f((float)(-dz / flat), 0.0F, (float)(dx / flat)) : new Vector3f(1.0F, 0.0F, 0.0F);
      poseStack.pushPose();
      poseStack.translate(burst.position().x - camPos.x, burst.position().y - camPos.y, burst.position().z - camPos.z);
      BufferBuilder buffer = Tesselator.getInstance().begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX);
      buildDisc(buffer, poseStack.last().pose(), right, half);
      SHADER_RENDERER.bindSceneSamplers();
      SHADER_RENDERER.setUniform("Progress", Mth.clamp((float)elapsed / (float)burst.duration(), 0.0F, 1.0F));
      SHADER_RENDERER.setUniform("FlashProgress", Mth.clamp((float)elapsed / 200.0F, 0.0F, 1.0F));
      SHADER_RENDERER.setUniform("Seed", burst.seed());
      SHADER_RENDERER.setUniform("Extent", burst.radius() / half);
      SHADER_RENDERER.setUniform("FlashExtent", flashRadius / half);
      SHADER_RENDERER.setUniform("FlashStrength", burst.flash() ? 1.0F : 0.0F);
      SHADER_RENDERER.setColorUniform("Color", burst.color());
      SHADER_RENDERER.setColorUniform("FlashColor", burst.flashColor());
      BufferUploader.drawWithShader(buffer.build());
      poseStack.popPose();
   }

   @SubscribeEvent(
      priority = EventPriority.HIGH
   )
   public static void onRenderLevel(RenderLevelStageEvent event) {
      if (!ACTIVE.isEmpty()) {
         long now = System.currentTimeMillis();
         ACTIVE.removeIf(burstx -> now - burstx.triggerTime() > burstx.duration());
         if (!ACTIVE.isEmpty()) {
            if (event.getStage() == Stage.AFTER_PARTICLES) {
               DirectCoreShaderRenderer.requestCapture();
            } else if (event.getStage() == Stage.AFTER_LEVEL) {
               PoseStack poseStack = SHADER_RENDERER.begin(false, false);
               if (poseStack != null) {
                  Vec3 camPos = event.getCamera().getPosition();

                  for (ImplosionBurstHandler.Burst burst : ACTIVE) {
                     SHADER_RENDERER.copySceneColor();
                     renderBurst(burst, now, poseStack, camPos);
                  }
                  SHADER_RENDERER.end();
               }
            }
         }
      }
   }

   private static record Burst(
      Vec3 position, float radius, long duration, int color, boolean flash, float flashRadius, int flashColor, float seed, long triggerTime
   ) {
   }
}
