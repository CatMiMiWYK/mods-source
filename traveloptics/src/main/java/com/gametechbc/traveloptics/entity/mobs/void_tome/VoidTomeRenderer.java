package com.gametechbc.traveloptics.entity.mobs.void_tome;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class VoidTomeRenderer extends GeoEntityRenderer<VoidTomeEntity> {
   public VoidTomeRenderer(Context context) {
      super(context, new VoidTomeModel());
      this.addRenderLayer(new VoidTomeEmissiveLayer(this));
   }

   public void render(VoidTomeEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      float scale = 1.3F;
      poseStack.pushPose();
      poseStack.scale(scale, scale, scale);
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }

   protected float getDeathMaxRotation(VoidTomeEntity entityLivingBaseIn) {
      return 0.0F;
   }

   public int getPackedOverlay(VoidTomeEntity animatable, float u, float partialTick) {
      return OverlayTexture.NO_OVERLAY;
   }
}
