package com.gametechbc.traveloptics.entity.item.wand_of_final_light;

import net.minecraft.util.FastColor;

import com.gametechbc.traveloptics.item.staff.WandOfFinalLightItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class WandOfFinalLightLayer extends GeoRenderLayer<WandOfFinalLightItem> {
   private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/supernova_staff/supernova_staff_layer.png");

   public WandOfFinalLightLayer(GeoRenderer<WandOfFinalLightItem> itemRenderer) {
      super(itemRenderer);
   }

   public void render(
      PoseStack poseStack,
      WandOfFinalLightItem animatable,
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
            15728880,
            OverlayTexture.NO_OVERLAY,
            FastColor.ARGB32.colorFromFloat(0.7F, 1.0F, 1.0F, 1.0F)
         );
   }
}
