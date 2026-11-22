package com.gametechbc.traveloptics.entity.mobs.aquamancer;

import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.github.L_Ender.cataclysm.init.ModSounds;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.goals.PatrolNearLocationGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.SpellBarrageGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardAttackGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardRecoverGoal;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public class AquamancerEntity extends AbstractSpellCastingMob implements Enemy {
   public AquamancerEntity(EntityType<AquamancerEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.xpReward = 25;
      this.setPersistenceRequired();
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new SpellBarrageGoal(this, (AbstractSpell)SpellRegistry.BALL_LIGHTNING_SPELL.get(), 3, 6, 100, 240, 1));
      this.goalSelector
         .addGoal(
            3,
            new WizardAttackGoal(this, 1.25, 50, 75)
               .setSpells(
                  List.of(
                     (AbstractSpell)TravelopticsSpells.HYDROSHOT_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.HYDROSHOT_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.FLOOD_SLASH_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.BUBBLE_SPRAY_SPELL.get()
                  ),
                  List.of((AbstractSpell)TravelopticsSpells.RAINFALL_SPELL.get()),
                  List.of(),
                  List.of()
               )
               .setSingleUseSpell((AbstractSpell)SpellRegistry.SHOCKWAVE_SPELL.get(), 80, 400, 5, 8)
               .setDrinksPotions()
         );
      this.goalSelector.addGoal(4, new PatrolNearLocationGoal(this, 30.0F, 0.75));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(10, new WizardRecoverGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public static Builder prepareAttributes() {
      return LivingEntity.createLivingAttributes()
         .add(Attributes.ATTACK_DAMAGE, 3.0)
         .add(Attributes.ATTACK_KNOCKBACK, 0.0)
         .add(Attributes.MAX_HEALTH, 60.0)
         .add(Attributes.ARMOR, 11.0)
         .add(Attributes.FOLLOW_RANGE, 24.0)
         .add(Attributes.MOVEMENT_SPEED, 0.25);
   }

   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor pLevel, DifficultyInstance pDifficulty, MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData) {
      return super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData);
   }

   public boolean canFreeze() {
      return true;
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean removeWhenFarAway(double p_21542_) {
      return false;
   }

   public boolean isPersistenceRequired() {
      return true;
   }

   @Nullable
   protected SoundEvent getHurtSound(DamageSource p_21239_) {
      return (SoundEvent)ModSounds.DEEPLING_HURT.get();
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return (SoundEvent)ACSoundRegistry.DEEP_ONE_MAGE_DEATH.get();
   }
}
