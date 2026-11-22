package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_drop_slam_clone;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class NightwardenDropSlamCloneRenderer extends GeoEntityRenderer<NightwardenDropSlamCloneEntity> {
   public NightwardenDropSlamCloneRenderer(Context renderManager) {
      super(renderManager, new NightwardenDropSlamCloneModel());
      this.addRenderLayer(new NightwardenDropSlamCloneEmissiveLayer(this));
   }

   public void render(
      NightwardenDropSlamCloneEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight
   ) {
      float scale = 1.75F;
      poseStack.pushPose();
      poseStack.scale(scale, scale, scale);
      this.getGeoModel().getBone("wings").ifPresent(bone -> bone.setHidden(true));
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
