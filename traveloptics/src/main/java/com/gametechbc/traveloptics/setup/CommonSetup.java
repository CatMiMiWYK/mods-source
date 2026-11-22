package com.gametechbc.traveloptics.setup;

import com.gametechbc.traveloptics.entity.misc.lab_computer.LabComputerEntity;
import com.gametechbc.traveloptics.entity.mobs.EnragedDeadKingBoss;
import com.gametechbc.traveloptics.entity.mobs.aqua_grandmaster.AquaGrandmasterEntity;
import com.gametechbc.traveloptics.entity.mobs.aquamancer.AquamancerEntity;
import com.gametechbc.traveloptics.entity.mobs.confluct.ConfluctAcidEntity;
import com.gametechbc.traveloptics.entity.mobs.fox_confluct_statue.FoxConfluctStatueEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.NightwardenBossEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_drop_slam_clone.NightwardenDropSlamCloneEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_explode_clone.NightwardenExplodeCloneEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_slam_clone.NightwardenSlamCloneEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_slash_clone.NightwardenSlashCloneEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_spin_clone.NightwardenSpinCloneEntity;
import com.gametechbc.traveloptics.entity.mobs.testwizard.TestWizardEntity;
import com.gametechbc.traveloptics.entity.mobs.void_tome.VoidTomeEntity;
import com.gametechbc.traveloptics.entity.mobs.voidshelf_golem.VoidshelfGolemEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.gametechbc.traveloptics.entity.summons.SummonedAptrgangr;
import com.gametechbc.traveloptics.entity.summons.SummonedAtlatitan;
import com.gametechbc.traveloptics.entity.summons.SummonedDeepling;
import com.gametechbc.traveloptics.entity.summons.SummonedDraugr;
import com.gametechbc.traveloptics.entity.summons.SummonedEliteDraugr;
import com.gametechbc.traveloptics.entity.summons.SummonedEnderGolem;
import com.gametechbc.traveloptics.entity.summons.SummonedForsaken;
import com.gametechbc.traveloptics.entity.summons.SummonedHullbreaker;
import com.gametechbc.traveloptics.entity.summons.SummonedIgnitedBerserker;
import com.gametechbc.traveloptics.entity.summons.SummonedIgnitedRevenant;
import com.gametechbc.traveloptics.entity.summons.SummonedKobolediator;
import com.gametechbc.traveloptics.entity.summons.SummonedKoboleton;
import com.gametechbc.traveloptics.entity.summons.SummonedMagnetron;
import com.gametechbc.traveloptics.entity.summons.SummonedRoyalDraugr;
import com.gametechbc.traveloptics.entity.summons.SummonedTheProwler;
import com.gametechbc.traveloptics.entity.summons.SummonedTheWatcher;
import com.gametechbc.traveloptics.entity.summons.SummonedTremorsaurus;
import com.gametechbc.traveloptics.entity.summons.SummonedVallumraptor;
import com.gametechbc.traveloptics.entity.summons.SummonedVesper;
import com.gametechbc.traveloptics.entity.summons.SummonedVoidTome;
import com.gametechbc.traveloptics.entity.summons.SummonedWadjet;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.AcropolisMonsters.Clawdian_Entity;
import com.github.alexmodguy.alexscaves.server.entity.living.GumWormEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(
   modid = "traveloptics",
   bus = EventBusSubscriber.Bus.MOD
)
public class CommonSetup {
   @SubscribeEvent
   public static void onAttributeCreate(EntityAttributeCreationEvent event) {
      event.put((EntityType)TravelopticsEntities.TEST_WIZARD.get(), TestWizardEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.NIGHTWARDEN_BOSS.get(), NightwardenBossEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.ZAEVORATH_BOSS.get(), ZaevorathBossEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_KOBOLETON.get(), SummonedKoboleton.koboleton().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_DEEPLING.get(), SummonedDeepling.deepling().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_KOBOLEDIATOR.get(), SummonedKobolediator.kobolediator().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_WADJET.get(), SummonedWadjet.wadjet().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_MAGNETRON.get(), SummonedMagnetron.createAttributes().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_THE_PROWLER.get(), SummonedTheProwler.the_prowler().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_THE_WATCHER.get(), SummonedTheWatcher.the_watcher().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_GUM_WORM.get(), GumWormEntity.createAttributes().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_FORSAKEN.get(), SummonedForsaken.createAttributes().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_VALLUMRAPTOR.get(), SummonedVallumraptor.createAttributes().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_TREMORSAURUS.get(), SummonedTremorsaurus.createAttributes().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_ATLATITAN.get(), SummonedAtlatitan.createAttributes().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_VESPER.get(), SummonedVesper.createAttributes().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_IGNITED_BERSERKER.get(), SummonedIgnitedBerserker.ignited_berserker().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_IGNITED_REVENANT.get(), SummonedIgnitedRevenant.ignited_revenant().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_ENDER_GOLEM.get(), SummonedEnderGolem.ender_golem().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_DRAUGR.get(), SummonedDraugr.draugr().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_ROYAL_DRAUGR.get(), SummonedRoyalDraugr.royal_draugr().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_ELITE_DRAUGR.get(), SummonedEliteDraugr.elite_draugr().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_APTRGANGR.get(), SummonedAptrgangr.aptrgangr().build());
      event.put((EntityType)TravelopticsEntities.ENRAGED_DEAD_KING.get(), EnragedDeadKingBoss.deadkingAttributes().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_HULLBREAKER.get(), SummonedHullbreaker.createAttributes().build());
      event.put((EntityType)TravelopticsEntities.AQUAMANCER_ENTITY.get(), AquamancerEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.AQUA_GRANDMASTER_ENTITY.get(), AquaGrandmasterEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.VOID_TOME_ENTITY.get(), VoidTomeEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_VOID_TOME.get(), SummonedVoidTome.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.NIGHTWARDEN_EXPLODE_CLONE.get(), NightwardenExplodeCloneEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.NIGHTWARDEN_SLASH_CLONE.get(), NightwardenSlashCloneEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.VOIDSHELF_GOLEM_ENTITY.get(), VoidshelfGolemEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.NIGHTWARDEN_DEFEATED.get(), NightwardenBossEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.FADING_MAGE.get(), NightwardenBossEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.NIGHTWARDEN_SLAM_CLONE.get(), NightwardenSlamCloneEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.NIGHTWARDEN_SPIN_CLONE.get(), NightwardenSpinCloneEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.NIGHTWARDEN_DROP_SLAM_CLONE.get(), NightwardenDropSlamCloneEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.SUMMONED_CLAWDIAN.get(), Clawdian_Entity.clawdian().build());
      event.put((EntityType)TravelopticsEntities.CONFLUCT_ACID.get(), ConfluctAcidEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.SNOW_FOX.get(), ZaevorathBossEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.FOX_CONFLUCT_STATUE.get(), FoxConfluctStatueEntity.prepareAttributes().build());
      event.put((EntityType)TravelopticsEntities.LAB_COMPUTER.get(), LabComputerEntity.createAttributes().build());
      event.put((EntityType)TravelopticsEntities.FADING_MAGE_FRAGMENT_2.get(), NightwardenBossEntity.prepareAttributes().build());
   }

   @SubscribeEvent
   public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
      event.register(
         (EntityType)TravelopticsEntities.AQUA_GRANDMASTER_ENTITY.get(),
         SpawnPlacementTypes.ON_GROUND,
         Types.MOTION_BLOCKING_NO_LEAVES,
         AquaGrandmasterEntity::checkGrandmasterSpawnRules,
         Operation.REPLACE
      );
   }
}
