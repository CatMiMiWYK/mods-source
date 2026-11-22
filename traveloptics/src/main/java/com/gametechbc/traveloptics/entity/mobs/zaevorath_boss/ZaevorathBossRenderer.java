package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss;

import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.particle.charging_trail_depth.ChargingTrailDepthParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.RoarParticleOptions;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import org.joml.Vector3d;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ZaevorathBossRenderer extends GeoEntityRenderer<ZaevorathBossEntity> {
   private int currentTick = -1;

   public ZaevorathBossRenderer(Context renderManager) {
      super(renderManager, new ZaevorathBossModel());
      this.addRenderLayer(new ZaevorathEmissiveLayer(this));
      this.shadowRadius = 3.5F;
   }

   public void render(ZaevorathBossEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      float scale = 1.0F;
      poseStack.pushPose();
      poseStack.scale(scale, scale, scale);
      this.getGeoModel().getBone("bodymainroot").ifPresent(bone -> bone.setHidden(entity.isHiddenModel()));
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }

   protected float getDeathMaxRotation(ZaevorathBossEntity animatable) {
      return 0.0F;
   }

   public void renderFinal(
      PoseStack poseStack,
      ZaevorathBossEntity animatable,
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
         if (animatable.isRoaring()) {
            this.spawnRoarParticles(animatable);
         }

         if (animatable.isChargingBreath()) {
            this.spawnChargingBreathParticles(animatable);
         }

         this.spawnSalivaParticles(animatable);
      }

      super.renderFinal(poseStack, animatable, model, bufferSource, buffer, partialTick, packedLight, packedOverlayIn, color);
   }

   private void spawnRoarParticles(ZaevorathBossEntity animatable) {
      if (animatable.tickCount % 3 == 0) {
         this.model.getBone("roarBone").ifPresent(roarBone -> {
            Vector3d roarPos = roarBone.getWorldPosition();
            int[] color = this.getShieldColor(animatable);
            int r = color[0];
            int g = color[1];
            int b = color[2];
            float f = Mth.cos(animatable.yBodyRot * (float) (Math.PI / 180.0));
            float f1 = Mth.sin(animatable.yBodyRot * (float) (Math.PI / 180.0));
            double theta = (double)animatable.yBodyRot * (Math.PI / 180.0);
            double vecX = Math.cos(++theta);
            double vecZ = Math.sin(theta);
            double x = roarPos.x() + 0.0 * vecX + (double)(f * 0.0F);
            double y = roarPos.y() + 0.0;
            double z = roarPos.z() + 0.0 * vecZ + (double)(f1 * 0.0F);
            animatable.getCommandSenderWorld().addParticle(new RoarParticleOptions(10, r, g, b, 0.8F, 1.0F, 0.8F, 4.0F), x, y, z, 0.0, 0.0, 0.0);
         });
      }
   }

   private void spawnChargingBreathParticles(ZaevorathBossEntity animatable) {
      this.model
         .getBone("roarBone")
         .ifPresent(
            roarBone -> {
               Vector3d roarPos = roarBone.getWorldPosition();
               float[] color = this.getShieldColorFloat(animatable);
               int particleCount = 1;
               double sphereRadius = 7.0;
               float yaw = animatable.yHeadRot;
               double yawRadians = Math.toRadians((double)yaw);

               for (int i = 0; i < particleCount; i++) {
                  double theta = animatable.getRandom().nextDouble() * 2.0 * Math.PI;
                  double phi = Math.acos(animatable.getRandom().nextDouble());
                  double localX = sphereRadius * Math.sin(phi) * Math.cos(theta);
                  double localY = sphereRadius * Math.sin(phi) * Math.sin(theta);
                  double localZ = sphereRadius * Math.cos(phi);
                  double rotatedX = localX * Math.cos(yawRadians) - localZ * Math.sin(yawRadians);
                  double rotatedZ = localX * Math.sin(yawRadians) + localZ * Math.cos(yawRadians);
                  double spawnX = roarPos.x() + rotatedX;
                  double spawnY = roarPos.y() + localY;
                  double spawnZ = roarPos.z() + rotatedZ;
                  double targetX = roarPos.x();
                  double targetY = roarPos.y();
                  double targetZ = roarPos.z();
                  animatable.getCommandSenderWorld()
                     .addAlwaysVisibleParticle(
                        new ChargingTrailDepthParticleOptions(color[0], color[1], color[2], 6, true, false),
                        true,
                        spawnX,
                        spawnY,
                        spawnZ,
                        targetX,
                        targetY,
                        targetZ
                     );
               }
            }
         );
   }

   private void spawnSalivaParticles(ZaevorathBossEntity animatable) {
      int spawnChance = animatable.isMouthOpen() ? 8 : 20;
      if (animatable.getRandom().nextInt(spawnChance) <= 2) {
         int emitterIndex;
         if (animatable.isMouthOpen()) {
            float roll = animatable.getRandom().nextFloat();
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
         } else {
            float roll = animatable.getRandom().nextFloat();
            if (roll < 0.35F) {
               emitterIndex = 1;
            } else if (roll < 0.7F) {
               emitterIndex = 2;
            } else if (roll < 0.85F) {
               emitterIndex = 3;
            } else {
               emitterIndex = 4;
            }
         }

         String boneName = "saliva_emitter" + emitterIndex;
         this.model
            .getBone(boneName)
            .ifPresent(
               emitterBone -> {
                  Vector3d emitterPos = emitterBone.getWorldPosition();
                  ZaevorathBossEntity.ShieldElement element = animatable.getShieldElement();
                  double offsetX = (animatable.getRandom().nextDouble() - 0.5) * 0.1;
                  double offsetZ = (animatable.getRandom().nextDouble() - 0.5) * 0.1;
                  double velocityX = 0.0;
                  double velocityY = 0.0;
                  double velocityZ = 0.0;
                  if (animatable.shouldAffectSaliva()) {
                     float yaw = animatable.yHeadRot;
                     double yawRadians = Math.toRadians((double)(yaw + 90.0F));
                     velocityX = Math.cos(yawRadians) * 0.3;
                     velocityZ = Math.sin(yawRadians) * 0.3;
                     velocityY = 0.05;
                  }

                  switch (element) {
                     case NATURE:
                        animatable.getCommandSenderWorld()
                           .addParticle(
                              (ParticleOptions)TravelopticsParticles.ACID_DROP_ENERGY_PARTICLE.get(),
                              emitterPos.x() + offsetX,
                              emitterPos.y(),
                              emitterPos.z() + offsetZ,
                              velocityX,
                              velocityY,
                              velocityZ
                           );
                        break;
                     case FIRE:
                        animatable.getCommandSenderWorld()
                           .addParticle(
                              (ParticleOptions)TravelopticsParticles.LAVA_DROP_ENERGY_PARTICLE.get(),
                              emitterPos.x() + offsetX,
                              emitterPos.y(),
                              emitterPos.z() + offsetZ,
                              velocityX,
                              velocityY,
                              velocityZ
                           );
                        break;
                     case AQUA:
                        animatable.getCommandSenderWorld()
                           .addParticle(
                              (ParticleOptions)TravelopticsParticles.WATER_DROP_ENERGY_PARTICLE.get(),
                              emitterPos.x() + offsetX,
                              emitterPos.y(),
                              emitterPos.z() + offsetZ,
                              velocityX,
                              velocityY,
                              velocityZ
                           );
                  }
               }
            );
      }
   }

   private int[] getShieldColor(ZaevorathBossEntity animatable) {
      if (animatable.isLunarColor()) {
         return new int[]{185, 189, 228};
      } else {
         return switch (animatable.getShieldElement()) {
            case NATURE -> new int[]{34, 139, 34};
            case FIRE -> new int[]{255, 69, 0};
            case AQUA -> new int[]{0, 191, 255};
         };
      }
   }

   private float[] getShieldColorFloat(ZaevorathBossEntity animatable) {
      if (animatable.isLunarColor()) {
         return new float[]{0.73F, 0.74F, 0.89F};
      } else {
         return switch (animatable.getShieldElement()) {
            case NATURE -> new float[]{0.55F, 1.0F, 0.03F};
            case FIRE -> new float[]{1.0F, 0.53F, 0.11F};
            case AQUA -> new float[]{0.46F, 0.83F, 0.96F};
         };
      }
   }
}
