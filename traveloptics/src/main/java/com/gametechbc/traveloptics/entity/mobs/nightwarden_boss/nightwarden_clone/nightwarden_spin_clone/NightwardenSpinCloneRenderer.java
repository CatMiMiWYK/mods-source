package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_spin_clone;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class NightwardenSpinCloneRenderer extends GeoEntityRenderer<NightwardenSpinCloneEntity> {
   public NightwardenSpinCloneRenderer(Context renderManager) {
      super(renderManager, new NightwardenSpinCloneModel());
      this.addRenderLayer(new NightwardenSpinCloneEmissiveLayer(this));
   }

   public void render(
      NightwardenSpinCloneEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight
   ) {
      float scale = 1.75F;
      poseStack.pushPose();
      poseStack.scale(scale, scale, scale);
      this.getGeoModel().getBone("wings").ifPresent(bone -> bone.setHidden(true));
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
