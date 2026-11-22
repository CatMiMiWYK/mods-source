package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_strike;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.render.RenderHelper;
import io.redspace.ironsspellbooks.render.SpellRenderingHelper;
import io.redspace.ironsspellbooks.render.RenderHelper.CustomerRenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class CatalyticStrikeRenderer extends EntityRenderer<CatalyticStrikeEntity> {
   public CatalyticStrikeRenderer(Context context) {
      super(context);
   }

   public boolean shouldRender(CatalyticStrikeEntity pLivingEntity, Frustum pCamera, double pCamX, double pCamY, double pCamZ) {
      return true;
   }

   public void render(CatalyticStrikeEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
      poseStack.pushPose();
      float[] rgb = entity.getElementRGB();
      float maxRadius = 2.5F;
      float minRadius = 0.002F;
      float impactRadius = 3.2F;
      float deltaTicks = (float)entity.tickCount + partialTicks;
      float deltaUV = -deltaTicks % 10.0F;
      float max = Mth.frac(deltaUV * 0.2F - (float)Mth.floor(deltaUV * 0.1F));
      float min = -1.0F + max;
      float totalDuration = 18.0F;
      float progress = deltaTicks / totalDuration;
      float radius;
      float intensity;
      if (progress < 0.75F) {
         float shrinkProgress = progress / 0.75F;
         shrinkProgress *= shrinkProgress;
         radius = Mth.clampedLerp(maxRadius, minRadius, shrinkProgress);
         intensity = shrinkProgress;
      } else {
         float expandProgress = (progress - 0.75F) / 0.25F;
         float easedExpand = 1.0F - (1.0F - expandProgress) * (1.0F - expandProgress) * (1.0F - expandProgress);
         radius = Mth.clampedLerp(minRadius, impactRadius, easedExpand);
         intensity = expandProgress < 0.7F ? 1.0F : 1.0F - (expandProgress - 0.7F) / 0.3F * 0.5F;
      }

      VertexConsumer inner = bufferSource.getBuffer(CustomerRenderType.magic(SpellRenderingHelper.BEACON));
      float halfRadius = radius * 0.5F;
      float quarterRadius = halfRadius * 0.5F;
      float yMin = entity.onGround() ? 0.0F : Utils.findRelativeGroundLevel(entity.level(), entity.position(), 8) - (float)entity.getY();

      for (int i = 0; i < 4; i++) {
         int r = (int)(Mth.clamp(rgb[0] * 0.8F * intensity, 0.0F, 1.0F) * 255.0F);
         int g = (int)(Mth.clamp(rgb[1] * 0.8F * intensity, 0.0F, 1.0F) * 255.0F);
         int b = (int)(Mth.clamp(rgb[2] * 0.8F * intensity, 0.0F, 1.0F) * 255.0F);
         int a = 255;
         Matrix4f poseMatrix = poseStack.last().pose();
         Matrix3f normalMatrix = poseStack.last().normal();
         inner.addVertex(poseMatrix, -halfRadius, yMin, -halfRadius)
            .setColor(r, g, b, a)
            .setUv(0.0F, min)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(15728880)
            .setNormal(0.0F, 1.0F, 0.0F)
            ;
         inner.addVertex(poseMatrix, -halfRadius, yMin, halfRadius)
            .setColor(r, g, b, a)
            .setUv(1.0F, min)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(15728880)
            .setNormal(0.0F, 1.0F, 0.0F)
            ;
         inner.addVertex(poseMatrix, -halfRadius, 250.0F, halfRadius)
            .setColor(r, g, b, a)
            .setUv(1.0F, max)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(15728880)
            .setNormal(0.0F, 1.0F, 0.0F)
            ;
         inner.addVertex(poseMatrix, -halfRadius, 250.0F, -halfRadius)
            .setColor(r, g, b, a)
            .setUv(0.0F, max)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(15728880)
            .setNormal(0.0F, 1.0F, 0.0F)
            ;
         float coreR = Mth.clamp(rgb[0] * 1.2F * intensity, 0.0F, 1.0F);
         float coreG = Mth.clamp(rgb[1] * 1.2F * intensity, 0.0F, 1.0F);
         float coreB = Mth.clamp(rgb[2] * 1.2F * intensity, 0.0F, 1.0F);
         int color = RenderHelper.colorf(coreR, coreG, coreB);
         inner.addVertex(poseMatrix, -quarterRadius, yMin, -quarterRadius)
            .setColor(color)
            .setUv(0.0F, min)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(15728880)
            .setNormal(0.0F, 1.0F, 0.0F)
            ;
         inner.addVertex(poseMatrix, -quarterRadius, yMin, quarterRadius)
            .setColor(color)
            .setUv(1.0F, min)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(15728880)
            .setNormal(0.0F, 1.0F, 0.0F)
            ;
         inner.addVertex(poseMatrix, -quarterRadius, 250.0F, quarterRadius)
            .setColor(color)
            .setUv(1.0F, max)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(15728880)
            .setNormal(0.0F, 1.0F, 0.0F)
            ;
         inner.addVertex(poseMatrix, -quarterRadius, 250.0F, -quarterRadius)
            .setColor(color)
            .setUv(0.0F, max)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(15728880)
            .setNormal(0.0F, 1.0F, 0.0F)
            ;
         poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
      }

      poseStack.popPose();
      super.render(entity, yaw, partialTicks, poseStack, bufferSource, light);
   }

   public ResourceLocation getTextureLocation(CatalyticStrikeEntity entity) {
      return SpellRenderingHelper.BEACON;
   }
}
