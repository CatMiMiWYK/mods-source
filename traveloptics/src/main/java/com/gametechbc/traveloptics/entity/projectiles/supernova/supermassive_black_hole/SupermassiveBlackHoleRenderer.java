package com.gametechbc.traveloptics.entity.projectiles.supernova.supermassive_black_hole;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SupermassiveBlackHoleRenderer extends GeoEntityRenderer<SupermassiveBlackHoleEntity> {
   public SupermassiveBlackHoleRenderer(Context renderManager) {
      super(renderManager, new SupermassiveBlackHoleModel());
      this.addRenderLayer(new SupermassiveBlackHoleLayer(this));
      this.shadowRadius = 0.0F;
   }

   public void render(
      SupermassiveBlackHoleEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight
   ) {
      float scale = 3.5F;
      poseStack.pushPose();
      poseStack.scale(scale, scale, scale);
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
