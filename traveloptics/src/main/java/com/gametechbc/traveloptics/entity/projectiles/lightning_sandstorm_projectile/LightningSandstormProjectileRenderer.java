package com.gametechbc.traveloptics.entity.projectiles.lightning_sandstorm_projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class LightningSandstormProjectileRenderer extends GeoEntityRenderer<BaseLightningSandstormProjectile> {
   public LightningSandstormProjectileRenderer(Context renderManager) {
      super(renderManager, new LightningSandstormProjectileModel());
      this.shadowRadius = 0.0F;
   }

   public RenderType getRenderType(BaseLightningSandstormProjectile animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.eyes(texture);
   }

   public void render(
      BaseLightningSandstormProjectile entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight
   ) {
      float scale = 0.65F;
      poseStack.pushPose();
      poseStack.scale(scale, scale, scale);
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
