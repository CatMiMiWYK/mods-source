package com.gametechbc.traveloptics.entity.mobs.aquamancer;

import net.minecraft.util.FastColor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class AquamancerEmissiveLayer extends GeoRenderLayer<AbstractSpellCastingMob> {
   private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/aquamancer_layer.png");

   public AquamancerEmissiveLayer(GeoRenderer<AbstractSpellCastingMob> entityRenderer) {
      super(entityRenderer);
   }

   public void render(
      PoseStack poseStack,
      AbstractSpellCastingMob animatable,
      BakedGeoModel bakedModel,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlayIn,
      int color
   ) {
      renderType = RenderType.eyes(LAYER);
      VertexConsumer vertexconsumer = bufferSource.getBuffer(renderType);
      poseStack.pushPose();
      float f = Mth.sin((float)(((double)((float)animatable.tickCount + partialTick) + (animatable.getX() + animatable.getZ()) * 500.0) * 0.15F))
            * 0.5F
         + 0.5F;
      this.getRenderer()
         .actuallyRender(
            poseStack, animatable, bakedModel, renderType, bufferSource, vertexconsumer, true, partialTick, 15728880, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.colorFromFloat(1.0F, f, f, f)
         );
      poseStack.popPose();
   }
}
