package com.gametechbc.traveloptics.util;

import com.gametechbc.traveloptics.api.boss_screen.BossScreenData;
import com.gametechbc.traveloptics.api.render.screen.BossInfoScreen;
import com.gametechbc.traveloptics.api.render.screen.computer.LabComputerScreen;
import com.gametechbc.traveloptics.init.TravelopticsBossScreens;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.particle.charging_trail.ChargingTrailParticleOptions;
import com.gametechbc.traveloptics.particle.charging_trail_depth.ChargingTrailDepthParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Vector3f;

public class TravelopticsClientHelper {
   @OnlyIn(Dist.CLIENT)
   public static void handleClientboundAcidicExplosion(Vec3 pos, float radius) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         Level level = player.level();
         double x = pos.x;
         double y = pos.y;
         double z = pos.z;
         level.addParticle(new BlastwaveParticleOptions(new Vector3f(0.3F, 1.0F, 0.3F), radius + 1.0F), x, y, z, 0.0, 0.0, 0.0);
         int c = (int)(6.28 * (double)radius) * 2;
         float step = 360.0F / (float)c * (float) (Math.PI / 180.0);
         float speed = (0.06F + 0.01F * radius) * 2.0F;

         for (int i = 0; i < c; i++) {
            Vec3 vec3 = new Vec3((double)Mth.cos(step * (float)i), 0.0, (double)Mth.sin(step * (float)i)).scale((double)speed);
            Vec3 posOffset = Utils.getRandomVec3(0.5).add(vec3.scale(10.0));
            vec3 = vec3.add(Utils.getRandomVec3(0.01));
            level.addParticle(
               (ParticleOptions)TravelopticsParticles.ACIDIC_SMOKE_PARTICLE.get(),
               x + posOffset.x,
               y + posOffset.y,
               z + posOffset.z,
               vec3.x,
               vec3.y,
               vec3.z
            );
         }

         int cloudDensity = 50 + (int)(25.0F * radius);

         for (int i = 0; i < cloudDensity; i++) {
            Vec3 posOffset = Utils.getRandomVec3(1.0).scale((double)(radius * 0.125F));
            Vec3 motion = posOffset.normalize().scale((double)(speed * 0.5F));
            posOffset = posOffset.add(motion.scale(Utils.getRandomScaled(1.0)));
            motion = motion.add(Utils.getRandomVec3((double)(speed * 0.1F)));
            level.addParticle(
               (ParticleOptions)TravelopticsParticles.ACIDIC_SMOKE_PARTICLE.get(),
               x + posOffset.x,
               y + posOffset.y,
               z + posOffset.z,
               motion.x,
               motion.y,
               motion.z
            );
         }

         for (int i = 0; i < cloudDensity; i += 2) {
            Vec3 posOffset = Utils.getRandomVec3(1.0).scale((double)(radius * 0.4F));
            Vec3 motion = posOffset.normalize().scale((double)(speed * 0.5F));
            motion = motion.add(Utils.getRandomVec3(0.25));
            level.addParticle(
               (ParticleOptions)TravelopticsParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(),
               true,
               x + posOffset.x,
               y + posOffset.y,
               z + posOffset.z,
               motion.x,
               motion.y,
               motion.z
            );
            level.addParticle(
               (ParticleOptions)TravelopticsParticles.ACID_DROP_PARTICLE.get(),
               x + posOffset.x * 0.5,
               y + posOffset.y * 0.5,
               z + posOffset.z * 0.5,
               motion.x,
               motion.y,
               motion.z
            );
         }

         for (int i = 0; i < cloudDensity; i += 2) {
            Vec3 posOffset = Utils.getRandomVec3((double)radius).scale(0.2F);
            Vec3 motion = posOffset.normalize().scale(0.8);
            motion = motion.add(Utils.getRandomVec3(0.18));
            level.addParticle(
               TravelopticsParticleHelper.ACIDIC_SPARKS,
               x + posOffset.x * 0.5,
               y + posOffset.y * 0.5,
               z + posOffset.z * 0.5,
               motion.x,
               motion.y,
               motion.z
            );
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static void handleClientboundAquaExplosion(Vec3 pos, float radius) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         Level level = player.level();
         double x = pos.x;
         double y = pos.y;
         double z = pos.z;
         float[] rgb = new float[]{0.46F, 0.83F, 0.96F};
         level.addParticle(new BlastwaveParticleOptions(new Vector3f(rgb[0], rgb[1], rgb[2]), radius + 1.0F), x, y, z, 0.0, 0.0, 0.0);
         int splashCount = 8 + (int)(radius * 1.5F);

         for (int i = 0; i < splashCount; i++) {
            double angle = player.getRandom().nextDouble() * 2.0 * Math.PI;
            double spawnDistance = (double)radius * (0.5 + player.getRandom().nextDouble() * 0.5);
            double spawnX = x + Math.cos(angle) * spawnDistance;
            double spawnY = y + 0.1;
            double spawnZ = z + Math.sin(angle) * spawnDistance;
            float velocity = 1.2F + player.getRandom().nextFloat() * 1.0F;
            double extraX = spawnX + (double)velocity * Math.cos(angle);
            double extraY = spawnY + 0.8F + (double)(player.getRandom().nextFloat() * 1.2F);
            double extraZ = spawnZ + (double)velocity * Math.sin(angle);
            level.addParticle(
               new NotSpinTrailParticleOptions(rgb[0], rgb[1], rgb[2], 0.04F, 0.6F, 0.75F, 0.0, 50 + player.getRandom().nextInt(30)),
               spawnX,
               spawnY,
               spawnZ,
               extraX,
               extraY,
               extraZ
            );
         }

         int bubbleCount = Math.round(radius * 4.0F);

         for (int i = 0; i < bubbleCount; i++) {
            double angle = player.getRandom().nextDouble() * 2.0 * Math.PI;
            double distance = player.getRandom().nextDouble() * (double)radius * 0.8;
            double particleX = x + Math.cos(angle) * distance;
            double particleY = y + 0.1;
            double particleZ = z + Math.sin(angle) * distance;
            double motionX = (player.getRandom().nextDouble() - 0.5) * 0.15;
            double motionY = 0.3 + player.getRandom().nextDouble() * 0.4;
            double motionZ = (player.getRandom().nextDouble() - 0.5) * 0.15;
            level.addParticle((ParticleOptions)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), particleX, particleY, particleZ, motionX, motionY, motionZ);
         }

         int foamCount = Math.round(radius * 3.5F);

         for (int i = 0; i < foamCount; i++) {
            double angle = player.getRandom().nextDouble() * 2.0 * Math.PI;
            double distance = player.getRandom().nextDouble() * (double)radius * 0.7;
            double particleX = x + Math.cos(angle) * distance;
            double particleY = y + 0.2;
            double particleZ = z + Math.sin(angle) * distance;
            int rand = player.getRandom().nextInt(30) - 15;
            int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0F) + rand));
            int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0F) + rand));
            int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0F) + rand));
            double motionX = (player.getRandom().nextDouble() - 0.5) * 0.3;
            double motionY = 0.2 + player.getRandom().nextDouble() * 0.3;
            double motionZ = (player.getRandom().nextDouble() - 0.5) * 0.3;
            level.addParticle(new CustomPoofParticleOptions(r, g, b, 0.15F), particleX, particleY, particleZ, motionX, motionY, motionZ);
         }

         int dropCount = Math.round(radius * 2.5F);

         for (int i = 0; i < dropCount; i++) {
            double angle = player.getRandom().nextDouble() * 2.0 * Math.PI;
            double distance = player.getRandom().nextDouble() * (double)radius * 0.6;
            double particleX = x + Math.cos(angle) * distance;
            double particleY = y + 0.3;
            double particleZ = z + Math.sin(angle) * distance;
            double motionX = (player.getRandom().nextDouble() - 0.5) * 0.4;
            double motionY = 0.4 + player.getRandom().nextDouble() * 0.3;
            double motionZ = (player.getRandom().nextDouble() - 0.5) * 0.4;
            level.addParticle((ParticleOptions)TravelopticsParticles.WATER_DROP_PARTICLE.get(), particleX, particleY, particleZ, motionX, motionY, motionZ);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static void handleClientboundSpawnChargingTrailParticle(
      float r,
      float g,
      float b,
      int lifetime,
      boolean curved,
      boolean preservePath,
      float thickness,
      boolean respectDepth,
      double x,
      double y,
      double z,
      double xEnd,
      double yEnd,
      double zEnd
   ) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         Level level = player.level();
         if (respectDepth) {
            ChargingTrailDepthParticleOptions particleOptions = new ChargingTrailDepthParticleOptions(r, g, b, lifetime, curved, preservePath, thickness);
            level.addParticle(particleOptions, true, x, y, z, xEnd, yEnd, zEnd);
         } else {
            ChargingTrailParticleOptions particleOptions = new ChargingTrailParticleOptions(r, g, b, lifetime, curved, preservePath, thickness);
            level.addParticle(particleOptions, true, x, y, z, xEnd, yEnd, zEnd);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static void openBossScreen(String bossKey, int entityId) {
      Minecraft mc = Minecraft.getInstance();
      BossScreenData data = TravelopticsBossScreens.get(bossKey);
      if (data != null) {
         mc.setScreen(new BossInfoScreen(data, entityId));
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static void forceLookAtEntity(int entityId, boolean lookAtEyeHeight, double yOffset) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.level != null) {
         Entity entity = mc.level.getEntity(entityId);
         if (entity != null) {
            double dx;
            double dy;
            double dz;
            if (lookAtEyeHeight) {
               Vec3 eyePos = entity.getEyePosition();
               Vec3 playerEyePos = mc.player.getEyePosition();
               dx = eyePos.x - playerEyePos.x;
               dy = eyePos.y - playerEyePos.y;
               dz = eyePos.z - playerEyePos.z;
            } else {
               Vec3 playerEyePos = mc.player.getEyePosition();
               Vec3 targetPos = entity.position().add(0.0, yOffset, 0.0);
               dx = targetPos.x - playerEyePos.x;
               dy = targetPos.y - playerEyePos.y;
               dz = targetPos.z - playerEyePos.z;
            }

            double horizontalDist = Math.sqrt(dx * dx + dz * dz);
            float yaw = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            float pitch = (float)(-(Mth.atan2(dy, horizontalDist) * (180.0 / Math.PI)));
            mc.player.setYRot(yaw);
            mc.player.setXRot(pitch);
            mc.player.setYHeadRot(yaw);
            mc.player.yRotO = yaw;
            mc.player.xRotO = pitch;
            mc.player.yHeadRotO = yaw;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static void openLabComputerScreen(boolean verified) {
      Minecraft.getInstance().setScreen(new LabComputerScreen(verified));
   }
}
