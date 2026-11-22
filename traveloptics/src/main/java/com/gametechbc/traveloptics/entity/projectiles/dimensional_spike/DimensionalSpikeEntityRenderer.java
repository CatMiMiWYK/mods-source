package com.gametechbc.traveloptics.entity.projectiles.dimensional_spike;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DimensionalSpikeEntityRenderer extends GeoEntityRenderer<DimensionalSpikeEntity> {
   public DimensionalSpikeEntityRenderer(Context renderManager) {
      super(renderManager, new DimensionalSpikeEntityModel());
      this.addRenderLayer(new DimensionalSpikeEntityLayer(this));
   }

   public void render(DimensionalSpikeEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      poseStack.pushPose();
      float scale = 1.3F;
      poseStack.scale(scale, scale, scale);
      poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
