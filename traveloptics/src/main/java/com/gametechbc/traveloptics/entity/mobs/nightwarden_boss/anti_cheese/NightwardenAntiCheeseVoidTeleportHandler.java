package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.anti_cheese;

import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.NightwardenBossEntity;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.phys.Vec3;

public class NightwardenAntiCheeseVoidTeleportHandler {
   public static void handleVoidDamage(NightwardenBossEntity boss, DamageSource source) {
      if (!boss.level().isClientSide && isVoidDamage(source)) {
         BlockPos home = boss.getHomePos();
         if (home != null) {
            boss.moveTo((double)home.getX() + 0.5, (double)home.getY(), (double)home.getZ() + 0.5, boss.getYRot(), boss.getXRot());
            boss.setDeltaMovement(Vec3.ZERO);
            boss.fallDistance = 0.0F;
            boss.playSound((SoundEvent)TravelopticsSounds.SPECTRAL_BLINK_SUCCESS.get(), 2.5F, 1.0F);
            MagicManager.spawnParticles(
               boss.level(),
               TravelopticsParticleHelper.LIGHT_PURPLE_GLOWING_ENCHANT,
               boss.getX(),
               boss.getY() + 1.0,
               boss.getZ(),
               20,
               0.1,
               0.1,
               0.1,
               0.05,
               true
            );
         }
      }
   }

   private static boolean isVoidDamage(DamageSource source) {
      return source.is(DamageTypes.FELL_OUT_OF_WORLD);
   }
}
