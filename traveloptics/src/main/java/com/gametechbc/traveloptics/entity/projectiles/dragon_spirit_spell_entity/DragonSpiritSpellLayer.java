package com.gametechbc.traveloptics.entity.projectiles.dragon_spirit_spell_entity;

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

public class DragonSpiritSpellLayer extends GeoRenderLayer<DragonSpiritSpellEntity> {
   private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/dragon_spirit/dragon_spirit_layer.png");

   public DragonSpiritSpellLayer(GeoRenderer<DragonSpiritSpellEntity> itemRenderer) {
      super(itemRenderer);
   }

   public void render(
      PoseStack poseStack,
      DragonSpiritSpellEntity animatable,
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
