package com.gametechbc.traveloptics.entity.mobs;

import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import io.redspace.ironsspellbooks.api.entity.IMagicEntity;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.entity.mobs.dead_king_boss.DeadKingBoss;
import io.redspace.ironsspellbooks.entity.mobs.dead_king_boss.goals.DeadKingAnimatedWarlockAttackGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.PatrolNearLocationGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.SpellBarrageGoal;
import java.util.List;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForgeMod;

public class EnragedDeadKingBoss extends DeadKingBoss {
   public EnragedDeadKingBoss(EntityType<EnragedDeadKingBoss> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.setPersistenceRequired();
      this.xpReward = 60;
   }

   public EnragedDeadKingBoss(Level level) {
      this(TravelopticsEntities.ENRAGED_DEAD_KING.get(), level);
      this.setPersistenceRequired();
   }

   protected void setFirstPhaseGoals() {
      this.goalSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).forEach(WrappedGoal::stop);
      this.goalSelector.removeAllGoals(x -> true);
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new EnragedDeadKingBoss.DeadKingBarrageGoal(this, (AbstractSpell)SpellRegistry.WITHER_SKULL_SPELL.get(), 3, 4, 70, 140, 3));
      this.goalSelector
         .addGoal(2, new EnragedDeadKingBoss.DeadKingBarrageGoal(this, (AbstractSpell)TravelopticsSpells.CURSED_REVENANTS_SPELL.get(), 4, 5, 400, 800, 1));
      this.goalSelector.addGoal(3, new EnragedDeadKingBoss.DeadKingBarrageGoal(this, (AbstractSpell)SpellRegistry.BLOOD_STEP_SPELL.get(), 1, 1, 100, 180, 1));
      this.goalSelector
         .addGoal(
            4,
            new DeadKingAnimatedWarlockAttackGoal(this, 1.0, 55, 85)
               .setSpellQuality(0.7F, 0.9F)
               .setSpells(
                  List.of(
                     (AbstractSpell)TravelopticsSpells.STELE_CASCADE_SPELL.get(),
                     (AbstractSpell)SpellRegistry.BLOOD_SLASH_SPELL.get(),
                     (AbstractSpell)SpellRegistry.WITHER_SKULL_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.BLOOD_HOWL_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.ASHEN_BREATH.get(),
                     (AbstractSpell)SpellRegistry.ACID_ORB_SPELL.get(),
                     (AbstractSpell)SpellRegistry.FANG_STRIKE_SPELL.get()
                  ),
                  List.of((AbstractSpell)SpellRegistry.BLOOD_STEP_SPELL.get(), (AbstractSpell)SpellRegistry.ACUPUNCTURE_SPELL.get()),
                  List.of(),
                  List.of()
               )
               .setSingleUseSpell((AbstractSpell)TravelopticsSpells.BLACKOUT_SPELL.get(), 10, 30, 3, 3)
               .setMeleeBias(0.8F, 0.8F)
               .setAllowFleeing(false)
         );
      this.goalSelector.addGoal(5, new PatrolNearLocationGoal(this, 32.0F, 0.9F));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
   }

   protected void setFinalPhaseGoals() {
      this.goalSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).forEach(WrappedGoal::stop);
      this.goalSelector.removeAllGoals(x -> true);
      this.goalSelector.addGoal(1, new EnragedDeadKingBoss.DeadKingBarrageGoal(this, (AbstractSpell)TravelopticsSpells.BLOOD_HOWL_SPELL.get(), 3, 3, 60, 140, 4));
      this.goalSelector
         .addGoal(2, new EnragedDeadKingBoss.DeadKingBarrageGoal(this, (AbstractSpell)TravelopticsSpells.NOCTURNAL_SWARM_SPELL.get(), 4, 6, 400, 600, 1));
      this.goalSelector.addGoal(3, new EnragedDeadKingBoss.DeadKingBarrageGoal(this, (AbstractSpell)TravelopticsSpells.METEOR_STORM.get(), 4, 4, 600, 800, 1));
      this.goalSelector
         .addGoal(
            4,
            new DeadKingAnimatedWarlockAttackGoal(this, 1.0, 55, 85)
               .setSpellQuality(1.0F, 1.0F)
               .setSpells(
                  List.of(
                     (AbstractSpell)TravelopticsSpells.AERIAL_COLLAPSE.get(),
                     (AbstractSpell)TravelopticsSpells.STELE_CASCADE_SPELL.get(),
                     (AbstractSpell)SpellRegistry.BLOOD_SLASH_SPELL.get(),
                     (AbstractSpell)SpellRegistry.BLOOD_SLASH_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.RAINFALL_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.BLOOD_HOWL_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.BLOOD_HOWL_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.ASHEN_BREATH.get()
                  ),
                  List.of((AbstractSpell)SpellRegistry.ACUPUNCTURE_SPELL.get()),
                  List.of((AbstractSpell)SpellRegistry.BLOOD_STEP_SPELL.get()),
                  List.of()
               )
               .setIsFlying()
               .setSingleUseSpell((AbstractSpell)TravelopticsSpells.BLACKOUT_SPELL.get(), 10, 30, 5, 5)
               .setMeleeBias(0.8F, 0.8F)
               .setAllowFleeing(false)
         );
      this.goalSelector.addGoal(5, new PatrolNearLocationGoal(this, 32.0F, 0.9F));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.hasUsedSingleAttack = false;
   }

   public static Builder deadkingAttributes() {
      return LivingEntity.createLivingAttributes()
         .add(Attributes.ATTACK_DAMAGE, 14.0)
         .add(AttributeRegistry.SPELL_POWER, 1.5)
         .add(Attributes.ARMOR, 20.0)
         .add(AttributeRegistry.SPELL_RESIST, 1.25)
         .add(Attributes.MAX_HEALTH, 600.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
         .add(Attributes.ATTACK_KNOCKBACK, 0.6)
         .add(Attributes.ENTITY_INTERACTION_RANGE, 4.0)
         .add(Attributes.FOLLOW_RANGE, 64.0)
         .add(Attributes.FLYING_SPEED, 0.155)
         .add(Attributes.MOVEMENT_SPEED, 0.155);
   }

   public boolean hurt(DamageSource source, float damage) {
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return super.hurt(source, damage);
      } else {
         damage = Math.min(this.DamageCap(), damage);
         return super.hurt(source, damage);
      }
   }

   public float DamageCap() {
      return 20.0F;
   }

   private class DeadKingBarrageGoal extends SpellBarrageGoal {
      public DeadKingBarrageGoal(
         IMagicEntity abstractSpellCastingMob,
         AbstractSpell spell,
         int minLevel,
         int maxLevel,
         int pAttackIntervalMin,
         int pAttackIntervalMax,
         int projectileCount
      ) {
         super(abstractSpellCastingMob, spell, minLevel, maxLevel, pAttackIntervalMin, pAttackIntervalMax, projectileCount);
      }

      public boolean canUse() {
         return !EnragedDeadKingBoss.this.isMeleeing && super.canUse();
      }
   }
}
