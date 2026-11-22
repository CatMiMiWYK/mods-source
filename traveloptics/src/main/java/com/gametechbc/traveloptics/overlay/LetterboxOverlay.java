package com.gametechbc.traveloptics.overlay;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Post;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.joml.Matrix4f;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT}
)
public class LetterboxOverlay {
   private static boolean active = false;
   private static long startTime = 0L;
   private static int introTicks = 20;
   private static int holdTicks = 60;
   private static int outroTicks = 20;
   private static float fillRatio = 0.12F;

   private static int totalTicks() {
      return introTicks + holdTicks + outroTicks;
   }

   public static void show(int intro, int hold, int outro, float fill) {
      introTicks = Math.max(1, intro);
      holdTicks = Math.max(0, hold);
      outroTicks = Math.max(1, outro);
      fillRatio = Math.max(0.01F, Math.min(0.49F, fill));
      startTime = System.currentTimeMillis();
      active = true;
   }

   public static void hide() {
      active = false;
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void onRenderOverlay(Post event) {
      if (active) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null) {
            long elapsed = System.currentTimeMillis() - startTime;
            long totalMs = (long)totalTicks() * 50L;
            if (elapsed >= totalMs) {
               active = false;
            } else {
               float barProgress = computeBarProgress(elapsed);
               renderBars(event.getGuiGraphics(), mc, barProgress);
            }
         }
      }
   }

   private static float computeBarProgress(long elapsedMs) {
      long introMs = (long)introTicks * 50L;
      long holdMs = (long)holdTicks * 50L;
      long outroMs = (long)outroTicks * 50L;
      if (elapsedMs < introMs) {
         float t = (float)elapsedMs / (float)introMs;
         return easeOutCubic(t);
      } else if (elapsedMs < introMs + holdMs) {
         return 1.0F;
      } else {
         float t = (float)(elapsedMs - introMs - holdMs) / (float)outroMs;
         return 1.0F - easeInCubic(Math.min(t, 1.0F));
      }
   }

   private static void renderBars(GuiGraphics guiGraphics, Minecraft mc, float progress) {
      int sw = mc.getWindow().getGuiScaledWidth();
      int sh = mc.getWindow().getGuiScaledHeight();
      int maxBarHeight = (int)((float)sh * fillRatio);
      int barHeight = (int)((float)maxBarHeight * progress);
      if (barHeight > 0) {
         Matrix4f matrix = guiGraphics.pose().last().pose();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShader(GameRenderer::getPositionColorShader);
         BufferBuilder buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
         float topY0 = 0.0F;
         float topY1 = (float)barHeight;
         float botY0 = (float)(sh - barHeight);
         float botY1 = (float)sh;
         buffer.addVertex(matrix, 0.0F, topY0, 0.0F).setColor(0.0F, 0.0F, 0.0F, 1.0F);
         buffer.addVertex(matrix, 0.0F, topY1, 0.0F).setColor(0.0F, 0.0F, 0.0F, 1.0F);
         buffer.addVertex(matrix, (float)sw, topY1, 0.0F).setColor(0.0F, 0.0F, 0.0F, 1.0F);
         buffer.addVertex(matrix, (float)sw, topY0, 0.0F).setColor(0.0F, 0.0F, 0.0F, 1.0F);
         buffer.addVertex(matrix, 0.0F, botY0, 0.0F).setColor(0.0F, 0.0F, 0.0F, 1.0F);
         buffer.addVertex(matrix, 0.0F, botY1, 0.0F).setColor(0.0F, 0.0F, 0.0F, 1.0F);
         buffer.addVertex(matrix, (float)sw, botY1, 0.0F).setColor(0.0F, 0.0F, 0.0F, 1.0F);
         buffer.addVertex(matrix, (float)sw, botY0, 0.0F).setColor(0.0F, 0.0F, 0.0F, 1.0F);
         BufferUploader.drawWithShader(buffer.build());
         RenderSystem.disableBlend();
      }
   }

   private static float easeOutCubic(float t) {
      return 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
   }

   private static float easeInCubic(float t) {
      return t * t * t;
   }
}
