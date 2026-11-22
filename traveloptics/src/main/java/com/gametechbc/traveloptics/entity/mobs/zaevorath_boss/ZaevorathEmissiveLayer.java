package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss;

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

public class ZaevorathEmissiveLayer extends GeoRenderLayer<ZaevorathBossEntity> {
   private static final ResourceLocation NATURE_LAYER = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/zaevorath/zaevorath_nature_layer.png"
   );
   private static final ResourceLocation FIRE_LAYER = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/zaevorath/zaevorath_fire_layer.png"
   );
   private static final ResourceLocation AQUA_LAYER = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/zaevorath/zaevorath_aqua_layer.png"
   );
   private static final ResourceLocation LUNAR_LAYER = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/zaevorath/zaevorath_lunar_layer.png"
   );
   private static final ResourceLocation LUNAR_DEATH_LAYER = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/zaevorath/zaevorath_lunar_death_layer.png"
   );

   public ZaevorathEmissiveLayer(GeoRenderer<ZaevorathBossEntity> entityRenderer) {
      super(entityRenderer);
   }

   public void render(
      PoseStack poseStack,
      ZaevorathBossEntity animatable,
      BakedGeoModel bakedModel,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlay
   ) {
      if (animatable.isEmissiveEnabled()) {
         ResourceLocation emissiveTexture = this.getEmissiveTextureForElement(animatable);
         RenderType glowRenderType = RenderType.eyes(emissiveTexture);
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

   private ResourceLocation getEmissiveTextureForElement(ZaevorathBossEntity entity) {
      if (entity.isLunarDeathTexture()) {
         return LUNAR_DEATH_LAYER;
      } else if (entity.isLunarColor()) {
         return LUNAR_LAYER;
      } else {
         return switch (entity.getShieldElement()) {
            case NATURE -> NATURE_LAYER;
            case FIRE -> FIRE_LAYER;
            case AQUA -> AQUA_LAYER;
         };
      }
   }
}
