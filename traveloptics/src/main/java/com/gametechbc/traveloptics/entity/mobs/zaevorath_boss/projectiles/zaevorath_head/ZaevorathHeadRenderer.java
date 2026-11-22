package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.zaevorath_head;

import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.core.particles.ParticleOptions;
import org.joml.Vector3d;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ZaevorathHeadRenderer extends GeoEntityRenderer<ZaevorathHeadEntity> {
   private int currentTick = -1;

   public ZaevorathHeadRenderer(Context renderManager) {
      super(renderManager, new ZaevorathHeadModel());
      this.addRenderLayer(new ZaevorathHeadEmissiveLayer(this));
      this.shadowRadius = 0.0F;
   }

   public void render(ZaevorathHeadEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      poseStack.pushPose();
      float scale = 1.0F;
      poseStack.scale(scale, scale, scale);
      poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }

   public void renderFinal(
      PoseStack poseStack,
      ZaevorathHeadEntity animatable,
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

   private void spawnSalivaParticles(ZaevorathHeadEntity animatable) {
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
                     int element = animatable.getElement();
                     double offsetX = (animatable.getRandom().nextDouble() - 0.5) * 0.1;
                     double offsetZ = (animatable.getRandom().nextDouble() - 0.5) * 0.1;
                     switch (element) {
                        case 0:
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
                           break;
                        case 1:
                           animatable.getCommandSenderWorld()
                              .addParticle(
                                 (ParticleOptions)TravelopticsParticles.LAVA_DROP_ENERGY_PARTICLE.get(),
                                 emitterPos.x() + offsetX,
                                 emitterPos.y(),
                                 emitterPos.z() + offsetZ,
                                 0.0,
                                 0.0,
                                 0.0
                              );
                           break;
                        case 2:
                           animatable.getCommandSenderWorld()
                              .addParticle(
                                 (ParticleOptions)TravelopticsParticles.WATER_DROP_ENERGY_PARTICLE.get(),
                                 emitterPos.x() + offsetX,
                                 emitterPos.y(),
                                 emitterPos.z() + offsetZ,
                                 0.0,
                                 0.0,
                                 0.0
                              );
                     }
                  }
               );
         }
      }
   }
}
