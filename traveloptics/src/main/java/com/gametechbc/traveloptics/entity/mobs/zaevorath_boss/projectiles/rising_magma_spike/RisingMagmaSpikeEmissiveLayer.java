package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.rising_magma_spike;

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

public class RisingMagmaSpikeEmissiveLayer extends GeoRenderLayer<RisingMagmaSpikeEntity> {
   private static final ResourceLocation FIRE_TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/rising_magma_rocks/rising_magma_spike.png");
   private static final ResourceLocation ACID_TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/rising_magma_rocks/rising_acid_spike.png");

   public RisingMagmaSpikeEmissiveLayer(GeoRenderer<RisingMagmaSpikeEntity> entityRenderer) {
      super(entityRenderer);
   }

   public void render(
      PoseStack poseStack,
      RisingMagmaSpikeEntity animatable,
      BakedGeoModel bakedModel,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlay
   ) {
      RenderType glowRenderType = RenderType.eyes(this.getTextureForElement(animatable));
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

   private ResourceLocation getTextureForElement(RisingMagmaSpikeEntity entity) {
      return entity.getElement() == 0 ? ACID_TEXTURE : FIRE_TEXTURE;
   }
}
