package com.gametechbc.traveloptics.entity.mobs.voidshelf_golem;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class VoidshelfGolemRenderer extends GeoEntityRenderer<VoidshelfGolemEntity> {
   public VoidshelfGolemRenderer(Context renderManager) {
      super(renderManager, new VoidshelfGolemModel());
      this.addRenderLayer(new VoidshelfGolemEmissiveLayer(this));
   }

   public void render(VoidshelfGolemEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      float scale = 1.0F;
      poseStack.pushPose();
      poseStack.scale(scale, scale, scale);
      this.getGeoModel().getBone("candles").ifPresent(bone -> bone.setHidden(!entity.shouldShowCandle()));
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
