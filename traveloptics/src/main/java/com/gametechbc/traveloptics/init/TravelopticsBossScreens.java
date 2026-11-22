package com.gametechbc.traveloptics.init;

import com.gametechbc.traveloptics.api.boss_screen.BossScreenData;
import com.gametechbc.traveloptics.shaders.LunarTideBackdrop;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TravelopticsBossScreens {
   private static final Map<String, BossScreenData> BOSS_SCREENS = new HashMap<>();

   public static void register(BossScreenData screenData) {
      BOSS_SCREENS.put(screenData.getBossRegistryKey(), screenData);
   }

   public static BossScreenData get(String key) {
      return BOSS_SCREENS.get(key);
   }

   public static boolean has(String key) {
      return BOSS_SCREENS.containsKey(key);
   }

   public static void registerAll() {
      BossScreenData nightwardenScreen = BossScreenData.builder("nightwarden_boss")
         .colorTheme(TravelopticsGUIColorThemes.NIGHTWARDEN)
         .bossName(Component.translatable("boss_screen.traveloptics.nightwarden.name"))
         .bossTitle(Component.translatable("boss_screen.traveloptics.nightwarden.title"))
         .lore(Component.translatable("boss_screen.traveloptics.nightwarden.lore"))
         .bossImage(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/bosses/nightwarden.png"), 869, 478, 0.6F, -100, 10)
         .suggestions(
            Component.translatable("boss_screen.traveloptics.nightwarden.suggestion.1"),
            Component.translatable("boss_screen.traveloptics.nightwarden.suggestion.2"),
            Component.translatable("boss_screen.traveloptics.nightwarden.suggestion.3")
         )
         .difficultyOption(
            Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.normal"),
            0,
            List.of(
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.normal_bonus.1"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.normal_bonus.2")
            )
         )
         .difficultyOption(
            Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.hard"),
            1,
            List.of(
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.hard_bonus.1"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.hard_bonus.2"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.hard_bonus.3"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.hard_bonus.4"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.hard_bonus.5"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.hard_bonus.6"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.hard_bonus.7")
            )
         )
         .difficultyOption(
            Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.overdose"),
            2,
            List.of(
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.overdose_bonus.1"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.overdose_bonus.2"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.overdose_bonus.3"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.overdose_bonus.4"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.overdose_bonus.5"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.overdose_bonus.6"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.overdose_bonus.7"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.overdose_bonus.8"),
               Component.translatable("boss_screen.traveloptics.nightwarden.difficulty.overdose_bonus.9")
            )
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.general.eclipse_attacks.title"),
            Component.translatable("boss_screen.traveloptics.general.eclipse_attacks.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.nightwarden.advanced_info.phase_system.title"),
            Component.translatable("boss_screen.traveloptics.nightwarden.advanced_info.phase_system.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.nightwarden.advanced_info.adaptation.title"),
            Component.translatable("boss_screen.traveloptics.nightwarden.advanced_info.adaptation.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.nightwarden.advanced_info.resurgence_counter.title"),
            Component.translatable("boss_screen.traveloptics.nightwarden.advanced_info.resurgence_counter.desc")
         )
         .addSpoilerAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.nightwarden.advanced_info.combo_spin_dodge.title"),
            Component.translatable("boss_screen.traveloptics.nightwarden.advanced_info.combo_spin_dodge.desc")
         )
         .addSpoilerAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.nightwarden.advanced_info.clone_ambush.title"),
            Component.translatable("boss_screen.traveloptics.nightwarden.advanced_info.clone_ambush.desc")
         )
         .addSpoilerAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.nightwarden.advanced_info.shear_of_the_stars.title"),
            Component.translatable("boss_screen.traveloptics.nightwarden.advanced_info.shear_of_the_stars.desc")
         )
         .addSpoilerAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.nightwarden.advanced_info.supernova_phase.title"),
            Component.translatable("boss_screen.traveloptics.nightwarden.advanced_info.supernova_phase.desc")
         )
         .requiredItem(new ItemStack((ItemLike)TravelopticsItems.EXCRUCIS.get()))
         .reward(new ItemStack((ItemLike)ItemRegistry.ARCANE_ESSENCE.get()), BossScreenData.RewardRarity.NORMAL)
         .reward(new ItemStack((ItemLike)ItemRegistry.BLANK_RUNE.get()), BossScreenData.RewardRarity.UNCOMMON)
         .reward(new ItemStack((ItemLike)ItemRegistry.INK_LEGENDARY.get()), BossScreenData.RewardRarity.LEGENDARY)
         .reward(new ItemStack((ItemLike)TravelopticsItems.WITHERED_EXCRUCIS.get()), BossScreenData.RewardRarity.EPIC)
         .reward(new ItemStack((ItemLike)TravelopticsItems.CRADLE_OF_WILL.get()), BossScreenData.RewardRarity.LEGENDARY)
         .reward(new ItemStack((ItemLike)TravelopticsItems.STELLOTHORN.get()), BossScreenData.RewardRarity.LEGENDARY)
         .reward(new ItemStack((ItemLike)TravelopticsItems.MUSIC_DISC_NIGHTWARDEN.get()), BossScreenData.RewardRarity.LEGENDARY)
         .build();
      register(nightwardenScreen);
      BossScreenData zaevorathScreen = BossScreenData.builder("zaevorath_boss")
         .colorTheme(TravelopticsGUIColorThemes.ZAEVORATH)
         .bossName(Component.translatable("boss_screen.traveloptics.zaevorath.name"))
         .bossTitle(Component.translatable("boss_screen.traveloptics.zaevorath.title"))
         .lore(Component.translatable("boss_screen.traveloptics.zaevorath.lore"))
         .backdrop(LunarTideBackdrop.zaevorathUI())
         .bossImage(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/bosses/zaevorath.png"), 528, 776, 0.45F, 60, -25)
         .suggestions(
            Component.translatable("boss_screen.traveloptics.zaevorath.suggestion.1"),
            Component.translatable("boss_screen.traveloptics.zaevorath.suggestion.2"),
            Component.translatable("boss_screen.traveloptics.zaevorath.suggestion.3")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.general.loot_protection.title"),
            Component.translatable("boss_screen.traveloptics.general.loot_protection.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.general.status_prevention.title"),
            Component.translatable("boss_screen.traveloptics.general.status_prevention_res.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.general.eclipse_attacks.title"),
            Component.translatable("boss_screen.traveloptics.general.eclipse_attacks.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.general.jump_attacks.title"),
            Component.translatable("boss_screen.traveloptics.general.jump_attacks.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.phase_system.title"),
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.phase_system.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.elemental_shield.title"),
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.elemental_shield.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.shield_layer.title"),
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.shield_layer.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.general.elemental_debuffs.title"),
            Component.translatable("boss_screen.traveloptics.general.elemental_debuffs.desc")
         )
         .addSpoilerAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.elemental_ultimates.title"),
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.elemental_ultimates.desc")
         )
         .addSpoilerAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.feast.title"),
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.feast.desc")
         )
         .addSpoilerAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.burrowed_strike.title"),
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.burrowed_strike.desc")
         )
         .requiredItem(new ItemStack(Items.SWEET_BERRIES), 20)
         .reward(new ItemStack((ItemLike)ItemRegistry.ARCANE_ESSENCE.get()), BossScreenData.RewardRarity.NORMAL)
         .reward(new ItemStack((ItemLike)ItemRegistry.BLANK_RUNE.get()), BossScreenData.RewardRarity.UNCOMMON)
         .reward(new ItemStack((ItemLike)ItemRegistry.INK_LEGENDARY.get()), BossScreenData.RewardRarity.LEGENDARY)
         .reward(new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_WEAPON_PARTS.get()), BossScreenData.RewardRarity.LEGENDARY)
         .reward(new ItemStack((ItemLike)TravelopticsItems.SCALE_OF_RUINED_REVERIE.get()), BossScreenData.RewardRarity.LEGENDARY)
         .reward(new ItemStack((ItemLike)TravelopticsItems.DORSAL_OF_RUINED_REVERIE.get()), BossScreenData.RewardRarity.LEGENDARY)
         .reward(new ItemStack((ItemLike)TravelopticsItems.LAMENT_OF_THE_MOON.get()), BossScreenData.RewardRarity.LEGENDARY)
         .reward(new ItemStack((ItemLike)TravelopticsItems.RECKONING_OF_THE_ETERNAL_HUNGER.get()), BossScreenData.RewardRarity.LEGENDARY)
         .build();
      register(zaevorathScreen);
      BossScreenData snowFoxScreen = BossScreenData.builder("snow_fox")
         .colorTheme(TravelopticsGUIColorThemes.SNOWFOX)
         .bossName(Component.translatable("boss_screen.traveloptics.zaevorath.name"))
         .bossTitle(Component.translatable("boss_screen.traveloptics.zaevorath.title"))
         .lore(Component.translatable("boss_screen.traveloptics.zaevorath.lore"))
         .backdrop(LunarTideBackdrop.zaevorathUI())
         .bossImage(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/bosses/snow_fox.png"), 365, 455, 0.6F, 60, -7)
         .suggestions(
            Component.translatable("boss_screen.traveloptics.zaevorath.suggestion.1"),
            Component.translatable("boss_screen.traveloptics.zaevorath.suggestion.2"),
            Component.translatable("boss_screen.traveloptics.zaevorath.suggestion.3")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.general.loot_protection.title"),
            Component.translatable("boss_screen.traveloptics.general.loot_protection.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.general.status_prevention.title"),
            Component.translatable("boss_screen.traveloptics.general.status_prevention_res.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.general.eclipse_attacks.title"),
            Component.translatable("boss_screen.traveloptics.general.eclipse_attacks.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.general.jump_attacks.title"),
            Component.translatable("boss_screen.traveloptics.general.jump_attacks.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.phase_system.title"),
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.phase_system.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.elemental_shield.title"),
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.elemental_shield.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.shield_layer.title"),
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.shield_layer.desc")
         )
         .addAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.general.elemental_debuffs.title"),
            Component.translatable("boss_screen.traveloptics.general.elemental_debuffs.desc")
         )
         .addSpoilerAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.elemental_ultimates.title"),
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.elemental_ultimates.desc")
         )
         .addSpoilerAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.feast.title"),
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.feast.desc")
         )
         .addSpoilerAdvancedInfo(
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.burrowed_strike.title"),
            Component.translatable("boss_screen.traveloptics.zaevorath.advanced_info.burrowed_strike.desc")
         )
         .requiredItem(new ItemStack(Items.SWEET_BERRIES), 20)
         .reward(new ItemStack((ItemLike)ItemRegistry.ARCANE_ESSENCE.get()), BossScreenData.RewardRarity.NORMAL)
         .reward(new ItemStack((ItemLike)ItemRegistry.BLANK_RUNE.get()), BossScreenData.RewardRarity.UNCOMMON)
         .reward(new ItemStack((ItemLike)ItemRegistry.INK_LEGENDARY.get()), BossScreenData.RewardRarity.LEGENDARY)
         .reward(new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_WEAPON_PARTS.get()), BossScreenData.RewardRarity.LEGENDARY)
         .reward(new ItemStack((ItemLike)TravelopticsItems.SCALE_OF_RUINED_REVERIE.get()), BossScreenData.RewardRarity.LEGENDARY)
         .reward(new ItemStack((ItemLike)TravelopticsItems.DORSAL_OF_RUINED_REVERIE.get()), BossScreenData.RewardRarity.LEGENDARY)
         .reward(new ItemStack((ItemLike)TravelopticsItems.LAMENT_OF_THE_MOON.get()), BossScreenData.RewardRarity.LEGENDARY)
         .reward(new ItemStack((ItemLike)TravelopticsItems.RECKONING_OF_THE_ETERNAL_HUNGER.get()), BossScreenData.RewardRarity.LEGENDARY)
         .build();
      register(snowFoxScreen);
   }
}
