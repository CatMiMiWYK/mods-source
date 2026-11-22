package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.radioactive_tree;

import com.gametechbc.traveloptics.api.render.TORenderEmissiveLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class RadioactiveTreeRenderer extends GeoEntityRenderer<RadioactiveTreeEntity> {
   private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/radioactive_tree/radioactive_tree_layer.png"
   );

   public RadioactiveTreeRenderer(Context renderManager) {
      super(renderManager, new RadioactiveTreeModel());
      this.addRenderLayer(new TORenderEmissiveLayer(this, RenderType.eyes(LAYER), 1.0F, 1.0F, 1.0F, 1.0F));
      this.shadowRadius = 0.0F;
   }

   public void render(RadioactiveTreeEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      poseStack.pushPose();
      float scale = entity.getModelScale();
      poseStack.scale(scale, scale, scale);
      poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
