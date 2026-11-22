package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.waning_moon;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class WaningMoonRenderer extends GeoEntityRenderer<WaningMoonEntity> {
   public WaningMoonRenderer(Context renderManager) {
      super(renderManager, new WaningMoonModel());
      this.addRenderLayer(new WaningMoonLayer(this));
      this.shadowRadius = 0.0F;
   }

   public void render(WaningMoonEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      float scale = 1.0F;
      poseStack.pushPose();
      poseStack.scale(scale, scale, scale);
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
