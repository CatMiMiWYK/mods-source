package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.eruption_ground_decal;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class EruptionGroundDecalRenderer extends EntityRenderer<EruptionGroundDecalEntity> {
   private static final ResourceLocation EMISSIVE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/eruption_ground_decal/eruption_ground_decal_layer.png"
   );
   private static final float HALF_SIZE = 48.0F;

   public EruptionGroundDecalRenderer(Context context) {
      super(context);
   }

   public void render(EruptionGroundDecalEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
      int windupTime = entity.getWindupTime();
      float outroScale = 1.0F;
      if (entity.tickCount > windupTime) {
         float outroProgress = ((float)(entity.tickCount - windupTime) + partialTicks) / 8.0F;
         outroScale = 1.0F - Math.min(outroProgress, 1.0F);
      }

      if (!(outroScale <= 0.0F)) {
         poseStack.pushPose();
         poseStack.scale(0.0625F * outroScale, 0.0625F * outroScale, 0.0625F * outroScale);
         poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
         poseStack.pushPose();
         poseStack.translate(0.0, 0.0, 0.2);
         Pose pose = poseStack.last();
         Matrix4f poseMatrix = pose.pose();
         Matrix3f normalMatrix = pose.normal();
         VertexConsumer emissiveConsumer = bufferSource.getBuffer(RenderType.eyes(EMISSIVE_TEXTURE));
         this.addVertex(poseMatrix, normalMatrix, emissiveConsumer, -48.0F, -48.0F, 0.0F, 0.0F, 0.0F, 15728880, 80, 20, 0);
         this.addVertex(poseMatrix, normalMatrix, emissiveConsumer, 48.0F, -48.0F, 0.0F, 1.0F, 0.0F, 15728880, 80, 20, 0);
         this.addVertex(poseMatrix, normalMatrix, emissiveConsumer, 48.0F, 48.0F, 0.0F, 1.0F, 1.0F, 15728880, 80, 20, 0);
         this.addVertex(poseMatrix, normalMatrix, emissiveConsumer, -48.0F, 48.0F, 0.0F, 0.0F, 1.0F, 15728880, 80, 20, 0);
         poseStack.popPose();
         poseStack.pushPose();
         poseStack.translate(0.0, 0.0, 0.35);
         pose = poseStack.last();
         poseMatrix = pose.pose();
         normalMatrix = pose.normal();
         emissiveConsumer = bufferSource.getBuffer(RenderType.eyes(EMISSIVE_TEXTURE));
         this.addVertex(poseMatrix, normalMatrix, emissiveConsumer, -48.0F, -48.0F, 0.0F, 0.0F, 0.0F, 15728880, 180, 60, 0);
         this.addVertex(poseMatrix, normalMatrix, emissiveConsumer, 48.0F, -48.0F, 0.0F, 1.0F, 0.0F, 15728880, 180, 60, 0);
         this.addVertex(poseMatrix, normalMatrix, emissiveConsumer, 48.0F, 48.0F, 0.0F, 1.0F, 1.0F, 15728880, 180, 60, 0);
         this.addVertex(poseMatrix, normalMatrix, emissiveConsumer, -48.0F, 48.0F, 0.0F, 0.0F, 1.0F, 15728880, 180, 60, 0);
         poseStack.popPose();
         poseStack.pushPose();
         poseStack.translate(0.0, 0.0, 0.4);
         pose = poseStack.last();
         poseMatrix = pose.pose();
         normalMatrix = pose.normal();
         emissiveConsumer = bufferSource.getBuffer(RenderType.eyes(EMISSIVE_TEXTURE));
         this.addVertex(poseMatrix, normalMatrix, emissiveConsumer, -48.0F, -48.0F, 0.0F, 0.0F, 0.0F, 15728880, 255, 255, 255);
         this.addVertex(poseMatrix, normalMatrix, emissiveConsumer, 48.0F, -48.0F, 0.0F, 1.0F, 0.0F, 15728880, 255, 255, 255);
         this.addVertex(poseMatrix, normalMatrix, emissiveConsumer, 48.0F, 48.0F, 0.0F, 1.0F, 1.0F, 15728880, 255, 255, 255);
         this.addVertex(poseMatrix, normalMatrix, emissiveConsumer, -48.0F, 48.0F, 0.0F, 0.0F, 1.0F, 15728880, 255, 255, 255);
         poseStack.popPose();
         poseStack.popPose();
         super.render(entity, yaw, partialTicks, poseStack, bufferSource, light);
      }
   }

   private void addVertex(Matrix4f pose, Matrix3f normal, VertexConsumer vc, float x, float y, float z, float u, float v, int light, int r, int g, int b) {
      vc.addVertex(pose, x, y, z)
         .setColor(r, g, b, 255)
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(0.0F, 1.0F, 0.0F)
         ;
   }

   public ResourceLocation getTextureLocation(EruptionGroundDecalEntity entity) {
      return EMISSIVE_TEXTURE;
   }
}
