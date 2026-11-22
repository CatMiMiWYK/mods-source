package com.gametechbc.traveloptics.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.network.chat.Component;

public class ZaevorathGlitchRenderer {
   private static final int GLITCH_COOLDOWN_MIN = 20;
   private static final int GLITCH_COOLDOWN_MAX = 100;
   private static final int GLITCH_BURST_MIN = 4;
   private static final int GLITCH_BURST_MAX = 14;
   private static final float GLITCH_FIRE_CHANCE = 0.5F;
   private static final int GLITCH_COLOR_A = 16729343;
   private static final int GLITCH_COLOR_B = 16777215;
   private static final int GLITCH_SHADOW = 6684774;
   private static final int ECHO_COLOR_A = -2013200572;
   private static final int ECHO_COLOR_B = -1996536832;
   private static final int ECHO_OFFSET_X = 3;
   private static final int ECHO_OFFSET_Y = 1;
   public static final int COLOR_NATURE_MAIN = 7591680;
   public static final int COLOR_NATURE_SHADOW = 2772992;
   public static final int COLOR_FIRE_MAIN = 16746269;
   public static final int COLOR_FIRE_SHADOW = 7023104;
   public static final int COLOR_AQUA_MAIN = 7787510;
   public static final int COLOR_AQUA_SHADOW = 1722970;
   private static final Random RANDOM = new Random();
   private static int glitchCooldown = 0;
   private static int glitchFramesRemaining = 0;
   private static boolean showSaelune = false;
   private static int glitchOffsetX = 0;
   private static float glitchOffsetY = 0.0F;
   private static float glitchScaleX = 1.0F;
   private static boolean drawEcho = false;
   private static boolean skipSlice = false;
   private static int sliceY = 0;

   public static void tick() {
      if (glitchFramesRemaining > 0) {
         glitchFramesRemaining--;
         showSaelune = RANDOM.nextBoolean();
         glitchOffsetX = RANDOM.nextInt(7) - 3;
         glitchOffsetY = (RANDOM.nextFloat() - 0.5F) * 2.0F;
         glitchScaleX = 0.88F + RANDOM.nextFloat() * 0.28F;
         drawEcho = RANDOM.nextFloat() < 0.6F;
         skipSlice = RANDOM.nextFloat() < 0.4F;
         sliceY = RANDOM.nextInt(9);
      } else {
         showSaelune = false;
         glitchOffsetX = 0;
         glitchOffsetY = 0.0F;
         glitchScaleX = 1.0F;
         drawEcho = false;
         skipSlice = false;
         if (glitchCooldown > 0) {
            glitchCooldown--;
         } else {
            glitchCooldown = 20 + RANDOM.nextInt(80);
            if (RANDOM.nextFloat() < 0.5F) {
               glitchFramesRemaining = 4 + RANDOM.nextInt(10);
            }
         }
      }
   }

   public static void renderName(GuiGraphics guiGraphics, int screenCenterX, int nameY, int mainColor, int shadowColor) {
      Minecraft mc = Minecraft.getInstance();
      boolean isGlitching = glitchFramesRemaining > 0 || showSaelune;
      Component displayName;
      int displayColor;
      int displayShadow;
      if (isGlitching && showSaelune) {
         displayName = Component.literal("Saelune");
         displayColor = RANDOM.nextBoolean() ? 16729343 : 16777215;
         displayShadow = 6684774;
      } else {
         displayName = Component.literal("Zaevorath");
         displayColor = mainColor;
         displayShadow = shadowColor;
      }

      int textWidth = mc.font.width(displayName);
      int drawX = screenCenterX - textWidth / 2 + (isGlitching ? glitchOffsetX : 0);
      float drawY = (float)nameY + (isGlitching ? glitchOffsetY : 0.0F);
      PoseStack poseStack = guiGraphics.pose();
      if (isGlitching && drawEcho) {
         poseStack.pushPose();
         poseStack.translate((float)(drawX + 3), drawY + 1.0F, 0.0F);
         poseStack.scale(glitchScaleX, 1.0F, 1.0F);
         mc.font
            .drawInBatch(
               displayName.getVisualOrderText(),
               0.0F,
               0.0F,
               RANDOM.nextBoolean() ? -2013200572 : -1996536832,
               false,
               poseStack.last().pose(),
               guiGraphics.bufferSource(),
               DisplayMode.NORMAL,
               0,
               240
            );
         poseStack.popPose();
      }

      if (isGlitching && skipSlice) {
         int sliceAbsY = (int)drawY + sliceY;
         if (sliceAbsY > (int)drawY) {
            RenderSystem.enableScissor(0, guiGraphics.guiHeight() - sliceAbsY, guiGraphics.guiWidth(), guiGraphics.guiHeight() - (int)drawY);
            poseStack.pushPose();
            poseStack.translate((float)drawX, drawY, 0.0F);
            poseStack.scale(glitchScaleX, 1.0F, 1.0F);
            mc.font
               .drawInBatch8xOutline(displayName.getVisualOrderText(), 0.0F, 0.0F, displayColor, displayShadow, poseStack.last().pose(), guiGraphics.bufferSource(), 240);
            poseStack.popPose();
            RenderSystem.disableScissor();
         }

         int bottomY = sliceAbsY + 2;
         RenderSystem.enableScissor(0, guiGraphics.guiHeight() - (int)(drawY + 9.0F), guiGraphics.guiWidth(), guiGraphics.guiHeight() - bottomY);
         poseStack.pushPose();
         poseStack.translate((float)(drawX + RANDOM.nextInt(5) - 2), drawY, 0.0F);
         poseStack.scale(glitchScaleX, 1.0F, 1.0F);
         mc.font.drawInBatch8xOutline(displayName.getVisualOrderText(), 0.0F, 0.0F, displayColor, displayShadow, poseStack.last().pose(), guiGraphics.bufferSource(), 240);
         poseStack.popPose();
         RenderSystem.disableScissor();
      } else {
         poseStack.pushPose();
         poseStack.translate((float)drawX, drawY, 0.0F);
         if (isGlitching) {
            poseStack.scale(glitchScaleX, 1.0F, 1.0F);
         }

         mc.font.drawInBatch8xOutline(displayName.getVisualOrderText(), 0.0F, 0.0F, displayColor, displayShadow, poseStack.last().pose(), guiGraphics.bufferSource(), 240);
         poseStack.popPose();
      }
   }
}
