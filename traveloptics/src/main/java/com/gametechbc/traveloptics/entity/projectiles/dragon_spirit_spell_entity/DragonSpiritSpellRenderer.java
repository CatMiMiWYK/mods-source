package com.gametechbc.traveloptics.entity.projectiles.dragon_spirit_spell_entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DragonSpiritSpellRenderer extends GeoEntityRenderer<DragonSpiritSpellEntity> {
   public DragonSpiritSpellRenderer(Context context) {
      super(context, new DragonSpiritSpellModel());
      this.addRenderLayer(new DragonSpiritSpellLayer(this));
      this.shadowRadius = 0.0F;
   }

   public void render(DragonSpiritSpellEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      poseStack.pushPose();
      float scale = 2.5F;
      poseStack.scale(scale, scale, scale);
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
