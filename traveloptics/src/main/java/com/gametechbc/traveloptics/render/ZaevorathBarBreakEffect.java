package com.gametechbc.traveloptics.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class ZaevorathBarBreakEffect {
   private static final int SHAKE_DURATION = 15;
   private static final int GLITCH_TRANSITION_DURATION = 25;
   private static final int IMPACT_BURST_TICKS = 4;
   private static int shakeTicks = 0;
   private static int glitchTransitionTicks = 0;
   private static int shakeOffsetX = 0;
   private static int shakeOffsetY = 0;
   private static boolean inTransition = false;
   private static boolean cachedShowLunaThisFrame = false;
   private static boolean hasGlitchSlice = false;
   private static int glitchSliceY = 0;
   private static int glitchSliceShiftX = 0;
   private static int glitchSliceHeight = 0;
   private static boolean hasSecondSlice = false;
   private static int glitchSlice2Y = 0;
   private static int glitchSlice2ShiftX = 0;
   private static int glitchSlice2Height = 0;
   private static final Random RANDOM = new Random();

   public static void triggerBreak() {
      shakeTicks = 15;
      glitchTransitionTicks = 25;
      inTransition = true;
   }

   public static void tick() {
      if (shakeTicks > 0) {
         shakeTicks--;
         if (shakeTicks >= 11) {
            int burstMag = 14 + RANDOM.nextInt(9);
            shakeOffsetX = (RANDOM.nextBoolean() ? 1 : -1) * burstMag;
            shakeOffsetY = (RANDOM.nextBoolean() ? 1 : -1) * (4 + RANDOM.nextInt(6));
         } else {
            float rawProgress = (float)shakeTicks / 11.0F;
            float curve = rawProgress * rawProgress;
            int maxOffset = (int)(13.0F * curve) + 1;
            shakeOffsetX = RANDOM.nextInt(maxOffset * 2 + 1) - maxOffset;
            shakeOffsetY = RANDOM.nextInt(maxOffset * 2 + 1) - maxOffset;
         }
      } else {
         shakeOffsetX = 0;
         shakeOffsetY = 0;
      }

      if (glitchTransitionTicks > 0) {
         glitchTransitionTicks--;
         float progress = (float)glitchTransitionTicks / 25.0F;
         float lunaChance;
         if (progress > 0.5F) {
            lunaChance = RANDOM.nextBoolean() ? 1.0F : 0.0F;
         } else if (progress > 0.2F) {
            lunaChance = 0.85F;
         } else {
            lunaChance = progress * 4.25F;
         }

         cachedShowLunaThisFrame = RANDOM.nextFloat() < lunaChance;
         if (progress > 0.3F && RANDOM.nextFloat() < 0.8F) {
            hasGlitchSlice = true;
            glitchSliceY = RANDOM.nextInt(20);
            glitchSliceShiftX = RANDOM.nextInt(22) - 11;
            glitchSliceHeight = 3 + RANDOM.nextInt(7);
         } else {
            hasGlitchSlice = false;
         }

         if (progress > 0.35F && RANDOM.nextFloat() < 0.6F) {
            hasSecondSlice = true;
            glitchSlice2Y = RANDOM.nextInt(20);
            glitchSlice2ShiftX = RANDOM.nextInt(16) - 8;
            glitchSlice2Height = 2 + RANDOM.nextInt(5);
         } else {
            hasSecondSlice = false;
         }

         if (glitchTransitionTicks == 0) {
            inTransition = false;
            cachedShowLunaThisFrame = false;
            hasGlitchSlice = false;
            hasSecondSlice = false;
         }
      } else {
         cachedShowLunaThisFrame = false;
         hasGlitchSlice = false;
         hasSecondSlice = false;
      }
   }

   public static boolean isShaking() {
      return shakeTicks > 0;
   }

   public static boolean isInTransition() {
      return inTransition;
   }

   public static boolean showLunaThisFrame() {
      return cachedShowLunaThisFrame;
   }

   public static int getShakeX() {
      return shakeOffsetX;
   }

   public static int getShakeY() {
      return shakeOffsetY;
   }

   public static boolean hasGlitchSlice() {
      return hasGlitchSlice;
   }

   public static int getGlitchSliceY() {
      return glitchSliceY;
   }

   public static int getGlitchSliceShiftX() {
      return glitchSliceShiftX;
   }

   public static int getGlitchSliceHeight() {
      return glitchSliceHeight;
   }

   public static boolean hasSecondSlice() {
      return hasSecondSlice;
   }

   public static int getGlitchSlice2Y() {
      return glitchSlice2Y;
   }

   public static int getGlitchSlice2ShiftX() {
      return glitchSlice2ShiftX;
   }

   public static int getGlitchSlice2Height() {
      return glitchSlice2Height;
   }

   public static void applyGlitchSliceOnBar(
      GuiGraphics guiGraphics, ResourceLocation tex, int barX, int barY, int totalWidth, int barHeight, int texU, int texFillV, int texW, int texH
   ) {
      if (isInTransition()) {
         if (isShaking()) {
            int echoShift = getShakeX() > 0 ? -7 : 7;
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.35F);
            guiGraphics.blit(tex, barX + echoShift, barY, (float)texU, (float)texFillV, totalWidth, barHeight, texW, texH);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         }

         if (hasGlitchSlice()) {
            renderBarSlice(
               guiGraphics,
               tex,
               barX,
               barY,
               totalWidth,
               barHeight,
               texU,
               texFillV,
               texW,
               texH,
               getGlitchSliceY(),
               getGlitchSliceShiftX(),
               getGlitchSliceHeight()
            );
         }

         if (hasSecondSlice()) {
            renderBarSlice(
               guiGraphics,
               tex,
               barX,
               barY,
               totalWidth,
               barHeight,
               texU,
               texFillV,
               texW,
               texH,
               getGlitchSlice2Y(),
               getGlitchSlice2ShiftX(),
               getGlitchSlice2Height()
            );
         }
      }
   }

   public static void renderBarSlice(
      GuiGraphics guiGraphics,
      ResourceLocation tex,
      int barX,
      int barY,
      int totalWidth,
      int barHeight,
      int texU,
      int texFillV,
      int texW,
      int texH,
      int sliceY,
      int sliceShiftX,
      int sliceH
   ) {
      int scissorTop = barY + sliceY;
      int scissorBot = scissorTop + sliceH;
      if (scissorTop < scissorBot) {
         RenderSystem.enableScissor(0, guiGraphics.guiHeight() - scissorBot, guiGraphics.guiWidth(), guiGraphics.guiHeight() - scissorTop);
         guiGraphics.blit(tex, barX + sliceShiftX, barY, (float)texU, (float)texFillV, totalWidth, barHeight, texW, texH);
         RenderSystem.disableScissor();
      }
   }
}
