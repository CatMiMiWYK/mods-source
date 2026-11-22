package com.gametechbc.traveloptics.entity.mobs.fox_confluct_statue;

import net.minecraft.util.FastColor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class FoxConfluctStatueRenderer extends GeoEntityRenderer<FoxConfluctStatueEntity> {
   public FoxConfluctStatueRenderer(Context context) {
      super(context, new FoxConfluctStatueModel());
      this.addRenderLayer(new FoxConfluctStatueRenderer.FoxShrineEmissiveLayer(this));
      this.shadowRadius = 0.8F;
   }

   public void render(FoxConfluctStatueEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      poseStack.pushPose();
      poseStack.scale(2.0F, 2.0F, 2.0F);
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }

   private static class FoxShrineEmissiveLayer extends GeoRenderLayer<FoxConfluctStatueEntity> {
      private static final ResourceLocation EMISSIVE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
         "traveloptics", "textures/entity/fox_statue/stone_fox_layer.png"
      );

      public FoxShrineEmissiveLayer(GeoEntityRenderer<FoxConfluctStatueEntity> renderer) {
         super(renderer);
      }

      public void render(
         PoseStack poseStack,
         FoxConfluctStatueEntity animatable,
         BakedGeoModel bakedModel,
         RenderType renderType,
         MultiBufferSource bufferSource,
         VertexConsumer buffer,
         float partialTick,
         int packedLight,
         int packedOverlay
      ) {
         if (animatable.isActive()) {
            RenderType glowType = RenderType.eyes(EMISSIVE_TEXTURE);
            this.getRenderer()
               .reRender(
                  this.getDefaultBakedModel(animatable),
                  poseStack,
                  bufferSource,
                  animatable,
                  glowType,
                  bufferSource.getBuffer(glowType),
                  partialTick,
                  packedLight,
                  OverlayTexture.NO_OVERLAY,
                  FastColor.ARGB32.colorFromFloat(1.0F, 1.0F, 1.0F, 1.0F)
               );
         }
      }
   }
}
