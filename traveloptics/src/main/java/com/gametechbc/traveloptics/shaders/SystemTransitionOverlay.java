package com.gametechbc.traveloptics.shaders;

import com.mojang.blaze3d.vertex.BufferUploader;

import com.gametechbc.traveloptics.init.TravelopticsShaders;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public final class SystemTransitionOverlay {
   private static final long EPOCH = Util.getMillis();

   private SystemTransitionOverlay() {
   }

   public static boolean render(
      GuiGraphics graphics, int x, int y, int width, int height, float progress, float phase, float focusX, float focusY, int tint, float alpha
   ) {
      ShaderInstance shader = TravelopticsShaders.getSystemTransition();
      if (shader != null && width > 0 && height > 0 && !(alpha <= 0.0F)) {
         graphics.flush();
         float time = (float)(Util.getMillis() - EPOCH) / 1000.0F;
         float red = (float)(tint >> 16 & 0xFF) / 255.0F;
         float green = (float)(tint >> 8 & 0xFF) / 255.0F;
         float blue = (float)(tint & 0xFF) / 255.0F;
         RenderSystem.setShader(TravelopticsShaders::getSystemTransition);
         shader.safeGetUniform("Time").set(time);
         shader.safeGetUniform("Aspect").set((float)width / (float)height);
         shader.safeGetUniform("Alpha").set(alpha);
         shader.safeGetUniform("Tint").set(red, green, blue);
         shader.safeGetUniform("Progress").set(progress);
         shader.safeGetUniform("Phase").set(phase);
         shader.safeGetUniform("Focus").set(focusX, focusY);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.depthMask(false);
         Matrix4f pose = graphics.pose().last().pose();
         Tesselator tesselator = Tesselator.getInstance();
         BufferBuilder buffer = tesselator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
         buffer.addVertex(pose, (float)x, (float)(y + height), 0.0F).setUv(0.0F, 1.0F);
         buffer.addVertex(pose, (float)(x + width), (float)(y + height), 0.0F).setUv(1.0F, 1.0F);
         buffer.addVertex(pose, (float)(x + width), (float)y, 0.0F).setUv(1.0F, 0.0F);
         buffer.addVertex(pose, (float)x, (float)y, 0.0F).setUv(0.0F, 0.0F);
         BufferUploader.drawWithShader(buffer.build());
         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
         return true;
      } else {
         return false;
      }
   }
}
