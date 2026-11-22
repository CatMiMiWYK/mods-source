package com.gametechbc.traveloptics.entity.projectiles.supernova.dying_star;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DyingStarRenderer extends GeoEntityRenderer<DyingStarEntity> {
   public DyingStarRenderer(Context renderManager) {
      super(renderManager, new DyingStarModel());
      this.addRenderLayer(new DyingStarLayer(this));
      this.shadowRadius = 0.0F;
   }

   public void render(DyingStarEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      float scale = 1.8F;
      poseStack.pushPose();
      poseStack.scale(scale, scale, scale);
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
