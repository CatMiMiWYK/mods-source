package com.gametechbc.traveloptics.entity.item.scourge_of_the_sands.evo_three;

import net.minecraft.util.FastColor;

import com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands.ScourgeOfTheSandsLevelThreeItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class ScourgeOfTheSandsLevelThreeLayer extends GeoRenderLayer<ScourgeOfTheSandsLevelThreeItem> {
   private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/scourge_of_the_sands_layer.png");

   public ScourgeOfTheSandsLevelThreeLayer(GeoRenderer<ScourgeOfTheSandsLevelThreeItem> itemRenderer) {
      super(itemRenderer);
   }

   public void render(
      PoseStack poseStack,
      ScourgeOfTheSandsLevelThreeItem animatable,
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
            FastColor.ARGB32.colorFromFloat(0.5F, 1.0F, 1.0F, 1.0F)
         );
   }
}
