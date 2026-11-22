package com.gametechbc.traveloptics.entity.misc.galena_mark;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GalenaMarkRenderer extends EntityRenderer<GalenaMarkEntity> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/galena_mark/mark_low_res.png");
   private static final int AZURE_COLOR = 49151;
   private static final int SCARLET_COLOR = 16720896;

   public GalenaMarkRenderer(Context context) {
      super(context);
      this.shadowRadius = 0.0F;
   }

   public void render(GalenaMarkEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      poseStack.pushPose();
      poseStack.translate(0.0, 0.3, 0.0);
      poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
      float scale = 0.5F;
      poseStack.scale(scale, scale, scale);
      int color = entity.isAzure() ? '뿿' : 16720896;
      float red = (float)(color >> 16 & 0xFF) / 255.0F;
      float green = (float)(color >> 8 & 0xFF) / 255.0F;
      float blue = (float)(color & 0xFF) / 255.0F;
      float age = (float)entity.tickCount + partialTicks;
      float pulse = (float)(Math.sin((double)age * 0.2) * 0.15 + 0.85);
      VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
      this.renderQuad(vertexConsumer, poseStack, -0.5F, 0.5F, 0.5F, -0.5F, red * pulse, green * pulse, blue * pulse, 1.0F, packedLight);
      poseStack.popPose();
   }

   private void renderQuad(
      VertexConsumer consumer,
      PoseStack poseStack,
      float minX,
      float maxX,
      float minY,
      float maxY,
      float red,
      float green,
      float blue,
      float alpha,
      int packedLight
   ) {
      consumer.addVertex(poseStack.last().pose(), minX, minY, 0.0F)
         .setColor(red, green, blue, alpha)
         .setUv(0.0F, 1.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setUv2(15728880, 15728880)
         .setNormal(poseStack.last(), 0.0F, 1.0F, 0.0F)
         ;
      consumer.addVertex(poseStack.last().pose(), maxX, minY, 0.0F)
         .setColor(red, green, blue, alpha)
         .setUv(1.0F, 1.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setUv2(15728880, 15728880)
         .setNormal(poseStack.last(), 0.0F, 1.0F, 0.0F)
         ;
      consumer.addVertex(poseStack.last().pose(), maxX, maxY, 0.0F)
         .setColor(red, green, blue, alpha)
         .setUv(1.0F, 0.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setUv2(15728880, 15728880)
         .setNormal(poseStack.last(), 0.0F, 1.0F, 0.0F)
         ;
      consumer.addVertex(poseStack.last().pose(), minX, maxY, 0.0F)
         .setColor(red, green, blue, alpha)
         .setUv(0.0F, 0.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setUv2(15728880, 15728880)
         .setNormal(poseStack.last(), 0.0F, 1.0F, 0.0F)
         ;
   }

   public ResourceLocation getTextureLocation(GalenaMarkEntity entity) {
      return TEXTURE;
   }
}
