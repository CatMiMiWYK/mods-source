package com.gametechbc.traveloptics.entity.armor.deepling_mage_armor;

import net.minecraft.util.FastColor;

import com.gametechbc.traveloptics.item.armor.DeeplingMageArmorItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class DeeplingMageArmorLayer extends GeoRenderLayer<DeeplingMageArmorItem> {
   private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/armor/deepling_mage_armor_layer.png");

   public DeeplingMageArmorLayer(GeoRenderer<DeeplingMageArmorItem> entityRenderer) {
      super(entityRenderer);
   }

   public void render(
      PoseStack poseStack,
      DeeplingMageArmorItem animatable,
      BakedGeoModel bakedModel,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlay
   ) {
      RenderType glowRenderType = RenderType.eyes(LAYER);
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
            FastColor.ARGB32.colorFromFloat(0.8F, 1.0F, 1.0F, 1.0F)
         );
   }
}
