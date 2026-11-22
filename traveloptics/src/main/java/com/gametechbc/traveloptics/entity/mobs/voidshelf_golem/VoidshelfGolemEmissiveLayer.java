package com.gametechbc.traveloptics.entity.mobs.voidshelf_golem;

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

public class VoidshelfGolemEmissiveLayer extends GeoRenderLayer<VoidshelfGolemEntity> {
   private static final ResourceLocation BASE_LAYER = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/voidshelf_golem/voidshelf_golem_obsidian_camo_layer.png"
   );
   private static final ResourceLocation CAMO_LAYER = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/voidshelf_golem/voidshelf_golem_chorus_camo_layer.png"
   );

   public VoidshelfGolemEmissiveLayer(GeoRenderer<VoidshelfGolemEntity> entityRenderer) {
      super(entityRenderer);
   }

   public void render(
      PoseStack poseStack,
      VoidshelfGolemEntity animatable,
      BakedGeoModel bakedModel,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlay
   ) {
      if (animatable.isActivated()) {
         ResourceLocation texture = animatable.isCamouflage() ? CAMO_LAYER : BASE_LAYER;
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
}
