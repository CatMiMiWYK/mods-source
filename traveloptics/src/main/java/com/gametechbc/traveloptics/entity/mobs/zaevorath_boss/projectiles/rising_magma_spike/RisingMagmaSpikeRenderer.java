package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.rising_magma_spike;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class RisingMagmaSpikeRenderer extends GeoEntityRenderer<RisingMagmaSpikeEntity> {
   public RisingMagmaSpikeRenderer(Context renderManager) {
      super(renderManager, new RisingMagmaSpikeModel());
      this.addRenderLayer(new RisingMagmaSpikeEmissiveLayer(this));
   }

   public void render(RisingMagmaSpikeEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      poseStack.pushPose();
      float scale = 3.0F;
      poseStack.scale(scale, scale, scale);
      poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
