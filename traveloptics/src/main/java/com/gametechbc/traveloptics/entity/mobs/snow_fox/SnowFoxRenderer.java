package com.gametechbc.traveloptics.entity.mobs.snow_fox;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SnowFoxRenderer extends GeoEntityRenderer<SnowFoxEntity> {
   public SnowFoxRenderer(Context renderManager) {
      super(renderManager, new SnowFoxModel());
   }

   public void render(SnowFoxEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      this.getGeoModel().getBone("head_sleeping").ifPresent(bone -> bone.setHidden(entity.isPlayerNearby() || entity.triggered() || entity.isPetting()));
      poseStack.pushPose();
      poseStack.scale(1.25F, 1.25F, 1.25F);
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
