package com.gametechbc.traveloptics.entity.projectiles.catalytic_sawblade_projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class CatalyticSawbladeProjectileRenderer extends GeoEntityRenderer<CatalyticSawbladeProjectileEntity> {
   public CatalyticSawbladeProjectileRenderer(Context renderManager) {
      super(renderManager, new CatalyticSawbladeProjectileModel());
      this.shadowRadius = 0.0F;
   }

   public RenderType getRenderType(CatalyticSawbladeProjectileEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.eyes(texture);
   }

   public void render(
      CatalyticSawbladeProjectileEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight
   ) {
      poseStack.pushPose();
      poseStack.scale(1.2F, 1.2F, 1.2F);
      Vec3 motion = entity.getDeltaMovement();
      double horizontalDistance = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
      float yaw = (float)(Mth.atan2(motion.x, motion.z) * (180.0 / Math.PI));
      float pitch = (float)(Mth.atan2(motion.y, horizontalDistance) * (180.0 / Math.PI));
      poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
      poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
