package com.gametechbc.traveloptics.entity.mobs.testwizard;

import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.api.particle.SphereParticleManager;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.github.L_Ender.cataclysm.init.ModParticle;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.goals.PatrolNearLocationGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.SpellBarrageGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardAttackGoal;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

public class TestWizardEntity extends AbstractSpellCastingMob implements Enemy {
   private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(TestWizardEntity.class, EntityDataSerializers.INT);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private int transitionTime = 10;
   private TestWizardEntity.Phase currentPhase = TestWizardEntity.Phase.PHASE_1;

   public TestWizardEntity(Level pLevel) {
      this(TravelopticsEntities.TEST_WIZARD.get(), pLevel);
      this.setPersistenceRequired();
   }

   public TestWizardEntity(EntityType<TestWizardEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.setPersistenceRequired();
      this.moveControl = this.createMoveControl();
      this.xpReward = 25;
   }

   protected void registerGoals() {
      this.setPhaseOneGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   protected void setPhaseOneGoals() {
      this.goalSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).forEach(WrappedGoal::stop);
      this.goalSelector.removeAllGoals(x -> true);
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new SpellBarrageGoal(this, (AbstractSpell)TravelopticsSpells.VORTEX_PUNCH_SPELL.get(), 3, 6, 100, 250, 1));
      this.goalSelector
         .addGoal(
            4,
            new WizardAttackGoal(this, 1.25, 50, 75)
               .setSpells(
                  List.of(
                     (AbstractSpell)SpellRegistry.ICICLE_SPELL.get(),
                     (AbstractSpell)SpellRegistry.ICICLE_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.BLOOD_HOWL_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.STELE_CASCADE_SPELL.get()
                  ),
                  List.of((AbstractSpell)TravelopticsSpells.ORBITAL_VOID_SPELL.get(), (AbstractSpell)TravelopticsSpells.AERIAL_COLLAPSE.get()),
                  List.of((AbstractSpell)SpellRegistry.BURNING_DASH_SPELL.get()),
                  List.of()
               )
               .setSingleUseSpell((AbstractSpell)TravelopticsSpells.ABYSSAL_BLAST_SPELL.get(), 80, 400, 3, 6)
               .setDrinksPotions()
               .setSpellQuality(0.8F, 1.0F)
         );
      this.goalSelector.addGoal(6, new PatrolNearLocationGoal(this, 30.0F, 0.75));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
   }

   protected void setPhaseTwoGoals() {
      this.goalSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).forEach(WrappedGoal::stop);
      this.goalSelector.removeAllGoals(x -> true);
      this.goalSelector.addGoal(3, new SpellBarrageGoal(this, (AbstractSpell)TravelopticsSpells.CURSED_MINEFIELD_SPELL.get(), 5, 7, 200, 400, 1));
      this.goalSelector
         .addGoal(
            4,
            new WizardAttackGoal(this, 1.5, 40, 60)
               .setSpells(
                  List.of(
                     (AbstractSpell)SpellRegistry.FIREBALL_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.AERIAL_COLLAPSE.get(),
                     (AbstractSpell)TravelopticsSpells.AQUA_MISSILES_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.HALBERD_HORIZON.get(),
                     (AbstractSpell)TravelopticsSpells.TIDAL_GRASP_SPELL.get()
                  ),
                  List.of((AbstractSpell)TravelopticsSpells.ORBITAL_VOID_SPELL.get()),
                  List.of((AbstractSpell)SpellRegistry.BLOOD_STEP_SPELL.get(), (AbstractSpell)TravelopticsSpells.SPECTRAL_BLINK_SPELL.get()),
                  List.of()
               )
               .setSingleUseSpell((AbstractSpell)TravelopticsSpells.TIDAL_GRASP_SPELL.get(), 80, 200, 3, 6)
               .setDrinksPotions()
               .setSpellQuality(1.2F, 1.3F)
               .setIsFlying()
         );
      this.goalSelector.addGoal(6, new PatrolNearLocationGoal(this, 30.0F, 0.85F));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
   }

   public void tick() {
      this.currentPhase = TestWizardEntity.Phase.values()[this.entityData.get(PHASE)];
      if (this.currentPhase == TestWizardEntity.Phase.TRANSITIONING) {
         this.transitionTime--;
         this.getNavigation().stop();
         this.goalSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).forEach(WrappedGoal::stop);
         SphereParticleManager.spawnParticles(this.level(), this, 15, ParticleHelper.FIRE, ParticleDirection.INWARD, 4.0);
         SphereParticleManager.spawnParticles(this.level(), this, 20, ParticleHelper.UNSTABLE_ENDER, ParticleDirection.OUTWARD, 6.0);
         SphereParticleManager.spawnParticles(this.level(), this, 10, (ParticleOptions)ModParticle.PHANTOM_WING_FLAME.get(), ParticleDirection.INWARD, 4.0);
         if (this.transitionTime <= 0) {
            this.currentPhase = TestWizardEntity.Phase.PHASE_2;
            this.setHealth(this.getMaxHealth());
            this.setPhaseTwoGoals();
            this.entityData.set(PHASE, TestWizardEntity.Phase.PHASE_2.value);
         }
      } else if (this.currentPhase == TestWizardEntity.Phase.PHASE_1 && (double)this.getHealth() < (double)this.getMaxHealth() * 0.5) {
         this.currentPhase = TestWizardEntity.Phase.TRANSITIONING;
         this.transitionTime = 10;
         this.entityData.set(PHASE, TestWizardEntity.Phase.TRANSITIONING.value);
      } else {
         super.tick();
      }
   }

   protected boolean isImmobile() {
      return this.currentPhase == TestWizardEntity.Phase.TRANSITIONING || super.isImmobile();
   }

   public boolean isPhaseTransitioning() {
      return this.currentPhase == TestWizardEntity.Phase.TRANSITIONING;
   }

   private void setPhase(int phase) {
      this.entityData.set(PHASE, phase);
   }

   public int getPhase() {
      return (Integer)this.entityData.get(PHASE);
   }

   public boolean isPhase(TestWizardEntity.Phase phase) {
      return phase.value == this.getPhase();
   }

   public void addAdditionalSaveData(CompoundTag pCompound) {
      super.addAdditionalSaveData(pCompound);
      pCompound.putInt("phase", this.getPhase());
   }

   public void readAdditionalSaveData(CompoundTag pCompound) {
      super.readAdditionalSaveData(pCompound);
      this.setPhase(pCompound.getInt("phase"));
      if (this.isPhase(TestWizardEntity.Phase.PHASE_2)) {
         this.setPhaseTwoGoals();
      }
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(PHASE, 0);
   }

   public boolean isTargetingPlayer() {
      LivingEntity target = this.getTarget();
      return target instanceof Player;
   }

   public boolean causeFallDamage(float pFallDistance, float pMultiplier, DamageSource pSource) {
      return false;
   }

   public boolean isPushable() {
      return !this.isPhaseTransitioning();
   }

   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor pLevel, DifficultyInstance pDifficulty, MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData) {
      RandomSource randomsource = Utils.random;
      this.populateDefaultEquipmentSlots(randomsource, pDifficulty);
      return super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData);
   }

   protected void populateDefaultEquipmentSlots(RandomSource pRandom, DifficultyInstance pDifficulty) {
      this.setItemSlot(EquipmentSlot.HEAD, new ItemStack((ItemLike)ItemRegistry.SHADOWWALKER_HELMET.get()));
      this.setItemSlot(EquipmentSlot.CHEST, new ItemStack((ItemLike)ItemRegistry.SHADOWWALKER_CHESTPLATE.get()));
      this.setItemSlot(EquipmentSlot.LEGS, new ItemStack((ItemLike)ItemRegistry.SHADOWWALKER_LEGGINGS.get()));
      this.setItemSlot(EquipmentSlot.FEET, new ItemStack((ItemLike)ItemRegistry.SHADOWWALKER_BOOTS.get()));
      this.setDropChance(EquipmentSlot.HEAD, 0.0F);
      this.setDropChance(EquipmentSlot.CHEST, 0.0F);
      this.setDropChance(EquipmentSlot.LEGS, 0.0F);
      this.setDropChance(EquipmentSlot.FEET, 0.0F);
   }

   public boolean canFreeze() {
      return false;
   }

   public static Builder prepareAttributes() {
      return LivingEntity.createLivingAttributes()
         .add(Attributes.ATTACK_DAMAGE, 3.0)
         .add(Attributes.ATTACK_KNOCKBACK, 0.0)
         .add(Attributes.MAX_HEALTH, 300.0)
         .add(Attributes.FOLLOW_RANGE, 24.0)
         .add(Attributes.MOVEMENT_SPEED, 0.25);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   protected MoveControl createMoveControl() {
      return new MoveControl(this) {
         protected float rotlerp(float pSourceAngle, float pTargetAngle, float pMaximumChange) {
            double d0 = this.wantedX - this.mob.getX();
            double d1 = this.wantedZ - this.mob.getZ();
            return d0 * d0 + d1 * d1 < 0.5 ? pSourceAngle : super.rotlerp(pSourceAngle, pTargetAngle, pMaximumChange * 0.25F);
         }
      };
   }

   public static enum Phase {
      PHASE_1(0),
      TRANSITIONING(1),
      PHASE_2(2);

      final int value;

      private Phase(int value) {
         this.value = value;
      }
   }
}
