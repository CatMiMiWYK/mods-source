package com.gametechbc.traveloptics.entity.projectiles.aqua_vortex;

import net.minecraft.util.FastColor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class AquaVortexRenderer extends GeoEntityRenderer<AquaVortexEntity> {
   public AquaVortexRenderer(Context renderManager) {
      super(renderManager, new AquaVortexModel());
      this.addRenderLayer(new AquaVortexEmissiveLayer(this));
      this.shadowRadius = 0.0F;
   }

   public void preRender(
      PoseStack poseStack,
      AquaVortexEntity entity,
      BakedGeoModel model,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, FastColor.ARGB32.colorFromFloat(alpha, red, green, blue));
      float scale = 1.4F;
      poseStack.scale(scale, scale, scale);
   }
}
