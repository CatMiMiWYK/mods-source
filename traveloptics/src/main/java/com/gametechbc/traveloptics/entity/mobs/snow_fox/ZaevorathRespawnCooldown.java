package com.gametechbc.traveloptics.entity.mobs.snow_fox;

import com.gametechbc.traveloptics.particle.glowing_enchantment.GlowingEnchantmentParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import org.joml.Vector3f;

public class ZaevorathRespawnCooldown {
   private static final ParticleOptions PALE_MOONLIGHT = new GlowingEnchantmentParticleOptions(new Vector3f(0.87451F, 0.835294F, 0.901961F), 0.05F, false, 12);
   private static final ParticleOptions MID_LUNAR = new GlowingEnchantmentParticleOptions(new Vector3f(0.72549F, 0.741176F, 0.894118F), 0.06F, false, 10);
   private static final ParticleOptions DEEP_VIOLET = new GlowingEnchantmentParticleOptions(new Vector3f(0.556863F, 0.552941F, 0.756863F), 0.06F, false, 10);

   public static void drawCooldownMoonCircle(SnowFoxEntity fox, boolean shouldShowParticle, int getCooldown, int getMaxCooldown) {
      if (shouldShowParticle) {
         float cooldownProgress = (float)getCooldown / (float)getMaxCooldown;
         float radius = fox.getBbWidth() * 3.0F;
         float height = 0.1F;
         int totalPoints = 36;
         int visiblePoints = Math.round((float)totalPoints * cooldownProgress);
         double timeOffset = (double)fox.level().getGameTime() / 80.0;

         for (int i = 0; i < visiblePoints; i++) {
            double angle = (Math.PI * 2) * (double)i / (double)totalPoints + timeOffset;
            double x = fox.getX() + (double)radius * Math.cos(angle);
            double z = fox.getZ() + (double)radius * Math.sin(angle);
            double y = fox.getY() + (double)height;
            if (i % 4 == 0) {
               for (int j = 0; j < 3; j++) {
                  double runeHeight = (double)height + (double)j * 0.15;
                  fox.level().addParticle(PALE_MOONLIGHT, false, x, fox.getY() + runeHeight, z, 0.0, 0.0, 0.0);
               }

               if (i % 8 == 0) {
                  double runeLength = 0.3;
                  double outwardX = x + runeLength * Math.cos(angle);
                  double outwardZ = z + runeLength * Math.sin(angle);
                  fox.level().addParticle(PALE_MOONLIGHT, false, outwardX, y, outwardZ, 0.0, 0.0, 0.0);
                  double glyphAngle = angle + (Math.PI / 2);
                  double glyphX1 = outwardX + 0.1 * Math.cos(glyphAngle);
                  double glyphZ1 = outwardZ + 0.1 * Math.sin(glyphAngle);
                  double glyphX2 = outwardX - 0.1 * Math.cos(glyphAngle);
                  double glyphZ2 = outwardZ - 0.1 * Math.sin(glyphAngle);
                  fox.level().addParticle(PALE_MOONLIGHT, false, glyphX1, y, glyphZ1, 0.0, 0.0, 0.0);
                  fox.level().addParticle(PALE_MOONLIGHT, false, glyphX2, y, glyphZ2, 0.0, 0.0, 0.0);
               }
            }

            double particleY = y + Math.sin((double)(fox.level().getGameTime() + (long)(i * 2)) / 10.0) * 0.03;
            fox.level().addParticle(MID_LUNAR, false, x, particleY, z, 0.0, 0.0, 0.0);
         }

         if ((double)cooldownProgress < 0.5) {
            float innerRadius = radius * 0.6F;
            int innerPoints = 12;
            double innerTimeOffset = (double)(-fox.level().getGameTime()) / 60.0;

            for (int i = 0; i < innerPoints; i++) {
               double angle = (Math.PI * 2) * (double)i / (double)innerPoints + innerTimeOffset;
               double x = fox.getX() + (double)innerRadius * Math.cos(angle);
               double z = fox.getZ() + (double)innerRadius * Math.sin(angle);
               double y = fox.getY() + (double)height * 1.2;
               fox.level().addParticle(DEEP_VIOLET, false, x, y, z, 0.0, 0.0, 0.0);
            }
         }
      }
   }
}
