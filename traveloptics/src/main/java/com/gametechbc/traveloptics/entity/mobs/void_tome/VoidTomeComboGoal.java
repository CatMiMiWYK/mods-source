package com.gametechbc.traveloptics.entity.mobs.void_tome;

import com.gametechbc.traveloptics.api.entity.ai.ComboWizardAttackGoal;
import io.redspace.ironsspellbooks.api.entity.IMagicEntity;
import net.minecraft.world.phys.Vec3;

public class VoidTomeComboGoal extends ComboWizardAttackGoal {
   private int strafeSwitchCooldown = 0;
   private Vec3 lastTargetVelocity = Vec3.ZERO;

   public VoidTomeComboGoal(IMagicEntity spellCastingMob, double pSpeedModifier, int pAttackIntervalMin, int pAttackIntervalMax) {
      super(spellCastingMob, pSpeedModifier, pAttackIntervalMin, pAttackIntervalMax);
      this.setIsFlying();
   }

   @Override
   protected void doMovement(double distanceSquared) {
      double speed = (double)(this.spellCastingMob.isCasting() ? 0.75F : 1.0F) * this.movementSpeed();
      this.mob.lookAt(this.target, 30.0F, 30.0F);
      Vec3 predictedVelocity = Vec3.ZERO;
      this.lastTargetVelocity = this.lastTargetVelocity.scale(0.8).add(predictedVelocity.scale(0.2));
      if (distanceSquared < (double)this.attackRadiusSqr && this.seeTime >= 5) {
         this.mob.getNavigation().stop();
         if (this.strafeSwitchCooldown > 0) {
            this.strafeSwitchCooldown--;
         } else if (++this.strafeTime > 25 && this.mob.getRandom().nextDouble() < 0.1) {
            this.strafingClockwise = !this.strafingClockwise;
            this.strafeTime = 0;
            this.strafeSwitchCooldown = 15;
         }

         Vec3 toTarget = new Vec3(this.target.getX() - this.mob.getX(), 0.0, this.target.getZ() - this.mob.getZ());
         if (toTarget.lengthSqr() != 0.0) {
            toTarget = toTarget.normalize();
         }

         Vec3 perp = new Vec3(-toTarget.z, 0.0, toTarget.x);
         double currentDistance = new Vec3(this.target.getX() - this.mob.getX(), 0.0, this.target.getZ() - this.mob.getZ()).length();
         double desiredDistance = 10.0;
         Vec3 forwardOffset = toTarget.scale(-(desiredDistance - currentDistance));
         float dynamicStrafeOffset = (distanceSquared < (double)this.attackRadiusSqr * 0.25 ? -1.0F : 0.5F) * 0.2F * (float)this.speedModifier;
         Vec3 strafeVec = perp.scale((double)(dynamicStrafeOffset * 10.0F));
         Vec3 predictionOffset = this.lastTargetVelocity.scale(5.0);
         Vec3 desiredPos = this.target.position().add(forwardOffset).add(strafeVec).add(predictionOffset).add(0.0, 2.0, 0.0);
         this.mob.getMoveControl().setWantedPosition(desiredPos.x, desiredPos.y, desiredPos.z, this.speedModifier);
         if (this.mob.horizontalCollision && this.mob.getRandom().nextFloat() < 0.1F) {
            this.tryJump();
         }
      } else if (this.mob.tickCount % 5 == 0) {
         Vec3 predictedPos = this.target.position().add(this.lastTargetVelocity.scale(3.0));
         this.mob.getMoveControl().setWantedPosition(predictedPos.x, predictedPos.y + 2.0, predictedPos.z, this.speedModifier);
      }
   }
}
