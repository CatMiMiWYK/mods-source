package com.gametechbc.traveloptics.overlay;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class ScreenEffectOverlayHelper {
   public static void renderFlashOverlay(GuiGraphics guiGraphics, float alpha, int color) {
      Minecraft mc = Minecraft.getInstance();
      int screenWidth = mc.getWindow().getGuiScaledWidth();
      int screenHeight = mc.getWindow().getGuiScaledHeight();
      float red = (float)(color >> 16 & 0xFF) / 255.0F;
      float green = (float)(color >> 8 & 0xFF) / 255.0F;
      float blue = (float)(color & 0xFF) / 255.0F;
      PoseStack poseStack = guiGraphics.pose();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      BufferBuilder buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      Matrix4f matrix = poseStack.last().pose();
      buffer.addVertex(matrix, 0.0F, (float)screenHeight, 0.0F).setColor(red, green, blue, alpha);
      buffer.addVertex(matrix, (float)screenWidth, (float)screenHeight, 0.0F).setColor(red, green, blue, alpha);
      buffer.addVertex(matrix, (float)screenWidth, 0.0F, 0.0F).setColor(red, green, blue, alpha);
      buffer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(red, green, blue, alpha);
      BufferUploader.drawWithShader(buffer.build());
      RenderSystem.disableBlend();
   }

   public static void renderEnhancedInversionPattern(GuiGraphics guiGraphics, int screenWidth, int screenHeight, float intensity) {
      if (!(intensity <= 0.0F)) {
         PoseStack poseStack = guiGraphics.pose();
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(SourceFactor.ONE_MINUS_DST_COLOR, DestFactor.ZERO);
         RenderSystem.setShader(GameRenderer::getPositionColorShader);
         BufferBuilder buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
         Matrix4f matrix = poseStack.last().pose();
         float inversionAlpha = Math.min(intensity * 1.5F, 0.95F);
         inversionAlpha *= inversionAlpha;
         buffer.addVertex(matrix, 0.0F, (float)screenHeight, 0.0F).setColor(0.97F, 0.97F, 0.97F, inversionAlpha);
         buffer.addVertex(matrix, (float)screenWidth, (float)screenHeight, 0.0F).setColor(0.97F, 0.97F, 0.97F, inversionAlpha);
         buffer.addVertex(matrix, (float)screenWidth, 0.0F, 0.0F).setColor(0.97F, 0.97F, 0.97F, inversionAlpha);
         buffer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(0.97F, 0.97F, 0.97F, inversionAlpha);
         BufferUploader.drawWithShader(buffer.build());
         RenderSystem.blendFunc(SourceFactor.DST_COLOR, DestFactor.ZERO);
         buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
         float contrastAlpha = intensity * 0.7F;
         contrastAlpha *= contrastAlpha;
         float contrastDarkness = 0.25F;
         buffer.addVertex(matrix, 0.0F, (float)screenHeight, 0.0F).setColor(contrastDarkness, contrastDarkness, contrastDarkness, contrastAlpha);
         buffer.addVertex(matrix, (float)screenWidth, (float)screenHeight, 0.0F)
            .setColor(contrastDarkness, contrastDarkness, contrastDarkness, contrastAlpha)
            ;
         buffer.addVertex(matrix, (float)screenWidth, 0.0F, 0.0F).setColor(contrastDarkness, contrastDarkness, contrastDarkness, contrastAlpha);
         buffer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(contrastDarkness, contrastDarkness, contrastDarkness, contrastAlpha);
         BufferUploader.drawWithShader(buffer.build());
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
      }
   }

   public static void renderEnhancedDesaturation(GuiGraphics guiGraphics, int screenWidth, int screenHeight, float intensity) {
      PoseStack poseStack = guiGraphics.pose();
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(SourceFactor.DST_COLOR, DestFactor.SRC_COLOR);
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      BufferBuilder buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      Matrix4f matrix = poseStack.last().pose();
      float desatAlpha = Math.min(intensity * 1.4F, 1.0F);
      float grayValue = 0.4F;
      buffer.addVertex(matrix, 0.0F, (float)screenHeight, 0.0F).setColor(grayValue, grayValue, grayValue, desatAlpha);
      buffer.addVertex(matrix, (float)screenWidth, (float)screenHeight, 0.0F).setColor(grayValue, grayValue, grayValue, desatAlpha);
      buffer.addVertex(matrix, (float)screenWidth, 0.0F, 0.0F).setColor(grayValue, grayValue, grayValue, desatAlpha);
      buffer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(grayValue, grayValue, grayValue, desatAlpha);
      BufferUploader.drawWithShader(buffer.build());
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
   }

   public static void renderFullScreenQuad(PoseStack poseStack, int screenWidth, int screenHeight, float red, float green, float blue, float alpha) {
      BufferBuilder buffer = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      Matrix4f matrix = poseStack.last().pose();
      buffer.addVertex(matrix, 0.0F, (float)screenHeight, 0.0F).setColor(red, green, blue, alpha);
      buffer.addVertex(matrix, (float)screenWidth, (float)screenHeight, 0.0F).setColor(red, green, blue, alpha);
      buffer.addVertex(matrix, (float)screenWidth, 0.0F, 0.0F).setColor(red, green, blue, alpha);
      buffer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(red, green, blue, alpha);
      BufferUploader.drawWithShader(buffer.build());
   }
}
