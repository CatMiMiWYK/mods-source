package com.gametechbc.traveloptics.shaders;

import com.mojang.blaze3d.vertex.BufferUploader;

import com.gametechbc.traveloptics.api.client.ScreenBackdrop;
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
public class LunarTideBackdrop implements ScreenBackdrop {
   private static final long EPOCH = Util.getMillis();
   private float centerX = 0.64F;
   private float centerY = 0.3F;
   private float zoom = 1.0F;
   private float pitch = 0.34F;
   private float tideRate = 1.0F;
   private float causticGain = 1.0F;
   private float murk = 1.0F;
   private float exposure = 1.0F;
   private float vignetteStrength = 0.52F;
   private float timeScale = 1.0F;
   private float scrim = 0.42F;
   private boolean replacesWash = true;

   public static LunarTideBackdrop zaevorathUI() {
      return new LunarTideBackdrop()
         .center(0.64F, 0.3F)
         .zoom(1.0F)
         .pitch(0.34F)
         .tide(1.0F)
         .caustics(1.0F)
         .murk(1.0F)
         .exposure(1.0F)
         .vignette(0.52F)
         .scrim(0.42F);
   }

   public LunarTideBackdrop center(float x, float y) {
      this.centerX = x;
      this.centerY = y;
      return this;
   }

   public LunarTideBackdrop zoom(float zoom) {
      this.zoom = zoom;
      return this;
   }

   public LunarTideBackdrop pitch(float pitch) {
      this.pitch = pitch;
      return this;
   }

   public LunarTideBackdrop tide(float tideRate) {
      this.tideRate = tideRate;
      return this;
   }

   public LunarTideBackdrop caustics(float causticGain) {
      this.causticGain = causticGain;
      return this;
   }

   public LunarTideBackdrop murk(float murk) {
      this.murk = murk;
      return this;
   }

   public LunarTideBackdrop exposure(float exposure) {
      this.exposure = exposure;
      return this;
   }

   public LunarTideBackdrop vignette(float vignetteStrength) {
      this.vignetteStrength = vignetteStrength;
      return this;
   }

   public LunarTideBackdrop timeScale(float timeScale) {
      this.timeScale = timeScale;
      return this;
   }

   public LunarTideBackdrop scrim(float scrim) {
      this.scrim = scrim;
      return this;
   }

   public LunarTideBackdrop keepSurfaceWash() {
      this.replacesWash = false;
      return this;
   }

   @Override
   public float scrimStrength() {
      return this.scrim;
   }

   @Override
   public boolean replacesSurfaceWash() {
      return this.replacesWash;
   }

   @Override
   public void render(GuiGraphics graphics, int x, int y, int width, int height, float alpha) {
      ShaderInstance shader = TravelopticsShaders.getLunarTide();
      if (shader != null && width > 0 && height > 0 && !(alpha <= 0.0F)) {
         graphics.flush();
         float time = (float)(Util.getMillis() - EPOCH) / 1000.0F * this.timeScale;
         RenderSystem.setShader(TravelopticsShaders::getLunarTide);
         shader.safeGetUniform("Time").set(time);
         shader.safeGetUniform("Aspect").set((float)width / (float)height);
         shader.safeGetUniform("Alpha").set(alpha);
         shader.safeGetUniform("Exposure").set(this.exposure);
         shader.safeGetUniform("Zoom").set(this.zoom);
         shader.safeGetUniform("Vignette").set(this.vignetteStrength);
         shader.safeGetUniform("Pitch").set(this.pitch);
         shader.safeGetUniform("TideRate").set(this.tideRate);
         shader.safeGetUniform("CausticGain").set(this.causticGain);
         shader.safeGetUniform("Murk").set(this.murk);
         shader.safeGetUniform("Center").set(this.centerX, this.centerY);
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
      }
   }
}
