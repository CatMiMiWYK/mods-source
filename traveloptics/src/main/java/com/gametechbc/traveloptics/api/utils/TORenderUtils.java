package com.gametechbc.traveloptics.api.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class TORenderUtils {
   public static final int BG_OVERLAY = -184219123;
   public static final int BORDER_DARK = -4684277;
   public static final int BORDER_LIGHT = -6020;
   public static final int BORDER_HIGHLIGHT = -86;
   public static final int BUTTON_BG_TOP = -534634987;
   public static final int BUTTON_BG_BOTTOM = -535687160;
   public static final int BUTTON_HOVER_TOP = -533516763;
   public static final int BUTTON_HOVER_BOT = -534634984;
   public static final int TITLE_BAR_TOP = -535292912;
   public static final int TITLE_BAR_BOT = -535950584;
   public static final int WINDOW_BG_TOP = -401601272;
   public static final int WINDOW_BG_BOT = -402127094;
   public static final int TEXT_PRIMARY = -1;
   public static final int TEXT_GOLDEN = -6020;
   public static final int TEXT_MUTED = -6715307;
   public static final int TASKBAR_BG_TOP = -266857976;
   public static final int TASKBAR_BG_BOT = -267514874;
   private static float uiScale = 1.0F;

   public static void drawTexturedRect(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height, int alpha) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, (float)(alpha & 0xFF) / 255.0F);
      graphics.blit(texture, x, y, 0.0F, 0.0F, width, height, width, height);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableBlend();
   }

   public static void drawVerticalGradient(GuiGraphics graphics, int x, int y, int width, int height, int topColor, int bottomColor) {
      Matrix4f matrix = graphics.pose().last().pose();
      BufferBuilder buffer = beginQuads();
      verticalQuad(buffer, matrix, x, y, x + width, y + height, topColor, bottomColor);
      endQuads(buffer);
   }

   public static void drawHorizontalGradient(GuiGraphics graphics, int x, int y, int width, int height, int leftColor, int rightColor) {
      Matrix4f matrix = graphics.pose().last().pose();
      BufferBuilder buffer = beginQuads();
      horizontalQuad(buffer, matrix, x, y, x + width, y + height, leftColor, rightColor);
      endQuads(buffer);
   }

   public static void drawSolidRect(GuiGraphics graphics, int x, int y, int width, int height, int color) {
      drawVerticalGradient(graphics, x, y, width, height, color, color);
   }

   public static void drawClippedGradientRect(GuiGraphics graphics, int x, int y, int width, int height, int clipSize, int topColor, int bottomColor) {
      Matrix4f matrix = graphics.pose().last().pose();
      BufferBuilder buffer = beginQuads();
      verticalQuad(buffer, matrix, x + clipSize, y, x + width - clipSize, y + height, topColor, bottomColor);
      verticalQuad(buffer, matrix, x, y + clipSize, x + clipSize, y + height - clipSize, topColor, bottomColor);
      verticalQuad(buffer, matrix, x + width - clipSize, y + clipSize, x + width, y + height - clipSize, topColor, bottomColor);
      endQuads(buffer);
   }

   public static void drawClippedBorder(GuiGraphics graphics, int x, int y, int width, int height, int clipSize, int lightColor, int darkColor) {
      Matrix4f matrix = graphics.pose().last().pose();
      BufferBuilder buffer = beginQuads();
      horizontalQuad(buffer, matrix, x + clipSize, y, x + width - clipSize, y + 1, lightColor, darkColor);
      horizontalQuad(buffer, matrix, x + clipSize, y + height - 1, x + width - clipSize, y + height, darkColor, lightColor);
      verticalQuad(buffer, matrix, x, y + clipSize, x + 1, y + height - clipSize, lightColor, darkColor);
      verticalQuad(buffer, matrix, x + width - 1, y + clipSize, x + width, y + height - clipSize, darkColor, lightColor);
      verticalQuad(buffer, matrix, x, y + clipSize - 1, x + clipSize, y + clipSize, lightColor, lightColor);
      verticalQuad(buffer, matrix, x + clipSize - 1, y, x + clipSize, y + clipSize, lightColor, lightColor);
      verticalQuad(buffer, matrix, x + width - clipSize, y + clipSize - 1, x + width, y + clipSize, darkColor, darkColor);
      verticalQuad(buffer, matrix, x + width - clipSize, y, x + width - clipSize + 1, y + clipSize, darkColor, darkColor);
      verticalQuad(buffer, matrix, x, y + height - clipSize, x + clipSize, y + height - clipSize + 1, darkColor, darkColor);
      verticalQuad(buffer, matrix, x + clipSize - 1, y + height - clipSize, x + clipSize, y + height, darkColor, darkColor);
      verticalQuad(buffer, matrix, x + width - clipSize, y + height - clipSize, x + width, y + height - clipSize + 1, lightColor, lightColor);
      verticalQuad(buffer, matrix, x + width - clipSize, y + height - clipSize, x + width - clipSize + 1, y + height, lightColor, lightColor);
      endQuads(buffer);
   }

   public static void drawFadedRule(GuiGraphics graphics, int x, int y, int ruleWidth, int color) {
      int half = ruleWidth / 2;
      int transparent = color & 16777215;
      drawHorizontalGradient(graphics, x, y, half, 1, transparent, color);
      drawHorizontalGradient(graphics, x + half, y, half, 1, color, transparent);
   }

   public static void drawTitleMarker(GuiGraphics graphics, int x, int y, int color) {
      drawSolidRect(graphics, x, y, 2, 7, color);
      drawSolidRect(graphics, x + 3, y + 2, 1, 3, color);
   }

   public static void enableScissor(GuiGraphics graphics, int x1, int y1, int x2, int y2) {
      graphics.enableScissor(Math.round((float)x1 * uiScale), Math.round((float)y1 * uiScale), Math.round((float)x2 * uiScale), Math.round((float)y2 * uiScale));
   }

   public static void setUiScale(float scale) {
      uiScale = scale;
   }

   public static int applyAlpha(int color, float alpha) {
      int alphaValue = (int)(alpha * 255.0F) & 0xFF;
      return color & 16777215 | alphaValue << 24;
   }

   public static int applyAlpha(int color, int alpha) {
      return color & 16777215 | (alpha & 0xFF) << 24;
   }

   public static float easeOutCubic(float t) {
      float inverted = 1.0F - t;
      return 1.0F - inverted * inverted * inverted;
   }

   private static BufferBuilder beginQuads() {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      BufferBuilder buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      return buffer;
   }

   private static void endQuads(BufferBuilder buffer) {
      BufferUploader.drawWithShader(buffer.build());
      RenderSystem.disableBlend();
   }

   private static void verticalQuad(BufferBuilder buffer, Matrix4f matrix, int x0, int y0, int x1, int y1, int topColor, int bottomColor) {
      addVertex(buffer, matrix, x0, y0, topColor);
      addVertex(buffer, matrix, x0, y1, bottomColor);
      addVertex(buffer, matrix, x1, y1, bottomColor);
      addVertex(buffer, matrix, x1, y0, topColor);
   }

   private static void horizontalQuad(BufferBuilder buffer, Matrix4f matrix, int x0, int y0, int x1, int y1, int leftColor, int rightColor) {
      addVertex(buffer, matrix, x0, y0, leftColor);
      addVertex(buffer, matrix, x0, y1, leftColor);
      addVertex(buffer, matrix, x1, y1, rightColor);
      addVertex(buffer, matrix, x1, y0, rightColor);
   }

   private static void addVertex(BufferBuilder buffer, Matrix4f matrix, int x, int y, int color) {
      buffer.addVertex(matrix, (float)x, (float)y, 0.0F).setColor(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, color >>> 24);
   }
}
