package com.gametechbc.traveloptics.api.entity.ai;

import io.redspace.ironsspellbooks.api.entity.IMagicEntity;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.api.util.Utils;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ComboWizardAttackGoal extends Goal {
   protected LivingEntity target;
   protected final double speedModifier;
   protected final int attackIntervalMin;
   protected final int attackIntervalMax;
   protected float attackRadius;
   protected float attackRadiusSqr;
   protected boolean shortCircuitTemp = false;
   protected boolean hasLineOfSight;
   protected int seeTime = 0;
   protected int strafeTime;
   protected boolean strafingClockwise;
   protected int attackTime = -1;
   protected int projectileCount;
   protected AbstractSpell singleUseSpell = SpellRegistry.none();
   protected int singleUseDelay;
   protected int singleUseLevel;
   protected boolean isFlying;
   protected boolean allowFleeing;
   protected int fleeCooldown;
   protected final ArrayList<ArrayList<AbstractSpell>> comboSpells = new ArrayList<>();
   protected int currentComboIndex = 0;
   protected int currentSpellInComboIndex = 0;
   protected int comboCooldown = 0;
   protected int comboCooldownMin = 20;
   protected int comboCooldownMax = 60;
   protected float minSpellQuality = 0.1F;
   protected float maxSpellQuality = 0.4F;
   protected boolean drinksPotions;
   protected final PathfinderMob mob;
   protected final IMagicEntity spellCastingMob;

   public ComboWizardAttackGoal(IMagicEntity abstractSpellCastingMob, double pSpeedModifier, int pAttackInterval) {
      this(abstractSpellCastingMob, pSpeedModifier, pAttackInterval, pAttackInterval);
   }

   public ComboWizardAttackGoal(IMagicEntity abstractSpellCastingMob, double pSpeedModifier, int pAttackIntervalMin, int pAttackIntervalMax) {
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      this.spellCastingMob = abstractSpellCastingMob;
      if (!(abstractSpellCastingMob instanceof PathfinderMob m)) {
         throw new IllegalStateException("Unable to add " + this.getClass().getSimpleName() + "to entity, must extend PathfinderMob.");
      } else {
         this.mob = m;
         this.speedModifier = pSpeedModifier;
         this.attackIntervalMin = pAttackIntervalMin;
         this.attackIntervalMax = pAttackIntervalMax;
         this.attackRadius = 20.0F;
         this.attackRadiusSqr = this.attackRadius * this.attackRadius;
         this.allowFleeing = true;

         for (int i = 0; i < 10; i++) {
            this.comboSpells.add(new ArrayList<>());
         }
      }
   }

   public ComboWizardAttackGoal setComboSpells(List<List<AbstractSpell>> combos) {
      for (ArrayList<AbstractSpell> combo : this.comboSpells) {
         combo.clear();
      }

      for (int i = 0; i < Math.min(combos.size(), 10); i++) {
         this.comboSpells.get(i).addAll(combos.get(i));
      }

      return this;
   }

   public ComboWizardAttackGoal addCombo(int comboIndex, List<AbstractSpell> spells) {
      if (comboIndex >= 0 && comboIndex < 10) {
         this.comboSpells.get(comboIndex).clear();
         this.comboSpells.get(comboIndex).addAll(spells);
      }

      return this;
   }

   public ComboWizardAttackGoal setComboCooldown(int minCooldown, int maxCooldown) {
      this.comboCooldownMin = minCooldown;
      this.comboCooldownMax = maxCooldown;
      return this;
   }

   public ComboWizardAttackGoal setSpellQuality(float minSpellQuality, float maxSpellQuality) {
      this.minSpellQuality = minSpellQuality;
      this.maxSpellQuality = maxSpellQuality;
      return this;
   }

   public ComboWizardAttackGoal setSingleUseSpell(AbstractSpell abstractSpell, int minDelay, int maxDelay, int minLevel, int maxLevel) {
      this.singleUseSpell = abstractSpell;
      this.singleUseDelay = Utils.random.nextIntBetweenInclusive(minDelay, maxDelay);
      this.singleUseLevel = Utils.random.nextIntBetweenInclusive(minLevel, maxLevel);
      return this;
   }

   public ComboWizardAttackGoal setIsFlying() {
      this.isFlying = true;
      return this;
   }

   public ComboWizardAttackGoal setDrinksPotions() {
      this.drinksPotions = true;
      return this;
   }

   public ComboWizardAttackGoal setAllowFleeing(boolean allowFleeing) {
      this.allowFleeing = allowFleeing;
      return this;
   }

   public boolean canUse() {
      LivingEntity livingentity = this.mob.getTarget();
      if (livingentity != null && livingentity.isAlive()) {
         this.target = livingentity;
         return true;
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      return this.canUse() || this.target.isAlive() && !this.mob.getNavigation().isDone();
   }

   public void stop() {
      this.target = null;
      this.seeTime = 0;
      this.attackTime = -1;
      this.mob.setAggressive(false);
      this.mob.getMoveControl().strafe(0.0F, 0.0F);
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      if (this.target != null) {
         double distanceSquared = this.mob.distanceToSqr(this.target.getX(), this.target.getY(), this.target.getZ());
         this.hasLineOfSight = this.mob.getSensing().hasLineOfSight(this.target);
         if (this.hasLineOfSight) {
            this.seeTime++;
         } else {
            this.seeTime--;
         }

         this.doMovement(distanceSquared);
         if (this.mob.getLastHurtByMobTimestamp() == this.mob.tickCount - 1) {
            int t = (int)(Mth.lerp(0.6F, (float)this.attackTime, 0.0F) + 1.0F);
            this.attackTime = t;
         }

         this.handleAttackLogic(distanceSquared);
         if (this.comboCooldown > 0) {
            this.comboCooldown--;
         }

         this.singleUseDelay--;
      }
   }

   protected void handleAttackLogic(double distanceSquared) {
      if (this.seeTime >= -50) {
         if (--this.attackTime == 0) {
            this.resetAttackTimer(distanceSquared);
            if (!this.spellCastingMob.isCasting() && !this.spellCastingMob.isDrinkingPotion()) {
               this.doSpellAction();
            }
         } else if (this.attackTime < 0) {
            this.attackTime = Mth.floor(
               Mth.lerp(Math.sqrt(distanceSquared) / (double)this.attackRadius, (double)this.attackIntervalMin, (double)this.attackIntervalMax)
            );
         }

         if (this.spellCastingMob.isCasting()) {
            SpellData spellData = MagicData.getPlayerMagicData(this.mob).getCastingSpell();
            if (this.target.isDeadOrDying() || spellData.getSpell().shouldAIStopCasting(spellData.getLevel(), this.mob, this.target)) {
               this.spellCastingMob.cancelCast();
            }
         }
      }
   }

   protected void resetAttackTimer(double distanceSquared) {
      float f = (float)Math.sqrt(distanceSquared) / this.attackRadius;
      this.attackTime = Mth.floor(f * (float)(this.attackIntervalMax - this.attackIntervalMin) + (float)this.attackIntervalMin);
   }

   protected void doMovement(double distanceSquared) {
      double speed = (double)(this.spellCastingMob.isCasting() ? 0.75F : 1.0F) * this.movementSpeed();
      this.mob.lookAt(this.target, 30.0F, 30.0F);
      float fleeDist = 0.275F;
      if (this.allowFleeing
         && !this.spellCastingMob.isCasting()
         && this.attackTime > 10
         && --this.fleeCooldown <= 0
         && distanceSquared < (double)(this.attackRadiusSqr * fleeDist * fleeDist)) {
         Vec3 flee = DefaultRandomPos.getPosAway(this.mob, 16, 7, this.target.position());
         if (flee != null) {
            this.mob.getNavigation().moveTo(flee.x, flee.y, flee.z, speed * 1.5);
         } else {
            this.mob.getMoveControl().strafe(-((float)speed), (float)speed);
         }
      } else if (distanceSquared < (double)this.attackRadiusSqr && this.seeTime >= 5) {
         this.mob.getNavigation().stop();
         if (++this.strafeTime > 25 && this.mob.getRandom().nextDouble() < 0.1) {
            this.strafingClockwise = !this.strafingClockwise;
            this.strafeTime = 0;
         }

         float strafeForward = (distanceSquared * 6.0 < (double)this.attackRadiusSqr ? -1.0F : 0.5F) * 0.2F * (float)this.speedModifier;
         int strafeDir = this.strafingClockwise ? 1 : -1;
         this.mob.getMoveControl().strafe(strafeForward, (float)speed * (float)strafeDir);
         if (this.mob.horizontalCollision && this.mob.getRandom().nextFloat() < 0.1F) {
            this.tryJump();
         }
      } else if (this.mob.tickCount % 5 == 0) {
         if (this.isFlying) {
            this.mob.getMoveControl().setWantedPosition(this.target.getX(), this.target.getY() + 2.0, this.target.getZ(), this.speedModifier);
         } else {
            this.mob.getNavigation().moveTo(this.target, this.speedModifier);
         }
      }
   }

   protected double movementSpeed() {
      return this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED) * 2.0;
   }

   protected void tryJump() {
      Vec3 nextBlock = new Vec3((double)this.mob.xxa, 0.0, (double)this.mob.zza).normalize();
      BlockPos blockpos = BlockPos.containing(this.mob.position().add(nextBlock));
      BlockState blockstate = this.mob.level().getBlockState(blockpos);
      VoxelShape voxelshape = blockstate.getCollisionShape(this.mob.level(), blockpos);
      if (!voxelshape.isEmpty() && !blockstate.is(BlockTags.DOORS) && !blockstate.is(BlockTags.FENCES)) {
         BlockPos blockposAbove = blockpos.above();
         BlockState blockstateAbove = this.mob.level().getBlockState(blockposAbove);
         VoxelShape voxelshapeAbove = blockstateAbove.getCollisionShape(this.mob.level(), blockposAbove);
         if (voxelshapeAbove.isEmpty()) {
            this.mob.getJumpControl().jump();
            this.mob.setXxa(this.mob.xxa * 5.0F);
            this.mob.setZza(this.mob.zza * 5.0F);
         }
      }
   }

   protected void doSpellAction() {
      if (!this.spellCastingMob.getHasUsedSingleAttack() && this.singleUseSpell != SpellRegistry.none() && this.singleUseDelay <= 0) {
         this.spellCastingMob.setHasUsedSingleAttack(true);
         this.spellCastingMob.initiateCastSpell(this.singleUseSpell, this.singleUseLevel);
         this.fleeCooldown = 7 + this.singleUseSpell.getCastTime(this.singleUseLevel);
      } else if (this.drinksPotions && this.shouldDrinkPotion()) {
         this.spellCastingMob.startDrinkingPotion();
      } else {
         AbstractSpell spell = this.getNextComboSpell();
         if (spell != SpellRegistry.none()) {
            int spellLevel = this.calculateSpellLevel(spell);
            if (!spell.shouldAIStopCasting(spellLevel, this.mob, this.target)) {
               this.spellCastingMob.initiateCastSpell(spell, spellLevel);
               this.fleeCooldown = 7 + spell.getCastTime(spellLevel);
            } else {
               this.attackTime = 5;
            }
         } else {
            this.attackTime = 5;
         }
      }
   }

   protected int calculateSpellLevel(AbstractSpell spell) {
      int spellLevel = (int)((float)spell.getMaxLevel() * Mth.lerp(this.mob.getRandom().nextFloat(), this.minSpellQuality, this.maxSpellQuality));
      return Math.max(spellLevel, 1);
   }

   protected boolean shouldDrinkPotion() {
      float health = this.mob.getHealth() / this.mob.getMaxHealth();
      double distanceSquared = this.mob.distanceToSqr(this.target.getX(), this.target.getY(), this.target.getZ());
      double distancePercent = Mth.clamp(distanceSquared / (double)this.attackRadiusSqr, 0.0, 1.0);
      return (double)this.mob.getRandom().nextFloat() < (double)(0.3F * (1.0F - health)) * distancePercent;
   }

   protected AbstractSpell getNextComboSpell() {
      boolean hasValidCombos = false;

      for (ArrayList<AbstractSpell> combo : this.comboSpells) {
         if (!combo.isEmpty()) {
            hasValidCombos = true;
            break;
         }
      }

      if (!hasValidCombos) {
         return SpellRegistry.none();
      } else if (this.comboCooldown > 0) {
         return SpellRegistry.none();
      } else {
         List<Integer> validComboIndices = new ArrayList<>();

         for (int i = 0; i < this.comboSpells.size(); i++) {
            if (!this.comboSpells.get(i).isEmpty()) {
               validComboIndices.add(i);
            }
         }

         if (validComboIndices.isEmpty()) {
            return SpellRegistry.none();
         } else {
            if (this.currentSpellInComboIndex > 0) {
               ArrayList<AbstractSpell> currentCombo = this.comboSpells.get(this.currentComboIndex);
               if (this.currentSpellInComboIndex < currentCombo.size()) {
                  AbstractSpell spell = currentCombo.get(this.currentSpellInComboIndex);
                  this.currentSpellInComboIndex++;
                  if (this.currentSpellInComboIndex >= currentCombo.size()) {
                     this.currentSpellInComboIndex = 0;
                     this.comboCooldown = Utils.random.nextIntBetweenInclusive(this.comboCooldownMin, this.comboCooldownMax);
                  }

                  return spell;
               }
            }

            this.currentComboIndex = validComboIndices.get(this.mob.getRandom().nextInt(validComboIndices.size()));
            ArrayList<AbstractSpell> selectedCombo = this.comboSpells.get(this.currentComboIndex);
            if (selectedCombo.isEmpty()) {
               return SpellRegistry.none();
            } else {
               this.currentSpellInComboIndex = 1;
               return selectedCombo.get(0);
            }
         }
      }
   }

   public void start() {
      super.start();
      this.mob.setAggressive(true);
   }
}
