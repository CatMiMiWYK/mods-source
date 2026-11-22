package com.gametechbc.traveloptics.entity.projectiles.aqua_vortex;

import net.minecraft.util.FastColor;

import com.gametechbc.traveloptics.TravelopticsMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

@OnlyIn(Dist.CLIENT)
public class AquaVortexEmissiveLayer extends GeoRenderLayer<AquaVortexEntity> {
   public static final ResourceLocation LAYER = TravelopticsMod.id("textures/models/entity/aqua_vortex_layer.png");

   public AquaVortexEmissiveLayer(GeoRenderer<AquaVortexEntity> entityRenderer) {
      super(entityRenderer);
   }

   public void render(
      PoseStack poseStack,
      AquaVortexEntity animatable,
      BakedGeoModel bakedModel,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlayIn,
      int color
   ) {
      renderType = RenderType.eyes(LAYER);
      VertexConsumer vertexconsumer = bufferSource.getBuffer(renderType);
      poseStack.pushPose();
      float f = Mth.sin((float)(((double)((float)animatable.tickCount + partialTick) + (animatable.getX() + animatable.getZ()) * 500.0) * 0.15F))
            * 0.5F
         + 0.5F;
      this.getRenderer()
         .actuallyRender(
            poseStack, animatable, bakedModel, renderType, bufferSource, vertexconsumer, true, partialTick, 15728880, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.colorFromFloat(1.0F, f, f, f)
         );
      poseStack.popPose();
   }
}
