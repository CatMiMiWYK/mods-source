package com.gametechbc.traveloptics.entity.misc.lab_computer;

import net.minecraft.util.FastColor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class LabComputerScreenDetailLayer extends GeoRenderLayer<LabComputerEntity> {
   private static final ResourceLocation RGB_TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/lab_computer/lab_computer_screen_rgb.png"
   );
   private static final float RGB_FADE_START = 2.5F;
   private static final float RGB_FADE_END = 1.75F;
   private static final float RGB_MAX_ALPHA = 0.5F;

   public LabComputerScreenDetailLayer(GeoEntityRenderer<LabComputerEntity> renderer) {
      super(renderer);
   }

   public void render(
      PoseStack poseStack,
      LabComputerEntity animatable,
      BakedGeoModel bakedModel,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlay
   ) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         float distance = animatable.distanceTo(player);
         float rgbAlpha = getFadeAlpha(distance, 2.5F, 1.75F) * 0.5F;
         if (!(rgbAlpha <= 0.001F)) {
            RenderType rgbType = RenderType.entityTranslucent(RGB_TEXTURE);
            this.getRenderer()
               .reRender(
                  bakedModel,
                  poseStack,
                  bufferSource,
                  animatable,
                  rgbType,
                  bufferSource.getBuffer(rgbType),
                  partialTick,
                  packedLight,
                  OverlayTexture.NO_OVERLAY,
                  FastColor.ARGB32.colorFromFloat(rgbAlpha, 1.0F, 1.0F, 1.0F)
               );
         }
      }
   }

   private static float getFadeAlpha(float distance, float farDistance, float nearDistance) {
      if (distance >= farDistance) {
         return 0.0F;
      } else if (distance <= nearDistance) {
         return 1.0F;
      } else {
         float t = (farDistance - distance) / (farDistance - nearDistance);
         return Math.max(0.0F, Math.min(1.0F, t));
      }
   }
}
