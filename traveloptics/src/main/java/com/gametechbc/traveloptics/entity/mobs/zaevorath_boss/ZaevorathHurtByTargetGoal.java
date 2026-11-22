package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;

public class ZaevorathHurtByTargetGoal extends HurtByTargetGoal {
   private final ZaevorathBossEntity zaevorath;

   public ZaevorathHurtByTargetGoal(ZaevorathBossEntity zaevorath, Class<?>... excludeReinforcementTypes) {
      super(zaevorath, excludeReinforcementTypes);
      this.zaevorath = zaevorath;
   }

   public boolean canUse() {
      if (this.zaevorath.isDevourActive()) {
         return false;
      } else if (!super.canUse()) {
         LivingEntity lastTarget = this.mob.getLastHurtMob();
         if (lastTarget != null && this.mob.getLastHurtByMob() == null) {
            this.mob.setLastHurtByMob(lastTarget);
         }

         return false;
      } else {
         return true;
      }
   }

   public boolean canContinueToUse() {
      if (this.zaevorath.isDevourActive()) {
         return false;
      } else if (!super.canContinueToUse()) {
         return false;
      } else {
         LivingEntity revengeTarget = this.mob.getLastHurtByMob();
         if (super.canUse()
            && revengeTarget != this.targetMob
            && this.targetMob != null
            && revengeTarget != null
            && this.mob.distanceToSqr(revengeTarget) < this.mob.distanceToSqr(this.targetMob)) {
            this.mob.setLastHurtMob(this.targetMob);
            return false;
         } else {
            return true;
         }
      }
   }
}
