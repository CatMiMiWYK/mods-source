package com.gametechbc.traveloptics.entity.visual.attack_indicator;

import com.gametechbc.traveloptics.render.TravelopticsRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class AttackIndicatorLaserRenderer extends EntityRenderer<AttackIndicatorLaserEntity> {
   private static final int FULL_BRIGHT = 15728880;

   public AttackIndicatorLaserRenderer(Context context) {
      super(context);
   }

   public void render(
      AttackIndicatorLaserEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight
   ) {
      super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
      float length = entity.getLength();
      float effectiveLength = entity.getEffectiveLength();
      float width = entity.getWidth();
      float progress = Mth.clamp(((float)entity.tickCount + partialTicks) / (float)entity.getDuration(), 0.0F, 1.0F);
      float[] rgb = entity.getRGBColor();
      float baseAlpha = entity.getAlpha();
      float flashStart = entity.getFlashStart();
      boolean inFlash = progress >= flashStart;
      float flashR = rgb[0];
      float flashG = rgb[1];
      float flashB = rgb[2];
      float flashAlpha = baseAlpha;
      if (inFlash) {
         float flashProgress = (progress - flashStart) / (1.0F - flashStart);
         float pulse = (float)Math.abs(Math.sin((double)flashProgress * Math.PI * 4.0));
         flashR = Mth.lerp(pulse, rgb[0], Math.min(1.0F, rgb[0] + 0.5F));
         flashG = Mth.lerp(pulse, rgb[1], Math.min(1.0F, rgb[1] + 0.5F));
         flashB = Mth.lerp(pulse, rgb[2], Math.min(1.0F, rgb[2] + 0.5F));
         flashAlpha = Mth.lerp(pulse, baseAlpha, 1.0F);
      }

      float interpYaw = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
      float interpPitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
      Quaternionf laserRot = new Quaternionf().rotateY((float)Math.toRadians((double)(-interpYaw))).rotateX((float)Math.toRadians((double)interpPitch));
      poseStack.pushPose();
      poseStack.mulPose(laserRot);
      if (inFlash) {
         this.renderLine(poseStack, bufferSource, effectiveLength, width, flashR, flashG, flashB, flashAlpha, 0.0F);
      } else {
         this.renderLine(poseStack, bufferSource, effectiveLength, width, rgb[0], rgb[1], rgb[2], baseAlpha * 0.4F, 0.0F);
         float chargeProgress = Mth.clamp(progress / flashStart, 0.0F, 1.0F);
         this.renderLine(poseStack, bufferSource, effectiveLength * chargeProgress, width * 0.6F, rgb[0], rgb[1], rgb[2], baseAlpha, 0.003F);
      }

      poseStack.popPose();
      float tipR = inFlash ? flashR : rgb[0];
      float tipG = inFlash ? flashG : rgb[1];
      float tipB = inFlash ? flashB : rgb[2];
      float tipAlpha = inFlash ? flashAlpha : baseAlpha * 0.6F;
      this.renderEndRing(poseStack, bufferSource, effectiveLength, laserRot, width, tipR, tipG, tipB, tipAlpha);
   }

   private void renderLine(
      PoseStack poseStack, MultiBufferSource bufferSource, float length, float width, float r, float g, float b, float alpha, float depthBias
   ) {
      if (!(alpha <= 0.01F) && !(length <= 0.0F)) {
         VertexConsumer vc = bufferSource.getBuffer(TravelopticsRenderTypes.laserIndicator());
         Matrix4f m = poseStack.last().pose();
         int ri = (int)(r * 255.0F);
         int gi = (int)(g * 255.0F);
         int bi = (int)(b * 255.0F);
         int ai = (int)(Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F);
         float hw = width / 2.0F;
         float b2 = depthBias + 0.001F;
         vc.addVertex(m, -hw, depthBias, 0.0F).setColor(ri, gi, bi, ai).setUv(0.0F, 0.0F).setLight(15728880);
         vc.addVertex(m, -hw, depthBias, length).setColor(ri, gi, bi, ai).setUv(0.0F, 1.0F).setLight(15728880);
         vc.addVertex(m, hw, depthBias, length).setColor(ri, gi, bi, ai).setUv(1.0F, 1.0F).setLight(15728880);
         vc.addVertex(m, -hw, depthBias, 0.0F).setColor(ri, gi, bi, ai).setUv(0.0F, 0.0F).setLight(15728880);
         vc.addVertex(m, hw, depthBias, length).setColor(ri, gi, bi, ai).setUv(1.0F, 1.0F).setLight(15728880);
         vc.addVertex(m, hw, depthBias, 0.0F).setColor(ri, gi, bi, ai).setUv(1.0F, 0.0F).setLight(15728880);
         vc.addVertex(m, b2, -hw, 0.0F).setColor(ri, gi, bi, ai).setUv(0.0F, 0.0F).setLight(15728880);
         vc.addVertex(m, b2, -hw, length).setColor(ri, gi, bi, ai).setUv(0.0F, 1.0F).setLight(15728880);
         vc.addVertex(m, b2, hw, length).setColor(ri, gi, bi, ai).setUv(1.0F, 1.0F).setLight(15728880);
         vc.addVertex(m, b2, -hw, 0.0F).setColor(ri, gi, bi, ai).setUv(0.0F, 0.0F).setLight(15728880);
         vc.addVertex(m, b2, hw, length).setColor(ri, gi, bi, ai).setUv(1.0F, 1.0F).setLight(15728880);
         vc.addVertex(m, b2, hw, 0.0F).setColor(ri, gi, bi, ai).setUv(1.0F, 0.0F).setLight(15728880);
      }
   }

   private void renderEndRing(
      PoseStack poseStack, MultiBufferSource bufferSource, float tipZ, Quaternionf laserRot, float width, float r, float g, float b, float alpha
   ) {
      if (!(alpha <= 0.01F) && !(tipZ <= 0.0F)) {
         float yawRad = new Vector3f(0.0F, 0.0F, tipZ).rotate(laserRot).x;
         Vector3f tip = new Vector3f(0.0F, 0.0F, tipZ).rotate(laserRot);
         poseStack.pushPose();
         poseStack.translate(tip.x, tip.y, tip.z);
         poseStack.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
         VertexConsumer vc = bufferSource.getBuffer(TravelopticsRenderTypes.laserIndicator());
         Matrix4f m = poseStack.last().pose();
         int ri = (int)(r * 255.0F);
         int gi = (int)(g * 255.0F);
         int bi = (int)(b * 255.0F);
         int ai = (int)(Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F);
         float innerR = width * 2.0F;
         float outerR = width * 3.0F;
         int segments = 32;
         float step = (float)((Math.PI * 2) / (double)segments);

         for (int i = 0; i < segments; i++) {
            float a1 = (float)i * step;
            float a2 = (float)(i + 1) * step;
            float x1i = Mth.cos(a1) * innerR;
            float y1i = Mth.sin(a1) * innerR;
            float x2i = Mth.cos(a2) * innerR;
            float y2i = Mth.sin(a2) * innerR;
            float x1o = Mth.cos(a1) * outerR;
            float y1o = Mth.sin(a1) * outerR;
            float x2o = Mth.cos(a2) * outerR;
            float y2o = Mth.sin(a2) * outerR;
            vc.addVertex(m, x1i, y1i, 0.0F).setColor(ri, gi, bi, ai).setUv(0.0F, 0.0F).setLight(15728880);
            vc.addVertex(m, x1o, y1o, 0.0F).setColor(ri, gi, bi, ai).setUv(0.0F, 1.0F).setLight(15728880);
            vc.addVertex(m, x2o, y2o, 0.0F).setColor(ri, gi, bi, ai).setUv(1.0F, 1.0F).setLight(15728880);
            vc.addVertex(m, x1i, y1i, 0.0F).setColor(ri, gi, bi, ai).setUv(0.0F, 0.0F).setLight(15728880);
            vc.addVertex(m, x2o, y2o, 0.0F).setColor(ri, gi, bi, ai).setUv(1.0F, 1.0F).setLight(15728880);
            vc.addVertex(m, x2i, y2i, 0.0F).setColor(ri, gi, bi, ai).setUv(1.0F, 0.0F).setLight(15728880);
         }

         innerR = width * 0.6F;
         outerR = width * 1.0F;

         for (int i = 0; i < segments; i++) {
            float a1 = (float)i * step;
            float a2 = (float)(i + 1) * step;
            float x1i = Mth.cos(a1) * innerR;
            float y1i = Mth.sin(a1) * innerR;
            float x2i = Mth.cos(a2) * innerR;
            float y2i = Mth.sin(a2) * innerR;
            float x1o = Mth.cos(a1) * outerR;
            float y1o = Mth.sin(a1) * outerR;
            float x2o = Mth.cos(a2) * outerR;
            float y2o = Mth.sin(a2) * outerR;
            vc.addVertex(m, x1i, y1i, 0.002F).setColor(ri, gi, bi, ai).setUv(0.0F, 0.0F).setLight(15728880);
            vc.addVertex(m, x1o, y1o, 0.002F).setColor(ri, gi, bi, ai).setUv(0.0F, 1.0F).setLight(15728880);
            vc.addVertex(m, x2o, y2o, 0.002F).setColor(ri, gi, bi, ai).setUv(1.0F, 1.0F).setLight(15728880);
            vc.addVertex(m, x1i, y1i, 0.002F).setColor(ri, gi, bi, ai).setUv(0.0F, 0.0F).setLight(15728880);
            vc.addVertex(m, x2o, y2o, 0.002F).setColor(ri, gi, bi, ai).setUv(1.0F, 1.0F).setLight(15728880);
            vc.addVertex(m, x2i, y2i, 0.002F).setColor(ri, gi, bi, ai).setUv(1.0F, 0.0F).setLight(15728880);
         }

         poseStack.popPose();
      }
   }

   public boolean shouldRender(AttackIndicatorLaserEntity entity, Frustum frustum, double x, double y, double z) {
      return true;
   }

   public ResourceLocation getTextureLocation(AttackIndicatorLaserEntity entity) {
      return ResourceLocation.withDefaultNamespace("textures/misc/white.png");
   }
}
