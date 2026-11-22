package com.gametechbc.traveloptics.entity.misc.stack_entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class StackEntityRenderer extends EntityRenderer<StackEntity> {
   public StackEntityRenderer(Context context) {
      super(context);
      this.shadowRadius = 0.0F;
   }

   public void render(StackEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      int stacks = entity.getStackCount();
      if (stacks > 0) {
         String numberStr = Integer.toString(stacks);
         Minecraft mc = Minecraft.getInstance();
         float distance = mc.player != null ? entity.distanceTo(mc.player) : 5.0F;
         float baseScale = 0.015F;
         float scalingFactor = 0.00125F;
         float dynamicScale = baseScale + distance * scalingFactor;
         float scale = Math.min(dynamicScale, 0.05F);
         float spacing = -4.0F;
         poseStack.pushPose();
         poseStack.translate(0.0F, 0.25F, 0.0F);
         poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
         poseStack.scale(-scale, scale, scale);
         int color = entity.getColor();
         float r = (float)(color >> 16 & 0xFF) / 255.0F;
         float g = (float)(color >> 8 & 0xFF) / 255.0F;
         float b = (float)(color & 0xFF) / 255.0F;

         for (int i = 0; i < numberStr.length(); i++) {
            int digit = Character.getNumericValue(numberStr.charAt(i));
            ResourceLocation tex = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/numbers/" + digit + ".png");
            poseStack.pushPose();
            poseStack.translate(((float)i - (float)(numberStr.length() - 1) / 2.0F) * (16.0F + spacing), 0.0F, 0.0F);
            VertexConsumer builder = buffer.getBuffer(RenderType.entityCutoutNoCull(tex));
            this.renderQuad(poseStack, builder, r, g, b, 15728880);
            poseStack.popPose();
         }

         poseStack.popPose();
         super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
      }
   }

   private void renderQuad(PoseStack poseStack, VertexConsumer builder, float r, float g, float b, int light) {
      Matrix4f matrix = poseStack.last().pose();
      float size = 16.0F;
      builder.addVertex(matrix, -size / 2.0F, -size / 2.0F, 0.0F)
         .setColor(r, g, b, 1.0F)
         .setUv(0.0F, 1.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(0.0F, 0.0F, 1.0F)
         ;
      builder.addVertex(matrix, size / 2.0F, -size / 2.0F, 0.0F)
         .setColor(r, g, b, 1.0F)
         .setUv(1.0F, 1.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(0.0F, 0.0F, 1.0F)
         ;
      builder.addVertex(matrix, size / 2.0F, size / 2.0F, 0.0F)
         .setColor(r, g, b, 1.0F)
         .setUv(1.0F, 0.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(0.0F, 0.0F, 1.0F)
         ;
      builder.addVertex(matrix, -size / 2.0F, size / 2.0F, 0.0F)
         .setColor(r, g, b, 1.0F)
         .setUv(0.0F, 0.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(0.0F, 0.0F, 1.0F)
         ;
   }

   public ResourceLocation getTextureLocation(StackEntity entity) {
      return null;
   }
}
