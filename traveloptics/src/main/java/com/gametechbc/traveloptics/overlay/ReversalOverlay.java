package com.gametechbc.traveloptics.overlay;

import com.gametechbc.traveloptics.config.ClientConfig;
import com.gametechbc.traveloptics.effects.reversal.ReversalComboManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ReversalOverlay {
   private static final long TOTAL_DURATION = 3000L;
   private static final long FRAME_DURATION = 150L;
   private static final float BASE_Y_FRACTION = 0.176F;
   private static final float REFERENCE_HEIGHT = 540.0F;
   private static final int HOTBAR_CLEARANCE = 52;
   private static final long FLASH_DURATION = 110L;
   private static final long IMPACT_DURATION = 460L;
   private static final long TALLY_DURATION = 480L;
   private static final long STEP_POP_DURATION = 180L;
   private static final long DRAIN_DURATION = 1500L;
   private static final long SAG_DURATION = 900L;
   private static final ResourceLocation[] FRAME_TEXTURES = new ResourceLocation[]{
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/reversal/reversal_1.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/reversal/reversal_2.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/reversal/reversal_3.png"),
      ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/reversal/reversal_4.png")
   };
   private static boolean isActive = false;
   private static long effectStartTime = 0L;
   private static boolean isProjectile = false;
   private static float damage = 0.0F;
   private static int comboStacks = 0;
   private static boolean showCombo = false;
   private static boolean isMiss = false;
   private static int lostStacks = 0;
   private static int previousStacks = 0;
   private static int lastRenderedStacks = -1;
   private static long lastStepTime = 0L;

   public static void renderOverlay(GuiGraphics graphics, Player player, int screenWidth, int screenHeight) {
      if ((Boolean)ClientConfig.enableReversalOverlay.get()) {
         if (isActive && player != null) {
            long elapsed = System.currentTimeMillis() - effectStartTime;
            if (elapsed >= 3000L) {
               isActive = false;
            } else {
               float alpha = 1.0F;
               if (elapsed > 2500L) {
                  alpha = (float)(3000L - elapsed) / 500.0F;
               }

               renderReversalEffect(graphics, screenWidth, screenHeight, elapsed, alpha);
            }
         }
      }
   }

   private static void renderReversalEffect(GuiGraphics graphics, int screenWidth, int screenHeight, long elapsed, float alpha) {
      int xOffset = (Integer)ClientConfig.reversalOverlayXOffset.get();
      int yOffset = (Integer)ClientConfig.reversalOverlayYOffset.get();
      float uiScale = 1.15F * Mth.clamp((float)screenHeight / 540.0F, 0.82F, 1.08F);
      int centerX = screenWidth / 2 + xOffset;
      int centerY = screenHeight / 2 + Mth.floor((float)screenHeight * 0.176F) + yOffset;
      int currentFrame = (int)(elapsed / 150L % (long)FRAME_TEXTURES.length);
      Font font = Minecraft.getInstance().font;
      PoseStack poseStack = graphics.pose();
      int slashSize = 156;
      float intensity = isMiss ? 0.0F : 0.65F + (float)comboStacks / (float)ReversalComboManager.getMaxStacks();
      float punch = isMiss ? 0.0F : 1.0F - easeOutBack(progress(elapsed, 460L));
      float flash = isMiss ? 0.0F : 1.0F - progress(elapsed, 110L);
      float sag = isMiss ? easeOutCubic(progress(elapsed, 900L)) : 0.0F;
      float breathe = isMiss ? 0.0F : Mth.sin((float)elapsed * 0.007F) * 0.025F;
      String primaryText = isMiss ? "Missed" : (isProjectile ? "Projectile" : String.format("%.0f", damage));
      float baseTextScale;
      if (!isMiss && !isProjectile) {
         int damageLength = primaryText.length();
         if (damageLength <= 3) {
            baseTextScale = 2.4F;
         } else {
            baseTextScale = Math.max(2.4F - (float)(damageLength - 3) * 0.15F, 1.0F);
         }
      } else {
         baseTextScale = 1.4F;
      }

      float layoutScale = baseTextScale * 1.1F;
      float textScale = layoutScale * (1.0F + punch * 1.15F * intensity + breathe) * (1.0F - sag * 0.12F);
      int primaryHeight = (int)(9.0F * layoutScale);
      boolean showSecondaryLine = showCombo || isMiss;
      int displayedStacks;
      if (isMiss) {
         displayedStacks = Mth.ceil((float)lostStacks * (1.0F - easeOutCubic(progress(elapsed, 1500L))));
      } else {
         float tally = easeOutCubic(progress(elapsed, 480L));
         displayedStacks = previousStacks + Mth.floor((float)(comboStacks - previousStacks) * tally);
      }

      if (displayedStacks != lastRenderedStacks) {
         lastRenderedStacks = displayedStacks;
         lastStepTime = elapsed;
      }

      float stepPop = isMiss ? 0.0F : 1.0F - progress(elapsed - lastStepTime, 180L);
      float displayedBonus = ReversalComboManager.getComboBonus(displayedStacks);
      String secondaryText = displayedStacks + " Combo +" + String.format("%.2f", displayedBonus) + "x";
      float secondaryScale = 1.08F;
      int secondaryHeight = (int)(9.0F * secondaryScale);
      int totalHeight = slashSize - 70 + primaryHeight + (showSecondaryLine ? 2 + secondaryHeight : 0);
      int startY = centerY - totalHeight / 2;
      int scaledBottom = Mth.ceil((float)(startY + totalHeight) * uiScale - (uiScale - 1.0F) * (float)centerY);
      int maxBottom = screenHeight - 52;
      if (scaledBottom > maxBottom) {
         startY -= Mth.ceil((float)(scaledBottom - maxBottom) / uiScale);
      }

      int slashCenterY = (int)((float)startY + (float)slashSize / 2.0F);
      int pivotY = startY + totalHeight / 2;
      poseStack.pushPose();
      poseStack.translate((float)centerX, (float)pivotY, 0.0F);
      poseStack.scale(uiScale, uiScale, 1.0F);
      poseStack.translate((float)(-centerX), (float)(-pivotY), 0.0F);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      int accentColor = comboColor(comboStacks);
      if (!isMiss) {
         renderImpactBar(graphics, centerX, startY + slashSize - 70 + primaryHeight / 2, punch, alpha, intensity, accentColor);
      }

      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
      float slashScale = 1.4F * (1.0F + punch * 0.35F * intensity) * (1.0F - sag * 0.06F);
      float slashSpin = 99.0F + (isMiss ? sag * 5.0F : -punch * 22.0F * intensity);
      poseStack.pushPose();
      poseStack.translate((float)centerX, (float)slashCenterY + sag * 3.0F, 0.0F);
      poseStack.scale(slashScale, slashScale, 1.0F);
      poseStack.mulPose(Axis.ZP.rotationDegrees(slashSpin));
      poseStack.translate(-56.0F, -56.0F, 0.0F);
      graphics.blit(FRAME_TEXTURES[currentFrame], 0, 0, 0.0F, 0.0F, 112, 112, 112, 112);
      poseStack.popPose();
      int textY = startY + slashSize - 70;
      float shakeAmp = punch > 0.0F ? punch * punch * 9.0F * intensity : 0.0F;
      float shakeX = isMiss ? 0.0F : Mth.sin((float)elapsed * 0.16F) * shakeAmp;
      float shakeY = isMiss ? sag * 5.0F : Mth.cos((float)elapsed * 0.21F) * shakeAmp * 0.7F;
      int primaryColor = isMiss
         ? colorWithAlpha(lerpColor(16726843, 14689830, sag), alpha)
         : colorWithAlpha(lerpColor(accentColor, 16777215, Math.min(1.0F, flash + punch * 0.6F)), alpha);
      if (!isMiss && punch > 0.02F) {
         for (int echo = 1; echo <= 3; echo++) {
            float spread = punch * intensity * 0.3F * (float)echo;
            float echoAlpha = alpha * punch * 0.3F / (float)echo;
            drawCenteredScaled(
               graphics,
               font,
               primaryText,
               (float)centerX + shakeX,
               (float)textY + shakeY,
               textScale * (1.0F + spread),
               colorWithAlpha(accentColor, echoAlpha),
               false
            );
         }
      }

      if (!isMiss && flash > 0.01F) {
         drawCenteredScaled(
            graphics,
            font,
            primaryText,
            (float)centerX + shakeX,
            (float)textY + shakeY,
            textScale * (1.0F + flash * 0.9F),
            colorWithAlpha(16777215, alpha * flash * 0.8F),
            false
         );
      }

      drawCenteredScaled(graphics, font, primaryText, (float)centerX + shakeX, (float)textY + shakeY, textScale, primaryColor, true);
      if (showSecondaryLine) {
         int secondaryY = textY + primaryHeight + 2;
         float secondaryPop = isMiss ? 0.0F : stepPop * (0.55F + intensity * 0.25F);
         float secondaryDrift = isMiss ? sag * 4.0F : -stepPop * 3.0F;
         float finalSecondaryScale = secondaryScale * (1.0F + secondaryPop);
         int secondaryColor = isMiss
            ? colorWithAlpha(lerpColor(16743034, 15226197, sag), alpha * (1.0F - sag * 0.15F))
            : colorWithAlpha(lerpColor(accentColor, 16777215, stepPop * 0.85F), alpha);
         if (!isMiss && stepPop > 0.02F) {
            drawCenteredScaled(
               graphics,
               font,
               secondaryText,
               (float)centerX,
               (float)secondaryY + secondaryDrift,
               finalSecondaryScale * (1.0F + stepPop * 0.35F),
               colorWithAlpha(accentColor, alpha * stepPop * 0.35F),
               false
            );
         }

         drawCenteredScaled(
            graphics, font, secondaryText, (float)centerX, (float)secondaryY + secondaryDrift, finalSecondaryScale, secondaryColor, !isMiss && stepPop > 0.05F
         );
      }

      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableBlend();
      poseStack.popPose();
   }

   private static void renderImpactBar(GuiGraphics graphics, int centerX, int centerY, float punch, float alpha, float intensity, int color) {
      if (!(punch <= 0.02F)) {
         int halfWidth = (int)((1.0F - punch) * (70.0F + intensity * 55.0F));
         int barAlpha = (int)(Mth.clamp(alpha * punch * 0.7F, 0.0F, 1.0F) * 255.0F);
         if (barAlpha > 0 && halfWidth > 0) {
            graphics.fill(centerX - halfWidth, centerY - 1, centerX + halfWidth, centerY + 1, barAlpha << 24 | color & 16777215);
            graphics.fill(centerX - halfWidth, centerY - 3, centerX + halfWidth, centerY - 2, barAlpha / 3 << 24 | 16777215);
            graphics.fill(centerX - halfWidth, centerY + 2, centerX + halfWidth, centerY + 3, barAlpha / 3 << 24 | 16777215);
         }
      }
   }

   private static void drawCenteredScaled(GuiGraphics graphics, Font font, String text, float x, float y, float scale, int color, boolean shadow) {
      PoseStack poseStack = graphics.pose();
      poseStack.pushPose();
      poseStack.translate(x, y, 0.0F);
      poseStack.scale(scale, scale, 1.0F);
      graphics.drawString(font, text, -font.width(text) / 2, 0, color, shadow);
      poseStack.popPose();
   }

   private static int comboColor(int stacks) {
      return 65535;
   }

   private static float progress(long elapsed, long duration) {
      return Mth.clamp((float)elapsed / (float)duration, 0.0F, 1.0F);
   }

   private static float easeOutCubic(float t) {
      float inverted = 1.0F - t;
      return 1.0F - inverted * inverted * inverted;
   }

   private static float easeOutBack(float t) {
      float overshoot = 1.9F;
      float scaled = overshoot + 1.0F;
      float inverted = t - 1.0F;
      return 1.0F + scaled * inverted * inverted * inverted + overshoot * inverted * inverted;
   }

   private static int lerpColor(int from, int to, float t) {
      float clamped = Mth.clamp(t, 0.0F, 1.0F);
      int r = Mth.lerpInt(clamped, from >> 16 & 0xFF, to >> 16 & 0xFF);
      int g = Mth.lerpInt(clamped, from >> 8 & 0xFF, to >> 8 & 0xFF);
      int b = Mth.lerpInt(clamped, from & 0xFF, to & 0xFF);
      return r << 16 | g << 8 | b;
   }

   private static int colorWithAlpha(int rgb, float alpha) {
      return (int)(Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F) << 24 | rgb & 16777215;
   }

   public static void triggerEffect(boolean projectile, float dmg, float mult, int stacks, boolean displayCombo) {
      isActive = true;
      effectStartTime = System.currentTimeMillis();
      isProjectile = projectile;
      damage = dmg;
      previousStacks = Math.max(0, stacks - 1);
      comboStacks = stacks;
      showCombo = displayCombo;
      isMiss = false;
      lastRenderedStacks = -1;
      lastStepTime = 0L;
   }

   public static void triggerMissEffect(int stacksLost) {
      isActive = true;
      effectStartTime = System.currentTimeMillis();
      isMiss = true;
      lostStacks = stacksLost;
      previousStacks = stacksLost;
      showCombo = false;
      lastRenderedStacks = -1;
      lastStepTime = 0L;
   }

   public static boolean isActive() {
      return isActive;
   }
}
