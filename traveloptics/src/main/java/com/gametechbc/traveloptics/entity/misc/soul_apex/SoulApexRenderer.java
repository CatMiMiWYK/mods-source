package com.gametechbc.traveloptics.entity.misc.soul_apex;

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
public class SoulApexRenderer extends EntityRenderer<SoulApexEntity> {
   private static final ResourceLocation[] TEXTURES = new ResourceLocation[11];

   public SoulApexRenderer(Context context) {
      super(context);
      this.shadowRadius = 0.0F;
   }

   public void render(SoulApexEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      poseStack.pushPose();
      poseStack.translate(0.0, 0.75, 0.0);
      poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
      float scale = 1.5F;
      poseStack.scale(scale, scale, scale);
      int frame = entity.getCurrentFrame();
      ResourceLocation texture = TEXTURES[frame];
      VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
      this.renderQuad(vertexConsumer, poseStack, -0.5F, 0.5F, -0.5F, 0.5F, 1.0F, 1.0F, 1.0F, 1.0F);
      poseStack.popPose();
   }

   private void renderQuad(
      VertexConsumer consumer, PoseStack poseStack, float minX, float maxX, float minY, float maxY, float red, float green, float blue, float alpha
   ) {
      consumer.addVertex(poseStack.last().pose(), minX, maxY, 0.0F)
         .setColor(red, green, blue, alpha)
         .setUv(0.0F, 0.0F)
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
      consumer.addVertex(poseStack.last().pose(), maxX, minY, 0.0F)
         .setColor(red, green, blue, alpha)
         .setUv(1.0F, 1.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setUv2(15728880, 15728880)
         .setNormal(poseStack.last(), 0.0F, 1.0F, 0.0F)
         ;
      consumer.addVertex(poseStack.last().pose(), minX, minY, 0.0F)
         .setColor(red, green, blue, alpha)
         .setUv(0.0F, 1.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setUv2(15728880, 15728880)
         .setNormal(poseStack.last(), 0.0F, 1.0F, 0.0F)
         ;
   }

   public ResourceLocation getTextureLocation(SoulApexEntity entity) {
      return TEXTURES[entity.getCurrentFrame()];
   }

   static {
      for (int i = 0; i <= 10; i++) {
         TEXTURES[i] = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/soul_apex/soul_apex_" + i + ".png");
      }
   }
}
