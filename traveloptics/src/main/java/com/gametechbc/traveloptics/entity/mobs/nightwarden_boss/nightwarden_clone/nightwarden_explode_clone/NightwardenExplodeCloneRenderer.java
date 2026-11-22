package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_explode_clone;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class NightwardenExplodeCloneRenderer extends GeoEntityRenderer<NightwardenExplodeCloneEntity> {
   public NightwardenExplodeCloneRenderer(Context renderManager) {
      super(renderManager, new NightwardenExplodeCloneModel());
      this.addRenderLayer(new NightwardenExplodeCloneEmissiveLayer(this));
   }

   public void render(
      NightwardenExplodeCloneEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight
   ) {
      if (entity instanceof NightwardenExplodeCloneEntity) {
         float scale = 1.75F;
         poseStack.pushPose();
         poseStack.scale(scale, scale, scale);
         this.getGeoModel().getBone("wings").ifPresent(bone -> bone.setHidden(true));
         this.getGeoModel().getBone("weapon").ifPresent(bone -> bone.setHidden(false));
         super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
         poseStack.popPose();
      }
   }
}
