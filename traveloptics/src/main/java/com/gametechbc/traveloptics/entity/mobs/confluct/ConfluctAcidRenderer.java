package com.gametechbc.traveloptics.entity.mobs.confluct;

import net.minecraft.util.FastColor;

import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3d;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class ConfluctAcidRenderer extends GeoEntityRenderer<ConfluctAcidEntity> {
   public ConfluctAcidRenderer(Context renderManager) {
      super(renderManager, new ConfluctAcidModel());
      this.addRenderLayer(new ConfluctAcidRenderer.ConfluctAcidEmissiveLayer(this));
      this.shadowRadius = 0.5F;
   }

   public void render(ConfluctAcidEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      float scale = 1.2F;
      poseStack.pushPose();
      poseStack.scale(scale, scale, scale);
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }

   protected float getDeathMaxRotation(ConfluctAcidEntity animatable) {
      return 0.0F;
   }

   public void renderFinal(
      PoseStack poseStack,
      ConfluctAcidEntity animatable,
      BakedGeoModel model,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlayIn,
      int color
   ) {
      if (animatable.pendingDripBone != null) {
         this.spawnDripParticles(animatable, animatable.pendingDripBone);
         animatable.pendingDripBone = null;
      }

      super.renderFinal(poseStack, animatable, model, bufferSource, buffer, partialTick, packedLight, packedOverlayIn, color);
   }

   private void spawnDripParticles(ConfluctAcidEntity animatable, String boneName) {
      this.model.getBone(boneName).ifPresent(dripBone -> {
         Vector3d pos = dripBone.getWorldPosition();
         double offsetX = (animatable.getRandom().nextDouble() - 0.5) * 0.1;
         double offsetZ = (animatable.getRandom().nextDouble() - 0.5) * 0.1;

         SimpleParticleType particle = switch (animatable.getElement()) {
            case FIRE -> (SimpleParticleType)TravelopticsParticles.LAVA_DROP_ENERGY_PARTICLE.get();
            case AQUA -> (SimpleParticleType)TravelopticsParticles.WATER_DROP_ENERGY_PARTICLE.get();
            case NATURE -> (SimpleParticleType)TravelopticsParticles.ACID_DROP_ENERGY_PARTICLE.get();
         };
         animatable.getCommandSenderWorld().addParticle(particle, pos.x() + offsetX, pos.y(), pos.z() + offsetZ, 0.0, 0.0, 0.0);
      });
   }

   private static class ConfluctAcidEmissiveLayer extends GeoRenderLayer<ConfluctAcidEntity> {
      private static final ResourceLocation LAYER_NATURE = ResourceLocation.fromNamespaceAndPath(
         "traveloptics", "textures/entity/confluct/confluct_acid_layer.png"
      );
      private static final ResourceLocation LAYER_FIRE = ResourceLocation.fromNamespaceAndPath(
         "traveloptics", "textures/entity/confluct/confluct_fire_layer.png"
      );
      private static final ResourceLocation LAYER_AQUA = ResourceLocation.fromNamespaceAndPath(
         "traveloptics", "textures/entity/confluct/confluct_aqua_layer.png"
      );

      public ConfluctAcidEmissiveLayer(GeoEntityRenderer<ConfluctAcidEntity> renderer) {
         super(renderer);
      }

      public void render(
         PoseStack poseStack,
         ConfluctAcidEntity animatable,
         BakedGeoModel bakedModel,
         RenderType renderType,
         MultiBufferSource bufferSource,
         VertexConsumer buffer,
         float partialTick,
         int packedLight,
         int packedOverlayIn,
         int color
      ) {
         ResourceLocation layerTex = switch (animatable.getElement()) {
            case FIRE -> LAYER_FIRE;
            case AQUA -> LAYER_AQUA;
            case NATURE -> LAYER_NATURE;
         };
         RenderType glowType = RenderType.eyes(layerTex);
         this.getRenderer()
            .reRender(
               this.getDefaultBakedModel(animatable),
               poseStack,
               bufferSource,
               animatable,
               glowType,
               bufferSource.getBuffer(glowType),
               partialTick,
               packedLight,
               OverlayTexture.NO_OVERLAY,
               FastColor.ARGB32.colorFromFloat(1.0F, 1.0F, 1.0F, 1.0F)
            );
      }
   }
}
