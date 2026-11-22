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
public class BlackHoleBackdrop implements ScreenBackdrop {
   private static final long EPOCH = Util.getMillis();
   private float centerX = 0.7F;
   private float centerY = 0.5F;
   private float zoom = 0.85F;
   private float tilt = 0.16F;
   private float spinSpeed = 10.0F;
   private float stepCount = 80.0F;
   private float drift = 1.0F;
   private float exposure = 1.0F;
   private float vignetteStrength = 0.58F;
   private float timeScale = 1.0F;
   private float scrim = 0.45F;
   private boolean replacesWash = true;

   public static BlackHoleBackdrop nightwardenUI() {
      return new BlackHoleBackdrop().center(0.7F, 0.5F).zoom(0.85F).tilt(0.16F).spin(10.0F).steps(80).drift(1.0F).exposure(1.0F).vignette(0.58F).scrim(0.45F);
   }

   public BlackHoleBackdrop center(float x, float y) {
      this.centerX = x;
      this.centerY = y;
      return this;
   }

   public BlackHoleBackdrop zoom(float zoom) {
      this.zoom = zoom;
      return this;
   }

   public BlackHoleBackdrop tilt(float tilt) {
      this.tilt = tilt;
      return this;
   }

   public BlackHoleBackdrop exposure(float exposure) {
      this.exposure = exposure;
      return this;
   }

   public BlackHoleBackdrop vignette(float vignetteStrength) {
      this.vignetteStrength = vignetteStrength;
      return this;
   }

   public BlackHoleBackdrop timeScale(float timeScale) {
      this.timeScale = timeScale;
      return this;
   }

   public BlackHoleBackdrop spin(float spinSpeed) {
      this.spinSpeed = spinSpeed;
      return this;
   }

   public BlackHoleBackdrop drift(float drift) {
      this.drift = drift;
      return this;
   }

   public BlackHoleBackdrop steps(int steps) {
      this.stepCount = (float)steps;
      return this;
   }

   public BlackHoleBackdrop scrim(float scrim) {
      this.scrim = scrim;
      return this;
   }

   public BlackHoleBackdrop keepSurfaceWash() {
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
      ShaderInstance shader = TravelopticsShaders.getBlackHoleBackdrop();
      if (shader != null && width > 0 && height > 0 && !(alpha <= 0.0F)) {
         graphics.flush();
         float time = (float)(Util.getMillis() - EPOCH) / 1000.0F * this.timeScale;
         RenderSystem.setShader(TravelopticsShaders::getBlackHoleBackdrop);
         shader.safeGetUniform("Time").set(time);
         shader.safeGetUniform("Aspect").set((float)width / (float)height);
         shader.safeGetUniform("Alpha").set(alpha);
         shader.safeGetUniform("Exposure").set(this.exposure);
         shader.safeGetUniform("Zoom").set(this.zoom);
         shader.safeGetUniform("Tilt").set(this.tilt);
         shader.safeGetUniform("Vignette").set(this.vignetteStrength);
         shader.safeGetUniform("StepCount").set(this.stepCount);
         shader.safeGetUniform("SpinSpeed").set(this.spinSpeed);
         shader.safeGetUniform("Drift").set(this.drift);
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
