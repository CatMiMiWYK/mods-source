package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.rising_magma_rock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class RisingMagmaRockRenderer extends GeoEntityRenderer<RisingMagmaRockEntity> {
   public RisingMagmaRockRenderer(Context renderManager) {
      super(renderManager, new RisingMagmaRockModel());
      this.addRenderLayer(new RisingMagmaRockEmissiveLayer(this));
   }

   public void render(RisingMagmaRockEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      poseStack.pushPose();
      float scale = 2.0F;
      poseStack.scale(scale, scale, scale);
      poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
