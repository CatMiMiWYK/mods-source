package com.gametechbc.traveloptics.entity.projectiles.end_eruption_bomb;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class EruptionBombProjectileRenderer extends GeoEntityRenderer<EruptionBombProjectileEntity> {
   public EruptionBombProjectileRenderer(Context renderManager) {
      super(renderManager, new EruptionBombProjectileModel());
      this.addRenderLayer(new EruptionBombProjectileLayer(this));
      this.shadowRadius = 0.0F;
   }

   public void render(
      EruptionBombProjectileEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight
   ) {
      float scale = 1.4F;
      poseStack.pushPose();
      poseStack.scale(scale, scale, scale);
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
