package com.gametechbc.traveloptics.entity.projectiles.maelstrom_trident_phantom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MaelstromTridentPhantomRenderer extends GeoEntityRenderer<MaelstromTridentPhantomEntity> {
   public MaelstromTridentPhantomRenderer(Context renderManager) {
      super(renderManager, new MaelstromTridentPhantomModel());
   }

   public RenderType getRenderType(MaelstromTridentPhantomEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.eyes(texture);
   }

   public void render(
      MaelstromTridentPhantomEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight
   ) {
      float scale = 2.0F;
      poseStack.pushPose();
      poseStack.scale(scale, scale, scale);
      poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
