package com.gametechbc.traveloptics.entity.visual.attack_indicator;

import com.gametechbc.traveloptics.render.TravelopticsRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class AttackIndicatorRadiusRenderer extends EntityRenderer<AttackIndicatorRadiusEntity> {
   public AttackIndicatorRadiusRenderer(Context context) {
      super(context);
   }

   public void render(
      AttackIndicatorRadiusEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight
   ) {
      super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
      float radius = entity.getRadius();
      float windupProgress = ((float)entity.tickCount + partialTicks) / (float)entity.getDuration();
      windupProgress = Mth.clamp(windupProgress, 0.0F, 1.0F);
      float[] rgb = entity.getRGBColor();
      float fadeMultiplier = entity.getFadeMultiplier(partialTicks);
      float outerAlpha = entity.getOuterAlpha() * fadeMultiplier;
      float innerAlpha = entity.getInnerAlpha() * fadeMultiplier;
      poseStack.pushPose();
      poseStack.translate(0.0, 0.05, 0.0);
      this.renderCircle(poseStack, bufferSource, radius, rgb[0], rgb[1], rgb[2], outerAlpha, packedLight, 0.0F);
      if (entity.isReverse()) {
         float innerRadius = radius * (1.0F - windupProgress);
         this.renderRing(poseStack, bufferSource, innerRadius, radius, rgb[0], rgb[1], rgb[2], innerAlpha, packedLight, 0.02F);
      } else {
         float fillRadius = radius * windupProgress;
         this.renderCircle(poseStack, bufferSource, fillRadius, rgb[0], rgb[1], rgb[2], innerAlpha, packedLight, 0.02F);
      }

      poseStack.popPose();
   }

   private void renderCircle(
      PoseStack poseStack, MultiBufferSource bufferSource, float radius, float r, float g, float b, float alpha, int packedLight, float yOffset
   ) {
      VertexConsumer vertexConsumer = bufferSource.getBuffer(TravelopticsRenderTypes.circleIndicator());
      Pose pose = poseStack.last();
      Matrix4f matrix4f = pose.pose();
      int segments = 64;
      float angleStep = (float)((Math.PI * 2) / (double)segments);
      int red = (int)(r * 255.0F);
      int green = (int)(g * 255.0F);
      int blue = (int)(b * 255.0F);
      int alphaInt = (int)(alpha * 255.0F);

      for (int i = 0; i < segments; i++) {
         float angle1 = (float)i * angleStep;
         float angle2 = (float)(i + 1) * angleStep;
         float x1 = Mth.cos(angle1) * radius;
         float z1 = Mth.sin(angle1) * radius;
         float x2 = Mth.cos(angle2) * radius;
         float z2 = Mth.sin(angle2) * radius;
         vertexConsumer.addVertex(matrix4f, 0.0F, yOffset, 0.0F).setColor(red, green, blue, alphaInt).setUv(0.5F, 0.5F).setLight(packedLight);
         vertexConsumer.addVertex(matrix4f, x1, yOffset, z1).setColor(red, green, blue, alphaInt).setUv(0.0F, 0.0F).setLight(packedLight);
         vertexConsumer.addVertex(matrix4f, x2, yOffset, z2).setColor(red, green, blue, alphaInt).setUv(1.0F, 0.0F).setLight(packedLight);
      }
   }

   private void renderRing(
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      float innerRadius,
      float outerRadius,
      float r,
      float g,
      float b,
      float alpha,
      int packedLight,
      float yOffset
   ) {
      VertexConsumer vertexConsumer = bufferSource.getBuffer(TravelopticsRenderTypes.circleIndicator());
      Pose pose = poseStack.last();
      Matrix4f matrix4f = pose.pose();
      int segments = 64;
      float angleStep = (float)((Math.PI * 2) / (double)segments);
      int red = (int)(r * 255.0F);
      int green = (int)(g * 255.0F);
      int blue = (int)(b * 255.0F);
      int alphaInt = (int)(alpha * 255.0F);

      for (int i = 0; i < segments; i++) {
         float angle1 = (float)i * angleStep;
         float angle2 = (float)(i + 1) * angleStep;
         float x1Inner = Mth.cos(angle1) * innerRadius;
         float z1Inner = Mth.sin(angle1) * innerRadius;
         float x2Inner = Mth.cos(angle2) * innerRadius;
         float z2Inner = Mth.sin(angle2) * innerRadius;
         float x1Outer = Mth.cos(angle1) * outerRadius;
         float z1Outer = Mth.sin(angle1) * outerRadius;
         float x2Outer = Mth.cos(angle2) * outerRadius;
         float z2Outer = Mth.sin(angle2) * outerRadius;
         vertexConsumer.addVertex(matrix4f, x1Inner, yOffset, z1Inner).setColor(red, green, blue, alphaInt).setUv(0.0F, 0.0F).setLight(packedLight);
         vertexConsumer.addVertex(matrix4f, x1Outer, yOffset, z1Outer).setColor(red, green, blue, alphaInt).setUv(0.0F, 1.0F).setLight(packedLight);
         vertexConsumer.addVertex(matrix4f, x2Outer, yOffset, z2Outer).setColor(red, green, blue, alphaInt).setUv(1.0F, 1.0F).setLight(packedLight);
         vertexConsumer.addVertex(matrix4f, x1Inner, yOffset, z1Inner).setColor(red, green, blue, alphaInt).setUv(0.0F, 0.0F).setLight(packedLight);
         vertexConsumer.addVertex(matrix4f, x2Outer, yOffset, z2Outer).setColor(red, green, blue, alphaInt).setUv(1.0F, 1.0F).setLight(packedLight);
         vertexConsumer.addVertex(matrix4f, x2Inner, yOffset, z2Inner).setColor(red, green, blue, alphaInt).setUv(1.0F, 0.0F).setLight(packedLight);
      }
   }

   public boolean shouldRender(AttackIndicatorRadiusEntity entity, Frustum frustum, double x, double y, double z) {
      return true;
   }

   public ResourceLocation getTextureLocation(AttackIndicatorRadiusEntity entity) {
      return ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
   }
}
