package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.anti_cheese;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.ZaevorathBossEntity;

public class ZaevorathAntiCheatHealingHandler {
   public void tick(ZaevorathBossEntity boss) {
      if (!boss.level().isClientSide) {
         if (!(boss.getShieldAmount() < 1.0F)) {
            if (!boss.isDeadOrDying()) {
               if (!boss.isSpawning()) {
                  float threshold = this.getCurrentPhaseHealthThreshold(boss);
                  if (threshold > 0.0F && boss.getHealth() < threshold) {
                     boss.setHealth(threshold);
                  }
               }
            }
         }
      }
   }

   private float getCurrentPhaseHealthThreshold(ZaevorathBossEntity boss) {
      float maxHealth = boss.getMaxHealth();
      ZaevorathBossEntity.Phase phase = boss.getCurrentPhase();

      return switch (phase) {
         case FIRST -> maxHealth;
         case TRANSITION_1, SECOND -> maxHealth * 0.6667F;
         case TRANSITION_2, THIRD -> maxHealth * 0.3333F;
         case DEATH -> 0.0F;
      };
   }
}
