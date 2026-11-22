package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_portal;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class CatalyticPortalRenderer extends EntityRenderer<CatalyticPortalEntity> {
   private static final ResourceLocation PORTAL_TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/portal_round_color.png");
   private static final int FRAME_COUNT = 10;
   private static final int TICKS_PER_FRAME = 2;
   public static float PORTAL_SCALE = 2.0F;

   public CatalyticPortalRenderer(Context context) {
      super(context);
   }

   public void render(CatalyticPortalEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
      poseStack.pushPose();
      Camera camera = this.entityRenderDispatcher.camera;
      Vec3 cameraPos = camera.getPosition();
      Vec3 entityPos = entity.position();
      double dx = cameraPos.x - entityPos.x;
      double dz = cameraPos.z - entityPos.z;
      float angleToCamera = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
      poseStack.mulPose(Axis.YP.rotationDegrees(-angleToCamera));
      int color = this.getElementColor(entity.getElement());
      this.renderPortal(poseStack, bufferSource, entity.tickCount, partialTicks, color);
      poseStack.popPose();
      super.render(entity, yaw, partialTicks, poseStack, bufferSource, light);
   }

   private void renderPortal(PoseStack poseStack, MultiBufferSource buffer, int animationTick, float partialTicks, int color) {
      poseStack.pushPose();
      float baseScale = 0.0625F;
      poseStack.scale(baseScale * PORTAL_SCALE, baseScale * PORTAL_SCALE, baseScale * PORTAL_SCALE);
      Pose pose = poseStack.last();
      Matrix4f poseMatrix = pose.pose();
      Matrix3f normalMatrix = pose.normal();
      RenderType renderType = RenderType.eyes(PORTAL_TEXTURE);
      VertexConsumer consumer = buffer.getBuffer(renderType);
      int anim = animationTick / 2 % 10;
      float uvMin = (float)anim / 10.0F;
      float uvMax = (float)(anim + 1) / 10.0F;
      float yOffset = -16.0F;
      this.addVertex(poseMatrix, normalMatrix, consumer, -8.0F, yOffset, 0.0F, uvMin, 0.0F, color);
      this.addVertex(poseMatrix, normalMatrix, consumer, 8.0F, yOffset, 0.0F, uvMax, 0.0F, color);
      this.addVertex(poseMatrix, normalMatrix, consumer, 8.0F, 32.0F + yOffset, 0.0F, uvMax, 1.0F, color);
      this.addVertex(poseMatrix, normalMatrix, consumer, -8.0F, 32.0F + yOffset, 0.0F, uvMin, 1.0F, color);
      poseStack.popPose();
   }

   private void addVertex(
      Matrix4f pMatrix,
      Matrix3f pNormals,
      VertexConsumer pVertexBuilder,
      float pOffsetX,
      float pOffsetY,
      float pOffsetZ,
      float pTextureX,
      float pTextureY,
      int color
   ) {
      int r = (color & 0xFF0000) >> 16;
      int g = (color & 0xFF00) >> 8;
      int b = color & 0xFF;
      pVertexBuilder.addVertex(pMatrix, pOffsetX, pOffsetY, pOffsetZ)
         .setColor(r, g, b, 255)
         .setUv(pTextureX, pTextureY)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(0.0F, 0.0F, 1.0F)
         ;
   }

   private int getElementColor(int element) {
      return switch (element) {
         case 1 -> 16739098;
         case 2 -> 7787765;
         default -> 9240327;
      };
   }

   public ResourceLocation getTextureLocation(CatalyticPortalEntity entity) {
      return PORTAL_TEXTURE;
   }
}
