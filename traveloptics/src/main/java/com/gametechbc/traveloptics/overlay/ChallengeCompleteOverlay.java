package com.gametechbc.traveloptics.overlay;

import com.mojang.blaze3d.vertex.BufferUploader;

import com.gametechbc.traveloptics.api.utils.TORenderUtils;
import com.gametechbc.traveloptics.config.ClientConfig;
import com.gametechbc.traveloptics.init.TravelopticsShaders;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Post;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.joml.Matrix4f;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT}
)
@OnlyIn(Dist.CLIENT)
public class ChallengeCompleteOverlay {
   private static Component leftWord;
   private static Component rightWord;
   private static Component timeLabel;
   private static int accentColor = 12172772;
   private static long triggerTime;
   private static long lifetimeMs;
   private static boolean active;
   public static float VERTICAL_POSITION_RATIO = 0.2F;

   public static void display(Component left, Component right, int timeTicks, int accent, int durationTicks) {
      if ((Boolean)ClientConfig.enableChallengeCompleteBanner.get()) {
         leftWord = left;
         rightWord = right;
         timeLabel = Component.translatable("gui.overlay.traveloptics.challenge_complete.time", new Object[]{formatTime(timeTicks)});
         accentColor = accent;
         lifetimeMs = (long)durationTicks * 50L;
         triggerTime = Util.getMillis();
         active = true;
      }
   }

   @SubscribeEvent
   public static void onRenderOverlay(Post event) {
      if (active && event.getName() == VanillaGuiLayers.CROSSHAIR) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null) {
            long elapsed = Util.getMillis() - triggerTime;
            if (elapsed >= lifetimeMs) {
               active = false;
            } else {
               render(event.getGuiGraphics(), mc, elapsed);
            }
         }
      }
   }

   private static void render(GuiGraphics graphics, Minecraft mc, long elapsed) {
      long fadeStart = lifetimeMs - 500L;
      float fade = elapsed > fadeStart ? 1.0F - (float)(elapsed - fadeStart) / 500.0F : 1.0F;
      float shaderTime = (float)elapsed / 1000.0F;
      float starLife = phase(elapsed, 0L, 1700L);
      float starAlpha = fade * (1.0F - smoothLimit(starLife));
      float wordSlide = easeOutBack(phase(elapsed, 1040L, 400L));
      float wordAlpha = fade * phase(elapsed, 1040L, 240L);
      float bannerReveal = easeOutCubic(phase(elapsed, 1100L, 460L));
      float dividerReveal = easeOutCubic(phase(elapsed, 1440L, 300L));
      float plateAlpha = fade * phase(elapsed, 1620L, 320L);
      int screenWidth = mc.getWindow().getGuiScaledWidth();
      int screenHeight = mc.getWindow().getGuiScaledHeight();
      int centerX = screenWidth / 2;
      int titleY = (int)((float)screenHeight * VERTICAL_POSITION_RATIO);
      float titleScale = 1.35F;
      float titleHeight = 9.0F * titleScale;
      float bannerHeight = titleHeight + 15.0F;
      float bannerWidth = Math.max(250.0F, (float)(mc.font.width(leftWord) + 7 + mc.font.width(rightWord)) * titleScale + 155.0F);
      float bannerTop = (float)titleY + titleHeight * 0.5F - bannerHeight * 0.5F;
      drawShaderQuad(graphics, TravelopticsShaders.getChallengeBanner(), (float)centerX - bannerWidth * 0.5F, bannerTop, bannerWidth, bannerHeight, shader -> {
         shader.safeGetUniform("Time").set(shaderTime);
         shader.safeGetUniform("Alpha").set(fade);
         shader.safeGetUniform("Reveal").set(bannerReveal);
         shader.safeGetUniform("Shape").set(0.0F);
         applyTint(shader, accentColor);
      });
      float starSize = bannerHeight * 2.5F;
      drawShaderQuad(
         graphics,
         TravelopticsShaders.getChallengeStar(),
         (float)centerX - starSize * 0.5F,
         bannerTop + bannerHeight * 0.5F - starSize * 0.5F,
         starSize,
         starSize,
         shader -> {
            shader.safeGetUniform("Time").set(shaderTime);
            shader.safeGetUniform("Alpha").set(starAlpha);
            shader.safeGetUniform("Progress").set(starLife);
            applyTint(shader, accentColor);
         }
      );
      drawWords(graphics, mc, centerX, titleY, titleScale, wordSlide, wordAlpha);
      float dividerWidth = bannerWidth * 0.48F;
      float dividerTop = bannerTop + bannerHeight + 3.0F;
      drawShaderQuad(graphics, TravelopticsShaders.getChallengeBanner(), (float)centerX - dividerWidth * 0.5F, dividerTop, dividerWidth, 8.0F, shader -> {
         shader.safeGetUniform("Time").set(shaderTime);
         shader.safeGetUniform("Alpha").set(fade);
         shader.safeGetUniform("Reveal").set(dividerReveal);
         shader.safeGetUniform("Shape").set(1.0F);
         applyTint(shader, accentColor);
      });
      drawTimePlate(graphics, mc, centerX, (int)(dividerTop + 12.0F), plateAlpha, shaderTime);
   }

   private static void drawWords(GuiGraphics graphics, Minecraft mc, int centerX, int titleY, float scale, float slide, float alpha) {
      if (alpha > 0.02F) {
         int leftWidth = mc.font.width(leftWord);
         int rightWidth = mc.font.width(rightWord);
         float total = (float)leftWidth + 7.0F + (float)rightWidth;
         float leftTarget = -total * 0.5F;
         float rightTarget = leftTarget + (float)leftWidth + 7.0F;
         int color = TORenderUtils.applyAlpha(-1, alpha);
         drawScaledWord(graphics, mc, leftWord, centerX, titleY, scale, Mth.lerp(slide, (float)(-leftWidth) * 0.5F, leftTarget), color);
         drawScaledWord(graphics, mc, rightWord, centerX, titleY, scale, Mth.lerp(slide, (float)(-rightWidth) * 0.5F, rightTarget), color);
      }
   }

   private static void drawScaledWord(GuiGraphics graphics, Minecraft mc, Component word, int centerX, int titleY, float scale, float offsetX, int color) {
      graphics.pose().pushPose();
      graphics.pose().translate((float)centerX, (float)titleY, 0.0F);
      graphics.pose().scale(scale, scale, 1.0F);
      graphics.pose().translate(offsetX, 0.0F, 0.0F);
      graphics.drawString(mc.font, word, 0, 0, color, true);
      graphics.pose().popPose();
   }

   private static void drawTimePlate(GuiGraphics graphics, Minecraft mc, int centerX, int y, float alpha, float shaderTime) {
      if (alpha > 0.02F) {
         int textWidth = mc.font.width(timeLabel);
         int plateWidth = textWidth + 20;
         int plateHeight = 9 + 6;
         int plateX = -plateWidth / 2;
         float shimmer = 0.8F + 0.2F * Mth.sin(shaderTime * 1.9F);
         int light = TORenderUtils.applyAlpha(-788484, alpha * shimmer);
         int dark = TORenderUtils.applyAlpha(accentColor, alpha * 0.85F);
         graphics.flush();
         graphics.pose().pushPose();
         graphics.pose().translate((float)centerX, (float)y, 0.0F);
         graphics.pose().scale(0.85F, 0.85F, 1.0F);
         TORenderUtils.drawClippedGradientRect(
            graphics, plateX, 0, plateWidth, plateHeight, 3, shade(accentColor, 0.26F, alpha * 0.92F), shade(accentColor, 0.1F, alpha * 0.92F)
         );
         TORenderUtils.drawClippedBorder(graphics, plateX, 0, plateWidth, plateHeight, 3, light, dark);
         graphics.drawString(mc.font, timeLabel, -textWidth / 2, (plateHeight - 9) / 2, TORenderUtils.applyAlpha(-1446156, alpha), true);
         graphics.pose().popPose();
      }
   }

   private static void drawShaderQuad(
      GuiGraphics graphics, ShaderInstance shader, float x, float y, float width, float height, ChallengeCompleteOverlay.UniformSetup setup
   ) {
      if (shader != null && width > 0.0F && height > 0.0F) {
         graphics.flush();
         RenderSystem.setShader(() -> shader);
         setup.apply(shader);
         RenderSystem.enableBlend();
         RenderSystem.disableCull();
         RenderSystem.depthMask(false);
         Matrix4f pose = graphics.pose().last().pose();
         Tesselator tesselator = Tesselator.getInstance();
         BufferBuilder buffer = tesselator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
         buffer.addVertex(pose, x, y + height, 0.0F).setUv(0.0F, 1.0F);
         buffer.addVertex(pose, x + width, y + height, 0.0F).setUv(1.0F, 1.0F);
         buffer.addVertex(pose, x + width, y, 0.0F).setUv(1.0F, 0.0F);
         buffer.addVertex(pose, x, y, 0.0F).setUv(0.0F, 0.0F);
         BufferUploader.drawWithShader(buffer.build());
         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
      }
   }

   private static void applyTint(ShaderInstance shader, int color) {
      shader.safeGetUniform("Tint").set((float)(color >> 16 & 0xFF) / 255.0F, (float)(color >> 8 & 0xFF) / 255.0F, (float)(color & 0xFF) / 255.0F);
   }

   private static int shade(int color, float factor, float alpha) {
      int red = (int)((float)(color >> 16 & 0xFF) * factor);
      int green = (int)((float)(color >> 8 & 0xFF) * factor);
      int blue = (int)((float)(color & 0xFF) * factor);
      return TORenderUtils.applyAlpha(red << 16 | green << 8 | blue, alpha);
   }

   private static float phase(long elapsed, long start, long length) {
      return Mth.clamp((float)(elapsed - start) / (float)length, 0.0F, 1.0F);
   }

   private static float smoothLimit(float t) {
      return Mth.clamp((t - 0.45F) / 0.45F, 0.0F, 1.0F);
   }

   private static float easeOutBack(float t) {
      float inverted = t - 1.0F;
      return 1.0F + 2.70158F * inverted * inverted * inverted + 1.70158F * inverted * inverted;
   }

   private static float easeOutCubic(float t) {
      float inverted = 1.0F - t;
      return 1.0F - inverted * inverted * inverted;
   }

   private static String formatTime(int ticks) {
      int totalSeconds = Math.max(0, ticks) / 20;
      int hours = totalSeconds / 3600;
      int minutes = totalSeconds % 3600 / 60;
      int seconds = totalSeconds % 60;
      if (hours > 0) {
         return hours + "h " + minutes + "m " + seconds + "s";
      } else {
         return minutes > 0 ? minutes + "m " + seconds + "s" : seconds + "s";
      }
   }

   @FunctionalInterface
   private interface UniformSetup {
      void apply(ShaderInstance var1);
   }
}
