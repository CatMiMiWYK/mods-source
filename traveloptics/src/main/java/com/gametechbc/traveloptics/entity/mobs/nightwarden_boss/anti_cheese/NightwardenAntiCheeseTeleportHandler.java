package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.anti_cheese;

import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.NightwardenBossEntity;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class NightwardenAntiCheeseTeleportHandler {
   public static void tryTeleport(NightwardenBossEntity boss, LivingEntity target, int particleCount, boolean allowTeleportBoss, boolean allowTeleportTarget) {
      Level level = boss.level();
      RandomSource rand = boss.getRandom();
      boolean canDoBoth = allowTeleportBoss && allowTeleportTarget;
      boolean teleportBossBehind = canDoBoth ? rand.nextBoolean() : allowTeleportBoss;
      if (teleportBossBehind) {
         Vec3 sourcePos = boss.position();
         Vec3 targetLook = target.getLookAngle().normalize();
         double teleportDistance = 3.0;
         Vec3 destinationPos = target.position().subtract(targetLook.scale(teleportDistance));
         spawnTeleportParticles(level, sourcePos, particleCount);
         boss.moveTo(destinationPos.x, destinationPos.y, destinationPos.z, boss.getYRot(), boss.getXRot());
         spawnTeleportParticles(level, destinationPos, particleCount);
      } else {
         if (!allowTeleportTarget) {
            return;
         }

         Vec3 sourcePos = target.position();
         Vec3 destinationPos = boss.position();
         spawnTeleportParticles(level, sourcePos, particleCount);
         target.teleportTo(destinationPos.x, destinationPos.y, destinationPos.z);
         spawnTeleportParticles(level, destinationPos, particleCount);
      }

      applyDarknessEffect(target);
      boss.playSound((SoundEvent)TravelopticsSounds.SPECTRAL_BLINK_SUCCESS.get(), 2.5F, 1.0F);
   }

   private static void applyDarknessEffect(LivingEntity target) {
      target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false, false));
   }

   private static void spawnTeleportParticles(Level level, Vec3 pos, int particleCount) {
      if (!level.isClientSide) {
         double width = 1.6;
         float height = 2.5F;

         for (int i = 0; i < particleCount; i++) {
            double x = pos.x + RandomSource.create().nextDouble() * width * 2.0 - width;
            double y = pos.y + (double)height + RandomSource.create().nextDouble() * (double)height * 1.2 * 2.0 - (double)height * 1.2;
            double z = pos.z + RandomSource.create().nextDouble() * width * 2.0 - width;
            double dx = RandomSource.create().nextDouble() * 0.1 * (double)(RandomSource.create().nextBoolean() ? 1 : -1);
            double dy = RandomSource.create().nextDouble() * 0.1 * (double)(RandomSource.create().nextBoolean() ? 1 : -1);
            double dz = RandomSource.create().nextDouble() * 0.1 * (double)(RandomSource.create().nextBoolean() ? 1 : -1);
            MagicManager.spawnParticles(level, TravelopticsParticleHelper.LIGHT_PURPLE_GLOWING_ENCHANT, x, y, z, 1, dx, dy, dz, 0.3, true);
         }
      }
   }
}
