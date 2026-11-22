package com.gametechbc.traveloptics.entity.visual.attack_indicator;

import com.gametechbc.traveloptics.render.TravelopticsRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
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
public class AttackIndicatorPathRenderer extends EntityRenderer<AttackIndicatorPathEntity> {
   public AttackIndicatorPathRenderer(Context context) {
      super(context);
   }

   public void render(
      AttackIndicatorPathEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight
   ) {
      super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
      float length = entity.getLength();
      float width = entity.getWidth();
      float windupProgress = ((float)entity.tickCount + partialTicks) / (float)entity.getDuration();
      windupProgress = Mth.clamp(windupProgress, 0.0F, 1.0F);
      float[] rgb = entity.getRGBColor();
      float fadeMultiplier = entity.getFadeMultiplier(partialTicks);
      float outerAlpha = entity.getOuterAlpha() * fadeMultiplier;
      float innerAlpha = entity.getInnerAlpha() * fadeMultiplier;
      poseStack.pushPose();
      poseStack.translate(0.0, 0.05, 0.0);
      float rotationYaw = entity.shouldFollowDirection() ? -entityYaw : -entity.getFixedYaw();
      poseStack.mulPose(Axis.YP.rotationDegrees(rotationYaw));
      this.renderRectangle(poseStack, bufferSource, 0.0F, length, width, rgb[0], rgb[1], rgb[2], outerAlpha, packedLight, 0.0F);
      float fillLength = length * windupProgress;
      this.renderRectangle(poseStack, bufferSource, 0.0F, fillLength, width, rgb[0], rgb[1], rgb[2], innerAlpha, packedLight, 0.02F);
      poseStack.popPose();
   }

   private void renderRectangle(
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      float startZ,
      float endZ,
      float width,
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
      int red = (int)(r * 255.0F);
      int green = (int)(g * 255.0F);
      int blue = (int)(b * 255.0F);
      int alphaInt = (int)(alpha * 255.0F);
      float halfWidth = width / 2.0F;
      float x1 = -halfWidth;
      vertexConsumer.addVertex(matrix4f, x1, yOffset, startZ).setColor(red, green, blue, alphaInt).setUv(0.0F, 0.0F).setLight(packedLight);
      vertexConsumer.addVertex(matrix4f, x1, yOffset, endZ).setColor(red, green, blue, alphaInt).setUv(0.0F, 1.0F).setLight(packedLight);
      vertexConsumer.addVertex(matrix4f, halfWidth, yOffset, endZ).setColor(red, green, blue, alphaInt).setUv(1.0F, 1.0F).setLight(packedLight);
      vertexConsumer.addVertex(matrix4f, x1, yOffset, startZ).setColor(red, green, blue, alphaInt).setUv(0.0F, 0.0F).setLight(packedLight);
      vertexConsumer.addVertex(matrix4f, halfWidth, yOffset, endZ).setColor(red, green, blue, alphaInt).setUv(1.0F, 1.0F).setLight(packedLight);
      vertexConsumer.addVertex(matrix4f, halfWidth, yOffset, startZ).setColor(red, green, blue, alphaInt).setUv(1.0F, 0.0F).setLight(packedLight);
   }

   public boolean shouldRender(AttackIndicatorPathEntity entity, Frustum frustum, double x, double y, double z) {
      return true;
   }

   public ResourceLocation getTextureLocation(AttackIndicatorPathEntity entity) {
      return ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
   }
}
