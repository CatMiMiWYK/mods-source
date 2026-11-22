package com.gametechbc.traveloptics.init;


import net.minecraft.core.registries.BuiltInRegistries;
import com.gametechbc.spelllib.item.AbstractPaintingItem;
import com.gametechbc.traveloptics.config.SpellsConfig;
import com.gametechbc.traveloptics.config.ConfigDefaults;
import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.config.ConfigDefaults;
import com.gametechbc.traveloptics.item.TravelopticsTemplate;
import com.gametechbc.traveloptics.item.armor.AbyssalHideArmorItem;
import com.gametechbc.traveloptics.item.armor.CursedWraithguardArmorItem;
import com.gametechbc.traveloptics.item.armor.DeeplingMageArmorItem;
import com.gametechbc.traveloptics.item.armor.ForlornHarbingerArmorItem;
import com.gametechbc.traveloptics.item.armor.MechanizedExoskeletonArmorItem;
import com.gametechbc.traveloptics.item.armor.PrimordialCrestArmorItem;
import com.gametechbc.traveloptics.item.armor.RiptideSovereignArmorItem;
import com.gametechbc.traveloptics.item.armor.TectonicCrestArmorItem;
import com.gametechbc.traveloptics.item.bossweapon.abyssaltidecaller.AbyssalTidecallerItem;
import com.gametechbc.traveloptics.item.bossweapon.abyssaltidecaller.AbyssalTidecallerLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.abyssaltidecaller.AbyssalTidecallerLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.abyssaltidecaller.AbyssalTidecallerLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.charged_sands.ChargedSandsItem;
import com.gametechbc.traveloptics.item.bossweapon.charged_sands.ChargedSandsLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.charged_sands.ChargedSandsLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.charged_sands.ChargedSandsLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.cursedwraithblade.CursedWraithbladeItem;
import com.gametechbc.traveloptics.item.bossweapon.cursedwraithblade.CursedWraithbladeLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.cursedwraithblade.CursedWraithbladeLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.cursedwraithblade.CursedWraithbladeLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.flamesofeldritch.FlamesOfEldritchItem;
import com.gametechbc.traveloptics.item.bossweapon.flamesofeldritch.FlamesOfEldritchLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.flamesofeldritch.FlamesOfEldritchLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.flamesofeldritch.FlamesOfEldritchLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.galenic_polarizer.GalenicPolarizerItem;
import com.gametechbc.traveloptics.item.bossweapon.galenic_polarizer.GalenicPolarizerLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.galenic_polarizer.GalenicPolarizerLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.galenic_polarizer.GalenicPolarizerLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.gauntletofextinction.GauntletOfExtinctionItem;
import com.gametechbc.traveloptics.item.bossweapon.gauntletofextinction.GauntletOfExtinctionLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.gauntletofextinction.GauntletOfExtinctionLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.gauntletofextinction.GauntletOfExtinctionLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.harbingerwrath.HarbingersWrathItem;
import com.gametechbc.traveloptics.item.bossweapon.harbingerwrath.HarbingersWrathLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.harbingerwrath.HarbingersWrathLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.harbingerwrath.HarbingersWrathLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.infernal_devastator.InfernalDevastatorItem;
import com.gametechbc.traveloptics.item.bossweapon.infernal_devastator.InfernalDevastatorLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.infernal_devastator.InfernalDevastatorLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.infernal_devastator.InfernalDevastatorLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.lament_of_the_moon.LamentOfTheMoonItem;
import com.gametechbc.traveloptics.item.bossweapon.lament_of_the_moon.LamentOfTheMoonLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.lament_of_the_moon.LamentOfTheMoonLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.lament_of_the_moon.LamentOfTheMoonLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.mechanized_wraithblade.MechanizedWraithbladeItem;
import com.gametechbc.traveloptics.item.bossweapon.mechanized_wraithblade.MechanizedWraithbladeLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.mechanized_wraithblade.MechanizedWraithbladeLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.mechanized_wraithblade.MechanizedWraithbladeLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.reckoning_of_the_eternal_hunger.ReckoningOfTheEternalHungerItem;
import com.gametechbc.traveloptics.item.bossweapon.reckoning_of_the_eternal_hunger.ReckoningOfTheEternalHungerLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.reckoning_of_the_eternal_hunger.ReckoningOfTheEternalHungerLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.reckoning_of_the_eternal_hunger.ReckoningOfTheEternalHungerLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands.ScourgeOfTheSandsItem;
import com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands.ScourgeOfTheSandsLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands.ScourgeOfTheSandsLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands.ScourgeOfTheSandsLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.stellothorn.StellothornItem;
import com.gametechbc.traveloptics.item.bossweapon.stellothorn.StellothornLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.stellothorn.StellothornLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.stellothorn.StellothornLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.the_obliterator.TheObliteratorItem;
import com.gametechbc.traveloptics.item.bossweapon.the_obliterator.TheObliteratorLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.the_obliterator.TheObliteratorLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.the_obliterator.TheObliteratorLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.thornsofoblivion.ThornsOfOblivionItem;
import com.gametechbc.traveloptics.item.bossweapon.thornsofoblivion.ThornsOfOblivionLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.thornsofoblivion.ThornsOfOblivionLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.thornsofoblivion.ThornsOfOblivionLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.trident_of_the_eternal_maelstrom.TridentOfTheEternalMaelstromItem;
import com.gametechbc.traveloptics.item.bossweapon.trident_of_the_eternal_maelstrom.TridentOfTheEternalMaelstromLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.trident_of_the_eternal_maelstrom.TridentOfTheEternalMaelstromLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.trident_of_the_eternal_maelstrom.TridentOfTheEternalMaelstromLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.voidstrikereaper.VoidstrikeReaperItem;
import com.gametechbc.traveloptics.item.bossweapon.voidstrikereaper.VoidstrikeReaperLevelOneItem;
import com.gametechbc.traveloptics.item.bossweapon.voidstrikereaper.VoidstrikeReaperLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.voidstrikereaper.VoidstrikeReaperLevelTwoItem;
import com.gametechbc.traveloptics.item.curios.AetherialDespairRingItem;
import com.gametechbc.traveloptics.item.curios.AmuletOfSpectralShiftItem;
import com.gametechbc.traveloptics.item.curios.AzureIgnitionBraceletItem;
import com.gametechbc.traveloptics.item.curios.BottledRaincloudItem;
import com.gametechbc.traveloptics.item.curios.ChlorosisBraceletItem;
import com.gametechbc.traveloptics.item.curios.CollarOfTheTurningTideItem;
import com.gametechbc.traveloptics.item.curios.CryostormBraceletItem;
import com.gametechbc.traveloptics.item.curios.ElytraJetpackComponentItem;
import com.gametechbc.traveloptics.item.curios.EnergyUnboundNecklaceItem;
import com.gametechbc.traveloptics.item.curios.FirestormRingItem;
import com.gametechbc.traveloptics.item.curios.GuidedCurrentsRingItem;
import com.gametechbc.traveloptics.item.curios.HydrochargeBraceletItem;
import com.gametechbc.traveloptics.item.curios.NecklaceOfTriluneAccord;
import com.gametechbc.traveloptics.item.curios.NighstalkersBandItem;
import com.gametechbc.traveloptics.item.curios.PocketBlackHoleBeltItem;
import com.gametechbc.traveloptics.item.curios.SaltedDepthsRingItem;
import com.gametechbc.traveloptics.item.curios.SigilOfTheSpiderSorcererItem;
import com.gametechbc.traveloptics.item.debug.BossPhaseDebugItem;
import com.gametechbc.traveloptics.item.imbued_echo.AquaEchoCurio;
import com.gametechbc.traveloptics.item.imbued_echo.BloodEchoCurio;
import com.gametechbc.traveloptics.item.imbued_echo.EldritchEchoCurio;
import com.gametechbc.traveloptics.item.imbued_echo.EnderEchoCurio;
import com.gametechbc.traveloptics.item.imbued_echo.EvocationEchoCurio;
import com.gametechbc.traveloptics.item.imbued_echo.FireEchoCurio;
import com.gametechbc.traveloptics.item.imbued_echo.HolyEchoCurio;
import com.gametechbc.traveloptics.item.imbued_echo.IceEchoCurio;
import com.gametechbc.traveloptics.item.imbued_echo.LightningEchoCurio;
import com.gametechbc.traveloptics.item.imbued_echo.NatureEchoCurio;
import com.gametechbc.traveloptics.item.items.AbyssalSpellweaveIngotItem;
import com.gametechbc.traveloptics.item.items.AbyssalTentacleItem;
import com.gametechbc.traveloptics.item.items.AncientMetalWeaponPartsItem;
import com.gametechbc.traveloptics.item.items.AquaScrollDummyItem;
import com.gametechbc.traveloptics.item.items.CatalyticAquaGelItem;
import com.gametechbc.traveloptics.item.items.CatalyticFireGelItem;
import com.gametechbc.traveloptics.item.items.CatalyticNatureGelItem;
import com.gametechbc.traveloptics.item.items.CatalyticWeaponPartsItem;
import com.gametechbc.traveloptics.item.items.CelestialSpellweaveIngotItem;
import com.gametechbc.traveloptics.item.items.CradleOfWillItem;
import com.gametechbc.traveloptics.item.items.CrimsonSpellweaveItem;
import com.gametechbc.traveloptics.item.items.CryoSpellweaveIngotItem;
import com.gametechbc.traveloptics.item.items.DarkGemOfTheLivingVoidItem;
import com.gametechbc.traveloptics.item.items.DarknessClothItem;
import com.gametechbc.traveloptics.item.items.DesertJewelFragmentItem;
import com.gametechbc.traveloptics.item.items.DorsalOfRuinedReverieItem;
import com.gametechbc.traveloptics.item.items.EchoWingletItem;
import com.gametechbc.traveloptics.item.items.EldritchSpellweaveIngotItem;
import com.gametechbc.traveloptics.item.items.EndEruptionBombItem;
import com.gametechbc.traveloptics.item.items.EvokatedSpellweaveIngotItem;
import com.gametechbc.traveloptics.item.items.ExcrucisItem;
import com.gametechbc.traveloptics.item.items.FeiryFeatherItem;
import com.gametechbc.traveloptics.item.items.FlameTemperedHandguardItem;
import com.gametechbc.traveloptics.item.items.FrostedCryostormBraceletItem;
import com.gametechbc.traveloptics.item.items.HullbreakerScalesItem;
import com.gametechbc.traveloptics.item.items.HullbreakerSteelItem;
import com.gametechbc.traveloptics.item.items.KyrexiClawsItem;
import com.gametechbc.traveloptics.item.items.LastGlowItem;
import com.gametechbc.traveloptics.item.items.LightningSpellweaveIngotItem;
import com.gametechbc.traveloptics.item.items.MechanizedCatalystItem;
import com.gametechbc.traveloptics.item.items.NeodymiumInfusedMechanizedCatalystItem;
import com.gametechbc.traveloptics.item.items.PlasmaPowerCellItem;
import com.gametechbc.traveloptics.item.items.PyroSpellweaveIngotItem;
import com.gametechbc.traveloptics.item.items.ResonantScrapItem;
import com.gametechbc.traveloptics.item.items.ScaleOfRuinedReverieItem;
import com.gametechbc.traveloptics.item.items.ShatteredHydrochargeBraceletItem;
import com.gametechbc.traveloptics.item.items.TectonicIngotItem;
import com.gametechbc.traveloptics.item.items.TremorCoreItem;
import com.gametechbc.traveloptics.item.items.VerdantSpellweaveItem;
import com.gametechbc.traveloptics.item.items.VoidManuscriptItem;
import com.gametechbc.traveloptics.item.items.VoidSpellweaveItem;
import com.gametechbc.traveloptics.item.items.WaningTriluneAccordItem;
import com.gametechbc.traveloptics.item.items.WitheredChlorosisBraceletItem;
import com.gametechbc.traveloptics.item.items.WitheredExcrucisItem;
import com.gametechbc.traveloptics.item.lore.AncientExperimentLoreScrollItem;
import com.gametechbc.traveloptics.item.lore.saelune.SaelunesDiary1Item;
import com.gametechbc.traveloptics.item.lore.saelune.SaelunesDiary2Item;
import com.gametechbc.traveloptics.item.lore.saelune.SaelunesDiary3Item;
import com.gametechbc.traveloptics.item.lore.saelune.SaelunesDiary4Item;
import com.gametechbc.traveloptics.item.lore.saelune.SaelunesDiary5Item;
import com.gametechbc.traveloptics.item.lore.saelune.SaelunesDiary6Item;
import com.gametechbc.traveloptics.item.lore.world.DevynsLastEntryItem;
import com.gametechbc.traveloptics.item.lore.world.PredeterminedItem;
import com.gametechbc.traveloptics.item.lore.wrong_direction_allegory.WrongDirection1Item;
import com.gametechbc.traveloptics.item.lore.wrong_direction_allegory.WrongDirection2Item;
import com.gametechbc.traveloptics.item.lore.wrong_direction_allegory.WrongDirection3Item;
import com.gametechbc.traveloptics.item.lore.wrong_direction_allegory.WrongDirection4Item;
import com.gametechbc.traveloptics.item.music_disc.MusicDiscEldritchAbyssamorphItem;
import com.gametechbc.traveloptics.item.music_disc.MusicDiscNightwardenItem;
import com.gametechbc.traveloptics.item.spellbook.ArchiveOfAbyssalSecretsSpellbook;
import com.gametechbc.traveloptics.item.spellbook.ChroniclesOfTheFirelordSpellbook;
import com.gametechbc.traveloptics.item.spellbook.CodexOfTheCrushingDepthsSpellbook;
import com.gametechbc.traveloptics.item.spellbook.TheAccusedCodexSpellbook;
import com.gametechbc.traveloptics.item.staff.StaffOfTheStormEmpressItem;
import com.gametechbc.traveloptics.item.staff.TitanlordScepterItem;
import com.gametechbc.traveloptics.item.staff.TitanlordScepterRetroItem;
import com.gametechbc.traveloptics.item.staff.TitanlordScepterTectonicItem;
import com.gametechbc.traveloptics.item.staff.WandOfFinalLightItem;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import com.github.L_Ender.cataclysm.items.DungeonEyeItem;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.item.SpellSlotUpgradeItem;
import io.redspace.ironsspellbooks.item.UpgradeOrbItem;
import io.redspace.ironsspellbooks.item.curios.CurioBaseItem;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.Collection;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TravelopticsItems {
   public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, "traveloptics");
   public static final Rarity RARITY_LEGENDARY = TravelopticsEnumParams.LEGENDARY.getValue();
   public static final Rarity RARITY_MYTHIC = TravelopticsEnumParams.MYTHIC.getValue();
   public static final Rarity RARITY_SIGNATURE = TravelopticsEnumParams.SIGNATURE.getValue();
   public static final Rarity RARITY_ABYSSAL = TravelopticsEnumParams.ABYSSAL.getValue();
   public static final Rarity RARITY_ANCIENT = TravelopticsEnumParams.ANCIENT.getValue();
   public static final Rarity RARITY_CURSED = TravelopticsEnumParams.CURSED.getValue();
   public static final Rarity RARITY_MECHANIZED = TravelopticsEnumParams.MECHANIZED.getValue();
   public static final Rarity RARITY_NATURAL = TravelopticsEnumParams.NATURAL.getValue();
   public static final Rarity RARITY_IGNIS = TravelopticsEnumParams.IGNIS.getValue();
   public static final Rarity RARITY_AMETHYST = TravelopticsEnumParams.AMETHYST.getValue();
   public static final Rarity RARITY_VOID = TravelopticsEnumParams.VOID.getValue();
   public static final Rarity RARITY_TOXIC = TravelopticsEnumParams.TOXIC.getValue();
   public static final Rarity RARITY_TECTONIC = TravelopticsEnumParams.TECTONIC.getValue();
   public static final Rarity RARITY_RETRO = TravelopticsEnumParams.RETRO.getValue();
   public static final Rarity RARITY_PRIMORDIAL = TravelopticsEnumParams.PRIMORDIAL.getValue();
   public static final Rarity RARITY_ELDRITCH = TravelopticsEnumParams.ELDRITCH.getValue();
   public static final Rarity RARITY_MONSTROUS = TravelopticsEnumParams.MONSTROUS.getValue();
   public static final Rarity RARITY_AQUATIC = TravelopticsEnumParams.AQUATIC.getValue();
   public static final Rarity RARITY_FROSTED = TravelopticsEnumParams.FROSTED.getValue();
   public static final Rarity RARITY_MAGNETIC = TravelopticsEnumParams.MAGNETIC.getValue();
   public static final Rarity RARITY_SCYLLA = TravelopticsEnumParams.SCYLLA.getValue();
   public static final Rarity RARITY_SAELUNE = TravelopticsEnumParams.SAELUNE.getValue();
   public static final DeferredHolder<Item, Item> MUSIC_DISC_169 = ITEMS.register("music_disc_169", MusicDiscEldritchAbyssamorphItem::new);
   public static final DeferredHolder<Item, Item> MUSIC_DISC_NIGHTWARDEN = ITEMS.register("music_disc_nightwarden", MusicDiscNightwardenItem::new);
   public static final DeferredHolder<Item, Item> CHRONICLES_OF_THE_FIRELORD = ITEMS.register("chronicles_of_the_firelord", ChroniclesOfTheFirelordSpellbook::new);
   public static final DeferredHolder<Item, Item> ARCHIVE_OF_ABYSSAL_SECRETS = ITEMS.register("archive_of_abyssal_secrets", ArchiveOfAbyssalSecretsSpellbook::new);
   public static final DeferredHolder<Item, Item> THE_ACCUSED_CODEX = ITEMS.register("the_accused_codex", TheAccusedCodexSpellbook::new);
   public static final DeferredHolder<Item, Item> CODEX_OF_THE_CRUSHING_DEPTHS = ITEMS.register(
      "codex_of_the_crushing_depths", CodexOfTheCrushingDepthsSpellbook::new
   );
   public static final DeferredHolder<Item, Item> TOME_OF_ABYSSAL_FLORA = ITEMS.register(
      "tome_of_abyssal_flora",
      () -> new SpellBook(12)
            .withSpellbookAttributes(
               new AttributeContainer[]{
                  new AttributeContainer(AttributeRegistry.MAX_MANA, 200.0 * ConfigDefaults.get(SpellsConfig.SPELLS_SPEC, SpellsConfig.shellboundMaxManaMultiplier), Operation.ADD_VALUE),
                  new AttributeContainer(
                     AttributeRegistry.NATURE_SPELL_POWER, 0.1 * ConfigDefaults.get(SpellsConfig.SPELLS_SPEC, SpellsConfig.shellboundNatureSpellPowerMultiplier), Operation.ADD_MULTIPLIED_BASE
                  ),
                  new AttributeContainer(
                     AttributeRegistry.COOLDOWN_REDUCTION, 0.1 * ConfigDefaults.get(SpellsConfig.SPELLS_SPEC, SpellsConfig.shellboundCooldownReductionMultiplier), Operation.ADD_MULTIPLIED_BASE
                  )
               }
            )
   );
   public static final DeferredHolder<Item, Item> GUIDE_TO_WATERY_WHISPERS = ITEMS.register(
      "guide_to_watery_whispers",
      () -> new SpellBook(10)
            .withSpellbookAttributes(
               new AttributeContainer[]{
                  new AttributeContainer(AttributeRegistry.MAX_MANA, 200.0 * ConfigDefaults.get(SpellsConfig.SPELLS_SPEC, SpellsConfig.wateryWhispersMaxManaMultiplier), Operation.ADD_VALUE),
                  new AttributeContainer(
                     TravelopticsAttributes.AQUA_SPELL_POWER, 0.1 * ConfigDefaults.get(SpellsConfig.SPELLS_SPEC, SpellsConfig.wateryWhispersAquaSpellPowerMultiplier), Operation.ADD_MULTIPLIED_BASE
                  ),
                  new AttributeContainer(
                     AttributeRegistry.MANA_REGEN, 0.15 * ConfigDefaults.get(SpellsConfig.SPELLS_SPEC, SpellsConfig.wateryWhispersManaRegenMultiplier), Operation.ADD_MULTIPLIED_BASE
                  )
               }
            )
   );
   public static final DeferredHolder<Item, Item> THE_DIAMANTIC_ARCHIVE = ITEMS.register(
      "the_diamantic_archive",
      () -> new SpellBook(12)
            .withSpellbookAttributes(
               new AttributeContainer[]{
                  new AttributeContainer(AttributeRegistry.MAX_MANA, 200.0 * ConfigDefaults.get(SpellsConfig.SPELLS_SPEC, SpellsConfig.diamanticArchiveMaxManaMultiplier), Operation.ADD_VALUE),
                  new AttributeContainer(
                     AttributeRegistry.LIGHTNING_SPELL_POWER,
                     0.3 * ConfigDefaults.get(SpellsConfig.SPELLS_SPEC, SpellsConfig.diamanticArchiveLightningSpellPowerMultiplier),
                     Operation.ADD_MULTIPLIED_BASE
                  )
               }
            )
   );
   public static final DeferredHolder<Item, CurioBaseItem> AETHERIAL_DESPAIR_RING = ITEMS.register("aetherial_despair_ring", AetherialDespairRingItem::new);
   public static final DeferredHolder<Item, CurioBaseItem> AMULET_OF_SPECTRAL_SHIFT = ITEMS.register("amulet_of_spectral_shift", AmuletOfSpectralShiftItem::new);
   public static final DeferredHolder<Item, CurioBaseItem> NIGHTSTALKERS_BAND = ITEMS.register("nightstalkers_band", NighstalkersBandItem::new);
   public static final DeferredHolder<Item, CurioBaseItem> AZURE_IGNITION_BRACELET = ITEMS.register("azure_ignition_bracelet", AzureIgnitionBraceletItem::new);
   public static final DeferredHolder<Item, CurioBaseItem> ENERGY_UNBOUND_NECKLACE = ITEMS.register("energy_unbound_necklace", EnergyUnboundNecklaceItem::new);
   public static final DeferredHolder<Item, CurioBaseItem> SIGIL_OF_THE_SPIDER_SORCERER = ITEMS.register(
      "sigil_of_the_spider_sorcerer", SigilOfTheSpiderSorcererItem::new
   );
   public static final DeferredHolder<Item, CurioBaseItem> FIRESTORM_RING = ITEMS.register("firestorm_ring", FirestormRingItem::new);
   public static final DeferredHolder<Item, CurioBaseItem> BOTTLED_RAINCLOUD = ITEMS.register("bottled_raincloud", BottledRaincloudItem::new);
   public static final DeferredHolder<Item, Item> ELYTRA_JETPACK_COMPONENT = ITEMS.register("elytra_jetpack_component", ElytraJetpackComponentItem::new);
   public static final DeferredHolder<Item, Item> POCKET_BLACK_HOLE_BELT = ITEMS.register("pocket_black_hole", PocketBlackHoleBeltItem::new);
   public static final DeferredHolder<Item, Item> HYDROCHARGE_BRACELET = ITEMS.register("hydrocharge_bracelet", HydrochargeBraceletItem::new);
   public static final DeferredHolder<Item, Item> CRYOSTORM_BRACELET = ITEMS.register("cryostorm_bracelet", CryostormBraceletItem::new);
   public static final DeferredHolder<Item, Item> COLLAR_OF_THE_TURNING_TIDE = ITEMS.register("collar_of_the_turning_tide", CollarOfTheTurningTideItem::new);
   public static final DeferredHolder<Item, Item> GUIDED_CURRENTS_RING = ITEMS.register("guided_currents_ring", GuidedCurrentsRingItem::new);
   public static final DeferredHolder<Item, Item> SALTED_DEPTHS_RING = ITEMS.register("salted_depths_ring", SaltedDepthsRingItem::new);
   public static final DeferredHolder<Item, Item> NECKLACE_OF_TRILUNE_ACCORD = ITEMS.register("necklace_of_trilune_accord", NecklaceOfTriluneAccord::new);
   public static final DeferredHolder<Item, Item> CHLOROSIS_BRACELET = ITEMS.register("chlorosis_bracelet", ChlorosisBraceletItem::new);
   public static final DeferredHolder<Item, Item> BLOOD_ECHO = ITEMS.register("blood_echo", () -> new BloodEchoCurio(new Properties()));
   public static final DeferredHolder<Item, Item> LIGHTNING_ECHO = ITEMS.register("lightning_echo", () -> new LightningEchoCurio(new Properties()));
   public static final DeferredHolder<Item, Item> ENDER_ECHO = ITEMS.register("ender_echo", () -> new EnderEchoCurio(new Properties()));
   public static final DeferredHolder<Item, Item> HOLY_ECHO = ITEMS.register("holy_echo", () -> new HolyEchoCurio(new Properties()));
   public static final DeferredHolder<Item, Item> ELDRITCH_ECHO = ITEMS.register("eldritch_echo", () -> new EldritchEchoCurio(new Properties()));
   public static final DeferredHolder<Item, Item> EVOCATION_ECHO = ITEMS.register("evocation_echo", () -> new EvocationEchoCurio(new Properties()));
   public static final DeferredHolder<Item, Item> FIRE_ECHO = ITEMS.register("fire_echo", () -> new FireEchoCurio(new Properties()));
   public static final DeferredHolder<Item, Item> ICE_ECHO = ITEMS.register("ice_echo", () -> new IceEchoCurio(new Properties()));
   public static final DeferredHolder<Item, Item> NATURE_ECHO = ITEMS.register("nature_echo", () -> new NatureEchoCurio(new Properties()));
   public static final DeferredHolder<Item, Item> AQUA_ECHO = ITEMS.register("aqua_echo", () -> new AquaEchoCurio(new Properties()));
   public static final DeferredHolder<Item, Item> ELDRITCH_UPGRADE_ORB = ITEMS.register(
      "eldritch_upgrade_orb",
      () -> new UpgradeOrbItem(TravelopticsUpgradeOrbTypes.ELDRITCH_TYPE, ItemPropertiesHelper.material().rarity(RARITY_ELDRITCH))
   );
   public static final DeferredHolder<Item, Item> AQUA_UPGRADE_ORB = ITEMS.register(
      "aqua_upgrade_orb", () -> new UpgradeOrbItem(TravelopticsUpgradeOrbTypes.AQUA_TYPE, ItemPropertiesHelper.material().rarity(Rarity.UNCOMMON))
   );
   public static final DeferredHolder<Item, Item> AQUA_RUNE = ITEMS.register("aqua_rune", () -> new Item(ItemPropertiesHelper.material()));
   public static final DeferredHolder<Item, Item> TITANLORD_SCEPTER = ITEMS.register("titanlord_scepter", TitanlordScepterItem::new);
   public static final DeferredHolder<Item, Item> TITANLORD_SCEPTER_RETRO = ITEMS.register("titanlord_scepter_retro", TitanlordScepterRetroItem::new);
   public static final DeferredHolder<Item, Item> TITANLORD_SCEPTER_TECTONIC = ITEMS.register("titanlord_scepter_tectonic", TitanlordScepterTectonicItem::new);
   public static final DeferredHolder<Item, Item> WAND_OF_FINAL_LIGHT = ITEMS.register("wand_of_final_light", WandOfFinalLightItem::new);
   public static final DeferredHolder<Item, Item> STAFF_OF_THE_STORM_EMPRESS = ITEMS.register("staff_of_the_storm_empress", StaffOfTheStormEmpressItem::new);
   public static final DeferredHolder<Item, Item> VERDANT_SPELLWEAVE_INGOT = ITEMS.register("verdant_spellweave_ingot", VerdantSpellweaveItem::new);
   public static final DeferredHolder<Item, Item> CRIMSON_SPELLWEAVE_INGOT = ITEMS.register("crimson_spellweave_ingot", CrimsonSpellweaveItem::new);
   public static final DeferredHolder<Item, Item> ELDRITCH_SPELLWEAVE_INGOT = ITEMS.register("eldritch_spellweave_ingot", EldritchSpellweaveIngotItem::new);
   public static final DeferredHolder<Item, Item> ABYSSAL_SPELLWEAVE_INGOT = ITEMS.register("abyssal_spellweave_ingot", AbyssalSpellweaveIngotItem::new);
   public static final DeferredHolder<Item, Item> EVOKATED_SPELLWEAVE_INGOT = ITEMS.register("evokated_spellweave_ingot", EvokatedSpellweaveIngotItem::new);
   public static final DeferredHolder<Item, Item> CELESTIAL_SPELLWEAVE_INGOT = ITEMS.register("celestial_spellweave_ingot", CelestialSpellweaveIngotItem::new);
   public static final DeferredHolder<Item, Item> PYRO_SPELLWEAVE_INGOT = ITEMS.register("pyro_spellweave_ingot", PyroSpellweaveIngotItem::new);
   public static final DeferredHolder<Item, Item> CRYO_SPELLWEAVE_INGOT = ITEMS.register("cryo_spellweave_ingot", CryoSpellweaveIngotItem::new);
   public static final DeferredHolder<Item, Item> LIGHTNING_SPELLWEAVE_INGOT = ITEMS.register("lightning_spellweave_ingot", LightningSpellweaveIngotItem::new);
   public static final DeferredHolder<Item, Item> TECTONIC_INGOT = ITEMS.register("tectonic_ingot", TectonicIngotItem::new);
   public static final DeferredHolder<Item, Item> VOID_SPELLWEAVE_INGOT = ITEMS.register("void_spellweave_ingot", VoidSpellweaveItem::new);
   public static final DeferredHolder<Item, Item> HULLBREAKER_STEEL = ITEMS.register("hullbreaker_steel", HullbreakerSteelItem::new);
   public static final DeferredHolder<Item, Item> VOID_MANUSCRIPT = ITEMS.register("void_manuscript", VoidManuscriptItem::new);
   public static final DeferredHolder<Item, Item> CRADLE_OF_WILL = ITEMS.register("cradle_of_will", CradleOfWillItem::new);
   public static final DeferredHolder<Item, Item> EXCRUCIS = ITEMS.register("excrucis", ExcrucisItem::new);
   public static final DeferredHolder<Item, Item> WITHERED_EXCRUCIS = ITEMS.register("withered_excrucis", WitheredExcrucisItem::new);
   public static final DeferredHolder<Item, Item> TREMOR_CORE = ITEMS.register("tremor_core", TremorCoreItem::new);
   public static final DeferredHolder<Item, Item> ABYSSAL_TENTACLE = ITEMS.register("abyssal_tentacle", AbyssalTentacleItem::new);
   public static final DeferredHolder<Item, Item> DESERT_JEWEL_FRAGMENT = ITEMS.register("desert_jewel_fragment", DesertJewelFragmentItem::new);
   public static final DeferredHolder<Item, Item> FIERY_FEATHER = ITEMS.register("fiery_feather", FeiryFeatherItem::new);
   public static final DeferredHolder<Item, Item> FLAME_TEMPERED_HANDGUARD = ITEMS.register("flame_tempered_handguard", FlameTemperedHandguardItem::new);
   public static final DeferredHolder<Item, Item> KYREXI_CLAWS = ITEMS.register("kyrexi_claws", KyrexiClawsItem::new);
   public static final DeferredHolder<Item, Item> LAST_GLOW = ITEMS.register("last_glow", LastGlowItem::new);
   public static final DeferredHolder<Item, Item> MECHANIZED_CATALYST = ITEMS.register("mechanized_catalyst", MechanizedCatalystItem::new);
   public static final DeferredHolder<Item, Item> NEODYMIUM_INFUSED_MECHANIZED_CATALYST = ITEMS.register(
      "neodymium_infused_mechanized_catalyst", NeodymiumInfusedMechanizedCatalystItem::new
   );
   public static final DeferredHolder<Item, Item> ECHO_WINGLET = ITEMS.register("echo_winglet", EchoWingletItem::new);
   public static final DeferredHolder<Item, Item> PLASMA_POWER_CELL = ITEMS.register("plasma_power_cell", PlasmaPowerCellItem::new);
   public static final DeferredHolder<Item, Item> DARKNESS_CLOTH = ITEMS.register("darkness_cloth", DarknessClothItem::new);
   public static final DeferredHolder<Item, Item> DARK_GEM_OF_THE_LIVING_VOID = ITEMS.register("dark_gem_of_the_living_void", DarkGemOfTheLivingVoidItem::new);
   public static final DeferredHolder<Item, Item> HULLBREAKER_SCALES = ITEMS.register("hullbreaker_scales", HullbreakerScalesItem::new);
   public static final DeferredHolder<Item, Item> RESONANT_SCRAP = ITEMS.register("resonant_scrap", ResonantScrapItem::new);
   public static final DeferredHolder<Item, Item> END_ERUPTION_BOMB_ITEM = ITEMS.register("end_eruption_bomb", EndEruptionBombItem::new);
   public static final DeferredHolder<Item, Item> ANCIENT_METAL_WEAPON_PARTS = ITEMS.register("ancient_metal_weapon_parts", AncientMetalWeaponPartsItem::new);
   public static final DeferredHolder<Item, Item> SHATTERED_HYDROCHARGE_BRACELET = ITEMS.register(
      "shattered_hydrocharge_bracelet", ShatteredHydrochargeBraceletItem::new
   );
   public static final DeferredHolder<Item, Item> FROSTED_CRYOSTORM_BRACELET = ITEMS.register("frosted_cryostorm_bracelet", FrostedCryostormBraceletItem::new);
   public static final DeferredHolder<Item, Item> CATALYTIC_AQUA_GEL = ITEMS.register("catalytic_aqua_gel", CatalyticAquaGelItem::new);
   public static final DeferredHolder<Item, Item> CATALYTIC_FIRE_GEL = ITEMS.register("catalytic_fire_gel", CatalyticFireGelItem::new);
   public static final DeferredHolder<Item, Item> CATALYTIC_NATURE_GEL = ITEMS.register("catalytic_nature_gel", CatalyticNatureGelItem::new);
   public static final DeferredHolder<Item, Item> DORSAL_OF_RUINED_REVERIE = ITEMS.register("dorsal_of_ruined_reverie", DorsalOfRuinedReverieItem::new);
   public static final DeferredHolder<Item, Item> SCALE_OF_RUINED_REVERIE = ITEMS.register("scale_of_ruined_reverie", ScaleOfRuinedReverieItem::new);
   public static final DeferredHolder<Item, Item> WANING_TRILUNE_ACCORD = ITEMS.register("waning_trilune_accord", WaningTriluneAccordItem::new);
   public static final DeferredHolder<Item, Item> WITHERED_CHLOROSIS_BRACELET = ITEMS.register("withered_chlorosis_bracelet", WitheredChlorosisBraceletItem::new);
   public static final DeferredHolder<Item, Item> CATALYTIC_WEAPON_PARTS = ITEMS.register("catalytic_weapon_parts", CatalyticWeaponPartsItem::new);
   public static final DeferredHolder<Item, Item> SPECTRAL_SPELL_SLOT_UPGRADE = ITEMS.register("spectral_spell_slot_upgrade", () -> new SpellSlotUpgradeItem(15));
   public static final DeferredHolder<Item, Item> SANCTIFIED_SPELL_SLOT_UPGRADE = ITEMS.register("sanctified_spell_slot_upgrade", () -> new SpellSlotUpgradeItem(15));
   public static final DeferredHolder<Item, Item> ABYSSAL_UPGRADE_SMITHING_TEMPLATE = ITEMS.register(
      "abyssal_upgrade_smithing_template", () -> TravelopticsTemplate.createUpgradeTemplate("abyssal")
   );
   public static final DeferredHolder<Item, Item> TECTONIC_UPGRADE_SMITHING_TEMPLATE = ITEMS.register(
      "tectonic_upgrade_smithing_template", () -> TravelopticsTemplate.createUpgradeTemplate("tectonic")
   );
   public static final DeferredHolder<Item, Item> WITHERITE_UPGRADE_SMITHING_TEMPLATE = ITEMS.register(
      "witherite_upgrade_smithing_template", () -> TravelopticsTemplate.createUpgradeTemplate("witherite")
   );
   public static final DeferredHolder<Item, Item> DARKNESS_UPGRADE_SMITHING_TEMPLATE = ITEMS.register(
      "darkness_upgrade_smithing_template", () -> TravelopticsTemplate.createUpgradeTemplate("darkness")
   );
   public static final DeferredHolder<Item, Item> OCEAN_SOVEREIGN_UPGRADE_SMITHING_TEMPLATE = ITEMS.register(
      "ocean_sovereign_upgrade_smithing_template", () -> TravelopticsTemplate.createUpgradeTemplate("ocean_sovereign")
   );
   public static final DeferredHolder<Item, Item> AQUA_SCROLL_DUMMY = ITEMS.register("aqua_scroll_dummy", AquaScrollDummyItem::new);
   public static final DeferredHolder<Item, Item> EYE_OF_NOTHINGNESS = ITEMS.register(
      "eye_of_nothingness",
      () -> new DungeonEyeItem(new Properties().fireResistant().rarity(RARITY_VOID), TravelopticsTags.EYE_OF_NOTHINGNESS_DESTINATION, 60, 0, 132)
   );
   public static final DeferredHolder<Item, Item> EYE_OF_MOONLIGHT = ITEMS.register(
      "eye_of_moonlight",
      () -> new DungeonEyeItem(new Properties().fireResistant().rarity(RARITY_SAELUNE), TravelopticsTags.EYE_OF_MOONLIGHT_DESTINATION, 185, 189, 228)
   );
   public static final DeferredHolder<Item, Item> TEST_WIZARD_SPAWN_EGG = ITEMS.register(
      "test_wizard_spawn_egg", () -> new DeferredSpawnEggItem(TravelopticsEntities.TEST_WIZARD, 139, 65535, new Properties())
   );
   public static final DeferredHolder<Item, DeferredSpawnEggItem> ENRAGED_DEAD_KING_SPAWN_EGG = ITEMS.register(
      "enraged_dead_king_spawn_egg", () -> new DeferredSpawnEggItem(TravelopticsEntities.ENRAGED_DEAD_KING, 5065037, 16024866, new Properties())
   );
   public static final DeferredHolder<Item, DeferredSpawnEggItem> AQUAMANCER_SPAWN_EGG = ITEMS.register(
      "aquamancer_spawn_egg", () -> new DeferredSpawnEggItem(TravelopticsEntities.AQUAMANCER_ENTITY, 1056815, 12369084, new Properties())
   );
   public static final DeferredHolder<Item, DeferredSpawnEggItem> AQUA_GRANDMASTER_SPAWN_EGG = ITEMS.register(
      "aqua_grandmaster_spawn_egg", () -> new DeferredSpawnEggItem(TravelopticsEntities.AQUA_GRANDMASTER_ENTITY, 3558497, 12250612, new Properties())
   );
   public static final DeferredHolder<Item, DeferredSpawnEggItem> THE_NIGHTWARDEN_SPAWN_EGG = ITEMS.register(
      "the_nightwarden_spawn_egg", () -> new DeferredSpawnEggItem(TravelopticsEntities.NIGHTWARDEN_DEFEATED, 2360140, 15817471, new Properties())
   );
   public static final DeferredHolder<Item, DeferredSpawnEggItem> VOID_TOME_SPAWN_EGG = ITEMS.register(
      "void_tome_spawn_egg", () -> new DeferredSpawnEggItem(TravelopticsEntities.VOID_TOME_ENTITY, 13283822, 8526335, new Properties())
   );
   public static final DeferredHolder<Item, DeferredSpawnEggItem> VOIDSHELF_GOLEM_SPAWN_EGG = ITEMS.register(
      "voidshelf_golem_spawn_egg", () -> new DeferredSpawnEggItem(TravelopticsEntities.VOIDSHELF_GOLEM_ENTITY, 4271207, 9597390, new Properties())
   );
   public static final DeferredHolder<Item, DeferredSpawnEggItem> FADING_MAGE_SPAWN_EGG = ITEMS.register(
      "fading_mage_spawn_egg", () -> new DeferredSpawnEggItem(TravelopticsEntities.FADING_MAGE, 986895, 3750201, new Properties())
   );
   public static final DeferredHolder<Item, DeferredSpawnEggItem> ZAEVORATH_SPAWN_EGG = ITEMS.register(
      "zaevorath_spawn_egg", () -> new DeferredSpawnEggItem(TravelopticsEntities.SNOW_FOX, 14214106, 3234655, new Properties())
   );
   public static final DeferredHolder<Item, DeferredSpawnEggItem> CONFLUCT_SPAWN_EGG = ITEMS.register(
      "confluct_spawn_egg", () -> new DeferredSpawnEggItem(TravelopticsEntities.CONFLUCT_ACID, 2039580, 7591680, new Properties())
   );
   public static final DeferredHolder<Item, DeferredSpawnEggItem> FADING_MAGE_FRAGMENT_2_SPAWN_EGG = ITEMS.register(
      "fading_mage_fragment_two_spawn_egg", () -> new DeferredSpawnEggItem(TravelopticsEntities.FADING_MAGE_FRAGMENT_2, 986895, 3750201, new Properties())
   );
   public static final DeferredHolder<Item, Item> ANCIENT_EXPERIMENT_LORE_SCROLL = ITEMS.register(
      "ancient_experiment_log_seventeen", AncientExperimentLoreScrollItem::new
   );
   public static final DeferredHolder<Item, Item> SAELUNES_DIARY_1 = ITEMS.register("saelune_diary_one", () -> new SaelunesDiary1Item(new Properties()));
   public static final DeferredHolder<Item, Item> SAELUNES_DIARY_2 = ITEMS.register("saelune_diary_two", () -> new SaelunesDiary2Item(new Properties()));
   public static final DeferredHolder<Item, Item> SAELUNES_DIARY_3 = ITEMS.register("saelune_diary_three", () -> new SaelunesDiary3Item(new Properties()));
   public static final DeferredHolder<Item, Item> SAELUNES_DIARY_4 = ITEMS.register("saelune_diary_four", () -> new SaelunesDiary4Item(new Properties()));
   public static final DeferredHolder<Item, Item> SAELUNES_DIARY_5 = ITEMS.register("saelune_diary_five", () -> new SaelunesDiary5Item(new Properties()));
   public static final DeferredHolder<Item, Item> SAELUNES_DIARY_6 = ITEMS.register("saelune_diary_six", () -> new SaelunesDiary6Item(new Properties()));
   public static final DeferredHolder<Item, Item> WRONG_DIRECTION_1 = ITEMS.register("wrong_direction_one", () -> new WrongDirection1Item(new Properties()));
   public static final DeferredHolder<Item, Item> WRONG_DIRECTION_2 = ITEMS.register("wrong_direction_two", () -> new WrongDirection2Item(new Properties()));
   public static final DeferredHolder<Item, Item> WRONG_DIRECTION_3 = ITEMS.register("wrong_direction_three", () -> new WrongDirection3Item(new Properties()));
   public static final DeferredHolder<Item, Item> WRONG_DIRECTION_4 = ITEMS.register("wrong_direction_four", () -> new WrongDirection4Item(new Properties()));
   public static final DeferredHolder<Item, Item> PREDETERMINED = ITEMS.register("predetermined", () -> new PredeterminedItem(new Properties()));
   public static final DeferredHolder<Item, Item> DEVYNS_LAST_ENTRY = ITEMS.register("devyns_last_entry", () -> new DevynsLastEntryItem(new Properties()));
   public static final DeferredHolder<Item, AbstractPaintingItem> PAINTING_ELDRITCH_MAGE = ITEMS.register(
      "painting_eldritch_mage", () -> new AbstractPaintingItem(ResourceLocation.fromNamespaceAndPath("traveloptics", "eldritch_mage"), 2, 4, new Properties())
   );
   public static final DeferredHolder<Item, AbstractPaintingItem> PAINTING_MOONLESS_NIGHT = ITEMS.register(
      "painting_moonless_night",
      () -> new AbstractPaintingItem(ResourceLocation.fromNamespaceAndPath("traveloptics", "moonless_night"), 4, 2, new Properties())
   );
   public static final DeferredHolder<Item, Item> BOSS_PHASE_DEBUGGER = ITEMS.register("boss_phase_debugger", BossPhaseDebugItem::new);
   public static final DeferredHolder<Item, Item> FLAMES_OF_ELDRITCH = ITEMS.register(
      "flames_of_eldritch",
      () -> new FlamesOfEldritchItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.BURNING_JUDGMENT, 6)})
         )
   );
   public static final DeferredHolder<Item, Item> FLAMES_OF_ELDRITCH_LEVEL_ONE = ITEMS.register(
      "flames_of_eldritch_level_one",
      () -> new FlamesOfEldritchLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.BURNING_JUDGMENT, 6)})
         )
   );
   public static final DeferredHolder<Item, Item> FLAMES_OF_ELDRITCH_LEVEL_TWO = ITEMS.register(
      "flames_of_eldritch_level_two",
      () -> new FlamesOfEldritchLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.BURNING_JUDGMENT, 6)})
         )
   );
   public static final DeferredHolder<Item, Item> FLAMES_OF_ELDRITCH_LEVEL_THREE = ITEMS.register(
      "flames_of_eldritch_level_three",
      () -> new FlamesOfEldritchLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.BURNING_JUDGMENT, 6)})
         )
   );
   public static final DeferredHolder<Item, Item> ABYSSAL_TIDECALLER = ITEMS.register(
      "abyssal_tidecaller",
      () -> new AbyssalTidecallerItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.SHADOWED_MIASMA_SPELL, 3)})
         )
   );
   public static final DeferredHolder<Item, Item> ABYSSAL_TIDECALLER_LEVEL_ONE = ITEMS.register(
      "abyssal_tidecaller_level_one",
      () -> new AbyssalTidecallerLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.SHADOWED_MIASMA_SPELL, 3)})
         )
   );
   public static final DeferredHolder<Item, Item> ABYSSAL_TIDECALLER_LEVEL_TWO = ITEMS.register(
      "abyssal_tidecaller_level_two",
      () -> new AbyssalTidecallerLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.SHADOWED_MIASMA_SPELL, 3)})
         )
   );
   public static final DeferredHolder<Item, Item> ABYSSAL_TIDECALLER_LEVEL_THREE = ITEMS.register(
      "abyssal_tidecaller_level_three",
      () -> new AbyssalTidecallerLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.SHADOWED_MIASMA_SPELL, 3)})
         )
   );
   public static final DeferredHolder<Item, Item> SCOURGE_OF_THE_SANDS = ITEMS.register(
      "scourge_of_the_sands",
      () -> new ScourgeOfTheSandsItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.STELE_CASCADE_SPELL, 6)})
         )
   );
   public static final DeferredHolder<Item, Item> SCOURGE_OF_THE_SANDS_LEVEL_ONE = ITEMS.register(
      "scourge_of_the_sands_level_one",
      () -> new ScourgeOfTheSandsLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.STELE_CASCADE_SPELL, 6)})
         )
   );
   public static final DeferredHolder<Item, Item> SCOURGE_OF_THE_SANDS_LEVEL_TWO = ITEMS.register(
      "scourge_of_the_sands_level_two",
      () -> new ScourgeOfTheSandsLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.STELE_CASCADE_SPELL, 6)})
         )
   );
   public static final DeferredHolder<Item, Item> SCOURGE_OF_THE_SANDS_LEVEL_THREE = ITEMS.register(
      "scourge_of_the_sands_level_three",
      () -> new ScourgeOfTheSandsLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.STELE_CASCADE_SPELL, 6)})
         )
   );
   public static final DeferredHolder<Item, Item> THORNS_OF_OBLIVION = ITEMS.register(
      "thorns_of_oblivion",
      () -> new ThornsOfOblivionItem(SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(SpellRegistry.BLIGHT_SPELL, 8)}))
   );
   public static final DeferredHolder<Item, Item> THORNS_OF_OBLIVION_LEVEL_ONE = ITEMS.register(
      "thorns_of_oblivion_level_one",
      () -> new ThornsOfOblivionLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(SpellRegistry.BLIGHT_SPELL, 8)})
         )
   );
   public static final DeferredHolder<Item, Item> THORNS_OF_OBLIVION_LEVEL_TWO = ITEMS.register(
      "thorns_of_oblivion_level_two",
      () -> new ThornsOfOblivionLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(SpellRegistry.BLIGHT_SPELL, 8)})
         )
   );
   public static final DeferredHolder<Item, Item> THORNS_OF_OBLIVION_LEVEL_THREE = ITEMS.register(
      "thorns_of_oblivion_level_three",
      () -> new ThornsOfOblivionLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(SpellRegistry.BLIGHT_SPELL, 8)})
         )
   );
   public static final DeferredHolder<Item, Item> HARBINGERS_WRATH = ITEMS.register(
      "harbingers_wrath",
      () -> new HarbingersWrathItem(SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.EM_PULSE, 5)}))
   );
   public static final DeferredHolder<Item, Item> HARBINGERS_WRATH_LEVEL_ONE = ITEMS.register(
      "harbingers_wrath_level_one",
      () -> new HarbingersWrathLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.EM_PULSE, 5)})
         )
   );
   public static final DeferredHolder<Item, Item> HARBINGERS_WRATH_LEVEL_TWO = ITEMS.register(
      "harbingers_wrath_level_two",
      () -> new HarbingersWrathLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.EM_PULSE, 5)})
         )
   );
   public static final DeferredHolder<Item, Item> HARBINGERS_WRATH_LEVEL_THREE = ITEMS.register(
      "harbingers_wrath_level_three",
      () -> new HarbingersWrathLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.EM_PULSE, 5)})
         )
   );
   public static final DeferredHolder<Item, Item> VOIDSTRIKE_REAPER = ITEMS.register(
      "voidstrike_reaper",
      () -> new VoidstrikeReaperItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.VORTEX_PUNCH_SPELL, 3)})
         )
   );
   public static final DeferredHolder<Item, Item> VOIDSTRIKE_REAPER_LEVEL_ONE = ITEMS.register(
      "voidstrike_reaper_level_one",
      () -> new VoidstrikeReaperLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.VORTEX_PUNCH_SPELL, 3)})
         )
   );
   public static final DeferredHolder<Item, Item> VOIDSTRIKE_REAPER_LEVEL_TWO = ITEMS.register(
      "voidstrike_reaper_level_two",
      () -> new VoidstrikeReaperLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.VORTEX_PUNCH_SPELL, 3)})
         )
   );
   public static final DeferredHolder<Item, Item> VOIDSTRIKE_REAPER_LEVEL_THREE = ITEMS.register(
      "voidstrike_reaper_level_three",
      () -> new VoidstrikeReaperLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.VORTEX_PUNCH_SPELL, 3)})
         )
   );
   public static final DeferredHolder<Item, Item> CURSED_WRAITHBLADE = ITEMS.register(
      "cursed_wraithblade",
      () -> new CursedWraithbladeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.APEX_HARVEST, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> CURSED_WRAITHBLADE_LEVEL_ONE = ITEMS.register(
      "cursed_wraithblade_level_one",
      () -> new CursedWraithbladeLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.APEX_HARVEST, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> CURSED_WRAITHBLADE_LEVEL_TWO = ITEMS.register(
      "cursed_wraithblade_level_two",
      () -> new CursedWraithbladeLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.APEX_HARVEST, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> CURSED_WRAITHBLADE_LEVEL_THREE = ITEMS.register(
      "cursed_wraithblade_level_three",
      () -> new CursedWraithbladeLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.APEX_HARVEST, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> GAUNTLET_OF_EXTINCTION = ITEMS.register(
      "gauntlet_of_extinction",
      () -> new GauntletOfExtinctionItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.EXTINCTION_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> GAUNTLET_OF_EXTINCTION_LEVEL_ONE = ITEMS.register(
      "gauntlet_of_extinction_level_one",
      () -> new GauntletOfExtinctionLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.EXTINCTION_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> GAUNTLET_OF_EXTINCTION_LEVEL_TWO = ITEMS.register(
      "gauntlet_of_extinction_level_two",
      () -> new GauntletOfExtinctionLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.EXTINCTION_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> GAUNTLET_OF_EXTINCTION_LEVEL_THREE = ITEMS.register(
      "gauntlet_of_extinction_level_three",
      () -> new GauntletOfExtinctionLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.EXTINCTION_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> MECHANIZED_WRAITHBLADE = ITEMS.register(
      "mechanized_wraithblade",
      () -> new MechanizedWraithbladeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.RAPID_LASER_SPELL, 5)})
         )
   );
   public static final DeferredHolder<Item, Item> MECHANIZED_WRAITHBLADE_LEVEL_ONE = ITEMS.register(
      "mechanized_wraithblade_level_one",
      () -> new MechanizedWraithbladeLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.RAPID_LASER_SPELL, 5)})
         )
   );
   public static final DeferredHolder<Item, Item> MECHANIZED_WRAITHBLADE_LEVEL_TWO = ITEMS.register(
      "mechanized_wraithblade_level_two",
      () -> new MechanizedWraithbladeLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.RAPID_LASER_SPELL, 5)})
         )
   );
   public static final DeferredHolder<Item, Item> MECHANIZED_WRAITHBLADE_LEVEL_THREE = ITEMS.register(
      "mechanized_wraithblade_level_three",
      () -> new MechanizedWraithbladeLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.RAPID_LASER_SPELL, 5)})
         )
   );
   public static final DeferredHolder<Item, Item> THE_OBLITERATOR = ITEMS.register(
      "the_obliterator",
      () -> new TheObliteratorItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.SHADOWED_MIASMA_SPELL, 3)})
         )
   );
   public static final DeferredHolder<Item, Item> THE_OBLITERATOR_LEVEL_ONE = ITEMS.register(
      "the_obliterator_level_one",
      () -> new TheObliteratorLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.SHADOWED_MIASMA_SPELL, 3)})
         )
   );
   public static final DeferredHolder<Item, Item> THE_OBLITERATOR_LEVEL_TWO = ITEMS.register(
      "the_obliterator_level_two",
      () -> new TheObliteratorLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.SHADOWED_MIASMA_SPELL, 3)})
         )
   );
   public static final DeferredHolder<Item, Item> THE_OBLITERATOR_LEVEL_THREE = ITEMS.register(
      "the_obliterator_level_three",
      () -> new TheObliteratorLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.SHADOWED_MIASMA_SPELL, 3)})
         )
   );
   public static final DeferredHolder<Item, Item> INFERNAL_DEVASTATOR = ITEMS.register(
      "infernal_devastator",
      () -> new InfernalDevastatorItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.GYRO_SLASH_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> INFERNAL_DEVASTATOR_LEVEL_ONE = ITEMS.register(
      "infernal_devastator_level_one",
      () -> new InfernalDevastatorLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.GYRO_SLASH_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> INFERNAL_DEVASTATOR_LEVEL_TWO = ITEMS.register(
      "infernal_devastator_level_two",
      () -> new InfernalDevastatorLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.GYRO_SLASH_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> INFERNAL_DEVASTATOR_LEVEL_THREE = ITEMS.register(
      "infernal_devastator_level_three",
      () -> new InfernalDevastatorLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.GYRO_SLASH_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> ETERNAL_MAELSTROM_TRIDENT = ITEMS.register(
      "trident_of_the_eternal_maelstrom",
      () -> new TridentOfTheEternalMaelstromItem(
            new Properties().durability(ConfigDefaults.get(WeaponConfig.WEAPON, WeaponConfig.eternalMaelstromDurability)).rarity(RARITY_AQUATIC).fireResistant()
         )
   );
   public static final DeferredHolder<Item, Item> ETERNAL_MAELSTROM_TRIDENT_LEVEL_ONE = ITEMS.register(
      "trident_of_the_eternal_maelstrom_level_one",
      () -> new TridentOfTheEternalMaelstromLevelOneItem(
            new Properties().durability(ConfigDefaults.get(WeaponConfig.WEAPON, WeaponConfig.eternalMaelstromDurability)).rarity(RARITY_AQUATIC).fireResistant()
         )
   );
   public static final DeferredHolder<Item, Item> ETERNAL_MAELSTROM_TRIDENT_LEVEL_TWO = ITEMS.register(
      "trident_of_the_eternal_maelstrom_level_two",
      () -> new TridentOfTheEternalMaelstromLevelTwoItem(
            new Properties().durability(ConfigDefaults.get(WeaponConfig.WEAPON, WeaponConfig.eternalMaelstromDurability)).rarity(RARITY_AQUATIC).fireResistant()
         )
   );
   public static final DeferredHolder<Item, Item> ETERNAL_MAELSTROM_TRIDENT_LEVEL_THREE = ITEMS.register(
      "trident_of_the_eternal_maelstrom_level_three",
      () -> new TridentOfTheEternalMaelstromLevelThreeItem(
            new Properties().durability(ConfigDefaults.get(WeaponConfig.WEAPON, WeaponConfig.eternalMaelstromDurability)).rarity(RARITY_AQUATIC).fireResistant()
         )
   );
   public static final DeferredHolder<Item, Item> STELLOTHORN = ITEMS.register(
      "stellothorn",
      () -> new StellothornItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.SHEAR_OF_THE_STARS_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> STELLOTHORN_LEVEL_ONE = ITEMS.register(
      "stellothorn_level_one",
      () -> new StellothornLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.SHEAR_OF_THE_STARS_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> STELLOTHORN_LEVEL_TWO = ITEMS.register(
      "stellothorn_level_two",
      () -> new StellothornLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.SHEAR_OF_THE_STARS_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> STELLOTHORN_LEVEL_THREE = ITEMS.register(
      "stellothorn_level_three",
      () -> new StellothornLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.SHEAR_OF_THE_STARS_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> GALENIC_POLARIZER = ITEMS.register(
      "galenic_polarizer",
      () -> new GalenicPolarizerItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.GALENA_SHATTER_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> GALENIC_POLARIZER_LEVEL_ONE = ITEMS.register(
      "galenic_polarizer_level_one",
      () -> new GalenicPolarizerLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.GALENA_SHATTER_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> GALENIC_POLARIZER_LEVEL_TWO = ITEMS.register(
      "galenic_polarizer_level_two",
      () -> new GalenicPolarizerLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.GALENA_SHATTER_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> GALENIC_POLARIZER_LEVEL_THREE = ITEMS.register(
      "galenic_polarizer_level_three",
      () -> new GalenicPolarizerLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.GALENA_SHATTER_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> CHARGED_SANDS = ITEMS.register(
      "charged_sands",
      () -> new ChargedSandsItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(SpellRegistry.LIGHTNING_LANCE_SPELL, 10)})
         )
   );
   public static final DeferredHolder<Item, Item> CHARGED_SANDS_LEVEL_ONE = ITEMS.register(
      "charged_sands_level_one",
      () -> new ChargedSandsLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(SpellRegistry.LIGHTNING_LANCE_SPELL, 10)})
         )
   );
   public static final DeferredHolder<Item, Item> CHARGED_SANDS_LEVEL_TWO = ITEMS.register(
      "charged_sands_level_two",
      () -> new ChargedSandsLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(SpellRegistry.LIGHTNING_LANCE_SPELL, 10)})
         )
   );
   public static final DeferredHolder<Item, Item> CHARGED_SANDS_LEVEL_THREE = ITEMS.register(
      "charged_sands_level_three",
      () -> new ChargedSandsLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(SpellRegistry.LIGHTNING_LANCE_SPELL, 10)})
         )
   );
   public static final DeferredHolder<Item, Item> RECKONING_OF_THE_ETERNAL_HUNGER = ITEMS.register(
      "reckoning_of_the_eternal_hunger",
      () -> new ReckoningOfTheEternalHungerItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.DESCENT_OF_DECAY_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> RECKONING_OF_THE_ETERNAL_HUNGER_LEVEL_ONE = ITEMS.register(
      "reckoning_of_the_eternal_hunger_level_one",
      () -> new ReckoningOfTheEternalHungerLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.DESCENT_OF_DECAY_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> RECKONING_OF_THE_ETERNAL_HUNGER_LEVEL_TWO = ITEMS.register(
      "reckoning_of_the_eternal_hunger_level_two",
      () -> new ReckoningOfTheEternalHungerLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.DESCENT_OF_DECAY_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> RECKONING_OF_THE_ETERNAL_HUNGER_LEVEL_THREE = ITEMS.register(
      "reckoning_of_the_eternal_hunger_level_three",
      () -> new ReckoningOfTheEternalHungerLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.DESCENT_OF_DECAY_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> LAMENT_OF_THE_MOON = ITEMS.register(
      "lament_of_the_moon",
      () -> new LamentOfTheMoonItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.RIFT_OF_WANING_MOON_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> LAMENT_OF_THE_MOON_LEVEL_ONE = ITEMS.register(
      "lament_of_the_moon_level_one",
      () -> new LamentOfTheMoonLevelOneItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.RIFT_OF_WANING_MOON_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> LAMENT_OF_THE_MOON_LEVEL_TWO = ITEMS.register(
      "lament_of_the_moon_level_two",
      () -> new LamentOfTheMoonLevelTwoItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.RIFT_OF_WANING_MOON_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, Item> LAMENT_OF_THE_MOON_LEVEL_THREE = ITEMS.register(
      "lament_of_the_moon_level_three",
      () -> new LamentOfTheMoonLevelThreeItem(
            SpellDataRegistryHolder.of(new SpellDataRegistryHolder[]{new SpellDataRegistryHolder(TravelopticsSpells.RIFT_OF_WANING_MOON_SPELL, 1)})
         )
   );
   public static final DeferredHolder<Item, AbyssalHideArmorItem> ABYSSAL_HIDE_ARMOR_HAT = ITEMS.register(
      "abyssal_hide_armor_hat", () -> new AbyssalHideArmorItem(Type.HELMET, new Properties().rarity(RARITY_ABYSSAL))
   );
   public static final DeferredHolder<Item, AbyssalHideArmorItem> ABYSSAL_HIDE_ARMOR_ROBE = ITEMS.register(
      "abyssal_hide_armor_robe", () -> new AbyssalHideArmorItem(Type.CHESTPLATE, new Properties().rarity(RARITY_ABYSSAL))
   );
   public static final DeferredHolder<Item, AbyssalHideArmorItem> ABYSSAL_HIDE_ARMOR_LEGGINGS = ITEMS.register(
      "abyssal_hide_armor_leggings", () -> new AbyssalHideArmorItem(Type.LEGGINGS, new Properties().rarity(RARITY_ABYSSAL))
   );
   public static final DeferredHolder<Item, AbyssalHideArmorItem> ABYSSAL_HIDE_ARMOR_BOOTS = ITEMS.register(
      "abyssal_hide_armor_boots", () -> new AbyssalHideArmorItem(Type.BOOTS, new Properties().rarity(RARITY_ABYSSAL))
   );
   public static final DeferredHolder<Item, PrimordialCrestArmorItem> PRIMORDIAL_CREST_ARMOR_HELMET = ITEMS.register(
      "primordial_crest_armor_helmet", () -> new PrimordialCrestArmorItem(Type.HELMET, new Properties().rarity(RARITY_PRIMORDIAL))
   );
   public static final DeferredHolder<Item, PrimordialCrestArmorItem> PRIMORDIAL_CREST_ARMOR_CHESTPLATE = ITEMS.register(
      "primordial_crest_armor_chestplate", () -> new PrimordialCrestArmorItem(Type.CHESTPLATE, new Properties().rarity(RARITY_PRIMORDIAL))
   );
   public static final DeferredHolder<Item, PrimordialCrestArmorItem> PRIMORDIAL_CREST_ARMOR_LEGGINGS = ITEMS.register(
      "primordial_crest_armor_leggings", () -> new PrimordialCrestArmorItem(Type.LEGGINGS, new Properties().rarity(RARITY_PRIMORDIAL))
   );
   public static final DeferredHolder<Item, PrimordialCrestArmorItem> PRIMORDIAL_CREST_ARMOR_BOOTS = ITEMS.register(
      "primordial_crest_armor_boots", () -> new PrimordialCrestArmorItem(Type.BOOTS, new Properties().rarity(RARITY_PRIMORDIAL))
   );
   public static final DeferredHolder<Item, TectonicCrestArmorItem> TECTONIC_CREST_ARMOR_HELMET = ITEMS.register(
      "tectonic_crest_armor_helmet", () -> new TectonicCrestArmorItem(Type.HELMET, new Properties().rarity(RARITY_TECTONIC))
   );
   public static final DeferredHolder<Item, TectonicCrestArmorItem> TECTONIC_CREST_ARMOR_CHESTPLATE = ITEMS.register(
      "tectonic_crest_armor_chestplate", () -> new TectonicCrestArmorItem(Type.CHESTPLATE, new Properties().rarity(RARITY_TECTONIC))
   );
   public static final DeferredHolder<Item, TectonicCrestArmorItem> TECTONIC_CREST_ARMOR_LEGGINGS = ITEMS.register(
      "tectonic_crest_armor_leggings", () -> new TectonicCrestArmorItem(Type.LEGGINGS, new Properties().rarity(RARITY_TECTONIC))
   );
   public static final DeferredHolder<Item, TectonicCrestArmorItem> TECTONIC_CREST_ARMOR_BOOTS = ITEMS.register(
      "tectonic_crest_armor_boots", () -> new TectonicCrestArmorItem(Type.BOOTS, new Properties().rarity(RARITY_TECTONIC))
   );
   public static final DeferredHolder<Item, CursedWraithguardArmorItem> CURSED_WRAITHGUARD_ARMOR_CROWN = ITEMS.register(
      "cursed_wraithguard_crown", () -> new CursedWraithguardArmorItem(Type.HELMET, new Properties().rarity(RARITY_CURSED))
   );
   public static final DeferredHolder<Item, CursedWraithguardArmorItem> CURSED_WRAITHGUARD_ARMOR_CHESTPLATE = ITEMS.register(
      "cursed_wraithguard_chestplate", () -> new CursedWraithguardArmorItem(Type.CHESTPLATE, new Properties().rarity(RARITY_CURSED))
   );
   public static final DeferredHolder<Item, CursedWraithguardArmorItem> CURSED_WRAITHGUARD_ARMOR_SPECTRAL_WRAPPING = ITEMS.register(
      "cursed_wraithguard_spectral_wrapping", () -> new CursedWraithguardArmorItem(Type.LEGGINGS, new Properties().rarity(RARITY_CURSED))
   );
   public static final DeferredHolder<Item, CursedWraithguardArmorItem> CURSED_WRAITHGUARD_ARMOR_BOOTS = ITEMS.register(
      "cursed_wraithguard_boots", () -> new CursedWraithguardArmorItem(Type.BOOTS, new Properties().rarity(RARITY_CURSED))
   );
   public static final DeferredHolder<Item, DeeplingMageArmorItem> DEEPLING_MAGE_ARMOR_HELMET = ITEMS.register(
      "deepling_mage_armor_helmet", () -> new DeeplingMageArmorItem(Type.HELMET, new Properties().rarity(RARITY_AQUATIC))
   );
   public static final DeferredHolder<Item, DeeplingMageArmorItem> DEEPLING_MAGE_ARMOR_ROBE = ITEMS.register(
      "deepling_mage_armor_robe", () -> new DeeplingMageArmorItem(Type.CHESTPLATE, new Properties().rarity(RARITY_AQUATIC))
   );
   public static final DeferredHolder<Item, DeeplingMageArmorItem> DEEPLING_MAGE_ARMOR_LEGGINGS = ITEMS.register(
      "deepling_mage_armor_leggings", () -> new DeeplingMageArmorItem(Type.LEGGINGS, new Properties().rarity(RARITY_AQUATIC))
   );
   public static final DeferredHolder<Item, DeeplingMageArmorItem> DEEPLING_MAGE_ARMOR_BOOTS = ITEMS.register(
      "deepling_mage_armor_boots", () -> new DeeplingMageArmorItem(Type.BOOTS, new Properties().rarity(RARITY_AQUATIC))
   );
   public static final DeferredHolder<Item, MechanizedExoskeletonArmorItem> MECHANIZED_EXOSKELETON_ARMOR_HELMET = ITEMS.register(
      "mechanized_exoskeleton_helmet", () -> new MechanizedExoskeletonArmorItem(Type.HELMET, new Properties().rarity(RARITY_MECHANIZED))
   );
   public static final DeferredHolder<Item, MechanizedExoskeletonArmorItem> MECHANIZED_EXOSKELETON_ARMOR_CHESTPLATE = ITEMS.register(
      "mechanized_exoskeleton_chestplate", () -> new MechanizedExoskeletonArmorItem(Type.CHESTPLATE, new Properties().rarity(RARITY_MECHANIZED))
   );
   public static final DeferredHolder<Item, MechanizedExoskeletonArmorItem> MECHANIZED_EXOSKELETON_ARMOR_LEGGINGS = ITEMS.register(
      "mechanized_exoskeleton_leggings", () -> new MechanizedExoskeletonArmorItem(Type.LEGGINGS, new Properties().rarity(RARITY_MECHANIZED))
   );
   public static final DeferredHolder<Item, MechanizedExoskeletonArmorItem> MECHANIZED_EXOSKELETON_ARMOR_BOOTS = ITEMS.register(
      "mechanized_exoskeleton_boots", () -> new MechanizedExoskeletonArmorItem(Type.BOOTS, new Properties().rarity(RARITY_MECHANIZED))
   );
   public static final DeferredHolder<Item, ForlornHarbingerArmorItem> FORLORN_HARBINGER_ARMOR_HOOD = ITEMS.register(
      "forlorn_harbinger_hood", () -> new ForlornHarbingerArmorItem(Type.HELMET, new Properties().rarity(ACItemRegistry.getRarityDemonic()))
   );
   public static final DeferredHolder<Item, ForlornHarbingerArmorItem> FORLORN_HARBINGER_ARMOR_ROBE = ITEMS.register(
      "forlorn_harbinger_robe", () -> new ForlornHarbingerArmorItem(Type.CHESTPLATE, new Properties().rarity(ACItemRegistry.getRarityDemonic()))
   );
   public static final DeferredHolder<Item, ForlornHarbingerArmorItem> FORLORN_HARBINGER_ARMOR_LEGGINGS = ITEMS.register(
      "forlorn_harbinger_leggings", () -> new ForlornHarbingerArmorItem(Type.LEGGINGS, new Properties().rarity(ACItemRegistry.getRarityDemonic()))
   );
   public static final DeferredHolder<Item, ForlornHarbingerArmorItem> FORLORN_HARBINGER_ARMOR_BOOTS = ITEMS.register(
      "forlorn_harbinger_boots", () -> new ForlornHarbingerArmorItem(Type.BOOTS, new Properties().rarity(ACItemRegistry.getRarityDemonic()))
   );
   public static final DeferredHolder<Item, RiptideSovereignArmorItem> RIPTIDE_SOVEREIGN_ARMOR_HAT = ITEMS.register(
      "riptide_sovereign_hat", () -> new RiptideSovereignArmorItem(Type.HELMET, new Properties().rarity(RARITY_AQUATIC))
   );
   public static final DeferredHolder<Item, RiptideSovereignArmorItem> RIPTIDE_SOVEREIGN_ARMOR_FINCLOAK = ITEMS.register(
      "riptide_sovereign_fincloak", () -> new RiptideSovereignArmorItem(Type.CHESTPLATE, new Properties().rarity(RARITY_AQUATIC))
   );
   public static final DeferredHolder<Item, RiptideSovereignArmorItem> RIPTIDE_SOVEREIGN_ARMOR_LEGGINGS = ITEMS.register(
      "riptide_sovereign_leggings", () -> new RiptideSovereignArmorItem(Type.LEGGINGS, new Properties().rarity(RARITY_AQUATIC))
   );
   public static final DeferredHolder<Item, RiptideSovereignArmorItem> RIPTIDE_SOVEREIGN_ARMOR_BOOTS = ITEMS.register(
      "riptide_sovereign_boots", () -> new RiptideSovereignArmorItem(Type.BOOTS, new Properties().rarity(RARITY_AQUATIC))
   );
   public static final DeferredHolder<Item, Item> DUSKWOOD_BOOKSHELF = block(TravelopticsBlocks.DUSKWOOD_BOOKSHELF);
   public static final DeferredHolder<Item, Item> OBSIDIAN_BOOKSHELF = blockWithProperties(
      TravelopticsBlocks.OBSIDIAN_BOOKSHELF, new Properties().rarity(Rarity.EPIC)
   );
   public static final DeferredHolder<Item, Item> RUNED_PURPUR_BLOCK = block(TravelopticsBlocks.RUNED_PURPUR_BLOCK);
   public static final DeferredHolder<Item, Item> FLICKER_REDSTONE_LAMP = block(TravelopticsBlocks.FLICKER_REDSTONE_LAMP);

   private static DeferredHolder<Item, Item> block(DeferredHolder<Block, Block> block) {
      return ITEMS.register(block.getId().getPath(), () -> new BlockItem((Block)block.get(), new Properties()));
   }

   private static DeferredHolder<Item, Item> blockWithProperties(DeferredHolder<Block, Block> block, Properties props) {
      return ITEMS.register(block.getId().getPath(), () -> new BlockItem((Block)block.get(), props));
   }

   public static Collection<DeferredHolder<Item, ? extends Item>> getTravelopticsItems() {
      return ITEMS.getEntries();
   }
}
