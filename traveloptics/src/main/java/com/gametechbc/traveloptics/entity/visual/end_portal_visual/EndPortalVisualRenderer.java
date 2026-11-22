package com.gametechbc.traveloptics.entity.visual.end_portal_visual;

import com.gametechbc.traveloptics.render.TravelopticsRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class EndPortalVisualRenderer extends EntityRenderer<EndPortalVisualEntity> {
   private static final float[][] SPIRAL_LAYERS = new float[][]{
      {-0.55F, 0.38F, 0.016F, 4.2F, 0.0017F, 0.72F, 0.06F},
      {-0.28F, 0.65F, 0.011F, 3.2F, 0.0013F, 0.68F, 0.35F},
      {0.0F, 1.0F, 0.005F, 2.0F, 9.0E-4F, 0.55F, 0.9F}
   };
   private static final float[][] BG_LAYERS = new float[][]{{-0.88F, 0.76F, 0.002F, 0.55F, 0.12F}};
   private static final float[][] PULSE_RINGS = new float[][]{{0.88F, 0.13F, 0.018F, 0.0F, 0.008F}, {0.52F, 0.09F, 0.011F, 2.09F, 0.01F}};
   private static final float TWO_PI = (float) (Math.PI * 2);

   public EndPortalVisualRenderer(Context context) {
      super(context);
   }

   public void render(EndPortalVisualEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
      float radius = entity.getRadius();
      float scale = entity.getScaleMultiplier(partialTicks);
      float alpha = entity.getAlphaMultiplier(partialTicks);
      if (!(alpha <= 0.01F)) {
         float gameTime = (float)entity.tickCount + partialTicks;
         float pr = entity.getColorR();
         float pg = entity.getColorG();
         float pb = entity.getColorB();
         poseStack.pushPose();
         poseStack.scale(scale, scale, scale);
         this.renderGradientBase(poseStack, bufferSource.getBuffer(TravelopticsRenderTypes.getEndPortalSky()), radius * 1.02F, alpha);

         for (float[] bg : BG_LAYERS) {
            float[] col = this.portalColor(pr, pg, pb, bg[4]);
            this.renderBgDisc(poseStack, bufferSource.getBuffer(TravelopticsRenderTypes.getEndPortalLayer()), radius, bg, col[0], col[1], col[2], alpha, gameTime);
         }

         this.renderCenterGlow(poseStack, bufferSource.getBuffer(TravelopticsRenderTypes.getEndPortalLayer()), radius, pr, pg, pb, alpha, gameTime);

         for (float[] layer : SPIRAL_LAYERS) {
            float[] col = this.portalColor(pr, pg, pb, layer[6]);
            this.renderSpiralDisc(
               poseStack, bufferSource.getBuffer(TravelopticsRenderTypes.getEndPortalLayer()), radius, layer, col[0], col[1], col[2], alpha, gameTime
            );
         }

         for (float[] ring : PULSE_RINGS) {
            this.renderPulseRing(poseStack, bufferSource.getBuffer(TravelopticsRenderTypes.getEndPortalLayer()), radius, ring, pr, pg, pb, alpha, gameTime);
         }

         this.renderEdgeBloom(poseStack, bufferSource.getBuffer(TravelopticsRenderTypes.getEndPortalLayer()), radius, pr, pg, pb, alpha, gameTime);
         poseStack.popPose();
      }
   }

   private void renderGradientBase(PoseStack poseStack, VertexConsumer consumer, float radius, float alpha) {
      Matrix4f m = poseStack.last().pose();
      Matrix3f n = poseStack.last().normal();
      int centerA = (int)(215.0F * Mth.clamp(alpha, 0.0F, 1.0F));
      int rings = 3;
      int seg = 36;
      float step = (float) (Math.PI * 2) / (float)seg;
      int cr = 3;
      int cg = 8;
      int cb = 10;

      for (int ri = 0; ri < rings; ri++) {
         float outerFrac = 1.0F - (float)ri / (float)rings;
         float innerFrac = 1.0F - (float)(ri + 1) / (float)rings;
         float outerRad = outerFrac * radius;
         float innerRad = innerFrac * radius;
         float tOuter = 1.0F - outerFrac;
         float tInner = 1.0F - innerFrac;
         tOuter = tOuter * tOuter * (3.0F - 2.0F * tOuter);
         tInner = tInner * tInner * (3.0F - 2.0F * tInner);
         int aiOuter = (int)((float)centerA * tOuter);
         int aiInner = (int)((float)centerA * tInner);

         for (int i = 0; i < seg; i++) {
            float a1 = (float)i * step;
            float a2 = (float)(i + 1) * step;
            float cx1 = Mth.cos(a1);
            float sz1 = Mth.sin(a1);
            float cx2 = Mth.cos(a2);
            float sz2 = Mth.sin(a2);
            this.vtx(consumer, m, n, cx1 * outerRad, 0.0F, sz1 * outerRad, 0.5F, 0.5F, cr, cg, cb, aiOuter);
            this.vtx(consumer, m, n, cx1 * innerRad, 0.0F, sz1 * innerRad, 0.5F, 0.5F, cr, cg, cb, aiInner);
            this.vtx(consumer, m, n, cx2 * outerRad, 0.0F, sz2 * outerRad, 0.5F, 0.5F, cr, cg, cb, aiOuter);
            this.vtx(consumer, m, n, cx1 * innerRad, 0.0F, sz1 * innerRad, 0.5F, 0.5F, cr, cg, cb, aiInner);
            this.vtx(consumer, m, n, cx2 * innerRad, 0.0F, sz2 * innerRad, 0.5F, 0.5F, cr, cg, cb, aiInner);
            this.vtx(consumer, m, n, cx2 * outerRad, 0.0F, sz2 * outerRad, 0.5F, 0.5F, cr, cg, cb, aiOuter);
         }
      }
   }

   private void renderCenterGlow(PoseStack poseStack, VertexConsumer consumer, float radius, float pr, float pg, float pb, float alpha, float gameTime) {
      Matrix4f m = poseStack.last().pose();
      Matrix3f n = poseStack.last().normal();
      float spin = gameTime * 0.003F;
      float inward = gameTime * 6.0E-4F;
      int cr = Math.min(255, (int)(pr * 255.0F * 2.5F));
      int cg = Math.min(255, (int)(pg * 255.0F * 2.5F));
      int cb = Math.min(255, (int)(pb * 255.0F * 2.5F));
      int coreAlpha = (int)(180.0F * Mth.clamp(alpha, 0.0F, 1.0F));
      float glowRadius = radius * 0.45F;
      int seg = 24;
      float uStep = 1.0F / (float)seg;
      float step = (float) (Math.PI * 2) / (float)seg;
      float[] ringFracs = new float[]{0.0F, 0.44F, 1.0F};
      float[] alphaFracs = new float[]{0.92F, 0.6F, 0.0F};

      for (int ri = 0; ri < 2; ri++) {
         float r0 = ringFracs[ri];
         float r1 = ringFracs[ri + 1];
         float rad0 = r0 * glowRadius;
         float rad1 = r1 * glowRadius;
         int aiI = (int)((float)coreAlpha * alphaFracs[ri]);
         int aiO = (int)((float)coreAlpha * alphaFracs[ri + 1]);
         float v0 = (r0 - inward) % 1.0F;
         if (v0 < 0.0F) {
            v0++;
         }

         float v1 = (r1 - inward) % 1.0F;
         if (v1 < 0.0F) {
            v1++;
         }

         for (int si = 0; si < seg; si++) {
            float a1 = (float)si / (float)seg;
            float ang1 = a1 * (float) (Math.PI * 2);
            float ang2 = ang1 + step;
            float uBase = (a1 + spin) % 1.0F;
            float uEnd = uBase + uStep;
            float x00 = Mth.cos(ang1) * rad0;
            float z00 = Mth.sin(ang1) * rad0;
            float x10 = Mth.cos(ang1) * rad1;
            float z10 = Mth.sin(ang1) * rad1;
            float x01 = Mth.cos(ang2) * rad0;
            float z01 = Mth.sin(ang2) * rad0;
            float x11 = Mth.cos(ang2) * rad1;
            float z11 = Mth.sin(ang2) * rad1;
            this.vtx(consumer, m, n, x00, -0.55F, z00, uBase, v0, cr, cg, cb, aiI);
            this.vtx(consumer, m, n, x10, -0.55F, z10, uBase, v1, cr, cg, cb, aiO);
            this.vtx(consumer, m, n, x01, -0.55F, z01, uEnd, v0, cr, cg, cb, aiI);
            this.vtx(consumer, m, n, x10, -0.55F, z10, uBase, v1, cr, cg, cb, aiO);
            this.vtx(consumer, m, n, x11, -0.55F, z11, uEnd, v1, cr, cg, cb, aiO);
            this.vtx(consumer, m, n, x01, -0.55F, z01, uEnd, v0, cr, cg, cb, aiI);
         }
      }
   }

   private void renderBgDisc(PoseStack poseStack, VertexConsumer consumer, float radius, float[] bg, float r, float g, float b, float alpha, float gameTime) {
      Matrix4f m = poseStack.last().pose();
      Matrix3f n = poseStack.last().normal();
      float depthY = bg[0];
      float rot = gameTime * bg[2];
      float discR = radius * bg[1];
      int ri = Math.min(255, (int)(r * 255.0F * 3.5F));
      int gi = Math.min(255, (int)(g * 255.0F * 3.5F));
      int bi = Math.min(255, (int)(b * 255.0F * 3.5F));
      int ai = (int)(255.0F * Mth.clamp(bg[3] * alpha, 0.0F, 1.0F));
      int rings = 2;
      int segments = 32;
      float uStep = 1.0F / (float)segments;

      for (int ri2 = 0; ri2 < rings; ri2++) {
         float r0 = (float)ri2 / (float)rings;
         float r1 = (float)(ri2 + 1) / (float)rings;
         float rad0 = r0 * discR;
         float rad1 = r1 * discR;
         int aiI = (int)((float)ai * (0.08F + 0.92F * r0));
         int aiO = (int)((float)ai * (0.08F + 0.92F * r1));

         for (int si = 0; si < segments; si++) {
            float a1 = (float)si / (float)segments;
            float ang1 = a1 * (float) (Math.PI * 2);
            float ang2 = ang1 + (float) (Math.PI * 2) / (float)segments;
            float u00 = (a1 + rot) % 1.0F;
            float u01 = u00 + uStep;
            float x00 = Mth.cos(ang1) * rad0;
            float z00 = Mth.sin(ang1) * rad0;
            float x10 = Mth.cos(ang1) * rad1;
            float z10 = Mth.sin(ang1) * rad1;
            float x01 = Mth.cos(ang2) * rad0;
            float z01 = Mth.sin(ang2) * rad0;
            float x11 = Mth.cos(ang2) * rad1;
            float z11 = Mth.sin(ang2) * rad1;
            this.vtx(consumer, m, n, x00, depthY, z00, u00, r0, ri, gi, bi, aiI);
            this.vtx(consumer, m, n, x10, depthY, z10, u00, r1, ri, gi, bi, aiO);
            this.vtx(consumer, m, n, x01, depthY, z01, u01, r0, ri, gi, bi, aiI);
            this.vtx(consumer, m, n, x10, depthY, z10, u00, r1, ri, gi, bi, aiO);
            this.vtx(consumer, m, n, x11, depthY, z11, u01, r1, ri, gi, bi, aiO);
            this.vtx(consumer, m, n, x01, depthY, z01, u01, r0, ri, gi, bi, aiI);
         }
      }
   }

   private void renderSpiralDisc(
      PoseStack poseStack, VertexConsumer consumer, float radius, float[] layer, float r, float g, float b, float alpha, float gameTime
   ) {
      Matrix4f m = poseStack.last().pose();
      Matrix3f n = poseStack.last().normal();
      float depthY = layer[0];
      float radScale = layer[1];
      float spiralT = layer[3];
      float discR = radius * radScale;
      float spinAngle = gameTime * layer[2];
      float inwardT = gameTime * layer[4];
      int ri = Math.min(255, (int)(r * 255.0F * 4.0F));
      int gi = Math.min(255, (int)(g * 255.0F * 4.0F));
      int bi = Math.min(255, (int)(b * 255.0F * 4.0F));
      int ai = (int)(255.0F * Mth.clamp(layer[5] * alpha, 0.0F, 1.0F));
      int segments = Mth.clamp((int)(48.0F * radScale), 20, 48);
      float uAngStep = spiralT / (float)segments;
      int rings = 3;
      float ringStart = 0.12F;

      for (int ri2 = 0; ri2 < rings; ri2++) {
         float r0 = ringStart + (float)ri2 / (float)rings * (1.0F - ringStart);
         float r1 = ringStart + (float)(ri2 + 1) / (float)rings * (1.0F - ringStart);
         float rad0 = r0 * discR;
         float rad1 = r1 * discR;
         float v0 = (r0 - inwardT) % 1.0F;
         if (v0 < 0.0F) {
            v0++;
         }

         float v1 = (r1 - inwardT) % 1.0F;
         if (v1 < 0.0F) {
            v1++;
         }

         int aiI = (int)((float)ai * (0.05F + 0.95F * r0));
         int aiO = (int)((float)ai * (0.05F + 0.95F * r1));

         for (int si = 0; si < segments; si++) {
            float a1 = (float)si / (float)segments;
            float ang1 = a1 * (float) (Math.PI * 2);
            float ang2 = ang1 + (float) (Math.PI * 2) / (float)segments;
            float uBase0 = (a1 * spiralT + r0 * spiralT * 0.5F + spinAngle) % 1.0F;
            float uBase1 = (a1 * spiralT + r1 * spiralT * 0.5F + spinAngle) % 1.0F;
            float uEnd0 = uBase0 + uAngStep;
            float uEnd1 = uBase1 + uAngStep;
            float x00 = Mth.cos(ang1) * rad0;
            float z00 = Mth.sin(ang1) * rad0;
            float x10 = Mth.cos(ang1) * rad1;
            float z10 = Mth.sin(ang1) * rad1;
            float x01 = Mth.cos(ang2) * rad0;
            float z01 = Mth.sin(ang2) * rad0;
            float x11 = Mth.cos(ang2) * rad1;
            float z11 = Mth.sin(ang2) * rad1;
            this.vtx(consumer, m, n, x00, depthY, z00, uBase0, v0, ri, gi, bi, aiI);
            this.vtx(consumer, m, n, x10, depthY, z10, uBase1, v1, ri, gi, bi, aiO);
            this.vtx(consumer, m, n, x01, depthY, z01, uEnd0, v0, ri, gi, bi, aiI);
            this.vtx(consumer, m, n, x10, depthY, z10, uBase1, v1, ri, gi, bi, aiO);
            this.vtx(consumer, m, n, x11, depthY, z11, uEnd1, v1, ri, gi, bi, aiO);
            this.vtx(consumer, m, n, x01, depthY, z01, uEnd0, v0, ri, gi, bi, aiI);
         }
      }
   }

   private void renderPulseRing(
      PoseStack poseStack, VertexConsumer consumer, float radius, float[] ring, float pr, float pg, float pb, float alpha, float gameTime
   ) {
      Matrix4f m = poseStack.last().pose();
      Matrix3f n = poseStack.last().normal();
      float drift = gameTime * ring[4] % ring[0];
      float ringR = radius * (ring[0] - drift);
      if (!(ringR < radius * 0.05F)) {
         float rawPulse = 0.5F + 0.5F * Mth.sin(gameTime * ring[2] + ring[3]);
         float pulse = rawPulse * rawPulse;
         float spin = gameTime * 0.007F;
         float hw = radius * ring[1] * 0.5F;
         int ri = Math.min(255, (int)(pr * 255.0F * 5.5F * pulse));
         int gi = Math.min(255, (int)(pg * 255.0F * 5.5F * pulse));
         int bi = Math.min(255, (int)(pb * 255.0F * 5.5F * pulse));
         int aiPeak = (int)(255.0F * Mth.clamp(alpha * 0.78F * pulse, 0.0F, 1.0F));
         int aiFade = (int)((float)aiPeak * 0.03F);
         int segments = 48;
         float step = (float) (Math.PI * 2) / (float)segments;
         float uStep = 1.0F / (float)segments;

         for (int i = 0; i < segments; i++) {
            float a1 = (float)i * step;
            float a2 = (float)(i + 1) * step;
            float u1 = (a1 / (float) (Math.PI * 2) + spin) % 1.0F;
            float u2 = u1 + uStep;
            float xi1 = Mth.cos(a1) * (ringR - hw);
            float zi1 = Mth.sin(a1) * (ringR - hw);
            float xm1 = Mth.cos(a1) * ringR;
            float zm1 = Mth.sin(a1) * ringR;
            float xo1 = Mth.cos(a1) * (ringR + hw);
            float zo1 = Mth.sin(a1) * (ringR + hw);
            float xi2 = Mth.cos(a2) * (ringR - hw);
            float zi2 = Mth.sin(a2) * (ringR - hw);
            float xm2 = Mth.cos(a2) * ringR;
            float zm2 = Mth.sin(a2) * ringR;
            float xo2 = Mth.cos(a2) * (ringR + hw);
            float zo2 = Mth.sin(a2) * (ringR + hw);
            this.vtx(consumer, m, n, xi1, 0.0F, zi1, u1, 0.0F, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xm1, 0.0F, zm1, u1, 0.5F, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xi2, 0.0F, zi2, u2, 0.0F, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xm1, 0.0F, zm1, u1, 0.5F, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xm2, 0.0F, zm2, u2, 0.5F, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xi2, 0.0F, zi2, u2, 0.0F, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xm1, 0.0F, zm1, u1, 0.5F, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xo1, 0.0F, zo1, u1, 1.0F, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xm2, 0.0F, zm2, u2, 0.5F, ri, gi, bi, aiPeak);
            this.vtx(consumer, m, n, xo1, 0.0F, zo1, u1, 1.0F, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xo2, 0.0F, zo2, u2, 1.0F, ri, gi, bi, aiFade);
            this.vtx(consumer, m, n, xm2, 0.0F, zm2, u2, 0.5F, ri, gi, bi, aiPeak);
         }
      }
   }

   private void renderEdgeBloom(PoseStack poseStack, VertexConsumer consumer, float radius, float pr, float pg, float pb, float alpha, float gameTime) {
      Matrix4f m = poseStack.last().pose();
      Matrix3f n = poseStack.last().normal();
      float inner = radius * 0.82F;
      float peak = radius * 1.0F;
      float outer = radius * 1.22F;
      float pulse = 0.72F + 0.28F * Mth.sin(gameTime * 0.011F);
      float spin = gameTime * 0.004F;
      int ri = Math.min(255, (int)(pr * 255.0F * 4.5F * pulse));
      int gi = Math.min(255, (int)(pg * 255.0F * 4.5F * pulse));
      int bi = Math.min(255, (int)(pb * 255.0F * 4.5F * pulse));
      int aiPeak = (int)(255.0F * Mth.clamp(alpha * 0.88F * pulse, 0.0F, 1.0F));
      int aiFade = (int)((float)aiPeak * 0.02F);
      int segments = 48;
      float step = (float) (Math.PI * 2) / (float)segments;
      float uStep = 1.0F / (float)segments;

      for (int i = 0; i < segments; i++) {
         float a1 = (float)i * step;
         float a2 = (float)(i + 1) * step;
         float u1 = (a1 / (float) (Math.PI * 2) + spin) % 1.0F;
         float u2 = u1 + uStep;
         float xi1 = Mth.cos(a1) * inner;
         float zi1 = Mth.sin(a1) * inner;
         float xp1 = Mth.cos(a1) * peak;
         float zp1 = Mth.sin(a1) * peak;
         float xo1 = Mth.cos(a1) * outer;
         float zo1 = Mth.sin(a1) * outer;
         float xi2 = Mth.cos(a2) * inner;
         float zi2 = Mth.sin(a2) * inner;
         float xp2 = Mth.cos(a2) * peak;
         float zp2 = Mth.sin(a2) * peak;
         float xo2 = Mth.cos(a2) * outer;
         float zo2 = Mth.sin(a2) * outer;
         this.vtx(consumer, m, n, xi1, 0.0F, zi1, u1, 0.0F, ri, gi, bi, aiFade);
         this.vtx(consumer, m, n, xp1, 0.0F, zp1, u1, 0.5F, ri, gi, bi, aiPeak);
         this.vtx(consumer, m, n, xi2, 0.0F, zi2, u2, 0.0F, ri, gi, bi, aiFade);
         this.vtx(consumer, m, n, xp1, 0.0F, zp1, u1, 0.5F, ri, gi, bi, aiPeak);
         this.vtx(consumer, m, n, xp2, 0.0F, zp2, u2, 0.5F, ri, gi, bi, aiPeak);
         this.vtx(consumer, m, n, xi2, 0.0F, zi2, u2, 0.0F, ri, gi, bi, aiFade);
         this.vtx(consumer, m, n, xp1, 0.0F, zp1, u1, 0.5F, ri, gi, bi, aiPeak);
         this.vtx(consumer, m, n, xo1, 0.0F, zo1, u1, 1.0F, ri, gi, bi, aiFade);
         this.vtx(consumer, m, n, xp2, 0.0F, zp2, u2, 0.5F, ri, gi, bi, aiPeak);
         this.vtx(consumer, m, n, xo1, 0.0F, zo1, u1, 1.0F, ri, gi, bi, aiFade);
         this.vtx(consumer, m, n, xo2, 0.0F, zo2, u2, 1.0F, ri, gi, bi, aiFade);
         this.vtx(consumer, m, n, xp2, 0.0F, zp2, u2, 0.5F, ri, gi, bi, aiPeak);
      }
   }

   private float[] portalColor(float pr, float pg, float pb, float t) {
      float deepR = 0.005F + pr * 0.025F;
      float deepG = 0.005F + pg * 0.025F;
      float deepB = 0.005F + pb * 0.025F;
      float midR = 0.04F + pr * 0.2F;
      float midG = 0.04F + pg * 0.2F;
      float midB = 0.04F + pb * 0.2F;
      float surfR = pr * 0.52F;
      float surfG = pg * 0.52F;
      float surfB = pb * 0.52F;
      if (t < 0.5F) {
         float lt = t * 2.0F;
         return new float[]{Mth.lerp(lt, deepR, midR), Mth.lerp(lt, deepG, midG), Mth.lerp(lt, deepB, midB)};
      } else {
         float lt = (t - 0.5F) * 2.0F;
         return new float[]{Mth.lerp(lt, midR, surfR), Mth.lerp(lt, midG, surfG), Mth.lerp(lt, midB, surfB)};
      }
   }

   private void vtx(VertexConsumer c, Matrix4f m, Matrix3f n, float x, float y, float z, float u, float v, int r, int g, int b, int a) {
      c.addVertex(m, x, y, z).setColor(r, g, b, a).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0.0F, 1.0F, 0.0F);
   }

   public boolean shouldRender(EndPortalVisualEntity entity, Frustum frustum, double x, double y, double z) {
      return true;
   }

   public ResourceLocation getTextureLocation(EndPortalVisualEntity entity) {
      return ResourceLocation.withDefaultNamespace("textures/entity/end_portal.png");
   }
}
