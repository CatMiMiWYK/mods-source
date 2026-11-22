package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_field;

import com.gametechbc.traveloptics.render.TravelopticsRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class CatalyticFieldRenderer extends EntityRenderer<CatalyticFieldEntity> {
   private static final int SEGMENTS = 64;
   private static final float ANGLE_STEP = 0.09817477F;

   public CatalyticFieldRenderer(Context context) {
      super(context);
   }

   public void render(CatalyticFieldEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
      if (entity.tickCount < 20) {
         float radius = entity.getRadius();
         float windupProgress = ((float)entity.tickCount + partialTicks) / 20.0F;
         windupProgress = Mth.clamp(windupProgress, 0.0F, 1.0F);
         float[] rgb = entity.getElementRGB();
         poseStack.pushPose();
         poseStack.translate(0.0, 0.05, 0.0);
         this.renderCircle(poseStack, bufferSource, radius, rgb[0], rgb[1], rgb[2], 0.2F, packedLight, 0.0F);
         float fillRadius = radius * windupProgress;
         this.renderCircle(poseStack, bufferSource, fillRadius, rgb[0], rgb[1], rgb[2], 0.35F, packedLight, 0.02F);
         poseStack.popPose();
      }
   }

   private void renderCircle(
      PoseStack poseStack, MultiBufferSource bufferSource, float radius, float r, float g, float b, float alpha, int packedLight, float yOffset
   ) {
      VertexConsumer vertexConsumer = bufferSource.getBuffer(TravelopticsRenderTypes.circleIndicator());
      Pose pose = poseStack.last();
      Matrix4f matrix4f = pose.pose();
      int red = (int)(r * 255.0F);
      int green = (int)(g * 255.0F);
      int blue = (int)(b * 255.0F);
      int alphaInt = (int)(alpha * 255.0F);

      for (int i = 0; i < 64; i++) {
         float angle1 = (float)i * 0.09817477F;
         float angle2 = (float)(i + 1) * 0.09817477F;
         float x1 = Mth.cos(angle1) * radius;
         float z1 = Mth.sin(angle1) * radius;
         float x2 = Mth.cos(angle2) * radius;
         float z2 = Mth.sin(angle2) * radius;
         vertexConsumer.addVertex(matrix4f, 0.0F, yOffset, 0.0F).setColor(red, green, blue, alphaInt).setUv(0.5F, 0.5F).setLight(packedLight);
         vertexConsumer.addVertex(matrix4f, x1, yOffset, z1).setColor(red, green, blue, alphaInt).setUv(0.0F, 0.0F).setLight(packedLight);
         vertexConsumer.addVertex(matrix4f, x2, yOffset, z2).setColor(red, green, blue, alphaInt).setUv(1.0F, 0.0F).setLight(packedLight);
      }
   }

   public ResourceLocation getTextureLocation(CatalyticFieldEntity entity) {
      return ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
   }
}
