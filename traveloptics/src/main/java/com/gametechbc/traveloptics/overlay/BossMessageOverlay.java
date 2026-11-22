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
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Post;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.joml.Matrix4f;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT}
)
public class BossMessageOverlay {
   private static Component currentMessage = null;
   private static int backgroundColor = Integer.MIN_VALUE;
   private static long messageStartTime = 0L;
   private static int messageDuration = 100;
   private static long lastRefreshTime = 0L;
   private static boolean shouldPlayIntroAnimation = false;
   public static float VERTICAL_POSITION_RATIO = 0.2F;
   private static final long INTRO_ANIMATION_DURATION = 400L;

   public static void displayMessage(Component message, int bgColor, int duration, boolean refresh, boolean forceIntroAnimation) {
      long currentTime = System.currentTimeMillis();
      boolean shouldShowIntro = false;
      if (forceIntroAnimation) {
         shouldShowIntro = true;
      } else if (currentMessage == null) {
         shouldShowIntro = true;
      } else {
         if (refresh && currentMessage.getString().equals(message.getString())) {
            lastRefreshTime = currentTime;
            return;
         }

         if (!currentMessage.getString().equals(message.getString())) {
            shouldShowIntro = true;
         }
      }

      currentMessage = message;
      backgroundColor = bgColor;
      messageDuration = duration;
      messageStartTime = currentTime;
      lastRefreshTime = currentTime;
      shouldPlayIntroAnimation = shouldShowIntro;
   }

   public static void displayMessage(Component message, int bgColor, int duration, boolean refresh) {
      displayMessage(message, bgColor, duration, refresh, false);
   }

   @SubscribeEvent
   public static void onRenderOverlay(Post event) {
      if (event.getName() == VanillaGuiLayers.CROSSHAIR) {
         if (currentMessage != null) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
               long currentTime = System.currentTimeMillis();
               long elapsedSinceRefresh = currentTime - lastRefreshTime;
               long durationMs = (long)messageDuration * 50L;
               if (elapsedSinceRefresh > durationMs) {
                  currentMessage = null;
                  shouldPlayIntroAnimation = false;
               } else {
                  double alpha = 1.0;
                  long fadeStartTime = Math.max(durationMs - 1000L, (long)((double)durationMs * 0.8));
                  if (elapsedSinceRefresh > fadeStartTime) {
                     double fadeProgress = (double)(elapsedSinceRefresh - fadeStartTime) / (double)(durationMs - fadeStartTime);
                     alpha = Math.max(0.0, 1.0 - fadeProgress);
                  }

                  if (alpha < 0.05) {
                     currentMessage = null;
                     shouldPlayIntroAnimation = false;
                  } else {
                     renderBossScreenMessage(event.getGuiGraphics(), mc, alpha, currentTime);
                  }
               }
            }
         }
      }
   }

   private static void renderBossScreenMessage(GuiGraphics guiGraphics, Minecraft mc, double alpha, long currentTime) {
      int screenWidth = mc.getWindow().getGuiScaledWidth();
      int screenHeight = mc.getWindow().getGuiScaledHeight();
      int messageY = (int)((float)screenHeight * VERTICAL_POSITION_RATIO);
      int textWidth = mc.font.width(currentMessage);
      int textHeight = 9;
      int bgWidth = Math.max(300, textWidth + 160);
      int bgHeight = textHeight + 16;
      int bgX = (screenWidth - bgWidth) / 2;
      int messageX = (screenWidth - textWidth) / 2;
      float animationScale = 1.0F;
      if (shouldPlayIntroAnimation) {
         long elapsedSinceStart = currentTime - messageStartTime;
         if (elapsedSinceStart < 400L) {
            float progress = (float)elapsedSinceStart / 400.0F;
            animationScale = easeOutBack(progress);
         } else {
            shouldPlayIntroAnimation = false;
            animationScale = 1.0F;
         }
      }

      int animatedBgWidth = (int)((float)bgWidth * animationScale);
      int animatedBgX = bgX + (bgWidth - animatedBgWidth) / 2;
      int finalBgColor = applyAlphaPrecise(backgroundColor, alpha);
      renderGradientBackground(guiGraphics, animatedBgX, messageY - 8, animatedBgWidth, bgHeight, finalBgColor);
      double textAlpha = alpha * Math.min(1.0, (double)animationScale);
      int textColor = applyAlphaPrecise(-1, textAlpha);
      boolean enableShadow = textAlpha > 0.3;
      guiGraphics.drawString(mc.font, currentMessage, messageX, messageY, textColor, enableShadow);
   }

   private static float easeOutBack(float t) {
      float c1 = 1.70158F;
      float c3 = 2.70158F;
      return 1.0F + 2.70158F * (float)Math.pow((double)(t - 1.0F), 3.0) + 1.70158F * (float)Math.pow((double)(t - 1.0F), 2.0);
   }

   private static void renderGradientBackground(GuiGraphics guiGraphics, int x, int y, int width, int height, int centerColor) {
      int alpha = centerColor >> 24 & 0xFF;
      int red = centerColor >> 16 & 0xFF;
      int green = centerColor >> 8 & 0xFF;
      int blue = centerColor & 0xFF;
      float r = (float)red / 255.0F;
      float g = (float)green / 255.0F;
      float b = (float)blue / 255.0F;
      float baseAlpha = (float)alpha / 255.0F;
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      Matrix4f matrix = guiGraphics.pose().last().pose();
      BufferBuilder buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      int segments = 16;
      int topEdgePixels = 5;
      int bottomEdgePixels = 5;
      float[] positions = new float[segments + 1];
      float[] alphas = new float[segments + 1];

      for (int i = 0; i <= segments; i++) {
         float t = (float)i / (float)segments;
         positions[i] = (float)x + t * (float)width;
         float distanceFromCenter = Math.abs(t - 0.5F) * 2.0F;
         float fadeAlpha = 1.0F - (float)((double)distanceFromCenter * Math.sqrt((double)distanceFromCenter));
         fadeAlpha = Math.max(0.0F, fadeAlpha);
         alphas[i] = baseAlpha * fadeAlpha;
      }

      for (int i = 0; i < segments; i++) {
         float x1 = positions[i];
         float x2 = positions[i + 1];
         float a1 = alphas[i];
         float a2 = alphas[i + 1];
         buffer.addVertex(matrix, x1, (float)(y + 2), 0.0F).setColor(r, g, b, a1);
         buffer.addVertex(matrix, x1, (float)(y + height - 2), 0.0F).setColor(r, g, b, a1);
         buffer.addVertex(matrix, x2, (float)(y + height - 2), 0.0F).setColor(r, g, b, a2);
         buffer.addVertex(matrix, x2, (float)(y + 2), 0.0F).setColor(r, g, b, a2);
      }

      for (int i = 0; i < segments; i++) {
         float x1 = positions[i];
         float x2 = positions[i + 1];
         float a1 = alphas[i];
         float a2 = alphas[i + 1];

         for (int j = 0; j < topEdgePixels; j++) {
            float y1 = (float)(y + j);
            float y2 = (float)(y + j + 1);
            float verticalFade1 = (float)j / (float)topEdgePixels;
            float verticalFade2 = (float)(j + 1) / (float)topEdgePixels;
            buffer.addVertex(matrix, x1, y1, 0.0F).setColor(r, g, b, a1 * verticalFade1);
            buffer.addVertex(matrix, x1, y2, 0.0F).setColor(r, g, b, a1 * verticalFade2);
            buffer.addVertex(matrix, x2, y2, 0.0F).setColor(r, g, b, a2 * verticalFade2);
            buffer.addVertex(matrix, x2, y1, 0.0F).setColor(r, g, b, a2 * verticalFade1);
         }
      }

      for (int i = 0; i < segments; i++) {
         float x1 = positions[i];
         float x2 = positions[i + 1];
         float a1 = alphas[i];
         float a2 = alphas[i + 1];

         for (int j = 0; j < bottomEdgePixels; j++) {
            float y1 = (float)(y + height - bottomEdgePixels + j);
            float y2 = (float)(y + height - bottomEdgePixels + j + 1);
            float verticalFade1 = (float)(bottomEdgePixels - j) / (float)bottomEdgePixels;
            float verticalFade2 = (float)(bottomEdgePixels - j - 1) / (float)bottomEdgePixels;
            buffer.addVertex(matrix, x1, y1, 0.0F).setColor(r, g, b, a1 * verticalFade1);
            buffer.addVertex(matrix, x1, y2, 0.0F).setColor(r, g, b, a1 * verticalFade2);
            buffer.addVertex(matrix, x2, y2, 0.0F).setColor(r, g, b, a2 * verticalFade2);
            buffer.addVertex(matrix, x2, y1, 0.0F).setColor(r, g, b, a2 * verticalFade1);
         }
      }

      BufferUploader.drawWithShader(buffer.build());
      RenderSystem.disableBlend();
   }

   private static int applyAlphaPrecise(int color, double alpha) {
      int originalAlpha = color >> 24 & 0xFF;
      int newAlpha = (int)Math.round((double)originalAlpha * alpha);
      newAlpha = Math.max(0, Math.min(255, newAlpha));
      return newAlpha << 24 | color & 16777215;
   }

   public static void setVerticalPosition(float ratio) {
      VERTICAL_POSITION_RATIO = Math.max(0.0F, Math.min(1.0F, ratio));
   }
}
