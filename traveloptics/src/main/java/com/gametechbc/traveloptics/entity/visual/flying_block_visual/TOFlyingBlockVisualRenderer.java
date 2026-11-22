package com.gametechbc.traveloptics.entity.visual.flying_block_visual;

import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class TOFlyingBlockVisualRenderer extends EntityRenderer<TOFlyingBlockVisualEntity> {
   public TOFlyingBlockVisualRenderer(Context mgr) {
      super(mgr);
   }

   public void render(
      TOFlyingBlockVisualEntity entityIn, float entityYaw, float partialTicks, PoseStack matrixStackIn, MultiBufferSource bufferIn, int packedLightIn
   ) {
      BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
      matrixStackIn.pushPose();
      matrixStackIn.translate(0.0F, 0.5F, 0.0F);
      matrixStackIn.mulPose(TOGeneralUtils.quatFromRotationXYZ(0.0F, Mth.lerp(partialTicks, entityIn.yRotO, entityIn.getYRot()), 0.0F, true));
      matrixStackIn.mulPose(TOGeneralUtils.quatFromRotationXYZ(Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot()), 0.0F, 0.0F, true));
      matrixStackIn.translate(-0.5F, -0.5F, -0.5F);
      dispatcher.renderSingleBlock(entityIn.getBlock(), matrixStackIn, bufferIn, packedLightIn, OverlayTexture.NO_OVERLAY);
      matrixStackIn.popPose();
   }

   public ResourceLocation getTextureLocation(TOFlyingBlockVisualEntity entity) {
      return null;
   }
}
