package com.inolia_zaicek.more_mod_tetra.Register;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.core.Holder;

import com.inolia_zaicek.more_mod_tetra.Modular.ModularAmulet;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularBracelet;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularCrown;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularEmblem;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularGlove;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularHeartProtectingMirror;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularJetpack;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularMMTBow;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularNecklace;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularRing;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularShoes;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularTotemOfUndying;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularWhiteBag;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularWhiteContainer;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularWhiteQuiver;
import com.inolia_zaicek.more_mod_tetra.Modular.ModularWhiteScabbard;
import com.inolia_zaicek.more_mod_tetra.Modular.Iron.ModularIronStaff;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class MoreModTetraItemRegister {
   public static final DeferredRegister<Item> ZeroingITEM = DeferredRegister.create(Registries.ITEM, "more_mod_tetra");
   public static final DeferredRegister<Item> IronSpellITEM = DeferredRegister.create(Registries.ITEM, "more_mod_tetra");
   public static final DeferredRegister<Item> IronSpellToITEM = DeferredRegister.create(Registries.ITEM, "more_mod_tetra");
   public static final DeferredRegister<Item> IronSpellAfITEM = DeferredRegister.create(Registries.ITEM, "more_mod_tetra");
   public static final DeferredRegister<Item> CataclysmITEM = DeferredRegister.create(Registries.ITEM, "more_mod_tetra");
   public static final DeferredRegister<Item> IceAndFireITEM = DeferredRegister.create(Registries.ITEM, "more_mod_tetra");
   public static final DeferredRegister<Item> EnigmaticlegacyITEM = DeferredRegister.create(Registries.ITEM, "more_mod_tetra");
   public static final DeferredRegister<Item> AlexsCavesITEM = DeferredRegister.create(Registries.ITEM, "more_mod_tetra");
   public static final DeferredRegister<Item> L2ITEM = DeferredRegister.create(Registries.ITEM, "more_mod_tetra");
   public static final DeferredRegister<Item> ArkNightsITEM = DeferredRegister.create(Registries.ITEM, "more_mod_tetra");
   public static final DeferredRegister<Item> GoetyITEM = DeferredRegister.create(Registries.ITEM, "more_mod_tetra");
   public static List<DeferredHolder<Item, ? extends Item>> CommonItem = new ArrayList<>(List.of());
   public static final TagKey<Item> malum_scythe_effect = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "malum_scythe_effect"));
   public static final TagKey<Item> iron_spell_casting = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "iron_spell_casting"));
   public static final TagKey<Item> stoneTag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("minecraft", "stone_tool_materials"));
   public static final TagKey<Item> stoneTag2 = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "stone"));
   public static final DeferredHolder<Item, ? extends Item> MODULAR_Emblem = ZeroingITEM.register("modular_mmt_emblem", ModularEmblem::new);
   public static final DeferredHolder<Item, ? extends Item> CuriosEmblem = registerCommonMaterials(
      ZeroingITEM, "curios_emblem", () -> new Item(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_Necklace = ZeroingITEM.register("modular_mmt_necklace", ModularNecklace::new);
   public static final DeferredHolder<Item, ? extends Item> CuriosNecklace = registerCommonMaterials(
      ZeroingITEM, "curios_necklace", () -> new Item(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_Shoes = ZeroingITEM.register("modular_mmt_shoes", ModularShoes::new);
   public static final DeferredHolder<Item, ? extends Item> CuriosShoes = registerCommonMaterials(
      ZeroingITEM, "curios_shoes", () -> new Item(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_Ring = ZeroingITEM.register("modular_mmt_ring", ModularRing::new);
   public static final DeferredHolder<Item, ? extends Item> CuriosRing = registerCommonMaterials(
      ZeroingITEM, "curios_ring", () -> new Item(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_Crown = ZeroingITEM.register("modular_mmt_crown", ModularCrown::new);
   public static final DeferredHolder<Item, ? extends Item> CuriosCrown = registerCommonMaterials(
      ZeroingITEM, "curios_crown", () -> new Item(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_Glove = ZeroingITEM.register("modular_mmt_glove", ModularGlove::new);
   public static final DeferredHolder<Item, ? extends Item> CuriosGlove = registerCommonMaterials(
      ZeroingITEM, "curios_glove", () -> new Item(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_Amulet = ZeroingITEM.register("modular_mmt_amulet", ModularAmulet::new);
   public static final DeferredHolder<Item, ? extends Item> CuriosAmulet = registerCommonMaterials(
      ZeroingITEM, "curios_amulet", () -> new Item(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_Bracelet = ZeroingITEM.register("modular_mmt_bracelet", ModularBracelet::new);
   public static final DeferredHolder<Item, ? extends Item> CuriosBracelet = registerCommonMaterials(
      ZeroingITEM, "curios_bracelet", () -> new Item(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_HeartProtectingMirror = ZeroingITEM.register(
      "modular_mmt_heart_protecting_mirror", ModularHeartProtectingMirror::new
   );
   public static final DeferredHolder<Item, ? extends Item> CuriosHeartProtectingMirror = registerCommonMaterials(
      ZeroingITEM, "curios_heart_protecting_mirror", () -> new Item(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_Jetpack = ZeroingITEM.register("modular_mmt_jetpack", ModularJetpack::new);
   public static final DeferredHolder<Item, ? extends Item> CuriosJetpack = registerCommonMaterials(
      ZeroingITEM, "curios_jetpack", () -> new Item(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_TotemOfUndying = ZeroingITEM.register("modular_mmt_totem_of_undying", ModularTotemOfUndying::new);
   public static final DeferredHolder<Item, ? extends Item> CuriosTotemOfUndying = registerCommonMaterials(
      ZeroingITEM, "curios_totem_of_undying", () -> new Item(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_WhiteContainer = ZeroingITEM.register("modular_mmt_white_container", ModularWhiteContainer::new);
   public static final DeferredHolder<Item, ? extends Item> CuriosWhiteContainer = registerCommonMaterials(
      ZeroingITEM, "tetra_white_container", () -> new TooltipItem(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_WhiteScabbard = ZeroingITEM.register("modular_mmt_white_scabbard", ModularWhiteScabbard::new);
   public static final DeferredHolder<Item, ? extends Item> CuriosWhiteScabbard = registerCommonMaterials(
      ZeroingITEM, "tetra_white_scabbard", () -> new TooltipItem(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_WhiteQuiver = ZeroingITEM.register("modular_mmt_white_quiver", ModularWhiteQuiver::new);
   public static final DeferredHolder<Item, ? extends Item> CuriosWhiteQuiver = registerCommonMaterials(
      ZeroingITEM, "tetra_white_quiver", () -> new TooltipItem(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_WhiteBag = ZeroingITEM.register("modular_mmt_white_bag", ModularWhiteBag::new);
   public static final DeferredHolder<Item, ? extends Item> CuriosWhiteBag = registerCommonMaterials(
      ZeroingITEM, "tetra_white_bag", () -> new TooltipItem(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_MMTBow = ZeroingITEM.register("modular_mmt_bow", ModularMMTBow::new);
   public static final DeferredHolder<Item, ? extends Item> TetraMMTBow = registerCommonMaterials(
      ZeroingITEM, "tetra_mmt_bow", () -> new TooltipItem(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> eclipse_skill_book = registerCommonMaterials(
      ZeroingITEM, "eclipse_skill_book", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> eclipse_star_burst_stream_skill_book = registerCommonMaterials(
      ZeroingITEM, "eclipse_star_burst_stream_skill_book", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> CopperLantern = registerCommonMaterials(
      ZeroingITEM, "copper_lantern", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> ReverseMirror = registerCommonMaterials(
      ZeroingITEM, "reverse_mirror", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> OxygenTank = registerCommonMaterials(ZeroingITEM, "oxygen_tank", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> ObsidianCore = registerCommonMaterials(ZeroingITEM, "obsidian_core", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> HasteCore = registerCommonMaterials(ZeroingITEM, "haste_core", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> AmethystRadar = registerCommonMaterials(
      ZeroingITEM, "amethyst_radar", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> Scabbord = registerCommonMaterials(ZeroingITEM, "scabbord", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> ShulkerPendant = registerCommonMaterials(
      ZeroingITEM, "shulker_pendant", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> RedstoneGenerator = registerCommonMaterials(
      ZeroingITEM, "redstone_generator", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> EnderRod = registerCommonMaterials(ZeroingITEM, "ender_rod", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> AmethystRod = registerCommonMaterials(ZeroingITEM, "amethyst_rod", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> NetherStarRod = registerCommonMaterials(
      ZeroingITEM, "nether_star_rod", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> GoldBambooStick = registerCommonMaterials(
      ZeroingITEM, "gold_bamboo_stick", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> SlimyVine = registerCommonMaterials(ZeroingITEM, "slimy_vine", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> FloatingThreads = registerCommonMaterials(
      ZeroingITEM, "floating_threads", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> SpreadingRoots = registerCommonMaterials(
      ZeroingITEM, "spreading_roots", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> GoldenSilk = registerCommonMaterials(ZeroingITEM, "golden_silk", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> BoneIngot = registerCommonMaterials(ZeroingITEM, "bone_ingot", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> DevouringStoneVine = registerCommonMaterials(
      ZeroingITEM, "devouring_stone_vine", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> GlassShard = registerCommonMaterials(ZeroingITEM, "glass_shard", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> RottenFleshIngot = registerCommonMaterials(
      ZeroingITEM, "rotten_flesh_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> WitherBoneIngot = registerCommonMaterials(
      ZeroingITEM, "wither_bone_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> TidalIngot = registerCommonMaterials(ZeroingITEM, "tidal_ingot", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> SacrificeStone = registerCommonMaterials(
      ZeroingITEM, "sacrifice_stone", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> BokushuuIngot = registerCommonMaterials(
      ZeroingITEM, "bokushuu_ingot", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> bokuka_ingot = registerCommonMaterials(ZeroingITEM, "bokuka_ingot", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> RennshiIngot = registerCommonMaterials(ZeroingITEM, "rennshi_ingot", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> BlazeIngot = registerCommonMaterials(ZeroingITEM, "blaze_ingot", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> BlueIceIngot = registerCommonMaterials(ZeroingITEM, "blue_ice_ingot", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> ElectroChargedIngot = registerCommonMaterials(
      ZeroingITEM, "electro_charged_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> WitherIngot = registerCommonMaterials(ZeroingITEM, "wither_ingot", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> DragonBreathIngot = registerCommonMaterials(
      ZeroingITEM, "dragon_breath_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> FakeManyullynIngot = registerCommonMaterials(
      ZeroingITEM, "fake_manyullyn_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> FakeHepatizonIngot = registerCommonMaterials(
      ZeroingITEM, "fake_hepatizon_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> FakeRoseGoldIngot = registerCommonMaterials(
      ZeroingITEM, "fake_rose_gold_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> FakePigIronIngot = registerCommonMaterials(
      ZeroingITEM, "fake_pig_iron_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> FakeRoseGoldenSilk = registerCommonMaterials(
      ZeroingITEM, "fake_rose_golden_silk", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> FakeSilkyCloth = registerCommonMaterials(
      ZeroingITEM, "fake_silky_cloth", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> FakeAlumiteIngot = registerCommonMaterials(
      ZeroingITEM, "fake_alumite_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> CopperMoney = registerCommonMaterials(
      ZeroingITEM, "copper_money", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> IronMoney = registerCommonMaterials(ZeroingITEM, "iron_money", () -> new TooltipItem(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> GoldMoney = registerCommonMaterials(ZeroingITEM, "gold_money", () -> new TooltipItem(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> DiamondMoney = registerCommonMaterials(
      ZeroingITEM, "diamond_money", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> NetheriteMoney = registerCommonMaterials(
      ZeroingITEM, "netherite_money", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> MODULAR_IronStaff = IronSpellITEM.register("modular_mmt_iron_staff", ModularIronStaff::new);
   public static final DeferredHolder<Item, ? extends Item> TetraIronStaff = registerCommonMaterials(
      IronSpellITEM, "tetra_iron_staff", () -> new Item(new Properties().stacksTo(1).fireResistant())
   );
   public static final DeferredHolder<Item, ? extends Item> EmptyArcaneIngot = registerCommonMaterials(
      IronSpellITEM, "empty_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> FireArcaneIngot = registerCommonMaterials(
      IronSpellITEM, "fire_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> IceArcaneIngot = registerCommonMaterials(
      IronSpellITEM, "ice_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> LightningArcaneIngot = registerCommonMaterials(
      IronSpellITEM, "lightning_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> EvocationArcaneIngot = registerCommonMaterials(
      IronSpellITEM, "evocation_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> HolyArcaneIngot = registerCommonMaterials(
      IronSpellITEM, "holy_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> BloodArcaneIngot = registerCommonMaterials(
      IronSpellITEM, "blood_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> EnderArcaneIngot = registerCommonMaterials(
      IronSpellITEM, "ender_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> NatureArcaneIngot = registerCommonMaterials(
      IronSpellITEM, "nature_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> EldritchArcaneIngot = registerCommonMaterials(
      IronSpellITEM, "eldritch_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> ArcaneArcaneIngot = registerCommonMaterials(
      IronSpellITEM, "arcane_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> CooldownArcaneIngot = registerCommonMaterials(
      IronSpellITEM, "cooldown_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> ProtectionArcaneIngot = registerCommonMaterials(
      IronSpellITEM, "protection_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> SoundArcaneIngot = registerCommonMaterials(
      IronSpellAfITEM, "sound_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> AquaArcaneIngot = registerCommonMaterials(
      IronSpellToITEM, "aqua_arcane_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> FireMagicCloth = registerCommonMaterials(
      IronSpellITEM, "fire_magic_cloth", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> IceMagicCloth = registerCommonMaterials(
      IronSpellITEM, "ice_magic_cloth", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> LightningMagicCloth = registerCommonMaterials(
      IronSpellITEM, "lightning_magic_cloth", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> EvocationMagicCloth = registerCommonMaterials(
      IronSpellITEM, "evocation_magic_cloth", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> HolyMagicCloth = registerCommonMaterials(
      IronSpellITEM, "holy_magic_cloth", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> BloodMagicCloth = registerCommonMaterials(
      IronSpellITEM, "blood_magic_cloth", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> EnderMagicCloth = registerCommonMaterials(
      IronSpellITEM, "ender_magic_cloth", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> NatureMagicCloth = registerCommonMaterials(
      IronSpellITEM, "nature_magic_cloth", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> EldritchMagicCloth = registerCommonMaterials(
      IronSpellITEM, "eldritch_magic_cloth", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> SoundMagicCloth = registerCommonMaterials(
      IronSpellAfITEM, "sound_magic_cloth", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> AquaMagicCloth = registerCommonMaterials(
      IronSpellToITEM, "aqua_magic_cloth", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> AbyssalIngot = registerCommonMaterials(
      CataclysmITEM, "abyssal_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> AbyssalCore = registerCommonMaterials(CataclysmITEM, "abyssal_core", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> IgnitiumCore = registerCommonMaterials(
      CataclysmITEM, "ignitium_core", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> CursiumCore = registerCommonMaterials(CataclysmITEM, "cursium_core", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> HarbingerCore = registerCommonMaterials(
      CataclysmITEM, "harbinger_core", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> StormCore = registerCommonMaterials(CataclysmITEM, "storm_core", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> StormIngot = registerCommonMaterials(CataclysmITEM, "storm_ingot", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> FireDragonsteelCore = registerCommonMaterials(
      IceAndFireITEM, "fire_dragonsteel_core", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> IceDragonsteelCore = registerCommonMaterials(
      IceAndFireITEM, "ice_dragonsteel_core", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> LightningDragonsteelCore = registerCommonMaterials(
      IceAndFireITEM, "lightning_dragonsteel_core", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> FireDragonBone = registerCommonMaterials(
      IceAndFireITEM, "fire_dragonbone", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> IceDragonBone = registerCommonMaterials(
      IceAndFireITEM, "ice_dragonbone", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> LightningDragonBone = registerCommonMaterials(
      IceAndFireITEM, "lightning_dragonbone", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> GhostCore = registerCommonMaterials(IceAndFireITEM, "ghost_core", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> MonstrousCore = registerCommonMaterials(CataclysmITEM, "monstrous_core", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> EvilCore = registerCommonMaterials(EnigmaticlegacyITEM, "evil_core", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> EtheriumCore = registerCommonMaterials(
      EnigmaticlegacyITEM, "etherium_core", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> ExtinctionCore = registerCommonMaterials(
      AlexsCavesITEM, "extinction_core", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> AbyssalOceanIngot = registerCommonMaterials(
      AlexsCavesITEM, "abyssal_ocean_ingot", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> RadiationAbsorptionCore = registerCommonMaterials(
      AlexsCavesITEM, "radiation_absorption_core", () -> new Item(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> HostilityCore = registerCommonMaterials(L2ITEM, "hostility_core", () -> new Item(new Properties().stacksTo(64)));
   public static final DeferredHolder<Item, ? extends Item> AttainmentPoint = registerCommonMaterials(
      ArkNightsITEM, "attainment_point", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> RhodesIslandStandardIngot = registerCommonMaterials(
      ArkNightsITEM, "rhodes_island_standard_ingot", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> RosmontisIngot = registerCommonMaterials(
      ArkNightsITEM, "rosmontis_ingot", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> FrostNovaIngot = registerCommonMaterials(
      ArkNightsITEM, "frost_nova_ingot", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> GunKnightPatriotIngot = registerCommonMaterials(
      ArkNightsITEM, "gun_knight_patriot_ingot", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> PatriotIngot = registerCommonMaterials(
      ArkNightsITEM, "patriot_ingot", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> PursuerIngot = registerCommonMaterials(
      ArkNightsITEM, "pursuer_ingot", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> ProofOfVictoryRosmontis = registerCommonMaterials(
      ArkNightsITEM, "proof_of_victory_rosmontis", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> ProofOfVictoryFrostNova = registerCommonMaterials(
      ArkNightsITEM, "proof_of_victory_frost_nova", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> ProofOfVictoryGunKnightPatriot = registerCommonMaterials(
      ArkNightsITEM, "proof_of_victory_gun_knight_patriot", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> ProofOfVictoryPatriot = registerCommonMaterials(
      ArkNightsITEM, "proof_of_victory_patriot", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static final DeferredHolder<Item, ? extends Item> ProofOfVictoryPursuer = registerCommonMaterials(
      ArkNightsITEM, "proof_of_victory_pursuer", () -> new TooltipItem(new Properties().stacksTo(64))
   );
   public static DeferredHolder<Item, ? extends Item> TetraGoetyWandItem;

   public static DeferredHolder<Item, ? extends Item> registerCommonMaterials(DeferredRegister<Item> register, String name, Supplier<? extends Item> sup) {
      DeferredHolder<Item, ? extends Item> object = register.register(name, sup);
      CommonItem.add(object);
      return object;
   }

   public static void register(IEventBus bus) {
      ZeroingITEM.register(bus);
      if (ModList.get().isLoaded("torchesbecomesunlight")) {
         ArkNightsITEM.register(bus);
      }

      if (ModList.get().isLoaded("goety")) {
         GoetyITEM.register(bus);
         TetraGoetyWandItem = registerCommonMaterials(GoetyITEM, "tetra_dark_wand", () -> new TooltipItem(new Properties().stacksTo(1).fireResistant()));
      }

      if (ModList.get().isLoaded("irons_spellbooks")) {
         IronSpellITEM.register(bus);
      }

      if (ModList.get().isLoaded("traveloptics")) {
         IronSpellToITEM.register(bus);
      }

      if (ModList.get().isLoaded("familiarslib")) {
         IronSpellAfITEM.register(bus);
      }

      if (ModList.get().isLoaded("cataclysm")) {
         CataclysmITEM.register(bus);
      }

      if (ModList.get().isLoaded("iceandfire")) {
         IceAndFireITEM.register(bus);
      }

      if (ModList.get().isLoaded("enigmaticlegacy")) {
         EnigmaticlegacyITEM.register(bus);
      }

      if (ModList.get().isLoaded("alexscaves") || ModList.get().isLoaded("alexscavesup")) {
         AlexsCavesITEM.register(bus);
      }

      if (ModList.get().isLoaded("l2complements")) {
         L2ITEM.register(bus);
      }
   }
}
