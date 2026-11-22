package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss;

import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

public class ZaevorathNearestTargetGoal extends NearestAttackableTargetGoal<Player> {
   private final ZaevorathBossEntity zaevorath;

   public ZaevorathNearestTargetGoal(ZaevorathBossEntity zaevorath, Class<Player> targetType, boolean losCheck) {
      super(zaevorath, targetType, losCheck);
      this.zaevorath = zaevorath;
   }

   public boolean canUse() {
      return this.zaevorath.isDevourActive() ? false : super.canUse();
   }

   public boolean canContinueToUse() {
      return this.zaevorath.isDevourActive() ? false : super.canContinueToUse();
   }
}
