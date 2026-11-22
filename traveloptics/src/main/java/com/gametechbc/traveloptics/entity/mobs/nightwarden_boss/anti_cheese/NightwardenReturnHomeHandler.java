package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.anti_cheese;

import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.NightwardenBossEntity;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.util.TravelopticsColors;
import com.github.L_Ender.cataclysm.client.particle.Options.LightningParticleOptions;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class NightwardenReturnHomeHandler {
   public static final int HOME_RADIUS = 60;
   public static final int RETURN_COUNTDOWN = 100;
   public static final int RETURN_ANIMATION_DURATION = 200;
   private int homeTimer = 0;
   private boolean returningHome = false;

   public void tick(NightwardenBossEntity boss, BlockPos homePos) {
      if (!homePos.equals(BlockPos.ZERO)) {
         Vec3 bossPos = boss.position();
         double distance = bossPos.distanceToSqr((double)homePos.getX() + 0.5, (double)homePos.getY(), (double)homePos.getZ() + 0.5);
         if (distance > 3600.0) {
            if (!this.returningHome) {
               if (this.homeTimer == 0) {
                  this.homeTimer = 100;
               } else if (this.homeTimer > 0) {
                  this.homeTimer--;
               }

               if (this.homeTimer <= 0) {
                  this.initiateReturnSequence(boss);
               }
            } else {
               this.spawnReturnParticles(boss);
               if (--this.homeTimer <= 0) {
                  this.teleportHome(boss, homePos);
               }
            }
         } else {
            this.homeTimer = 0;
            this.returningHome = false;
         }
      }
   }

   private void initiateReturnSequence(NightwardenBossEntity boss) {
      this.returningHome = true;
      this.homeTimer = 200;
      TravelopticsMessages.sendBossMessageToRange(
         boss, Component.translatable("entity.traveloptics.message.nightwarden_returning"), TravelopticsColors.rgbToARGB(6619356, 0.5F), 60, 32.0, false
      );
   }

   private void teleportHome(NightwardenBossEntity boss, BlockPos homePos) {
      TravelopticsMessages.sendBossMessageToRange(
         boss, Component.translatable("entity.traveloptics.message.nightwarden_returned"), TravelopticsColors.rgbToARGB(6619356, 0.5F), 60, 32.0, false
      );
      boss.moveTo((double)homePos.getX() + 0.5, (double)homePos.getY(), (double)homePos.getZ() + 0.5, boss.getYRot(), boss.getXRot());
      this.returningHome = false;
   }

   private void spawnReturnParticles(NightwardenBossEntity boss) {
      Level level = boss.level();
      if (!level.isClientSide) {
         for (int i = 0; i < 1; i++) {
            double offsetX = (boss.getRandom().nextDouble() - 0.5) * (double)boss.getBbWidth();
            double offsetY = boss.getRandom().nextDouble() * (double)boss.getBbHeight();
            double offsetZ = (boss.getRandom().nextDouble() - 0.5) * (double)boss.getBbWidth();
            MagicManager.spawnParticles(
               level,
               new LightningParticleOptions(178, 35, 255),
               boss.getX() + offsetX,
               boss.getY() + offsetY,
               boss.getZ() + offsetZ,
               1,
               0.0,
               0.0,
               0.0,
               0.3,
               false
            );
         }
      }
   }
}
