package com.gametechbc.traveloptics.entity.summons;

import com.gametechbc.traveloptics.entity.mobs.void_tome.VoidTomeComboGoal;
import com.gametechbc.traveloptics.entity.mobs.void_tome.VoidTomeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericCopyOwnerTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericFollowOwnerGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericHurtByTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericOwnerHurtByTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericOwnerHurtTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericProtectOwnerTargetGoal;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SummonedVoidTome extends VoidTomeEntity implements IMagicSummon {
   public SummonedVoidTome(EntityType<SummonedVoidTome> pEntityType, Level pLevel) {
      super((EntityType<VoidTomeEntity>)(EntityType<?>)pEntityType, pLevel);
      this.xpReward = 0;
   }

   public SummonedVoidTome(Level level, LivingEntity owner) {
      this(TravelopticsEntities.SUMMONED_VOID_TOME.get(), level);
      SummonManager.setOwner(this, owner);
   }

   @Override
   public void registerGoals() {
      this.goalSelector
         .addGoal(
            1,
            new VoidTomeComboGoal(this, 1.25, 40, 40)
               .addCombo(
                  1,
                  List.of(
                     (AbstractSpell)SpellRegistry.MAGIC_MISSILE_SPELL.get(),
                     (AbstractSpell)SpellRegistry.MAGIC_MISSILE_SPELL.get(),
                     (AbstractSpell)SpellRegistry.MAGIC_ARROW_SPELL.get()
                  )
               )
               .setComboCooldown(80, 80)
               .setSpellQuality(0.9F, 1.1F)
               .setSingleUseSpell((AbstractSpell)TravelopticsSpells.ORBITAL_VOID_SPELL.get(), 200, 400, 1, 1)
         );
      this.goalSelector.addGoal(3, new GenericFollowOwnerGoal(this, this::getSummoner, 1.0, 9.0F, 4.0F, true, 20.0F));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 0.75));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
      this.targetSelector.addGoal(1, new GenericOwnerHurtByTargetGoal(this, this::getSummoner));
      this.targetSelector.addGoal(2, new GenericOwnerHurtTargetGoal(this, this::getSummoner));
      this.targetSelector.addGoal(3, new GenericCopyOwnerTargetGoal(this, this::getSummoner));
      this.targetSelector.addGoal(4, new GenericHurtByTargetGoal(this, entity -> entity == this.getSummoner()).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(5, new GenericProtectOwnerTargetGoal(this, this::getSummoner));
   }

   public void remove(RemovalReason pReason) {
      super.remove(pReason);
   }

   public void die(DamageSource pDamageSource) {
      this.onDeathHelper();
      super.die(pDamageSource);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compoundTag) {
      super.readAdditionalSaveData(compoundTag);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compoundTag) {
      super.addAdditionalSaveData(compoundTag);
   }

   public boolean doHurtTarget(Entity pEntity) {
      return Utils.doMeleeAttack(this, pEntity, ((AbstractSpell)TravelopticsSpells.CONJURE_VOID_TOMES_SPELL.get()).getDamageSource(this, this.getSummoner()));
   }

   @Override
   public boolean isAlliedTo(Entity pEntity) {
      return super.isAlliedTo(pEntity) || this.isAlliedHelper(pEntity);
   }

   public void onUnSummon() {
      if (!this.level().isClientSide) {
         MagicManager.spawnParticles(
            this.level(),
            TravelopticsParticleHelper.LIGHT_RED_GLOWING_ENCHANT,
            this.getX(),
            this.getY() + 1.8,
            this.getZ(),
            30,
            0.4,
            0.8,
            0.4,
            0.03,
            false
         );
         this.discard();
      }
   }

   @Override
   public boolean hurt(DamageSource pSource, float pAmount) {
      return !pSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && this.shouldIgnoreDamage(pSource) ? false : super.hurt(pSource, pAmount);
   }

   protected boolean shouldDespawnInPeaceful() {
      return false;
   }
}
