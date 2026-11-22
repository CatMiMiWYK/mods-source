package com.gametechbc.traveloptics.entity.projectiles.zaevorath_head_phantom;

import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3d;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ZaevorathHeadPhantomRenderer extends GeoEntityRenderer<ZaevorathHeadPhantomEntity> {
   private int currentTick = -1;

   public ZaevorathHeadPhantomRenderer(Context renderManager) {
      super(renderManager, new ZaevorathHeadPhantomModel());
      this.shadowRadius = 0.0F;
   }

   public RenderType getRenderType(ZaevorathHeadPhantomEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.eyes(texture);
   }

   public void render(
      ZaevorathHeadPhantomEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight
   ) {
      poseStack.pushPose();
      poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }

   public void renderFinal(
      PoseStack poseStack,
      ZaevorathHeadPhantomEntity animatable,
      BakedGeoModel model,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlayIn,
      int color
   ) {
      if (this.currentTick < 0 || this.currentTick != animatable.tickCount) {
         this.currentTick = animatable.tickCount;
         this.spawnSalivaParticles(animatable);
      }

      super.renderFinal(poseStack, animatable, model, bufferSource, buffer, partialTick, packedLight, packedOverlayIn, color);
   }

   private void spawnSalivaParticles(ZaevorathHeadPhantomEntity animatable) {
      if (animatable.getRandom().nextInt(2) <= 0) {
         for (int i = 0; i < 2; i++) {
            float roll = animatable.getRandom().nextFloat();
            int emitterIndex;
            if (roll < 0.3F) {
               emitterIndex = 5;
            } else if (roll < 0.6F) {
               emitterIndex = 6;
            } else if (roll < 0.75F) {
               emitterIndex = 1;
            } else if (roll < 0.9F) {
               emitterIndex = 2;
            } else if (roll < 0.95F) {
               emitterIndex = 3;
            } else {
               emitterIndex = 4;
            }

            String boneName = "saliva_emitter" + emitterIndex;
            this.model
               .getBone(boneName)
               .ifPresent(
                  emitterBone -> {
                     Vector3d emitterPos = emitterBone.getWorldPosition();
                     double offsetX = (animatable.getRandom().nextDouble() - 0.5) * 0.1;
                     double offsetZ = (animatable.getRandom().nextDouble() - 0.5) * 0.1;
                     animatable.getCommandSenderWorld()
                        .addParticle(
                           (ParticleOptions)TravelopticsParticles.ACID_DROP_ENERGY_PARTICLE.get(),
                           emitterPos.x() + offsetX,
                           emitterPos.y(),
                           emitterPos.z() + offsetZ,
                           0.0,
                           0.0,
                           0.0
                        );
                  }
               );
         }
      }
   }
}
