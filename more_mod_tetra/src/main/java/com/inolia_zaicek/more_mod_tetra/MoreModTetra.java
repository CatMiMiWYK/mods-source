package com.inolia_zaicek.more_mod_tetra;
import net.neoforged.neoforge.common.NeoForge;

import com.google.common.collect.ImmutableList;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMTEffectClent;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.WhiteAttack;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.ArmorCompleteForm;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.ArmorCriticalStrike;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.ArmorHealAndRevival;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.ArmorLastAndFinalStand;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.ArmorSturdyAndTenacity;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.EtheriumProtection;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.FlawlessEffect;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Orders;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.UndeadAndArthropodsProtection;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Concept.CriAndClone;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Concept.DeathAndTick;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Concept.DropEvent;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Concept.HurtAndDamage;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Thorns.ArmorThorns;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Thorns.DragonBreathThorns;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Thorns.FireThorns;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Thorns.FreezeThorns;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Thorns.LightningThorns;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Thorns.MagicThorns;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Thorns.WitherThorns;
import com.inolia_zaicek.more_mod_tetra.Effect.Duel;
import com.inolia_zaicek.more_mod_tetra.Effect.FantasyDevour;
import com.inolia_zaicek.more_mod_tetra.Effect.MMTClientGuiRegistry;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Assassinate;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.BanHeal;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.BanHealEvent;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Beheading;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.BlessingsOfWater;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.BokushuuSDesire;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Capturing;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.ConstantFlux;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.DeepDarkFantasy;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.DefeatDemons;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.DevouringStone;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.DiamondGuard;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Eclipse;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.EclipseStarBurstStream;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.EmeraldPillage;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.EmergencyRescue;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Enderference;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.EnderferenceEvent;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.EndermanKiller;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.EntityResonance;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Extinction;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.ExtraAquaticProducts;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.FieryPalpitation;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.FlameKiller;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.FlamelessKiller;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.FoodAcquisition;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Fragile;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Glowing;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Growing;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.HealthPower;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.HeavyChop;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.HeavyHit;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.HideBlade;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Ignite;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.InvulnerabilityBlade;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.InvulnerableTimeDown;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.LetThePeopleRejoice;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Levitation;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.MagicOscillation;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.MeleeAttackCombo;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.MinerLantern;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Necrotic;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.PhantomKiller;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.PiglinKiller;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Poison;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Powerless;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.PowerlessEvent;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Puncture;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.ReverseMirror;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.ReverseMirrorHurt;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.ReverselSmite;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.RideSkill;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.RipeningHalo;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.ShootingSun;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Slowness;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.SmallShulker;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.StandTall;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.StarBurstStream;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.ToolBlocking;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.TwinSlash;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.UnderwaterOperations;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.UniversePower;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Vampiric;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Wither;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.WorkWorkWork;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.CuriosArmorPenetration;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.CuriosCriticalStrike;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.CuriosFeatherFalling;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.CuriosFly;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.CuriosJank;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.CuriosJump;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.CuriosKamui;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.CuriosMagmaWalker;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.CuriosMaterialsEffectInvalidation;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.CuriosProtect;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.CuriosTotemEvent;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.CuriosWaterWalker;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.HideBladeCurious;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.ReverseMirrorHurtCurious;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.SmallShulkerHurtCurious;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffClear.CuriosBlindnessClear;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffClear.CuriosDarknessClear;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffClear.CuriosFireClear;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffClear.CuriosHungerClear;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffClear.CuriosLevitationClear;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffClear.CuriosMiningFatigueClear;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffClear.CuriosPoisonClear;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffClear.CuriosSlownessClear;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffClear.CuriosWeaknessClear;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffClear.CuriosWitherClear;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffGive.CuriosFireResistance;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffGive.CuriosHaste;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffGive.CuriosHealthBoost;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffGive.CuriosHeroOfTheVillage;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffGive.CuriosJumpBoost;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffGive.CuriosLuck;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffGive.CuriosNightVision;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffGive.CuriosRegeneration;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffGive.CuriosResistance;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffGive.CuriosSaturation;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffGive.CuriosSpeed;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffGive.CuriosStrength;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffGive.CuriosWaterBreathing;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.DamageUp.CuriosAllDamageUp;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.DamageUp.CuriosMagicDamageUp;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.DamageUp.CuriosMeleeDamageUp;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.DamageUp.CuriosProjectileDamageUp;
import com.inolia_zaicek.more_mod_tetra.Effect.Azure.WardenKiller;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.DamageUp.Iron.TOCuriosMagicDamageUp;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.DamageUp.Iron.IronCuriosMagicDamageUp;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.DragonBreathCombo;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.DragonBreathEdge;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.DragonBreathProficiency;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.FireCombo;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.FireEdge;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.FireProficiency;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.FreezeCombo;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.FreezeEdge;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.FreezeProficiency;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.LightningCombo;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.LightningEdge;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.LightningProficiency;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.MagicCombo;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.MagicEdge;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.MagicProficiency;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.WitherCombo;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.WitherEdge;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge.WitherProficiency;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.IndustrialProtection.IndustrialProtection;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.NitenIchiryu.NitenIchiryuKatana;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.NitenIchiryu.NitenIchiryuWakizashi;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Shield.ShieldSkillAutomaticDefense;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Shield.ShieldSkillAutomaticProtection;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Shield.ShieldSkillCooldownDown;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Slash.AwakeningSlash;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Slash.ExceedSlash;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Slash.FinalSlash;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Slash.OriginSlash;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Slash.OverSlash;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Slash.RisingSlash;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Slash.TrueSlash;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Slash.UltimateSlash;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan.EverythingIsInEverything;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan.FirstLightHealsTheWorld;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan.JackpotForTheTaking;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan.OdeToCyrene;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan.OdeToPassage;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan.OdeToTrailblaze;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan.PyricCorpus;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan.SanctuaryOfMooncocoon;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan.SirenicSerenade;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan.TheCenturyGate;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan.ThoughWorldsApart;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan.ToEvernightsStars;
import com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan.TorchTheLawsOfOld;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.IronSpellCastingEvent;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.IronSpellTetraActualImpl;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.MMTFreezeTetraEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.MMTManaSiphonTetraEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Finish.BloodStaffSocket;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Finish.EldritchStaffSocket;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Finish.EnderStaffSocket;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Finish.EvocationStaffSocket;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Finish.FireStaffSocket;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Finish.HolyStaffSocket;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Finish.IceStaffSocket;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Finish.LightningStaffSocket;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Finish.NatureStaffSocket;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Metal.ArcaneArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Metal.BloodArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Metal.CooldownArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Metal.EldritchArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Metal.EnderArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Metal.EvocationArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Metal.FireArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Metal.HolyArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Metal.IceArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Metal.LightningArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Metal.NatureArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Metal.ProtectionArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Fabric.BloodArcaneGuardEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Fabric.EldritchArcaneGuardEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Fabric.EnderArcaneGuardEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Fabric.EvocationArcaneGuardEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Fabric.FireArcaneGuardEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Fabric.HolyArcaneGuardEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Fabric.IceArcaneGuardEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Fabric.LightningArcaneGuardEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Fabric.NatureArcaneGuardEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.FE.FantasyArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.FE.FantasyArcaneGuardEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.FE.FantasyShadow;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.FE.FantasyTrace;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.AF.AFIronSpellTetraActualImpl;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.AF.SoundArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.AF.SoundArcaneGuardEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.AF.SoundStaffSocket;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.TO.AquaArcaneEdgeEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.TO.AquaArcaneGuardEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.TO.AquaStaffSocket;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.TO.TOIronSpellTetraActualImpl;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.Cataclysm.CursiumSuit;
import com.inolia_zaicek.more_mod_tetra.ArmorEffect.Cataclysm.IgnitiumSuit;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.AbyssalCurse;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.BlazingBrand;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.BlessingOfAmethyst;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.BoneFracture;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.CataclysmStun;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.GhostForm;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Monstrous;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.TearsOfThunder;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Core.AbyssalFinish;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Core.Analysis;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Core.BlazingAbsorb;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Core.IAmStorm;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Core.LavaDriver;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Core.OverPostmortal;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Storm.UnceasingStorm;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Witherite.WitheriteA;
import com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Witherite.WitheriteB;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.FireDragonSteel.FireDragonBloodCoating;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.FireDragonSteel.FireDragonPower;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.FireDragonSteel.FireDragonsteelMaterial;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.GhostSword;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.IceDragonSteel.IceDragonBloodCoating;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.IceDragonSteel.IceDragonPower;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.IceDragonSteel.IceDragonsteelMaterial;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.LightningDragonSteel.LightningDragonBloodCoating;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.LightningDragonSteel.LightningDragonPower;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.LightningDragonSteel.LightningDragonsteelMaterial;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.UndeadHydra;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.UnlimitedPhantasmalBladeWorks;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.WaterPower;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.WeaknessRealm;
import com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.WitherRealm;
import com.inolia_zaicek.more_mod_tetra.Event.BokushuuIngotEvent;
import com.inolia_zaicek.more_mod_tetra.Event.EntityJoinEvent;
import com.inolia_zaicek.more_mod_tetra.Event.MMTFluidCollisionEvent;
import com.inolia_zaicek.more_mod_tetra.Event.SacrificeStoneEvent;

import com.inolia_zaicek.more_mod_tetra.Network.MMTNetworkHandler;

import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Register.MoreModTetraItemRegister;
import com.inolia_zaicek.more_mod_tetra.Register.MoreModTetraTab;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCompat;
import com.inolia_zaicek.more_mod_tetra.config.MMTConfig;
import com.mojang.logging.LogUtils;
import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slf4j.Logger;
import se.mickelus.tetra.blocks.scroll.ScrollData;

@Mod("more_mod_tetra")
public class MoreModTetra {
   public static final String MODID = "more_mod_tetra";
   public static final Logger LOGGER = LogUtils.getLogger();
   private static final Supplier<Item> tetraScroll = () -> BuiltInRegistries.ITEM.get(ResourceLocation.parse("tetra:scroll_rolled"));

   public MoreModTetra(IEventBus modEventBus, ModContainer modContainer) {
      this.init(modEventBus);
      modContainer.registerConfig(Type.COMMON, MMTConfig.SPEC);
   }

   public void init(IEventBus bus) {
      bus.register(this);
      bus.addListener(this::buildCreativeTab);
      MoreModTetraTab.register(bus);
      MoreModTetraItemRegister.register(bus);
      MMTEffectsRegister.INOEFFECT.register(bus);
      bus.addListener(this::clientSetup);
      NeoForge.EVENT_BUS.register(WhiteAttack.class);
      NeoForge.EVENT_BUS.register(EntityJoinEvent.class);
      NeoForge.EVENT_BUS.register(CriAndClone.class);
      NeoForge.EVENT_BUS.register(DeathAndTick.class);
      NeoForge.EVENT_BUS.register(DropEvent.class);
      NeoForge.EVENT_BUS.register(HurtAndDamage.class);
      NeoForge.EVENT_BUS.register(Orders.class);
      if (ModList.get().isLoaded("cataclysm")) {
         NeoForge.EVENT_BUS.register(AbyssalCurse.class);
         NeoForge.EVENT_BUS.register(BlazingBrand.class);
         NeoForge.EVENT_BUS.register(BoneFracture.class);
         NeoForge.EVENT_BUS.register(CataclysmStun.class);
         NeoForge.EVENT_BUS.register(GhostForm.class);
         NeoForge.EVENT_BUS.register(WitheriteB.class);
         NeoForge.EVENT_BUS.register(AbyssalFinish.class);
         NeoForge.EVENT_BUS.register(Analysis.class);
         NeoForge.EVENT_BUS.register(BlazingAbsorb.class);
         NeoForge.EVENT_BUS.register(LavaDriver.class);
         NeoForge.EVENT_BUS.register(OverPostmortal.class);
         NeoForge.EVENT_BUS.register(TearsOfThunder.class);
         NeoForge.EVENT_BUS.register(IAmStorm.class);
         NeoForge.EVENT_BUS.register(UnceasingStorm.class);
         NeoForge.EVENT_BUS.register(IgnitiumSuit.class);
         NeoForge.EVENT_BUS.register(CursiumSuit.class);
      }

      if (ModList.get().isLoaded("irons_spellbooks")) {
         NeoForge.EVENT_BUS.register(IronSpellCastingEvent.class);
         NeoForge.EVENT_BUS.register(IronCuriosMagicDamageUp.class);
         NeoForge.EVENT_BUS.register(MMTFreezeTetraEffect.class);
         NeoForge.EVENT_BUS.register(MMTManaSiphonTetraEffect.class);
         NeoForge.EVENT_BUS.register(FireArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(IceArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(LightningArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(EvocationArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(HolyArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(BloodArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(EnderArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(NatureArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(EldritchArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(ProtectionArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(CooldownArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(ArcaneArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(FireArcaneGuardEffect.class);
         NeoForge.EVENT_BUS.register(IceArcaneGuardEffect.class);
         NeoForge.EVENT_BUS.register(LightningArcaneGuardEffect.class);
         NeoForge.EVENT_BUS.register(EvocationArcaneGuardEffect.class);
         NeoForge.EVENT_BUS.register(HolyArcaneGuardEffect.class);
         NeoForge.EVENT_BUS.register(BloodArcaneGuardEffect.class);
         NeoForge.EVENT_BUS.register(EnderArcaneGuardEffect.class);
         NeoForge.EVENT_BUS.register(NatureArcaneGuardEffect.class);
         NeoForge.EVENT_BUS.register(EldritchArcaneGuardEffect.class);
         NeoForge.EVENT_BUS.register(FireStaffSocket.class);
         NeoForge.EVENT_BUS.register(IceStaffSocket.class);
         NeoForge.EVENT_BUS.register(LightningStaffSocket.class);
         NeoForge.EVENT_BUS.register(EvocationStaffSocket.class);
         NeoForge.EVENT_BUS.register(HolyStaffSocket.class);
         NeoForge.EVENT_BUS.register(BloodStaffSocket.class);
         NeoForge.EVENT_BUS.register(EnderStaffSocket.class);
         NeoForge.EVENT_BUS.register(NatureStaffSocket.class);
         NeoForge.EVENT_BUS.register(EldritchStaffSocket.class);
      }

      if (ModList.get().isLoaded("traveloptics")) {
         NeoForge.EVENT_BUS.register(AquaArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(AquaArcaneGuardEffect.class);
         NeoForge.EVENT_BUS.register(AquaStaffSocket.class);
         NeoForge.EVENT_BUS.register(TOCuriosMagicDamageUp.class);
      }

      if (ModList.get().isLoaded("familiarslib")) {
         NeoForge.EVENT_BUS.register(SoundArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(SoundArcaneGuardEffect.class);
         NeoForge.EVENT_BUS.register(SoundStaffSocket.class);
      }

      if (ModList.get().isLoaded("malum")) {
      }

      if (ModList.get().isLoaded("eidolon")) {
      }

      if (ModList.get().isLoaded("biomancy")) {
      }

      if (ModList.get().isLoaded("iceandfire")) {
         NeoForge.EVENT_BUS.register(FireDragonsteelMaterial.class);
         NeoForge.EVENT_BUS.register(IceDragonsteelMaterial.class);
         NeoForge.EVENT_BUS.register(LightningDragonsteelMaterial.class);
         NeoForge.EVENT_BUS.register(FireDragonBloodCoating.class);
         NeoForge.EVENT_BUS.register(IceDragonBloodCoating.class);
         NeoForge.EVENT_BUS.register(LightningDragonBloodCoating.class);
         NeoForge.EVENT_BUS.register(FireDragonPower.class);
         NeoForge.EVENT_BUS.register(IceDragonPower.class);
         NeoForge.EVENT_BUS.register(LightningDragonPower.class);
         if (!ModList.get().isLoaded("uranus") && !ModList.get().isLoaded("jupiter")) {
            NeoForge.EVENT_BUS.register(GhostSword.class);
         }
      }

      NeoForge.EVENT_BUS.register(UndeadHydra.class);

      if (ModList.get().isLoaded("torchesbecomesunlight")) {
      }

      if (ModList.get().isLoaded("enigmaticlegacy")) {
      }

      if (ModList.get().isLoaded("extrabotany")) {
      }

      if (ModList.get().isLoaded("botania")) {
      }

      if (MMTCompat.isAlexscaves()) {
      }

      if (ModList.get().isLoaded("l2complements")) {
      }

      if (ModList.get().isLoaded("aquamirae")) {
      }

      if (ModList.get().isLoaded("caerula_arbor")) {
      }

      if (ModList.get().isLoaded("tacz")) {
      }

      if (ModList.get().isLoaded("fantasy_ending")) {
         NeoForge.EVENT_BUS.register(FantasyArcaneEdgeEffect.class);
         NeoForge.EVENT_BUS.register(FantasyArcaneGuardEffect.class);
         NeoForge.EVENT_BUS.register(FantasyShadow.class);
         NeoForge.EVENT_BUS.register(FantasyTrace.class);
      }

      if (ModList.get().isLoaded("more_tetra_tools")) {
      }

      if (ModList.get().isLoaded("goety")) {
      }

      NeoForge.EVENT_BUS.register(Assassinate.class);
      NeoForge.EVENT_BUS.register(ConstantFlux.class);
      NeoForge.EVENT_BUS.register(DefeatDemons.class);
      NeoForge.EVENT_BUS.register(OverSlash.class);
      NeoForge.EVENT_BUS.register(UltimateSlash.class);
      NeoForge.EVENT_BUS.register(FinalSlash.class);
      NeoForge.EVENT_BUS.register(RisingSlash.class);
      NeoForge.EVENT_BUS.register(ExceedSlash.class);
      NeoForge.EVENT_BUS.register(BanHeal.class);
      NeoForge.EVENT_BUS.register(BanHealEvent.class);
      NeoForge.EVENT_BUS.register(Powerless.class);
      NeoForge.EVENT_BUS.register(PowerlessEvent.class);
      NeoForge.EVENT_BUS.register(Poison.class);
      NeoForge.EVENT_BUS.register(NitenIchiryuKatana.class);
      NeoForge.EVENT_BUS.register(NitenIchiryuWakizashi.class);
      NeoForge.EVENT_BUS.register(ReverseMirrorHurt.class);
      NeoForge.EVENT_BUS.register(HideBladeCurious.class);
      NeoForge.EVENT_BUS.register(HideBlade.class);
      NeoForge.EVENT_BUS.register(SmallShulker.class);
      NeoForge.EVENT_BUS.register(SmallShulkerHurtCurious.class);
      NeoForge.EVENT_BUS.register(IndustrialProtection.class);
      NeoForge.EVENT_BUS.register(FoodAcquisition.class);
      NeoForge.EVENT_BUS.register(InvulnerabilityBlade.class);
      NeoForge.EVENT_BUS.register(DevouringStone.class);
      NeoForge.EVENT_BUS.register(Growing.class);
      NeoForge.EVENT_BUS.register(RipeningHalo.class);
      NeoForge.EVENT_BUS.register(BlessingsOfWater.class);
      NeoForge.EVENT_BUS.register(DeepDarkFantasy.class);
      NeoForge.EVENT_BUS.register(Fragile.class);
      NeoForge.EVENT_BUS.register(ReverselSmite.class);
      NeoForge.EVENT_BUS.register(Necrotic.class);
      NeoForge.EVENT_BUS.register(LetThePeopleRejoice.class);
      NeoForge.EVENT_BUS.register(MagicProficiency.class);
      NeoForge.EVENT_BUS.register(LightningProficiency.class);
      NeoForge.EVENT_BUS.register(FireProficiency.class);
      NeoForge.EVENT_BUS.register(FreezeProficiency.class);
      NeoForge.EVENT_BUS.register(ShieldSkillAutomaticDefense.class);
      NeoForge.EVENT_BUS.register(ShieldSkillAutomaticProtection.class);
      NeoForge.EVENT_BUS.register(ShieldSkillCooldownDown.class);
      NeoForge.EVENT_BUS.register(Puncture.class);
      NeoForge.EVENT_BUS.register(HeavyChop.class);
      NeoForge.EVENT_BUS.register(StarBurstStream.class);
      NeoForge.EVENT_BUS.register(Eclipse.class);
      NeoForge.EVENT_BUS.register(EclipseStarBurstStream.class);
      NeoForge.EVENT_BUS.register(HeavyHit.class);
      NeoForge.EVENT_BUS.register(OriginSlash.class);
      NeoForge.EVENT_BUS.register(ToolBlocking.class);
      NeoForge.EVENT_BUS.register(TwinSlash.class);
      NeoForge.EVENT_BUS.register(Beheading.class);
      NeoForge.EVENT_BUS.register(Glowing.class);
      NeoForge.EVENT_BUS.register(ShootingSun.class);
      NeoForge.EVENT_BUS.register(TheCenturyGate.class);
      NeoForge.EVENT_BUS.register(SirenicSerenade.class);
      NeoForge.EVENT_BUS.register(FirstLightHealsTheWorld.class);
      NeoForge.EVENT_BUS.register(JackpotForTheTaking.class);
      NeoForge.EVENT_BUS.register(EverythingIsInEverything.class);
      NeoForge.EVENT_BUS.register(TorchTheLawsOfOld.class);
      NeoForge.EVENT_BUS.register(SanctuaryOfMooncocoon.class);
      NeoForge.EVENT_BUS.register(ToEvernightsStars.class);
      NeoForge.EVENT_BUS.register(ThoughWorldsApart.class);
      NeoForge.EVENT_BUS.register(PyricCorpus.class);
      NeoForge.EVENT_BUS.register(FantasyDevour.class);
      NeoForge.EVENT_BUS.register(Levitation.class);
      NeoForge.EVENT_BUS.register(Slowness.class);
      NeoForge.EVENT_BUS.register(Ignite.class);
      NeoForge.EVENT_BUS.register(FlameKiller.class);
      NeoForge.EVENT_BUS.register(FlamelessKiller.class);
      NeoForge.EVENT_BUS.register(FireCombo.class);
      NeoForge.EVENT_BUS.register(WitherProficiency.class);
      NeoForge.EVENT_BUS.register(DragonBreathEdge.class);
      NeoForge.EVENT_BUS.register(DragonBreathProficiency.class);
      NeoForge.EVENT_BUS.register(Enderference.class);
      NeoForge.EVENT_BUS.register(Duel.class);
      NeoForge.EVENT_BUS.register(Wither.class);
      NeoForge.EVENT_BUS.register(EnderferenceEvent.class);
      NeoForge.EVENT_BUS.register(PiglinKiller.class);
      NeoForge.EVENT_BUS.register(PhantomKiller.class);
      NeoForge.EVENT_BUS.register(EndermanKiller.class);
      NeoForge.EVENT_BUS.register(EmeraldPillage.class);
      NeoForge.EVENT_BUS.register(ExtraAquaticProducts.class);
      NeoForge.EVENT_BUS.register(HealthPower.class);
      NeoForge.EVENT_BUS.register(Vampiric.class);
      NeoForge.EVENT_BUS.register(Capturing.class);
      NeoForge.EVENT_BUS.register(MagicOscillation.class);
      NeoForge.EVENT_BUS.register(AwakeningSlash.class);
      NeoForge.EVENT_BUS.register(TrueSlash.class);
      NeoForge.EVENT_BUS.register(CuriosArmorPenetration.class);
      NeoForge.EVENT_BUS.register(CuriosKamui.class);
      NeoForge.EVENT_BUS.register(CuriosCriticalStrike.class);
      NeoForge.EVENT_BUS.register(CuriosProtect.class);
      NeoForge.EVENT_BUS.register(CuriosAllDamageUp.class);
      NeoForge.EVENT_BUS.register(CuriosMagicDamageUp.class);
      NeoForge.EVENT_BUS.register(WardenKiller.class);
      NeoForge.EVENT_BUS.register(CuriosMeleeDamageUp.class);
      NeoForge.EVENT_BUS.register(CuriosProjectileDamageUp.class);
      NeoForge.EVENT_BUS.register(CuriosMagmaWalker.class);
      NeoForge.EVENT_BUS.register(CuriosWaterWalker.class);
      NeoForge.EVENT_BUS.register(CuriosTotemEvent.class);
      NeoForge.EVENT_BUS.register(SacrificeStoneEvent.class);
      NeoForge.EVENT_BUS.register(BokushuuSDesire.class);
      NeoForge.EVENT_BUS.register(StandTall.class);
      NeoForge.EVENT_BUS.register(BokushuuIngotEvent.class);
      NeoForge.EVENT_BUS.register(OdeToPassage.class);
      NeoForge.EVENT_BUS.register(OdeToCyrene.class);
      NeoForge.EVENT_BUS.register(OdeToTrailblaze.class);
      NeoForge.EVENT_BUS.register(FieryPalpitation.class);
      NeoForge.EVENT_BUS.register(InvulnerableTimeDown.class);
      if (ModList.get().isLoaded("ars_nouveau")) {
      }

      NeoForge.EVENT_BUS.register(ArmorCriticalStrike.class);
      NeoForge.EVENT_BUS.register(ArmorSturdyAndTenacity.class);
      NeoForge.EVENT_BUS.register(ArmorHealAndRevival.class);
      NeoForge.EVENT_BUS.register(ArmorLastAndFinalStand.class);
      NeoForge.EVENT_BUS.register(ArmorCompleteForm.class);
      NeoForge.EVENT_BUS.register(FlawlessEffect.class);
      NeoForge.EVENT_BUS.register(ArmorThorns.class);
      NeoForge.EVENT_BUS.register(DragonBreathThorns.class);
      NeoForge.EVENT_BUS.register(FireThorns.class);
      NeoForge.EVENT_BUS.register(FreezeThorns.class);
      NeoForge.EVENT_BUS.register(LightningThorns.class);
      NeoForge.EVENT_BUS.register(MagicThorns.class);
      NeoForge.EVENT_BUS.register(WitherThorns.class);
      NeoForge.EVENT_BUS.register(MeleeAttackCombo.class);
      NeoForge.EVENT_BUS.register(UniversePower.class);
      NeoForge.EVENT_BUS.register(RideSkill.class);
   }

   @SubscribeEvent
   public void commonSetup(FMLCommonSetupEvent event) {
   }

   private void clientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(() -> {
         UniversePower.init();
         DiamondGuard.init();
         FieryPalpitation.init();
         OdeToPassage.init();
         OdeToCyrene.init();
         OdeToTrailblaze.init();
         StandTall.init();
         BokushuuSDesire.init();
         CuriosWaterBreathing.init();
         CuriosStrength.init();
         CuriosSpeed.init();
         CuriosSaturation.init();
         CuriosResistance.init();
         CuriosRegeneration.init();
         CuriosNightVision.init();
         CuriosLuck.init();
         CuriosJumpBoost.init();
         CuriosHeroOfTheVillage.init();
         CuriosHealthBoost.init();
         CuriosHaste.init();
         CuriosFireResistance.init();
         if (ModList.get().isLoaded("goety")) {
         }

         if (ModList.get().isLoaded("fantasy_ending")) {
            FantasyArcaneEdgeEffect.init();
            FantasyArcaneGuardEffect.init();
            FantasyTrace.init();
            FantasyShadow.init();
         }

         CuriosTotemEvent.init();
         CuriosFly.init();
         CuriosWaterWalker.init();
         CuriosMagmaWalker.init();
         CuriosProjectileDamageUp.init();
         CuriosMeleeDamageUp.init();
         CuriosMagicDamageUp.init();
         CuriosAllDamageUp.init();
         CuriosJump.init();
         CuriosProtect.init();
         CuriosFeatherFalling.init();
         CuriosJank.init();
         CuriosCriticalStrike.init();
         MMTEffectClent.init();
         CuriosFireClear.init();
         CuriosBlindnessClear.init();
         CuriosDarknessClear.init();
         CuriosHungerClear.init();
         CuriosLevitationClear.init();
         CuriosMiningFatigueClear.init();
         CuriosPoisonClear.init();
         CuriosSlownessClear.init();
         CuriosWeaknessClear.init();
         CuriosWitherClear.init();
         MMTClientGuiRegistry.registerAllBars();
         CuriosMaterialsEffectInvalidation.init();
         CuriosKamui.init();
         CuriosArmorPenetration.init();
         TrueSlash.init();
         AwakeningSlash.init();
         MagicOscillation.init();
         Capturing.init();
         Vampiric.init();
         HealthPower.init();
         ExtraAquaticProducts.init();
         MeleeAttackCombo.init();
         EmeraldPillage.init();
         EmeraldPillage.init();
         PhantomKiller.init();
         EndermanKiller.init();
         PiglinKiller.init();
         Enderference.init();
         DragonBreathCombo.init();
         DragonBreathEdge.init();
         DragonBreathProficiency.init();
         WitherCombo.init();
         WitherEdge.init();
         WitherProficiency.init();
         FireCombo.init();
         FreezeCombo.init();
         LightningCombo.init();
         MagicCombo.init();
         FlamelessKiller.init();
         FlameKiller.init();
         Ignite.init();
         Slowness.init();
         Levitation.init();
         PyricCorpus.init();
         FantasyDevour.init();
         ThoughWorldsApart.init();
         ToEvernightsStars.init();
         SanctuaryOfMooncocoon.init();
         TorchTheLawsOfOld.init();
         EverythingIsInEverything.init();
         JackpotForTheTaking.init();
         FirstLightHealsTheWorld.init();
         SirenicSerenade.init();
         TheCenturyGate.init();
         ShootingSun.init();
         Glowing.init();
         Beheading.init();
         TwinSlash.init();
         ToolBlocking.init();
         HeavyHit.init();
         OriginSlash.init();
         InvulnerableTimeDown.init();
         EclipseStarBurstStream.init();
         Eclipse.init();
         StarBurstStream.init();
         HeavyChop.init();
         Puncture.init();
         ShieldSkillCooldownDown.init();
         ShieldSkillAutomaticProtection.init();
         ShieldSkillAutomaticDefense.init();
         FreezeProficiency.init();
         FreezeEdge.init();
         FireProficiency.init();
         FireEdge.init();
         LightningProficiency.init();
         LightningEdge.init();
         MagicProficiency.init();
         MagicEdge.init();
         LetThePeopleRejoice.init();
         Necrotic.init();
         ReverselSmite.init();
         Fragile.init();
         Growing.init();
         RipeningHalo.init();
         DevouringStone.init();
         InvulnerabilityBlade.init();
         FoodAcquisition.init();
         IndustrialProtection.init();
         HideBladeCurious.init();
         HideBlade.init();
         NitenIchiryuKatana.init();
         NitenIchiryuWakizashi.init();
         Poison.init();
         Powerless.init();
         BanHeal.init();
         Duel.init();
         Wither.init();
         MinerLantern.init();
         Assassinate.init();
         ConstantFlux.init();
         DefeatDemons.init();
         OverSlash.init();
         UltimateSlash.init();
         FinalSlash.init();
         RisingSlash.init();
         ExceedSlash.init();
         ReverseMirror.init();
         UnderwaterOperations.init();
         EmergencyRescue.init();
         WorkWorkWork.init();
         EntityResonance.init();
         SmallShulker.init();
         BlessingsOfWater.init();
         if (ModList.get().isLoaded("caerula_arbor")) {
         }

         if (ModList.get().isLoaded("torchesbecomesunlight")) {
         }

         if (ModList.get().isLoaded("aquamirae")) {
         }

         if (ModList.get().isLoaded("l2complements")) {
         }

         if (MMTCompat.isAlexscaves()) {
            Extinction.init();
            DeepDarkFantasy.init();
         }

         if (ModList.get().isLoaded("botania")) {
         }

         if (ModList.get().isLoaded("enigmaticlegacy")) {
         }

         if (ModList.get().isLoaded("ars_nouveau")) {
         }

         if (ModList.get().isLoaded("malum")) {
         }

         if (ModList.get().isLoaded("eidolon")) {
         }

         if (ModList.get().isLoaded("biomancy")) {
         }

         if (ModList.get().isLoaded("cataclysm")) {
            AbyssalCurse.init();
            BlazingBrand.init();
            BoneFracture.init();
            CataclysmStun.init();
            GhostForm.init();
            Monstrous.init();
            BlessingOfAmethyst.init();
            WitheriteA.init();
            AbyssalFinish.init();
            Analysis.init();
            BlazingAbsorb.init();
            LavaDriver.init();
            OverPostmortal.init();
            TearsOfThunder.init();
            IAmStorm.init();
            UnceasingStorm.init();
         }

         if (ModList.get().isLoaded("extrabotany")) {
         }

         WaterPower.init();
         WeaknessRealm.init();
         WitherRealm.init();
         if (ModList.get().isLoaded("iceandfire")) {
            FireDragonsteelMaterial.init();
            IceDragonsteelMaterial.init();
            LightningDragonsteelMaterial.init();
            FireDragonBloodCoating.init();
            IceDragonBloodCoating.init();
            LightningDragonBloodCoating.init();
            FireDragonPower.init();
            IceDragonPower.init();
            LightningDragonPower.init();
            if (!ModList.get().isLoaded("uranus") && !ModList.get().isLoaded("jupiter")) {
               GhostSword.init();
               UnlimitedPhantasmalBladeWorks.init();
            }
         }

         if (ModList.get().isLoaded("irons_spellbooks")) {
            IronSpellCastingEvent.init();
            IronSpellTetraActualImpl.initClient();
            ProtectionArcaneEdgeEffect.init();
            CooldownArcaneEdgeEffect.init();
            ArcaneArcaneEdgeEffect.init();
            FireArcaneEdgeEffect.init();
            IceArcaneEdgeEffect.init();
            LightningArcaneEdgeEffect.init();
            EvocationArcaneEdgeEffect.init();
            HolyArcaneEdgeEffect.init();
            BloodArcaneEdgeEffect.init();
            EnderArcaneEdgeEffect.init();
            NatureArcaneEdgeEffect.init();
            EldritchArcaneEdgeEffect.init();
            FireArcaneGuardEffect.init();
            IceArcaneGuardEffect.init();
            LightningArcaneGuardEffect.init();
            EvocationArcaneGuardEffect.init();
            HolyArcaneGuardEffect.init();
            BloodArcaneGuardEffect.init();
            EnderArcaneGuardEffect.init();
            NatureArcaneGuardEffect.init();
            EldritchArcaneGuardEffect.init();
            FireStaffSocket.init();
            IceStaffSocket.init();
            LightningStaffSocket.init();
            EvocationStaffSocket.init();
            HolyStaffSocket.init();
            BloodStaffSocket.init();
            EnderStaffSocket.init();
            NatureStaffSocket.init();
            EldritchStaffSocket.init();
         }

         if (ModList.get().isLoaded("traveloptics")) {
            AquaArcaneEdgeEffect.init();
            AquaArcaneGuardEffect.init();
            AquaStaffSocket.init();
            TOIronSpellTetraActualImpl.initClient();
         }

         if (ModList.get().isLoaded("familiarslib")) {
            SoundArcaneEdgeEffect.init();
            SoundArcaneGuardEffect.init();
            SoundStaffSocket.init();
            AFIronSpellTetraActualImpl.initClient();
         }

         UndeadHydra.init();

      });
   }

   @SubscribeEvent
   public void gatherData(GatherDataEvent event) {
      DataGenerator generator = event.getGenerator();
      PackOutput output = generator.getPackOutput();
      CompletableFuture<Provider> lookupProvider = event.getLookupProvider();
      if (event.includeServer()) {
      }
   }

   public static ResourceLocation prefix(String name) {
      return ResourceLocation.fromNamespaceAndPath("more_mod_tetra", name.toLowerCase(Locale.ROOT));
   }

   public static ResourceLocation getResource(String id) {
      return ResourceLocation.fromNamespaceAndPath("more_mod_tetra", id);
   }

   public void buildCreativeTab(BuildCreativeModeTabContentsEvent event) {
      if (event.getTabKey().location().equals(ResourceLocation.parse("tetra:default"))) {
         LOGGER.info("Registering MMT schematics with Tetra creative tab");
         event.accept(this.setupSchematic("sword/mmt_katana", "more_mod_tetra", new String[]{"sword/mmt_katana"}, false, 2, 16777215, 9, 3, 6, 2));
         event.accept(
            this.setupSchematic("bow/mmt_bow_improvements", "more_mod_tetra", new String[]{"bow/mmt_bow_improvements"}, false, 2, 3407667, 9, 3, 6, 2)
         );
         event.accept(
            this.setupSchematic(
               "shared/mmt_critical_strike_improvements",
               "more_mod_tetra",
               new String[]{"shared/mmt_critical_strike_improvements"},
               false,
               2,
               65280,
               9,
               3,
               6,
               2
            )
         );
         event.accept(
            this.setupSchematic("shared/mmt_upgraded_netherite", "more_mod_tetra", new String[]{"shared/mmt_upgraded_netherite"}, false, 1, 6914367, 9, 3, 6, 2)
         );
         event.accept(
            this.setupSchematic("shared/mmt_more_improvements", "more_mod_tetra", new String[]{"shared/mmt_more_improvements"}, false, 2, 0, 9, 3, 6, 2)
         );
         event.accept(
            this.setupSchematic("shared/mmt_over_improvements", "more_mod_tetra", new String[]{"shared/mmt_over_improvements"}, false, 2, 16777215, 9, 3, 6, 2)
         );
         event.accept(
            this.setupSchematic(
               "shared/mmt_skill_improvements", "more_mod_tetra", new String[]{"shared/mmt_skill_improvements"}, false, 2, 10066329, 9, 3, 6, 2
            )
         );
         event.accept(this.setupSchematic("shield/mmt_shield_skill", "more_mod_tetra", new String[]{"shield/mmt_shield_skill"}, false, 2, 16777215, 9, 3, 6, 2));
         event.accept(
            this.setupSchematic(
               "shared/the_legend_scroll_of_sky_titan", "more_mod_tetra", new String[]{"shared/the_legend_scroll_of_sky_titan"}, false, 2, 65280, 9, 3, 6, 2
            )
         );
         event.accept(
            this.setupSchematic(
               "shared/the_legend_scroll_of_earth_titan",
               "more_mod_tetra",
               new String[]{"shared/the_legend_scroll_of_earth_titan"},
               false,
               2,
               16776960,
               9,
               3,
               6,
               2
            )
         );
         event.accept(
            this.setupSchematic(
               "shared/the_legend_scroll_of_ocean_titan",
               "more_mod_tetra",
               new String[]{"shared/the_legend_scroll_of_ocean_titan"},
               false,
               2,
               3302399,
               9,
               3,
               6,
               2
            )
         );
         event.accept(
            this.setupSchematic(
               "shared/the_legend_scroll_of_romance_titan",
               "more_mod_tetra",
               new String[]{"shared/the_legend_scroll_of_romance_titan"},
               false,
               2,
               6431426,
               9,
               3,
               6,
               2
            )
         );
         event.accept(
            this.setupSchematic(
               "shared/the_legend_scroll_of_worldbearing_titan",
               "more_mod_tetra",
               new String[]{"shared/the_legend_scroll_of_worldbearing_titan"},
               false,
               2,
               4079231,
               9,
               3,
               6,
               2
            )
         );
         event.accept(
            this.setupSchematic(
               "shared/the_legend_scroll_of_reason_titan",
               "more_mod_tetra",
               new String[]{"shared/the_legend_scroll_of_reason_titan"},
               false,
               2,
               65453,
               9,
               3,
               6,
               2
            )
         );
         event.accept(
            this.setupSchematic(
               "shared/the_legend_scroll_of_trickery_titan",
               "more_mod_tetra",
               new String[]{"shared/the_legend_scroll_of_trickery_titan"},
               false,
               2,
               4419965,
               9,
               3,
               6,
               2
            )
         );
         event.accept(
            this.setupSchematic(
               "shared/the_legend_scroll_of_strife_titan",
               "more_mod_tetra",
               new String[]{"shared/the_legend_scroll_of_strife_titan"},
               false,
               2,
               16766976,
               9,
               3,
               6,
               2
            )
         );
         event.accept(
            this.setupSchematic(
               "shared/the_legend_scroll_of_death_titan",
               "more_mod_tetra",
               new String[]{"shared/the_legend_scroll_of_death_titan"},
               false,
               2,
               10040127,
               9,
               3,
               6,
               2
            )
         );
         event.accept(
            this.setupSchematic(
               "shared/the_legend_scroll_of_time_titan",
               "more_mod_tetra",
               new String[]{"shared/the_legend_scroll_of_time_titan"},
               false,
               2,
               16738751,
               9,
               3,
               6,
               2
            )
         );
         event.accept(
            this.setupSchematic(
               "shared/the_legend_scroll_of_law_titan", "more_mod_tetra", new String[]{"shared/the_legend_scroll_of_law_titan"}, false, 2, 3670015, 9, 3, 6, 2
            )
         );
         event.accept(
            this.setupSchematic(
               "shared/the_legend_scroll_of_passage_titan",
               "more_mod_tetra",
               new String[]{"shared/the_legend_scroll_of_passage_titan"},
               false,
               2,
               16711680,
               9,
               3,
               6,
               2
            )
         );
         event.accept(
            this.setupSchematic(
               "shared/the_legend_scroll_of_cyrene_titan",
               "more_mod_tetra",
               new String[]{"shared/the_legend_scroll_of_cyrene_titan"},
               false,
               2,
               16738751,
               9,
               3,
               6,
               2
            )
         );
         event.accept(this.setupTreatise("mmt_quality_scroll", false, 0, 13421772, 9, 3, 6, 2));
         event.accept(this.setupTreatise("mmt_high_quality_scroll", false, 0, 13421772, 9, 3, 6, 2));
         event.accept(this.setupTreatise("mmt_settled_scroll", false, 0, 13421772, 9, 3, 6, 2));
         event.accept(this.setupTreatise("mmt_high_settled_scroll", false, 0, 13421772, 9, 3, 6, 2));
         if (ModList.get().isLoaded("iceandfire")) {
            event.accept(
               this.setupSchematic(
                  "iceandfire/mmt_iceandfire_dragon_scroll",
                  "more_mod_tetra",
                  new String[]{"iceandfire/mmt_iceandfire_dragon_scroll"},
                  false,
                  1,
                  11711154,
                  9,
                  3,
                  6,
                  2
               )
            );
         }

         if (ModList.get().isLoaded("biomancy")) {
            event.accept(
               this.setupSchematic(
                  "sword/mmt_biomancy_despoil_sickle", "more_mod_tetra", new String[]{"sword/mmt_biomancy_despoil_sickle"}, false, 1, 16711982, 9, 3, 6, 2
               )
            );
         }

         if (ModList.get().isLoaded("botania")) {
            event.accept(
               this.setupSchematic("shared/mmt_botania_scroll", "more_mod_tetra", new String[]{"shared/mmt_botania_scroll"}, false, 1, 24991, 9, 3, 6, 2)
            );
         }

         if (ModList.get().isLoaded("witherstormmod")) {
            event.accept(
               this.setupSchematic(
                  "shared/witherstormmod_command_block_tools",
                  "more_mod_tetra",
                  new String[]{"shared/witherstormmod_command_block_tools"},
                  false,
                  1,
                  24991,
                  9,
                  3,
                  6,
                  2
               )
            );
         }

         if (ModList.get().isLoaded("eidolon")) {
            event.accept(
               this.setupSchematic(
                  "sword/mmt_eidolon_reaper_scythe", "more_mod_tetra", new String[]{"sword/mmt_eidolon_reaper_scythe"}, false, 1, 16777215, 9, 3, 6, 2
               )
            );
         }

         if (ModList.get().isLoaded("malum")) {
            event.accept(
               this.setupSchematic("sword/mmt_malum_scythe", "more_mod_tetra", new String[]{"sword/mmt_malum_scythe"}, false, 1, 13079231, 9, 3, 6, 2)
            );
         }

         if (ModList.get().isLoaded("irons_spellbooks")) {
            event.accept(
               this.setupSchematic(
                  "single/more_mod_tetra_iron_spell_staff",
                  "more_mod_tetra",
                  new String[]{"single/more_mod_tetra_iron_spell_staff"},
                  false,
                  1,
                  5603126,
                  9,
                  3,
                  6,
                  2
               )
            );
            event.accept(
               this.setupSchematic(
                  "single/more_mod_tetra_iron_spell_blood_staff",
                  "more_mod_tetra",
                  new String[]{"single/more_mod_tetra_iron_spell_blood_staff"},
                  false,
                  2,
                  15185609,
                  9,
                  3,
                  6,
                  2
               )
            );
            event.accept(
               this.setupSchematic(
                  "single/more_mod_tetra_iron_spell_eldritch_staff",
                  "more_mod_tetra",
                  new String[]{"single/more_mod_tetra_iron_spell_eldritch_staff"},
                  false,
                  2,
                  358234,
                  9,
                  3,
                  6,
                  2
               )
            );
            event.accept(
               this.setupSchematic(
                  "single/more_mod_tetra_iron_spell_ender_staff",
                  "more_mod_tetra",
                  new String[]{"single/more_mod_tetra_iron_spell_ender_staff"},
                  false,
                  2,
                  11584323,
                  9,
                  3,
                  6,
                  2
               )
            );
            event.accept(
               this.setupSchematic(
                  "single/more_mod_tetra_iron_spell_evocation_staff",
                  "more_mod_tetra",
                  new String[]{"single/more_mod_tetra_iron_spell_evocation_staff"},
                  false,
                  2,
                  5612322,
                  9,
                  3,
                  6,
                  2
               )
            );
            event.accept(
               this.setupSchematic(
                  "single/more_mod_tetra_iron_spell_fire_staff",
                  "more_mod_tetra",
                  new String[]{"single/more_mod_tetra_iron_spell_fire_staff"},
                  false,
                  2,
                  16344064,
                  9,
                  3,
                  6,
                  2
               )
            );
            event.accept(
               this.setupSchematic(
                  "single/more_mod_tetra_iron_spell_holy_staff",
                  "more_mod_tetra",
                  new String[]{"single/more_mod_tetra_iron_spell_holy_staff"},
                  false,
                  2,
                  15789906,
                  9,
                  3,
                  6,
                  2
               )
            );
            event.accept(
               this.setupSchematic(
                  "single/more_mod_tetra_iron_spell_ice_staff",
                  "more_mod_tetra",
                  new String[]{"single/more_mod_tetra_iron_spell_ice_staff"},
                  false,
                  2,
                  7734316,
                  9,
                  3,
                  6,
                  2
               )
            );
            event.accept(
               this.setupSchematic(
                  "single/more_mod_tetra_iron_spell_lightning_staff",
                  "more_mod_tetra",
                  new String[]{"single/more_mod_tetra_iron_spell_lightning_staff"},
                  false,
                  2,
                  8583392,
                  9,
                  3,
                  6,
                  2
               )
            );
            event.accept(
               this.setupSchematic(
                  "single/more_mod_tetra_iron_spell_nature_staff",
                  "more_mod_tetra",
                  new String[]{"single/more_mod_tetra_iron_spell_nature_staff"},
                  false,
                  2,
                  11592809,
                  9,
                  3,
                  6,
                  2
               )
            );
         }

         if (ModList.get().isLoaded("traveloptics")) {
            event.accept(
               this.setupSchematic(
                  "single/more_mod_tetra_iron_spell_aqua_staff",
                  "more_mod_tetra",
                  new String[]{"single/more_mod_tetra_iron_spell_aqua_staff"},
                  false,
                  2,
                  5614843,
                  9,
                  3,
                  6,
                  2
               )
            );
         }

         if (ModList.get().isLoaded("familiarslib")) {
            event.accept(
               this.setupSchematic(
                  "single/more_mod_tetra_iron_spell_sound_staff",
                  "more_mod_tetra",
                  new String[]{"single/more_mod_tetra_iron_spell_sound_staff"},
                  false,
                  2,
                  8084219,
                  9,
                  3,
                  6,
                  2
               )
            );
         }
      }
   }

   private ItemStack setupSchematic(String key, String details, String[] schematics, boolean isIntricate, int material, int tint, Integer... glyphs) {
      ScrollData data = new ScrollData(
         key,
         Optional.ofNullable(details),
         isIntricate,
         material,
         tint,
         Arrays.asList(glyphs),
         Arrays.stream(schematics).map(s -> ResourceLocation.fromNamespaceAndPath("tetra", s)).collect(Collectors.toList()),
         Collections.emptyList()
      );
      ItemStack itemStack = new ItemStack((ItemLike)tetraScroll.get());
      data.write(itemStack);
      return itemStack;
   }

   private ItemStack setupTreatise(String key, boolean isIntricate, int material, int tint, Integer... glyphs) {
      ScrollData data = new ScrollData(
         key,
         Optional.empty(),
         isIntricate,
         material,
         tint,
         Arrays.asList(glyphs),
         Collections.emptyList(),
         ImmutableList.of(ResourceLocation.fromNamespaceAndPath("tetra", key))
      );
      ItemStack itemStack = new ItemStack((ItemLike)tetraScroll.get());
      data.write(itemStack);
      return itemStack;
   }
}
