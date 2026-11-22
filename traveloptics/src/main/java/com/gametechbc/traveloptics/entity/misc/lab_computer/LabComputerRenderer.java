package com.gametechbc.traveloptics.entity.misc.lab_computer;

import com.gametechbc.traveloptics.api.render.TORenderEmissiveLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class LabComputerRenderer extends GeoEntityRenderer<LabComputerEntity> {
   private static final ResourceLocation LAYER_TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/lab_computer/lab_computer_layer.png"
   );
   private static final ResourceLocation SCREEN_TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/lab_computer/lab_computer_screen.png"
   );

   public LabComputerRenderer(Context renderManager) {
      super(renderManager, new LabComputerModel());
      this.addRenderLayer(new TORenderEmissiveLayer(this, RenderType.eyes(LAYER_TEXTURE), 1.0F, 1.0F, 1.0F, 1.0F));
      this.addRenderLayer(new TORenderEmissiveLayer(this, RenderType.eyes(SCREEN_TEXTURE), 0.9F, 0.9F, 0.9F, 1.0F));
      this.addRenderLayer(new LabComputerScreenDetailLayer(this));
   }

   public void render(LabComputerEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
   }
}
