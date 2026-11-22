package com.gametechbc.traveloptics.entity.projectiles.supernova.dying_star;

import net.minecraft.util.FastColor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class DyingStarLayer extends GeoRenderLayer<DyingStarEntity> {
   private static final ResourceLocation DEFAULT = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/dying_star/dying_star.png");
   private static final ResourceLocation RED_GIANT = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/dying_star/dying_star_red_giant.png");

   public DyingStarLayer(GeoRenderer<DyingStarEntity> itemRenderer) {
      super(itemRenderer);
   }

   public void render(
      PoseStack poseStack,
      DyingStarEntity animatable,
      BakedGeoModel bakedModel,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlay
   ) {
      ResourceLocation texture = animatable.isAntiMagicVulnerable() ? RED_GIANT : DEFAULT;
      RenderType glowRenderType = RenderType.eyes(texture);
      this.getRenderer()
         .reRender(
            this.getDefaultBakedModel(animatable),
            poseStack,
            bufferSource,
            animatable,
            glowRenderType,
            bufferSource.getBuffer(glowRenderType),
            partialTick,
            packedLight,
            OverlayTexture.NO_OVERLAY,
            FastColor.ARGB32.colorFromFloat(1.0F, 1.0F, 1.0F, 1.0F)
         );
   }
}
