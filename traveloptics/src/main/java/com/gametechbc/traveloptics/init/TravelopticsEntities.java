package com.gametechbc.traveloptics.init;


import net.minecraft.core.registries.BuiltInRegistries;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedAbyssBlastEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedDeathLaserBeamEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedFlameStrikeEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedFlareBombEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedIgnisFireballEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedPhantomArrowEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedPhantomHalberdEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedSandstormEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedStormSerpentEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedWaterBoltEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedWaterSpearEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedWitherHomingMissileEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedWitherHowitzerEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.extended_wave.ExtendedWaveEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.extended_wave.ReturningWaveEntity;
import com.gametechbc.traveloptics.entity.misc.elemental_burn_effect.ElementalBurnEffectEntity;
import com.gametechbc.traveloptics.entity.misc.elemental_wound_effect.ElementalWoundEffectEntity;
import com.gametechbc.traveloptics.entity.misc.galena_mark.GalenaMarkEntity;
import com.gametechbc.traveloptics.entity.misc.lab_computer.LabComputerEntity;
import com.gametechbc.traveloptics.entity.misc.soul_apex.SoulApexEntity;
import com.gametechbc.traveloptics.entity.misc.stack_entity.StackEntity;
import com.gametechbc.traveloptics.entity.mobs.EnragedDeadKingBoss;
import com.gametechbc.traveloptics.entity.mobs.aqua_grandmaster.AquaGrandmasterEntity;
import com.gametechbc.traveloptics.entity.mobs.aquamancer.AquamancerEntity;
import com.gametechbc.traveloptics.entity.mobs.confluct.ConfluctAcidEntity;
import com.gametechbc.traveloptics.entity.mobs.confluct.abomination_beam.AbominationBeamEntity;
import com.gametechbc.traveloptics.entity.mobs.fading_mage.FadingMageFragment1Entity;
import com.gametechbc.traveloptics.entity.mobs.fading_mage.FadingMageFragment2Entity;
import com.gametechbc.traveloptics.entity.mobs.fox_confluct_statue.FoxConfluctStatueEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.NightwardenBossEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.misc.EndEruptionEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_drop_slam_clone.NightwardenDropSlamCloneEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_explode_clone.NightwardenExplodeCloneEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_slam_clone.NightwardenSlamCloneEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_slash_clone.NightwardenSlashCloneEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_spin_clone.NightwardenSpinCloneEntity;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_defeated.NightwardenDefeatedEntity;
import com.gametechbc.traveloptics.entity.mobs.snow_fox.SnowFoxEntity;
import com.gametechbc.traveloptics.entity.mobs.testwizard.TestWizardEntity;
import com.gametechbc.traveloptics.entity.mobs.void_tome.VoidTomeEntity;
import com.gametechbc.traveloptics.entity.mobs.voidshelf_golem.VoidshelfGolemEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.aqua_quake_beam.AquaQuakeBeamEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_ball.CatalyticBallEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_beam.CatalyticBeamEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt.CatalyticBoltEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt.CatalyticBoltHomingEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_eruption_beam.CatalyticEruptionBeamEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_eruption_field.CatalyticEruptionFieldEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_field.CatalyticFieldEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_portal.CatalyticPortalEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_rain_field.CatalyticRainFieldEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_strike.CatalyticStrikeEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.eruption_fireball.EruptionFireballEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.eruption_ground_decal.EruptionGroundDecalEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.luna_bolt.LunaBoltEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.radioactive_tree.RadioactiveTreeEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.rising_magma_rock.RisingMagmaRockEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.rising_magma_spike.RisingMagmaSpikeEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.waning_moon.WaningMoonEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.zaevorath_head.ZaevorathHeadEntity;
import com.gametechbc.traveloptics.entity.projectiles.AcidRainAoe;
import com.gametechbc.traveloptics.entity.projectiles.AerialCollapseVisualEntity;
import com.gametechbc.traveloptics.entity.projectiles.AshenBreathProjectile;
import com.gametechbc.traveloptics.entity.projectiles.BlackoutAntiMagicField;
import com.gametechbc.traveloptics.entity.projectiles.BlizzardAoe;
import com.gametechbc.traveloptics.entity.projectiles.BubbleSprayProjectile;
import com.gametechbc.traveloptics.entity.projectiles.CursedVolleyEntity;
import com.gametechbc.traveloptics.entity.projectiles.EnsnareEntity;
import com.gametechbc.traveloptics.entity.projectiles.GalenaTremorAoe;
import com.gametechbc.traveloptics.entity.projectiles.RainfallAoe;
import com.gametechbc.traveloptics.entity.projectiles.StellarTrailAoeEntity;
import com.gametechbc.traveloptics.entity.projectiles.TectonicRiftEntity;
import com.gametechbc.traveloptics.entity.projectiles.WaterFieldEntity;
import com.gametechbc.traveloptics.entity.projectiles.aqua_trident.EternalMaelstromTridentEntity;
import com.gametechbc.traveloptics.entity.projectiles.aqua_vortex.AquaVortexEntity;
import com.gametechbc.traveloptics.entity.projectiles.asteroid.AsteroidEntity;
import com.gametechbc.traveloptics.entity.projectiles.asteroid.AsteroidImpactCraterEntity;
import com.gametechbc.traveloptics.entity.projectiles.catalytic_sawblade_projectile.CatalyticSawbladeProjectileEntity;
import com.gametechbc.traveloptics.entity.projectiles.coral_bolt.CoralBoltProjectile;
import com.gametechbc.traveloptics.entity.projectiles.dimensional_spike.DimensionalSpikeEntity;
import com.gametechbc.traveloptics.entity.projectiles.dragon_spirit.DragonSpiritEntity;
import com.gametechbc.traveloptics.entity.projectiles.dragon_spirit_spell_entity.DragonSpiritSpellEntity;
import com.gametechbc.traveloptics.entity.projectiles.end_eruption_bomb.EruptionBombProjectileEntity;
import com.gametechbc.traveloptics.entity.projectiles.flood_slash.FloodSlashProjectile;
import com.gametechbc.traveloptics.entity.projectiles.gyro_slash.GyroSlashProjectile;
import com.gametechbc.traveloptics.entity.projectiles.gyro_slash.GyroSlashVisual;
import com.gametechbc.traveloptics.entity.projectiles.hydroshot.HydroshotProjectile;
import com.gametechbc.traveloptics.entity.projectiles.lightning_sandstorm_projectile.LightningSandstormAoeProjectileEntity;
import com.gametechbc.traveloptics.entity.projectiles.lightning_sandstorm_projectile.LightningSandstormPierceProjectileEntity;
import com.gametechbc.traveloptics.entity.projectiles.maelstrom.MaelstromEntity;
import com.gametechbc.traveloptics.entity.projectiles.maelstrom_trident_phantom.MaelstromTridentPhantomEntity;
import com.gametechbc.traveloptics.entity.projectiles.overflow.BrinePoolEntity;
import com.gametechbc.traveloptics.entity.projectiles.overflow.FloodPoolEntity;
import com.gametechbc.traveloptics.entity.projectiles.phantom_bloom.PhantomBloomFly;
import com.gametechbc.traveloptics.entity.projectiles.phantom_bloom.PhantomFlytrapEntity;
import com.gametechbc.traveloptics.entity.projectiles.psychic_bolt.PsychicBoltProjectile;
import com.gametechbc.traveloptics.entity.projectiles.reversal.ReversalEntity;
import com.gametechbc.traveloptics.entity.projectiles.stellothorn_projectile.StellothornProjectileEntity;
import com.gametechbc.traveloptics.entity.projectiles.supernova.dying_star.DyingStarEntity;
import com.gametechbc.traveloptics.entity.projectiles.supernova.supermassive_black_hole.SupermassiveBlackHoleEntity;
import com.gametechbc.traveloptics.entity.projectiles.void_slash.VoidSlashProjectile;
import com.gametechbc.traveloptics.entity.projectiles.zaevorath_head_phantom.ZaevorathHeadPhantomEntity;
import com.gametechbc.traveloptics.entity.summons.SummonedAptrgangr;
import com.gametechbc.traveloptics.entity.summons.SummonedAtlatitan;
import com.gametechbc.traveloptics.entity.summons.SummonedClawdian;
import com.gametechbc.traveloptics.entity.summons.SummonedDeepling;
import com.gametechbc.traveloptics.entity.summons.SummonedDraugr;
import com.gametechbc.traveloptics.entity.summons.SummonedEliteDraugr;
import com.gametechbc.traveloptics.entity.summons.SummonedEnderGolem;
import com.gametechbc.traveloptics.entity.summons.SummonedForsaken;
import com.gametechbc.traveloptics.entity.summons.SummonedGumWorm;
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
import com.gametechbc.traveloptics.entity.visual.TOFollowingScreenShakeEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenFlashEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.entity.visual.TOWallBlastEntity;
import com.gametechbc.traveloptics.entity.visual.attack_indicator.AttackIndicatorLaserEntity;
import com.gametechbc.traveloptics.entity.visual.attack_indicator.AttackIndicatorPathEntity;
import com.gametechbc.traveloptics.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.gametechbc.traveloptics.entity.visual.cut.SwordCutEntity;
import com.gametechbc.traveloptics.entity.visual.end_portal_visual.EndPortalVisualEntity;
import com.gametechbc.traveloptics.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TravelopticsEntities {
   public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, "traveloptics");
   public static final DeferredHolder<EntityType<?>, EntityType<TestWizardEntity>> TEST_WIZARD = ENTITIES.register(
      "test_wizard",
      () -> Builder.<TestWizardEntity>of(TestWizardEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "test_wizard").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<NightwardenBossEntity>> NIGHTWARDEN_BOSS = ENTITIES.register(
      "the_nightwarden",
      () -> Builder.<NightwardenBossEntity>of(NightwardenBossEntity::new, MobCategory.MONSTER)
            .sized(1.6F, 3.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "the_nightwarden").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ZaevorathBossEntity>> ZAEVORATH_BOSS = ENTITIES.register(
      "zaevorath",
      () -> Builder.<ZaevorathBossEntity>of(ZaevorathBossEntity::new, MobCategory.MONSTER)
            .sized(4.5F, 12.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<NightwardenDefeatedEntity>> NIGHTWARDEN_DEFEATED = ENTITIES.register(
      "the_nightwarden_defeated",
      () -> Builder.<NightwardenDefeatedEntity>of(NightwardenDefeatedEntity::new, MobCategory.MISC)
            .sized(1.7F, 2.1F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "the_nightwarden_defeated").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<FadingMageFragment1Entity>> FADING_MAGE = ENTITIES.register(
      "fading_mage",
      () -> Builder.<FadingMageFragment1Entity>of(FadingMageFragment1Entity::new, MobCategory.MISC)
            .sized(0.8F, 2.4F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "fading_mage").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<FadingMageFragment2Entity>> FADING_MAGE_FRAGMENT_2 = ENTITIES.register(
      "fading_mage_fragment_two",
      () -> Builder.<FadingMageFragment2Entity>of(FadingMageFragment2Entity::new, MobCategory.MISC)
            .sized(0.8F, 2.4F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "fading_mage_fragment_two").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<AquamancerEntity>> AQUAMANCER_ENTITY = ENTITIES.register(
      "aquamancer",
      () -> Builder.<AquamancerEntity>of(AquamancerEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 2.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "aquamancer").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<VoidTomeEntity>> VOID_TOME_ENTITY = ENTITIES.register(
      "void_tome",
      () -> Builder.<VoidTomeEntity>of(VoidTomeEntity::new, MobCategory.CREATURE)
            .sized(0.8F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "void_tome").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<VoidshelfGolemEntity>> VOIDSHELF_GOLEM_ENTITY = ENTITIES.register(
      "voidshelf_golem",
      () -> Builder.<VoidshelfGolemEntity>of(VoidshelfGolemEntity::new, MobCategory.MISC)
            .sized(1.0F, 2.2F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "voidshelf_golem").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<AquaGrandmasterEntity>> AQUA_GRANDMASTER_ENTITY = ENTITIES.register(
      "aqua_grandmaster",
      () -> Builder.<AquaGrandmasterEntity>of(AquaGrandmasterEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 2.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua_grandmaster").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ConfluctAcidEntity>> CONFLUCT_ACID = ENTITIES.register(
      "confluct_acid",
      () -> Builder.<ConfluctAcidEntity>of(ConfluctAcidEntity::new, MobCategory.MONSTER)
            .sized(2.0F, 3.0F)
            .clientTrackingRange(10)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "confluct_acid").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SnowFoxEntity>> SNOW_FOX = ENTITIES.register(
      "snow_fox",
      () -> Builder.<SnowFoxEntity>of(SnowFoxEntity::new, MobCategory.MISC)
            .sized(0.8F, 1.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "snow_fox").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<FoxConfluctStatueEntity>> FOX_CONFLUCT_STATUE = ENTITIES.register(
      "fox_confluct_statue",
      () -> Builder.<FoxConfluctStatueEntity>of(FoxConfluctStatueEntity::new, MobCategory.MISC)
            .sized(1.0F, 2.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "fox_confluct_statue").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<NightwardenExplodeCloneEntity>> NIGHTWARDEN_EXPLODE_CLONE = ENTITIES.register(
      "nightwarden_explode_clone_entity",
      () -> Builder.<NightwardenExplodeCloneEntity>of(NightwardenExplodeCloneEntity::new, MobCategory.MISC)
            .sized(1.6F, 3.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_explode_clone_entity").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<NightwardenSlashCloneEntity>> NIGHTWARDEN_SLASH_CLONE = ENTITIES.register(
      "nightwarden_slash_clone_entity",
      () -> Builder.<NightwardenSlashCloneEntity>of(NightwardenSlashCloneEntity::new, MobCategory.MISC)
            .sized(1.6F, 3.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_slash_clone_entity").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<NightwardenSlamCloneEntity>> NIGHTWARDEN_SLAM_CLONE = ENTITIES.register(
      "nightwarden_slam_clone_entity",
      () -> Builder.<NightwardenSlamCloneEntity>of(NightwardenSlamCloneEntity::new, MobCategory.MISC)
            .sized(1.6F, 3.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_slam_clone_entity").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<NightwardenSpinCloneEntity>> NIGHTWARDEN_SPIN_CLONE = ENTITIES.register(
      "nightwarden_spin_clone_entity",
      () -> Builder.<NightwardenSpinCloneEntity>of(NightwardenSpinCloneEntity::new, MobCategory.MISC)
            .sized(1.6F, 3.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_spin_clone_entity").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<NightwardenDropSlamCloneEntity>> NIGHTWARDEN_DROP_SLAM_CLONE = ENTITIES.register(
      "nightwarden_drop_slam_clone_entity",
      () -> Builder.<NightwardenDropSlamCloneEntity>of(NightwardenDropSlamCloneEntity::new, MobCategory.MISC)
            .sized(1.6F, 3.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_drop_slam_clone_entity").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EternalMaelstromTridentEntity>> ETERNAL_MAELSTROM_TRIDENT_ENTITY = ENTITIES.register(
      "eternal_maelstrom_trident_entity",
      () -> Builder.<EternalMaelstromTridentEntity>of(EternalMaelstromTridentEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .setUpdateInterval(1)
            .setShouldReceiveVelocityUpdates(true)
            .fireImmune()
            .build("eternal_maelstrom_trident_entity")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<StellothornProjectileEntity>> STELLOTHORN_PROJECTILE = ENTITIES.register(
      "stellothorn_projectile",
      () -> Builder.<StellothornProjectileEntity>of(StellothornProjectileEntity::new, MobCategory.MISC)
            .sized(2.2F, 0.4F)
            .setUpdateInterval(1)
            .setShouldReceiveVelocityUpdates(true)
            .fireImmune()
            .build("stellothorn_projectile")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EruptionBombProjectileEntity>> END_ERUPTION_BOMB = ENTITIES.register(
      "end_eruption_bomb",
      () -> Builder.<EruptionBombProjectileEntity>of(EruptionBombProjectileEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(4)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "end_eruption_bomb").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MaelstromEntity>> MAELSTROM_ENTITY = ENTITIES.register(
      "maelstrom_entity",
      () -> Builder.<MaelstromEntity>of(MaelstromEntity::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "maelstrom_entity").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ReversalEntity>> REVERSAL = ENTITIES.register(
      "reversal",
      () -> Builder.<ReversalEntity>of(ReversalEntity::new, MobCategory.MISC)
            .sized(5.0F, 1.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "reversal").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SupermassiveBlackHoleEntity>> SUPERMASSIVE_BLACK_HOLE = ENTITIES.register(
      "supermassive_black_hole",
      () -> Builder.<SupermassiveBlackHoleEntity>of(SupermassiveBlackHoleEntity::new, MobCategory.MISC)
            .sized(12.0F, 6.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "supermassive_black_hole").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DyingStarEntity>> DYING_STAR = ENTITIES.register(
      "dying_star",
      () -> Builder.<DyingStarEntity>of(DyingStarEntity::new, MobCategory.MISC)
            .sized(8.0F, 8.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "dying_star").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GyroSlashVisual>> GYRO_SLASH_VISUAL = ENTITIES.register(
      "gyro_slash_visual",
      () -> Builder.<GyroSlashVisual>of(GyroSlashVisual::new, MobCategory.MISC)
            .sized(5.0F, 1.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "gyro_slash_visual").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<AshenBreathProjectile>> ASHEN_BREATH_PROJECTILE = ENTITIES.register(
      "ashen_breath",
      () -> Builder.<AshenBreathProjectile>of(AshenBreathProjectile::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "ashen_breath").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BubbleSprayProjectile>> BUBBLE_SPRAY_PROJECTILE = ENTITIES.register(
      "bubble_spray",
      () -> Builder.<BubbleSprayProjectile>of(BubbleSprayProjectile::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "bubble_spray").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CursedVolleyEntity>> CURSED_VOLLEY_ENTITY = ENTITIES.register(
      "cursed_volley",
      () -> Builder.<CursedVolleyEntity>of(CursedVolleyEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "cursed_volley").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExtendedPhantomArrowEntity>> EXTENDED_PHANTOM_ARROW = ENTITIES.register(
      "extended_phantom_arrow",
      () -> Builder.<ExtendedPhantomArrowEntity>of(ExtendedPhantomArrowEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .setUpdateInterval(1)
            .setShouldReceiveVelocityUpdates(true)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "extended_phantom_arrow").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExtendedSandstormEntity>> EXTENDED_SANDSTORM = ENTITIES.register(
      "extended_sandstorm",
      () -> Builder.<ExtendedSandstormEntity>of(ExtendedSandstormEntity::new, MobCategory.MISC)
            .sized(2.5F, 4.5F)
            .fireImmune()
            .clientTrackingRange(10)
            .updateInterval(Integer.MAX_VALUE)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "extended_sandstorm").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HydroshotProjectile>> HYDROSHOT_PROJECTILE = ENTITIES.register(
      "hydroshot",
      () -> Builder.<HydroshotProjectile>of(HydroshotProjectile::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "hydroshot").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExtendedDeathLaserBeamEntity>> EXTENDED_DEATH_LASER = ENTITIES.register(
      "extended_death_laser",
      () -> Builder.<ExtendedDeathLaserBeamEntity>of(ExtendedDeathLaserBeamEntity::new, MobCategory.MISC)
            .sized(0.1F, 0.1F)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "extended_death_laser").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<WaterFieldEntity>> WATER_FIELD = ENTITIES.register(
      "water_field",
      () -> Builder.<WaterFieldEntity>of(WaterFieldEntity::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "water_field").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExtendedWaterBoltEntity>> EXTENDED_WATER_BOLT = ENTITIES.register(
      "extended_water_bolt",
      () -> Builder.<ExtendedWaterBoltEntity>of(ExtendedWaterBoltEntity::new, MobCategory.MISC)
            .sized(0.6F, 0.6F)
            .setShouldReceiveVelocityUpdates(true)
            .setUpdateInterval(1)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "extended_water_bolt").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExtendedWitherHowitzerEntity>> EXTENDED_WITHER_HOWITZER = ENTITIES.register(
      "extended_wither_howitzer",
      () -> Builder.<ExtendedWitherHowitzerEntity>of(ExtendedWitherHowitzerEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .fireImmune()
            .setShouldReceiveVelocityUpdates(true)
            .setUpdateInterval(20)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "travelopticsextended_wither_howitzer").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExtendedAbyssBlastEntity>> EXTENDED_ABYSS_BLAST = ENTITIES.register(
      "extended_abyss_blast",
      () -> Builder.<ExtendedAbyssBlastEntity>of(ExtendedAbyssBlastEntity::new, MobCategory.MISC)
            .sized(0.1F, 0.1F)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "extended_abyss_blast").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExtendedIgnisFireballEntity>> EXTENDED_IGNIS_FIREBALL = ENTITIES.register(
      "extended_ignis_fireball",
      () -> Builder.<ExtendedIgnisFireballEntity>of(ExtendedIgnisFireballEntity::new, MobCategory.MISC)
            .sized(0.6F, 0.6F)
            .setUpdateInterval(1)
            .setTrackingRange(20)
            .setShouldReceiveVelocityUpdates(true)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "extended_ignis_fireball").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExtendedFlareBombEntity>> EXTENDED_FLARE_BOMB = ENTITIES.register(
      "extended_flare_bomb",
      () -> Builder.<ExtendedFlareBombEntity>of(ExtendedFlareBombEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .fireImmune()
            .setShouldReceiveVelocityUpdates(true)
            .setUpdateInterval(20)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "extended_flare_bomb").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExtendedWaterSpearEntity>> EXTENDED_WATER_SPEAR = ENTITIES.register(
      "extended_water_spear",
      () -> Builder.<ExtendedWaterSpearEntity>of(ExtendedWaterSpearEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(4)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "extended_water_spear").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExtendedStormSerpentEntity>> EXTENDED_STORM_SERPENT = ENTITIES.register(
      "extended_storm_serpent",
      () -> Builder.<ExtendedStormSerpentEntity>of(ExtendedStormSerpentEntity::new, MobCategory.MISC)
            .sized(2.0F, 9.0F)
            .clientTrackingRange(6)
            .updateInterval(2)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "extended_storm_serpent").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExtendedFlameStrikeEntity>> EXTENDED_FLAME_STRIKE = ENTITIES.register(
      "extended_flame_strike",
      () -> Builder.<ExtendedFlameStrikeEntity>of(ExtendedFlameStrikeEntity::new, MobCategory.MISC)
            .sized(6.0F, 0.5F)
            .fireImmune()
            .clientTrackingRange(10)
            .updateInterval(Integer.MAX_VALUE)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "extended_flame_strike").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GyroSlashProjectile>> GYRO_SLASH_PROJECTILE = ENTITIES.register(
      "gyro_slash_projectile",
      () -> Builder.<GyroSlashProjectile>of(GyroSlashProjectile::new, MobCategory.MISC)
            .sized(2.0F, 0.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "gyro_slash_projectile").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<VoidSlashProjectile>> VOID_SLASH_PROJECTILE = ENTITIES.register(
      "void_slash_projectile",
      () -> Builder.<VoidSlashProjectile>of(VoidSlashProjectile::new, MobCategory.MISC)
            .sized(2.0F, 0.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "void_slash_projectile").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<FloodSlashProjectile>> FLOOD_SLASH_PROJECTILE = ENTITIES.register(
      "flood_slash_projectile",
      () -> Builder.<FloodSlashProjectile>of(FloodSlashProjectile::new, MobCategory.MISC)
            .sized(2.0F, 0.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "flood_slash_projectile").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExtendedWaveEntity>> EXTENDED_WAVE = ENTITIES.register(
      "extended_wave",
      () -> Builder.<ExtendedWaveEntity>of(ExtendedWaveEntity::new, MobCategory.MISC)
            .sized(0.9F, 0.9F)
            .setShouldReceiveVelocityUpdates(true)
            .setUpdateInterval(1)
            .build("extended_wave")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ReturningWaveEntity>> RETURNING_WAVE = ENTITIES.register(
      "returning_wave",
      () -> Builder.<ReturningWaveEntity>of(ReturningWaveEntity::new, MobCategory.MISC)
            .sized(0.9F, 0.9F)
            .setShouldReceiveVelocityUpdates(true)
            .setUpdateInterval(1)
            .build("returning_wave")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExtendedWitherHomingMissileEntity>> EXTENDED_WITHER_HOMING_MISSILE = ENTITIES.register(
      "extended_wither_homing_missile",
      () -> Builder.<ExtendedWitherHomingMissileEntity>of(ExtendedWitherHomingMissileEntity::new, MobCategory.MISC)
            .sized(0.25F, 0.25F)
            .setUpdateInterval(1)
            .setTrackingRange(20)
            .setShouldReceiveVelocityUpdates(true)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "extended_wither_homing_missile").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CoralBoltProjectile>> CORAL_BOLT_PROJECTILE = ENTITIES.register(
      "coral_bolt_projectile",
      () -> Builder.<CoralBoltProjectile>of(CoralBoltProjectile::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "coral_bolt_projectile").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PsychicBoltProjectile>> PSYCHIC_BOLT_PROJECTILE = ENTITIES.register(
      "psychic_bolt_projectile",
      () -> Builder.<PsychicBoltProjectile>of(PsychicBoltProjectile::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "psychic_bolt_projectile").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EnsnareEntity>> ENSNARE = ENTITIES.register(
      "ensnare",
      () -> Builder.<EnsnareEntity>of(EnsnareEntity::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "ensnare").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GalenaTremorAoe>> GALENA_TREMOR_AOE = ENTITIES.register(
      "galena_tremor",
      () -> Builder.<GalenaTremorAoe>of(GalenaTremorAoe::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "galena_tremor").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<RainfallAoe>> RAINFALL_ENTITY = ENTITIES.register(
      "rainfall_aoe",
      () -> Builder.<RainfallAoe>of(RainfallAoe::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "rainfall_aoe").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BlizzardAoe>> BLIZZARD_ENTITY = ENTITIES.register(
      "blizzard_aoe",
      () -> Builder.<BlizzardAoe>of(BlizzardAoe::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "blizzard_aoe").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<AcidRainAoe>> ACID_RAIN_ENTITY = ENTITIES.register(
      "acid_rain_aoe",
      () -> Builder.<AcidRainAoe>of(AcidRainAoe::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "acid_rain_aoe").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<AerialCollapseVisualEntity>> AERIAL_COLLAPSE_VISUAL_ENTITY = ENTITIES.register(
      "aerial_collapse_visual_entity",
      () -> Builder.<AerialCollapseVisualEntity>of(AerialCollapseVisualEntity::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "aerial_collapse_visual_entity").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<AquaVortexEntity>> AQUA_VORTEX_ENTITY = ENTITIES.register(
      "aqua_vortex_entity",
      () -> Builder.<AquaVortexEntity>of(AquaVortexEntity::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua_vortex_entity").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BlackoutAntiMagicField>> BLACKOUT_ANTI_MAGIC_FIELD = ENTITIES.register(
      "blackout_anti_magic_field",
      () -> Builder.<BlackoutAntiMagicField>of(BlackoutAntiMagicField::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "blackout_anti_magic_field").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<StellarTrailAoeEntity>> STELLAR_TRAIL_AOE = ENTITIES.register(
      "stellar_trail_aoe",
      () -> Builder.<StellarTrailAoeEntity>of(StellarTrailAoeEntity::new, MobCategory.MISC)
            .sized(4.0F, 4.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "stellar_trail_aoe").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<TectonicRiftEntity>> TECTONIC_RIFT_FIELD = ENTITIES.register(
      "tectonic_rift_field",
      () -> Builder.<TectonicRiftEntity>of(TectonicRiftEntity::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "tectonic_rift_field").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EndEruptionEntity>> END_ERUPTION = ENTITIES.register(
      "end_eruption",
      () -> Builder.<EndEruptionEntity>of(EndEruptionEntity::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "end_eruption").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<AsteroidImpactCraterEntity>> ASTEROID_IMPACT_CRATER = ENTITIES.register(
      "asteroid_impact_crater",
      () -> Builder.<AsteroidImpactCraterEntity>of(AsteroidImpactCraterEntity::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "asteroid_impact_crater").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<AsteroidEntity>> ASTEROID = ENTITIES.register(
      "asteroid",
      () -> Builder.<AsteroidEntity>of(AsteroidEntity::new, MobCategory.MISC)
            .sized(12.0F, 12.0F)
            .clientTrackingRange(4)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "asteroid").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DragonSpiritEntity>> DRAGON_SPIRIT_ENTITY = ENTITIES.register(
      "dragon_spirit",
      () -> Builder.<DragonSpiritEntity>of(DragonSpiritEntity::new, MobCategory.MISC)
            .sized(20.0F, 20.0F)
            .clientTrackingRange(4)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "dragon_spirit").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DragonSpiritSpellEntity>> DRAGON_SPIRIT_SPELL_ENTITY = ENTITIES.register(
      "dragon_spirit_spell",
      () -> Builder.<DragonSpiritSpellEntity>of(DragonSpiritSpellEntity::new, MobCategory.MISC)
            .sized(12.0F, 12.0F)
            .clientTrackingRange(4)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "dragon_spirit_spell").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DimensionalSpikeEntity>> DIMENSIONAL_SPIKE = ENTITIES.register(
      "dimensional_spike",
      () -> Builder.<DimensionalSpikeEntity>of(DimensionalSpikeEntity::new, MobCategory.MISC)
            .sized(0.6F, 1.9F)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "dimensional_spike").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExtendedPhantomHalberdEntity>> EXTENDED_PHANTOM_HALBERD = ENTITIES.register(
      "extended_phantom_halberd",
      () -> Builder.<ExtendedPhantomHalberdEntity>of(ExtendedPhantomHalberdEntity::new, MobCategory.MISC)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(6)
            .updateInterval(2)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "extended_phantom_halberd").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MaelstromTridentPhantomEntity>> MAELSTROM_TRIDENT_PHANTOM = ENTITIES.register(
      "maelstrom_trident_phantom",
      () -> Builder.<MaelstromTridentPhantomEntity>of(MaelstromTridentPhantomEntity::new, MobCategory.MISC)
            .sized(1.5F, 5.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "maelstrom_trident_phantom").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<FloodPoolEntity>> FLOOD_POOL_ENTITY = ENTITIES.register(
      "flood_pool_aoe",
      () -> Builder.<FloodPoolEntity>of(FloodPoolEntity::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "flood_pool_aoe").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BrinePoolEntity>> BRINE_POOL_ENTITY = ENTITIES.register(
      "brine_pool_aoe",
      () -> Builder.<BrinePoolEntity>of(BrinePoolEntity::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "brine_pool_aoe").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LightningSandstormAoeProjectileEntity>> LIGHTNING_SANDSTORM_PROJECTILE = ENTITIES.register(
      "lightning_sandstorm_projectile",
      () -> Builder.<LightningSandstormAoeProjectileEntity>of(LightningSandstormAoeProjectileEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(4)
            .setShouldReceiveVelocityUpdates(true)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "lightning_sandstorm_projectile").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LightningSandstormPierceProjectileEntity>> LIGHTNING_SANDSTORM_PIERCE_PROJECTILE = ENTITIES.register(
      "lightning_sandstorm_pierce_projectile",
      () -> Builder.<LightningSandstormPierceProjectileEntity>of(LightningSandstormPierceProjectileEntity::new, MobCategory.MISC)
            .sized(0.5F, 1.0F)
            .clientTrackingRange(4)
            .setShouldReceiveVelocityUpdates(true)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "lightning_sandstorm_pierce_projectile").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CatalyticSawbladeProjectileEntity>> CATALYTIC_SAWBLADE_PROJECTILE = ENTITIES.register(
      "catalytic_spectral_sawblade_projectile",
      () -> Builder.<CatalyticSawbladeProjectileEntity>of(CatalyticSawbladeProjectileEntity::new, MobCategory.MISC)
            .sized(1.35F, 0.45F)
            .clientTrackingRange(4)
            .setShouldReceiveVelocityUpdates(true)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_spectral_sawblade_projectile").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CatalyticBeamEntity>> CATALYTIC_BEAM = ENTITIES.register(
      "catalytic_beam",
      () -> Builder.<CatalyticBeamEntity>of(CatalyticBeamEntity::new, MobCategory.MISC)
            .sized(0.1F, 0.1F)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_beam").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CatalyticEruptionBeamEntity>> CATALYTIC_ERUPTION_BEAM = ENTITIES.register(
      "catalytic_eruption_beam",
      () -> Builder.<CatalyticEruptionBeamEntity>of(CatalyticEruptionBeamEntity::new, MobCategory.MISC)
            .sized(0.1F, 0.1F)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_eruption_beam").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CatalyticFieldEntity>> CATALYTIC_FIELD_AOE = ENTITIES.register(
      "catalytic_field",
      () -> Builder.<CatalyticFieldEntity>of(CatalyticFieldEntity::new, MobCategory.MISC)
            .sized(4.0F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_field").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CatalyticEruptionFieldEntity>> CATALYTIC_ERUPTION_FIELD = ENTITIES.register(
      "catalytic_eruption_field",
      () -> Builder.<CatalyticEruptionFieldEntity>of(CatalyticEruptionFieldEntity::new, MobCategory.MISC)
            .sized(1.0F, 2.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_eruption_field").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CatalyticStrikeEntity>> CATALYTIC_STRIKE = ENTITIES.register(
      "catalytic_strike",
      () -> Builder.<CatalyticStrikeEntity>of(CatalyticStrikeEntity::new, MobCategory.MISC)
            .sized(1.5F, 14.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_strike").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CatalyticRainFieldEntity>> CATALYTIC_RAIN_FIELD = ENTITIES.register(
      "catalytic_rain_field",
      () -> Builder.<CatalyticRainFieldEntity>of(CatalyticRainFieldEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_rain_field").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CatalyticBallEntity>> CATALYTIC_BALL = ENTITIES.register(
      "catalytic_ball",
      () -> Builder.<CatalyticBallEntity>of(CatalyticBallEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(4)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_ball").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CatalyticBoltEntity>> CATALYTIC_BOLT = ENTITIES.register(
      "catalytic_bolt",
      () -> Builder.<CatalyticBoltEntity>of(CatalyticBoltEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_bolt").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CatalyticBoltHomingEntity>> CATALYTIC_BOLT_HOMING = ENTITIES.register(
      "catalytic_bolt_homing",
      () -> Builder.<CatalyticBoltHomingEntity>of(CatalyticBoltHomingEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_bolt_homing").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CatalyticPortalEntity>> CATALYTIC_PORTAL = ENTITIES.register(
      "catalytic_portal",
      () -> Builder.<CatalyticPortalEntity>of(CatalyticPortalEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_portal").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ZaevorathHeadEntity>> ZAEVORATH_HEAD = ENTITIES.register(
      "zaevorath_head",
      () -> Builder.<ZaevorathHeadEntity>of(ZaevorathHeadEntity::new, MobCategory.MISC)
            .noSummon()
            .sized(4.5F, 8.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_head").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ZaevorathHeadPhantomEntity>> ZAEVORATH_HEAD_PHANTOM = ENTITIES.register(
      "zaevorath_head_phantom",
      () -> Builder.<ZaevorathHeadPhantomEntity>of(ZaevorathHeadPhantomEntity::new, MobCategory.MISC)
            .noSummon()
            .sized(4.5F, 8.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_head_phantom").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<RadioactiveTreeEntity>> RADIOACTIVE_TREE = ENTITIES.register(
      "radioactive_tree",
      () -> Builder.<RadioactiveTreeEntity>of(RadioactiveTreeEntity::new, MobCategory.MISC)
            .sized(4.5F, 8.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "radioactive_tree").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EruptionGroundDecalEntity>> ERUPTION_GROUND_DECAL = ENTITIES.register(
      "eruption_ground_decal",
      () -> Builder.<EruptionGroundDecalEntity>of(EruptionGroundDecalEntity::new, MobCategory.MISC)
            .sized(3.0F, 5.25F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "eruption_ground_decal").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<AquaQuakeBeamEntity>> AQUA_QUAKE_BEAM = ENTITIES.register(
      "aqua_aquake_beam",
      () -> Builder.<AquaQuakeBeamEntity>of(AquaQuakeBeamEntity::new, MobCategory.MISC)
            .sized(0.1F, 0.1F)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua_aquake_beam").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EruptionFireballEntity>> ERUPTION_FIREBALL = ENTITIES.register(
      "eruption_fireball",
      () -> Builder.<EruptionFireballEntity>of(EruptionFireballEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(4)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "eruption_fireball").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<WaningMoonEntity>> WANING_MOON = ENTITIES.register(
      "waning_moon",
      () -> Builder.<WaningMoonEntity>of(WaningMoonEntity::new, MobCategory.MISC)
            .sized(8.0F, 8.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "waning_moon").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LunaBoltEntity>> LUNA_BOLT = ENTITIES.register(
      "luna_bolt",
      () -> Builder.<LunaBoltEntity>of(LunaBoltEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "luna_bolt").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<RisingMagmaRockEntity>> RISING_MAGMA_ROCK = ENTITIES.register(
      "rising_magma_rock",
      () -> Builder.<RisingMagmaRockEntity>of(RisingMagmaRockEntity::new, MobCategory.MISC)
            .sized(5.0F, 3.0F)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "rising_magma_rock").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<RisingMagmaSpikeEntity>> RISING_MAGMA_SPIKE = ENTITIES.register(
      "rising_magma_spike",
      () -> Builder.<RisingMagmaSpikeEntity>of(RisingMagmaSpikeEntity::new, MobCategory.MISC)
            .sized(9.5F, 11.0F)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "rising_magma_spike").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<AbominationBeamEntity>> ABOMINATION_BEAM = ENTITIES.register(
      "abomination_beam",
      () -> Builder.<AbominationBeamEntity>of(AbominationBeamEntity::new, MobCategory.MISC)
            .sized(0.1F, 0.1F)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "abomination_beam").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PhantomBloomFly>> PHANTOM_BLOOM_FLY = ENTITIES.register(
      "phantom_bloom_fly",
      () -> Builder.<PhantomBloomFly>of(PhantomBloomFly::new, MobCategory.MISC).sized(0.3F, 0.3F).clientTrackingRange(8).updateInterval(1).build("phantom_bloom_fly")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PhantomFlytrapEntity>> PHANTOM_FLYTRAP = ENTITIES.register(
      "phantom_flytrap",
      () -> Builder.<PhantomFlytrapEntity>of(PhantomFlytrapEntity::new, MobCategory.MISC).sized(0.5F, 1.0F).clientTrackingRange(8).updateInterval(1).build("phantom_flytrap")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedClawdian>> SUMMONED_CLAWDIAN = ENTITIES.register(
      "summoned_clawdian",
      () -> Builder.<SummonedClawdian>of(SummonedClawdian::new, MobCategory.MONSTER)
            .sized(2.5F, 4.5F)
            .clientTrackingRange(8)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_clawdian").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedHullbreaker>> SUMMONED_HULLBREAKER = ENTITIES.register(
      "summoned_hullbreaker",
      () -> Builder.<SummonedHullbreaker>of(SummonedHullbreaker::new, MobCategory.UNDERGROUND_WATER_CREATURE)
            .sized(4.65F, 4.5F)
            .setShouldReceiveVelocityUpdates(true)
            .clientTrackingRange(20)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_hullbreaker").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedKoboleton>> SUMMONED_KOBOLETON = ENTITIES.register(
      "summoned_koboleton",
      () -> Builder.<SummonedKoboleton>of(SummonedKoboleton::new, MobCategory.MONSTER)
            .sized(0.85F, 1.6F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_koboleton").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedDeepling>> SUMMONED_DEEPLING = ENTITIES.register(
      "summoned_deepling",
      () -> Builder.<SummonedDeepling>of(SummonedDeepling::new, MobCategory.MONSTER)
            .sized(0.6F, 2.3F)
            .clientTrackingRange(8)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_deepling").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedKobolediator>> SUMMONED_KOBOLEDIATOR = ENTITIES.register(
      "summoned_kobolediator",
      () -> Builder.<SummonedKobolediator>of(SummonedKobolediator::new, MobCategory.MONSTER)
            .sized(2.4F, 4.4F)
            .clientTrackingRange(8)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_kobolediator").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedWadjet>> SUMMONED_WADJET = ENTITIES.register(
      "summoned_wadjet",
      () -> Builder.<SummonedWadjet>of(SummonedWadjet::new, MobCategory.MONSTER)
            .sized(0.85F, 3.4F)
            .clientTrackingRange(8)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_wadjet").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedMagnetron>> SUMMONED_MAGNETRON = ENTITIES.register(
      "summoned_magnetron",
      () -> Builder.<SummonedMagnetron>of(SummonedMagnetron::new, MobCategory.MONSTER)
            .sized(0.8F, 2.0F)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_magnetron").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedTheProwler>> SUMMONED_THE_PROWLER = ENTITIES.register(
      "summoned_the_prowler",
      () -> Builder.<SummonedTheProwler>of(SummonedTheProwler::new, MobCategory.MONSTER)
            .sized(2.5F, 2.75F)
            .fireImmune()
            .clientTrackingRange(8)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_the_prowler").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedTheWatcher>> SUMMONED_THE_WATCHER = ENTITIES.register(
      "summoned_the_watcher",
      () -> Builder.<SummonedTheWatcher>of(SummonedTheWatcher::new, MobCategory.MONSTER)
            .sized(0.85F, 0.85F)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_the_watcher").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedGumWorm>> SUMMONED_GUM_WORM = ENTITIES.register(
      "summoned_gum_worm",
      () -> Builder.<SummonedGumWorm>of(SummonedGumWorm::new, MobCategory.CREATURE)
            .sized(3.5F, 2.7F)
            .setTrackingRange(14)
            .setShouldReceiveVelocityUpdates(true)
            .setUpdateInterval(1)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_gum_worm").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedForsaken>> SUMMONED_FORSAKEN = ENTITIES.register(
      "summoned_forsaken",
      () -> Builder.<SummonedForsaken>of(SummonedForsaken::new, MobCategory.CREATURE)
            .sized(3.0F, 4.0F)
            .setTrackingRange(12)
            .setShouldReceiveVelocityUpdates(true)
            .setUpdateInterval(1)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_forsaken").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedVallumraptor>> SUMMONED_VALLUMRAPTOR = ENTITIES.register(
      "summoned_vallumraptor",
      () -> Builder.<SummonedVallumraptor>of(SummonedVallumraptor::new, MobCategory.CREATURE)
            .sized(0.8F, 1.5F)
            .setTrackingRange(8)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_vallumraptor").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedTremorsaurus>> SUMMONED_TREMORSAURUS = ENTITIES.register(
      "summoned_tremorsaurus",
      () -> Builder.<SummonedTremorsaurus>of(SummonedTremorsaurus::new, MobCategory.CREATURE)
            .sized(2.5F, 3.85F)
            .setTrackingRange(8)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_tremorsaurus").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedAtlatitan>> SUMMONED_ATLATITAN = ENTITIES.register(
      "summoned_atlatitan",
      () -> Builder.<SummonedAtlatitan>of(SummonedAtlatitan::new, MobCategory.CREATURE)
            .sized(5.0F, 8.0F)
            .setTrackingRange(11)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_atlatitan").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedVesper>> SUMMONED_VESPER = ENTITIES.register(
      "summoned_vesper",
      () -> Builder.<SummonedVesper>of(SummonedVesper::new, MobCategory.CREATURE)
            .sized(1.2F, 1.65F)
            .setTrackingRange(12)
            .setShouldReceiveVelocityUpdates(true)
            .setUpdateInterval(1)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_vesper").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedIgnitedRevenant>> SUMMONED_IGNITED_REVENANT = ENTITIES.register(
      "summoned_ignited_revenant",
      () -> Builder.<SummonedIgnitedRevenant>of(SummonedIgnitedRevenant::new, MobCategory.MONSTER)
            .sized(1.6F, 2.8F)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_ignited_revenant").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedIgnitedBerserker>> SUMMONED_IGNITED_BERSERKER = ENTITIES.register(
      "summoned_ignited_berserker",
      () -> Builder.<SummonedIgnitedBerserker>of(SummonedIgnitedBerserker::new, MobCategory.MONSTER)
            .sized(1.0F, 2.4F)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_ignited_berserker").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedEnderGolem>> SUMMONED_ENDER_GOLEM = ENTITIES.register(
      "summoned_ender_golem",
      () -> Builder.<SummonedEnderGolem>of(SummonedEnderGolem::new, MobCategory.MONSTER)
            .sized(2.5F, 3.5F)
            .fireImmune()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_ender_golem").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedDraugr>> SUMMONED_DRAUGR = ENTITIES.register(
      "summoned_draugr",
      () -> Builder.<SummonedDraugr>of(SummonedDraugr::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(10)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_draugr").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedRoyalDraugr>> SUMMONED_ROYAL_DRAUGR = ENTITIES.register(
      "summoned_royal_draugr",
      () -> Builder.<SummonedRoyalDraugr>of(SummonedRoyalDraugr::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(10)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_royal_draugr").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedEliteDraugr>> SUMMONED_ELITE_DRAUGR = ENTITIES.register(
      "summoned_elite_draugr",
      () -> Builder.<SummonedEliteDraugr>of(SummonedEliteDraugr::new, MobCategory.MONSTER)
            .sized(0.8F, 2.6F)
            .clientTrackingRange(10)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_elite_draugr").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedAptrgangr>> SUMMONED_APTRGANGR = ENTITIES.register(
      "summoned_aptrgangr",
      () -> Builder.<SummonedAptrgangr>of(SummonedAptrgangr::new, MobCategory.MONSTER)
            .sized(2.4F, 4.0F)
            .clientTrackingRange(8)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_aptrgangr").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EnragedDeadKingBoss>> ENRAGED_DEAD_KING = ENTITIES.register(
      "enraged_dead_king",
      () -> Builder.<EnragedDeadKingBoss>of(EnragedDeadKingBoss::new, MobCategory.MONSTER)
            .sized(0.9F, 3.5F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "enraged_dead_king").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SummonedVoidTome>> SUMMONED_VOID_TOME = ENTITIES.register(
      "summoned_void_tome",
      () -> Builder.<SummonedVoidTome>of(SummonedVoidTome::new, MobCategory.CREATURE)
            .sized(0.8F, 0.8F)
            .clientTrackingRange(64)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "summoned_void_tome").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<StackEntity>> STACK = ENTITIES.register(
      "stack_entity",
      () -> Builder.<StackEntity>of(StackEntity::new, MobCategory.MISC)
            .noSummon()
            .sized(1.0F, 1.0F)
            .clientTrackingRange(64)
            .fireImmune()
            .updateInterval(1)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "stack_entity").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GalenaMarkEntity>> GALENA_MARK = ENTITIES.register(
      "galena_mark_entity",
      () -> Builder.<GalenaMarkEntity>of(GalenaMarkEntity::new, MobCategory.MISC)
            .noSummon()
            .sized(1.0F, 1.0F)
            .clientTrackingRange(64)
            .fireImmune()
            .updateInterval(1)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "galena_mark_entity").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ElementalWoundEffectEntity>> ELEMENTAL_WOUND_EFFECT = ENTITIES.register(
      "elemental_wound_effect",
      () -> Builder.<ElementalWoundEffectEntity>of(ElementalWoundEffectEntity::new, MobCategory.MISC)
            .noSummon()
            .sized(0.2F, 0.2F)
            .fireImmune()
            .updateInterval(1)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "elemental_wound_effect").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ElementalBurnEffectEntity>> ELEMENTAL_BURN_EFFECT = ENTITIES.register(
      "elemental_burn_effect",
      () -> Builder.<ElementalBurnEffectEntity>of(ElementalBurnEffectEntity::new, MobCategory.MISC)
            .noSummon()
            .sized(0.2F, 0.2F)
            .fireImmune()
            .updateInterval(1)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "elemental_burn_effect").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SoulApexEntity>> SOUL_APEX = ENTITIES.register(
      "soul_apex_entity",
      () -> Builder.<SoulApexEntity>of(SoulApexEntity::new, MobCategory.MISC)
            .noSummon()
            .sized(1.5F, 1.5F)
            .clientTrackingRange(64)
            .fireImmune()
            .updateInterval(1)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "soul_apex_entity").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<TOScreenShakeEntity>> SCREEN_SHAKE = ENTITIES.register(
      "screen_shake",
      () -> Builder.<TOScreenShakeEntity>of(TOScreenShakeEntity::new, MobCategory.MISC)
            .noSummon()
            .sized(0.0F, 0.0F)
            .setUpdateInterval(Integer.MAX_VALUE)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "screen_shake").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<TOFollowingScreenShakeEntity>> FOLLOWING_SCREEN_SHAKE = ENTITIES.register(
      "following_screen_shake",
      () -> Builder.<TOFollowingScreenShakeEntity>of(TOFollowingScreenShakeEntity::new, MobCategory.MISC)
            .noSummon()
            .sized(0.0F, 0.0F)
            .setUpdateInterval(Integer.MAX_VALUE)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "following_screen_shake").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<TOScreenFlashEntity>> SCREEN_FLASH = ENTITIES.register(
      "screen_flash",
      () -> Builder.<TOScreenFlashEntity>of(TOScreenFlashEntity::new, MobCategory.MISC)
            .noSummon()
            .sized(0.0F, 0.0F)
            .setUpdateInterval(Integer.MAX_VALUE)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "screen_flash").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<TOFlyingBlockVisualEntity>> FLYING_BLOCK = ENTITIES.register(
      "flying_block",
      () -> Builder.<TOFlyingBlockVisualEntity>of(TOFlyingBlockVisualEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "flying_block").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<AttackIndicatorRadiusEntity>> ATTACK_INDICATOR_RADIUS = ENTITIES.register(
      "attack_indicator_radius",
      () -> Builder.<AttackIndicatorRadiusEntity>of(AttackIndicatorRadiusEntity::new, MobCategory.MISC)
            .sized(0.1F, 0.1F)
            .clientTrackingRange(64)
            .noSummon()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "attack_indicator_radius").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<AttackIndicatorPathEntity>> ATTACK_INDICATOR_PATH = ENTITIES.register(
      "attack_indicator_path",
      () -> Builder.<AttackIndicatorPathEntity>of(AttackIndicatorPathEntity::new, MobCategory.MISC)
            .sized(0.1F, 0.1F)
            .clientTrackingRange(64)
            .noSummon()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "attack_indicator_path").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<AttackIndicatorLaserEntity>> ATTACK_INDICATOR_LASER = ENTITIES.register(
      "attack_indicator_laser",
      () -> Builder.<AttackIndicatorLaserEntity>of(AttackIndicatorLaserEntity::new, MobCategory.MISC)
            .sized(0.1F, 0.1F)
            .clientTrackingRange(64)
            .noSummon()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "attack_indicator_laser").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SwordCutEntity>> SWORD_CUT = ENTITIES.register(
      "sword_cut",
      () -> Builder.<SwordCutEntity>of(SwordCutEntity::new, MobCategory.MISC)
            .sized(0.1F, 0.1F)
            .clientTrackingRange(32)
            .updateInterval(40)
            .fireImmune()
            .noSummon()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "sword_cut").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EndPortalVisualEntity>> END_PORTAL_VISUAL = ENTITIES.register(
      "end_portal_visual",
      () -> Builder.<EndPortalVisualEntity>of(EndPortalVisualEntity::new, MobCategory.MISC)
            .sized(0.1F, 0.1F)
            .clientTrackingRange(64)
            .noSummon()
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "end_portal_visual").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<TOWallBlastEntity>> WALL_BLAST = ENTITIES.register(
      "wall_blast",
      () -> Builder.<TOWallBlastEntity>of(TOWallBlastEntity::new, MobCategory.MISC)
            .sized(0.1F, 0.1F)
            .setUpdateInterval(Integer.MAX_VALUE)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "wall_blast").toString())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LabComputerEntity>> LAB_COMPUTER = ENTITIES.register(
      "lab_computer",
      () -> Builder.<LabComputerEntity>of(LabComputerEntity::new, MobCategory.MISC)
            .sized(3.0F, 2.0F)
            .clientTrackingRange(10)
            .build(ResourceLocation.fromNamespaceAndPath("traveloptics", "lab_computer").toString())
   );

   public static void register(IEventBus eventBus) {
      ENTITIES.register(eventBus);
   }

   private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String registryname, Builder<T> entityTypeBuilder) {
      return ENTITIES.register(registryname, () -> entityTypeBuilder.build(registryname));
   }
}
