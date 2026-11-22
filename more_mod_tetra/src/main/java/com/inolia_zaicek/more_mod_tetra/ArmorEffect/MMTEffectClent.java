package com.inolia_zaicek.more_mod_tetra.ArmorEffect;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatFormat;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatFormat;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectEfficiency;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterDecimalSingle;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterMultiValue;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class MMTEffectClent {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      addSingleBar(
         EffectGuiStats.concept_of_reverse_Effect, "more_mod_tetra.effect.concept_of_reverse.name", "more_mod_tetra.effect.concept_of_reverse.tooltip", 10
      );
      addSingleBar(EffectGuiStats.gather_ore_Effect, "more_mod_tetra.effect.gather_ore.name", "more_mod_tetra.effect.gather_ore.tooltip", 1);
      addSingleBar(
         EffectGuiStats.immortalers_delight_gas_poison_Effect,
         "more_mod_tetra.effect.immortalers_delight_gas_poison.name",
         "more_mod_tetra.effect.immortalers_delight_gas_poison.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.immortalers_delight_incandescence_Effect,
         "more_mod_tetra.effect.immortalers_delight_incandescence.name",
         "more_mod_tetra.effect.immortalers_delight_incandescence.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.immortalers_delight_moon_bright_Effect,
         "more_mod_tetra.effect.immortalers_delight_moon_bright.name",
         "more_mod_tetra.effect.immortalers_delight_moon_bright.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.damage_adaptation_Effect, "more_mod_tetra.effect.damage_adaptation.name", "more_mod_tetra.effect.damage_adaptation.tooltip", 10
      );
      addSingleBar(EffectGuiStats.fake_kinetic_Effect, "more_mod_tetra.effect.fake_kinetic.name", "more_mod_tetra.effect.fake_kinetic.tooltip", 1);
      addSingleBar(EffectGuiStats.concept_of_death_Effect, "more_mod_tetra.effect.concept_of_death.name", "more_mod_tetra.effect.concept_of_death.tooltip", 10);
      addMultiBar(EffectGuiStats.pure_Effect, "more_mod_tetra.effect.pure.name", "more_mod_tetra.effect.pure.tooltip", 10);
      addMultiBar(EffectGuiStats.erase_Effect, "more_mod_tetra.effect.erase.name", "more_mod_tetra.effect.erase.tooltip", 10);
      addMultiBar(EffectGuiStats.wave_blade_Effect, "more_mod_tetra.effect.wave_blade.name", "more_mod_tetra.effect.wave_blade.tooltip", 200);
      addMultiBar(EffectGuiStats.gathering_power_Effect, "more_mod_tetra.effect.gathering_power.name", "more_mod_tetra.effect.gathering_power.tooltip", 100);
      addMultiBar(EffectGuiStats.temp_hp_Effect, "more_mod_tetra.effect.temp_hp.name", "more_mod_tetra.effect.temp_hp.tooltip", 4);
      addMultiBar(
         EffectGuiStats.attack_proficiency_Effect, "more_mod_tetra.effect.attack_proficiency.name", "more_mod_tetra.effect.attack_proficiency.tooltip", 200
      );
      addMultiBar(EffectGuiStats.killaura_Effect, "more_mod_tetra.effect.killaura.name", "more_mod_tetra.effect.killaura.tooltip", 10);
      addMultiBar(EffectGuiStats.concept_of_guard_Effect, "more_mod_tetra.effect.concept_of_guard.name", "more_mod_tetra.effect.concept_of_guard.tooltip", 10);
      addMultiBar(EffectGuiStats.concept_of_blade_Effect, "more_mod_tetra.effect.concept_of_blade.name", "more_mod_tetra.effect.concept_of_blade.tooltip", 10);
      addMultiBar(EffectGuiStats.concept_of_sword_Effect, "more_mod_tetra.effect.concept_of_sword.name", "more_mod_tetra.effect.concept_of_sword.tooltip", 10);
      addMultiBar(EffectGuiStats.concept_of_soul_Effect, "more_mod_tetra.effect.concept_of_soul.name", "more_mod_tetra.effect.concept_of_soul.tooltip", 10);
      addMultiBar(EffectGuiStats.concept_of_life_Effect, "more_mod_tetra.effect.concept_of_life.name", "more_mod_tetra.effect.concept_of_life.tooltip", 10);
      addMultiBar(
         EffectGuiStats.concept_of_element_Effect, "more_mod_tetra.effect.concept_of_element.name", "more_mod_tetra.effect.concept_of_element.tooltip", 10
      );
      addMultiBar(
         EffectGuiStats.concept_of_substance_Effect,
         "more_mod_tetra.effect.concept_of_substance.name",
         "more_mod_tetra.effect.concept_of_substance.tooltip",
         10
      );
      addMultiBar(EffectGuiStats.concept_of_order_Effect, "more_mod_tetra.effect.concept_of_order.name", "more_mod_tetra.effect.concept_of_order.tooltip", 10);
      addMultiBar(
         EffectGuiStats.ritualOfHolyGuardEffect, "more_mod_tetra.effect.ritual_of_holy_guard.name", "more_mod_tetra.effect.ritual_of_holy_guard.tooltip", 50
      );
      addMultiBar(EffectGuiStats.white_scabbard_Effect, "more_mod_tetra.effect.white_scabbard.name", "more_mod_tetra.effect.white_scabbard.tooltip", 50);
      addMultiBar(EffectGuiStats.enchanting_edge_Effect, "more_mod_tetra.effect.enchanting_edge.name", "more_mod_tetra.effect.enchanting_edge.tooltip", 100);
      addMultiBar(EffectGuiStats.experience_edge_Effect, "more_mod_tetra.effect.experience_edge.name", "more_mod_tetra.effect.experience_edge.tooltip", 100);
      addMultiBar(EffectGuiStats.damage_buffering_Effect, "more_mod_tetra.effect.damage_buffering.name", "more_mod_tetra.effect.damage_buffering.tooltip", 100);
      addMultiBar(EffectGuiStats.white_quiver_Effect, "more_mod_tetra.effect.white_quiver.name", "more_mod_tetra.effect.white_quiver.tooltip", 50);
      addMultiBar(EffectGuiStats.white_bag_Effect, "more_mod_tetra.effect.white_bag.name", "more_mod_tetra.effect.white_bag.tooltip", 50);
      addMultiBar(
         EffectGuiStats.goety_soul_cost_discount_Effect,
         "more_mod_tetra.effect.goety_soul_cost_discount.name",
         "more_mod_tetra.effect.goety_soul_cost_discount.tooltip",
         5
      );
      addMultiBar(
         EffectGuiStats.goety_soul_focus_potency_Effect,
         "more_mod_tetra.effect.goety_soul_focus_potency.name",
         "more_mod_tetra.effect.goety_soul_focus_potency.tooltip",
         5
      );
      addMultiBar(
         EffectGuiStats.curios_goety_soul_cost_discount_Effect,
         "more_mod_tetra.effect.curios_goety_soul_cost_discount.name",
         "more_mod_tetra.effect.curios_goety_soul_cost_discount.tooltip",
         10
      );
      addMultiBar(
         EffectGuiStats.curios_goety_soul_focus_potency_Effect,
         "more_mod_tetra.effect.curios_goety_soul_focus_potency.name",
         "more_mod_tetra.effect.curios_goety_soul_focus_potency.tooltip",
         10
      );
      addSingleBar(EffectGuiStats.ignitium_suit_Effect, "more_mod_tetra.effect.ignitium_suit.name", "more_mod_tetra.effect.ignitium_suit.tooltip", 12);
      addMultiBar(EffectGuiStats.ignitium_suit_Effect, "more_mod_tetra.effect.ignitium_suit.name", "more_mod_tetra.effect.ignitium_suit.tooltip", 100);
      addSingleBar(EffectGuiStats.cursium_feet_Effect, "more_mod_tetra.effect.cursium_feet.name", "more_mod_tetra.effect.cursium_feet.tooltip", 24);
      addSingleBar(EffectGuiStats.cursium_legs_Effect, "more_mod_tetra.effect.cursium_legs.name", "more_mod_tetra.effect.cursium_legs.tooltip", 10);
      addSingleBar(EffectGuiStats.cursium_head_Effect, "more_mod_tetra.effect.cursium_head.name", "more_mod_tetra.effect.cursium_head.tooltip", 10);
      addSingleBar(EffectGuiStats.cursium_chest_Effect, "more_mod_tetra.effect.cursium_chest.name", "more_mod_tetra.effect.cursium_chest.tooltip", 100);
      addMultiBar(
         EffectGuiStats.armor_critical_strike_Effect,
         "more_mod_tetra.effect.armor_critical_strike.name",
         "more_mod_tetra.effect.armor_critical_strike.tooltip",
         100
      );
      addSingleBar(EffectGuiStats.armor_sturdy_Effect, "more_mod_tetra.effect.armor_sturdy.name", "more_mod_tetra.effect.armor_sturdy.tooltip", 10);
      addSingleBar(EffectGuiStats.armor_tenacity_Effect, "more_mod_tetra.effect.armor_tenacity.name", "more_mod_tetra.effect.armor_tenacity.tooltip", 100);
      addSingleBar(EffectGuiStats.armor_heal_Effect, "more_mod_tetra.effect.armor_heal.name", "more_mod_tetra.effect.armor_heal.tooltip", 10);
      addSingleBar(EffectGuiStats.armor_revival_Effect, "more_mod_tetra.effect.armor_revival.name", "more_mod_tetra.effect.armor_revival.tooltip", 10);
      addSingleBar(
         EffectGuiStats.arthropods_protection_Effect,
         "more_mod_tetra.effect.arthropods_protection.name",
         "more_mod_tetra.effect.arthropods_protection.tooltip",
         100
      );
      addSingleBar(
         EffectGuiStats.undead_protection_Effect, "more_mod_tetra.effect.undead_protection.name", "more_mod_tetra.effect.undead_protection.tooltip", 100
      );
      addSingleBar(
         EffectGuiStats.armor_complete_form_Effect, "more_mod_tetra.effect.armor_complete_form.name", "more_mod_tetra.effect.armor_complete_form.tooltip", 100
      );
      addSingleBar(EffectGuiStats.armor_thorns_Effect, "more_mod_tetra.effect.armor_thorns.name", "more_mod_tetra.effect.armor_thorns.tooltip", 10);
      addSingleBar(EffectGuiStats.magic_thorns_Effect, "more_mod_tetra.effect.magic_thorns.name", "more_mod_tetra.effect.magic_thorns.tooltip", 10);
      addSingleBar(EffectGuiStats.lightning_thorns_Effect, "more_mod_tetra.effect.lightning_thorns.name", "more_mod_tetra.effect.lightning_thorns.tooltip", 100);
      addSingleBar(EffectGuiStats.fire_thorns_Effect, "more_mod_tetra.effect.fire_thorns.name", "more_mod_tetra.effect.fire_thorns.tooltip", 100);
      addSingleBar(EffectGuiStats.freeze_thorns_Effect, "more_mod_tetra.effect.freeze_thorns.name", "more_mod_tetra.effect.freeze_thorns.tooltip", 100);
      addSingleBar(EffectGuiStats.wither_thorns_Effect, "more_mod_tetra.effect.wither_thorns.name", "more_mod_tetra.effect.wither_thorns.tooltip", 100);
      addSingleBar(
         EffectGuiStats.dragon_breath_thorns_Effect,
         "more_mod_tetra.effect.dragon_breath_thorns.name",
         "more_mod_tetra.effect.dragon_breath_thorns.tooltip",
         100
      );
      addSingleBar(EffectGuiStats.flawless_attack_Effect, "more_mod_tetra.effect.flawless_attack.name", "more_mod_tetra.effect.flawless_attack.tooltip", 100);
      addSingleBar(
         EffectGuiStats.flawless_protection_Effect, "more_mod_tetra.effect.flawless_protection.name", "more_mod_tetra.effect.flawless_protection.tooltip", 100
      );
      addSingleBar(EffectGuiStats.ride_skill_Effect, "more_mod_tetra.effect.ride_skill.name", "more_mod_tetra.effect.ride_skill.tooltip", 100);
      addSingleBar(
         EffectGuiStats.dolphins_grace_buff_Effect, "more_mod_tetra.effect.dolphins_grace_buff.name", "more_mod_tetra.effect.dolphins_grace_buff.tooltip", 1
      );
      addSingleBar(EffectGuiStats.saturation_buff_Effect, "more_mod_tetra.effect.saturation_buff.name", "more_mod_tetra.effect.saturation_buff.tooltip", 1);
      addSingleBar(
         EffectGuiStats.hero_of_the_village_buff_Effect,
         "more_mod_tetra.effect.hero_of_the_village_buff.name",
         "more_mod_tetra.effect.hero_of_the_village_buff.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.luck_buff_Effect, "more_mod_tetra.effect.luck_buff.name", "more_mod_tetra.effect.luck_buff.tooltip", 1);
      addSingleBar(EffectGuiStats.speed_buff_Effect, "more_mod_tetra.effect.speed_buff.name", "more_mod_tetra.effect.speed_buff.tooltip", 1);
      addSingleBar(
         EffectGuiStats.fire_resistance_buff_Effect, "more_mod_tetra.effect.fire_resistance_buff.name", "more_mod_tetra.effect.fire_resistance_buff.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.slow_falling_buff_Effect, "more_mod_tetra.effect.slow_falling_buff.name", "more_mod_tetra.effect.slow_falling_buff.tooltip", 1
      );
      addSingleBar(EffectGuiStats.haste_buff_Effect, "more_mod_tetra.effect.haste_buff.name", "more_mod_tetra.effect.haste_buff.tooltip", 1);
      addSingleBar(EffectGuiStats.resistance_buff_Effect, "more_mod_tetra.effect.resistance_buff.name", "more_mod_tetra.effect.resistance_buff.tooltip", 1);
      addSingleBar(EffectGuiStats.strength_buff_Effect, "more_mod_tetra.effect.strength_buff.name", "more_mod_tetra.effect.strength_buff.tooltip", 1);
      addSingleBar(
         EffectGuiStats.regeneration_buff_Effect, "more_mod_tetra.effect.regeneration_buff.name", "more_mod_tetra.effect.regeneration_buff.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.invisibility_buff_Effect, "more_mod_tetra.effect.invisibility_buff.name", "more_mod_tetra.effect.invisibility_buff.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curiosProjectileTrackingEffect,
         "more_mod_tetra.effect.curios_projectile_tracking.name",
         "more_mod_tetra.effect.curios_projectile_tracking.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.turning_stone_into_gold_Effect,
         "more_mod_tetra.effect.turning_stone_into_gold.name",
         "more_mod_tetra.effect.turning_stone_into_gold.tooltip",
         50
      );
      addSingleBar(
         EffectGuiStats.projectileTrackingEffect, "more_mod_tetra.effect.projectile_tracking.name", "more_mod_tetra.effect.projectile_tracking.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.goety_soul_repair_Effect, "more_mod_tetra.effect.goety_soul_repair.name", "more_mod_tetra.effect.goety_soul_repair.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.goety_soul_absorb_Effect, "more_mod_tetra.effect.goety_soul_absorb.name", "more_mod_tetra.effect.goety_soul_absorb.tooltip", 1
      );
      addSingleBar(EffectGuiStats.goety_acid_venom_Effect, "more_mod_tetra.effect.goety_acid_venom.name", "more_mod_tetra.effect.goety_acid_venom.tooltip", 5);
      addSingleBar(EffectGuiStats.goety_ally_vex_Effect, "more_mod_tetra.effect.goety_ally_vex.name", "more_mod_tetra.effect.goety_ally_vex.tooltip", 50);
      addSingleBar(
         EffectGuiStats.goety_soul_extract_Effect, "more_mod_tetra.effect.goety_soul_extract.name", "more_mod_tetra.effect.goety_soul_extract.tooltip", 100
      );
      addSingleBar(EffectGuiStats.goety_soul_edge_Effect, "more_mod_tetra.effect.goety_soul_edge.name", "more_mod_tetra.effect.goety_soul_edge.tooltip", 10);
      addSingleBar(EffectGuiStats.goety_soul_burst_Effect, "more_mod_tetra.effect.goety_soul_burst.name", "more_mod_tetra.effect.goety_soul_burst.tooltip", 50);
      addSingleBar(EffectGuiStats.ars_mana_regen_Effect, "more_mod_tetra.effect.ars_mana_regen.name", "more_mod_tetra.effect.ars_mana_regen.tooltip", 1);
      addSingleBar(EffectGuiStats.ars_spell_damage_Effect, "more_mod_tetra.effect.ars_spell_damage.name", "more_mod_tetra.effect.ars_spell_damage.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_ars_mana_regen_Effect,
         "more_mod_tetra.effect.curios_ars_mana_regen.name",
         "more_mod_tetra.effect.curios_ars_mana_regen.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_ars_spell_damage_Effect,
         "more_mod_tetra.effect.curios_ars_spell_damage.name",
         "more_mod_tetra.effect.curios_ars_spell_damage.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.irons_spellbooks_oakskin_Effect,
         "more_mod_tetra.effect.irons_spellbooks_oakskin.name",
         "more_mod_tetra.effect.irons_spellbooks_oakskin.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_irons_spellbooks_oakskin_Effect,
         "more_mod_tetra.effect.curios_irons_spellbooks_oakskin.name",
         "more_mod_tetra.effect.curios_irons_spellbooks_oakskin.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.irons_spellbooks_true_invisibility_Effect,
         "more_mod_tetra.effect.irons_spellbooks_true_invisibility.name",
         "more_mod_tetra.effect.irons_spellbooks_true_invisibility.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_irons_spellbooks_true_invisibility_Effect,
         "more_mod_tetra.effect.curios_irons_spellbooks_true_invisibility.name",
         "more_mod_tetra.effect.curios_irons_spellbooks_true_invisibility.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.youkaishomecoming_unconscious_Effect,
         "more_mod_tetra.effect.youkaishomecoming_unconscious.name",
         "more_mod_tetra.effect.youkaishomecoming_unconscious.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_youkaishomecoming_unconscious_Effect,
         "more_mod_tetra.effect.curios_youkaishomecoming_unconscious.name",
         "more_mod_tetra.effect.curios_youkaishomecoming_unconscious.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.youkaishomecoming_caffeinated_Effect,
         "more_mod_tetra.effect.youkaishomecoming_caffeinated.name",
         "more_mod_tetra.effect.youkaishomecoming_caffeinated.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_youkaishomecoming_caffeinated_Effect,
         "more_mod_tetra.effect.curios_youkaishomecoming_caffeinated.name",
         "more_mod_tetra.effect.curios_youkaishomecoming_caffeinated.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.youkaishomecoming_tea_polyphenols_Effect,
         "more_mod_tetra.effect.youkaishomecoming_tea_polyphenols.name",
         "more_mod_tetra.effect.youkaishomecoming_tea_polyphenols.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_youkaishomecoming_tea_polyphenols_Effect,
         "more_mod_tetra.effect.curios_youkaishomecoming_tea_polyphenols.name",
         "more_mod_tetra.effect.curios_youkaishomecoming_tea_polyphenols.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.youkaishomecoming_youkaified_Effect,
         "more_mod_tetra.effect.youkaishomecoming_youkaified.name",
         "more_mod_tetra.effect.youkaishomecoming_youkaified.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_youkaishomecoming_youkaified_Effect,
         "more_mod_tetra.effect.curios_youkaishomecoming_youkaified.name",
         "more_mod_tetra.effect.curios_youkaishomecoming_youkaified.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.youkaishomecoming_youkaifying_Effect,
         "more_mod_tetra.effect.youkaishomecoming_youkaifying.name",
         "more_mod_tetra.effect.youkaishomecoming_youkaifying.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_youkaishomecoming_youkaifying_Effect,
         "more_mod_tetra.effect.curios_youkaishomecoming_youkaifying.name",
         "more_mod_tetra.effect.curios_youkaishomecoming_youkaifying.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_climbing_Effect, "more_mod_tetra.effect.goety_climbing.name", "more_mod_tetra.effect.goety_climbing.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_climbing_Effect,
         "more_mod_tetra.effect.curios_goety_climbing.name",
         "more_mod_tetra.effect.curios_goety_climbing.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_explosive_Effect, "more_mod_tetra.effect.goety_explosive.name", "more_mod_tetra.effect.goety_explosive.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_explosive_Effect,
         "more_mod_tetra.effect.curios_goety_explosive.name",
         "more_mod_tetra.effect.curios_goety_explosive.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_swift_swim_Effect, "more_mod_tetra.effect.goety_swift_swim.name", "more_mod_tetra.effect.goety_swift_swim.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_swift_swim_Effect,
         "more_mod_tetra.effect.curios_goety_swift_swim.name",
         "more_mod_tetra.effect.curios_goety_swift_swim.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_frog_leg_Effect, "more_mod_tetra.effect.goety_frog_leg.name", "more_mod_tetra.effect.goety_frog_leg.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_frog_leg_Effect,
         "more_mod_tetra.effect.curios_goety_frog_leg.name",
         "more_mod_tetra.effect.curios_goety_frog_leg.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.goety_flame_hands_Effect, "more_mod_tetra.effect.goety_flame_hands.name", "more_mod_tetra.effect.goety_flame_hands.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curios_goety_flame_hands_Effect,
         "more_mod_tetra.effect.curios_goety_flame_hands.name",
         "more_mod_tetra.effect.curios_goety_flame_hands.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.goety_venomous_hands_Effect, "more_mod_tetra.effect.goety_venomous_hands.name", "more_mod_tetra.effect.goety_venomous_hands.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curios_goety_venomous_hands_Effect,
         "more_mod_tetra.effect.curios_goety_venomous_hands.name",
         "more_mod_tetra.effect.curios_goety_venomous_hands.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_repulsive_Effect, "more_mod_tetra.effect.goety_repulsive.name", "more_mod_tetra.effect.goety_repulsive.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_repulsive_Effect,
         "more_mod_tetra.effect.curios_goety_repulsive.name",
         "more_mod_tetra.effect.curios_goety_repulsive.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_fiery_aura_Effect, "more_mod_tetra.effect.goety_fiery_aura.name", "more_mod_tetra.effect.goety_fiery_aura.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_fiery_aura_Effect,
         "more_mod_tetra.effect.curios_goety_fiery_aura.name",
         "more_mod_tetra.effect.curios_goety_fiery_aura.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.goety_frosty_aura_Effect, "more_mod_tetra.effect.goety_frosty_aura.name", "more_mod_tetra.effect.goety_frosty_aura.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curios_goety_frosty_aura_Effect,
         "more_mod_tetra.effect.curios_goety_frosty_aura.name",
         "more_mod_tetra.effect.curios_goety_frosty_aura.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.goety_photosynthesis_Effect, "more_mod_tetra.effect.goety_photosynthesis.name", "more_mod_tetra.effect.goety_photosynthesis.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curios_goety_photosynthesis_Effect,
         "more_mod_tetra.effect.curios_goety_photosynthesis.name",
         "more_mod_tetra.effect.curios_goety_photosynthesis.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_insight_Effect, "more_mod_tetra.effect.goety_insight.name", "more_mod_tetra.effect.goety_insight.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_insight_Effect, "more_mod_tetra.effect.curios_goety_insight.name", "more_mod_tetra.effect.curios_goety_insight.tooltip", 1
      );
      addSingleBar(EffectGuiStats.goety_fortunate_Effect, "more_mod_tetra.effect.goety_fortunate.name", "more_mod_tetra.effect.goety_fortunate.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_fortunate_Effect,
         "more_mod_tetra.effect.curios_goety_fortunate.name",
         "more_mod_tetra.effect.curios_goety_fortunate.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_bottling_Effect, "more_mod_tetra.effect.goety_bottling.name", "more_mod_tetra.effect.goety_bottling.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_bottling_Effect,
         "more_mod_tetra.effect.curios_goety_bottling.name",
         "more_mod_tetra.effect.curios_goety_bottling.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_radiance_Effect, "more_mod_tetra.effect.goety_radiance.name", "more_mod_tetra.effect.goety_radiance.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_radiance_Effect,
         "more_mod_tetra.effect.curios_goety_radiance.name",
         "more_mod_tetra.effect.curios_goety_radiance.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_deflective_Effect, "more_mod_tetra.effect.goety_deflective.name", "more_mod_tetra.effect.goety_deflective.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_deflective_Effect,
         "more_mod_tetra.effect.curios_goety_deflective.name",
         "more_mod_tetra.effect.curios_goety_deflective.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_leeching_Effect, "more_mod_tetra.effect.goety_leeching.name", "more_mod_tetra.effect.goety_leeching.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_leeching_Effect,
         "more_mod_tetra.effect.curios_goety_leeching.name",
         "more_mod_tetra.effect.curios_goety_leeching.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_swirling_Effect, "more_mod_tetra.effect.goety_swirling.name", "more_mod_tetra.effect.goety_swirling.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_swirling_Effect,
         "more_mod_tetra.effect.curios_goety_swirling.name",
         "more_mod_tetra.effect.curios_goety_swirling.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_shielding_Effect, "more_mod_tetra.effect.goety_shielding.name", "more_mod_tetra.effect.goety_shielding.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_shielding_Effect,
         "more_mod_tetra.effect.curios_goety_shielding.name",
         "more_mod_tetra.effect.curios_goety_shielding.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_rallying_Effect, "more_mod_tetra.effect.goety_rallying.name", "more_mod_tetra.effect.goety_rallying.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_goety_rallying_Effect,
         "more_mod_tetra.effect.curios_goety_rallying.name",
         "more_mod_tetra.effect.curios_goety_rallying.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.goety_gravity_pulse_Effect, "more_mod_tetra.effect.goety_gravity_pulse.name", "more_mod_tetra.effect.goety_gravity_pulse.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curios_goety_gravity_pulse_Effect,
         "more_mod_tetra.effect.curios_goety_gravity_pulse.name",
         "more_mod_tetra.effect.curios_goety_gravity_pulse.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.attack_glowing_buff_Effect, "more_mod_tetra.effect.attack_glowing_buff.name", "more_mod_tetra.effect.attack_glowing_buff.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.l2complements_curse_clear_Effect,
         "more_mod_tetra.effect.l2complements_curse_clear.name",
         "more_mod_tetra.effect.l2complements_curse_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_l2complements_curse_clear_Effect,
         "more_mod_tetra.effect.curios_l2complements_curse_clear.name",
         "more_mod_tetra.effect.curios_l2complements_curse_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.l2complements_flame_clear_Effect,
         "more_mod_tetra.effect.l2complements_flame_clear.name",
         "more_mod_tetra.effect.l2complements_flame_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_l2complements_flame_clear_Effect,
         "more_mod_tetra.effect.curios_l2complements_flame_clear.name",
         "more_mod_tetra.effect.curios_l2complements_flame_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.l2complements_frozen_clear_Effect,
         "more_mod_tetra.effect.l2complements_frozen_clear.name",
         "more_mod_tetra.effect.l2complements_frozen_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_l2complements_frozen_clear_Effect,
         "more_mod_tetra.effect.curios_l2complements_frozen_clear.name",
         "more_mod_tetra.effect.curios_l2complements_frozen_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.goety_cursed_clear_Effect, "more_mod_tetra.effect.goety_cursed_clear.name", "more_mod_tetra.effect.goety_cursed_clear.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curios_goety_cursed_clear_Effect,
         "more_mod_tetra.effect.curios_goety_cursed_clear.name",
         "more_mod_tetra.effect.curios_goety_cursed_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.goety_plunge_clear_Effect, "more_mod_tetra.effect.goety_plunge_clear.name", "more_mod_tetra.effect.goety_plunge_clear.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curios_goety_plunge_clear_Effect,
         "more_mod_tetra.effect.curios_goety_plunge_clear.name",
         "more_mod_tetra.effect.curios_goety_plunge_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.goety_crippled_clear_Effect, "more_mod_tetra.effect.goety_crippled_clear.name", "more_mod_tetra.effect.goety_crippled_clear.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curios_goety_crippled_clear_Effect,
         "more_mod_tetra.effect.curios_goety_crippled_clear.name",
         "more_mod_tetra.effect.curios_goety_crippled_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.chapter_of_yuusha_3_core_voidification_clear_Effect,
         "more_mod_tetra.effect.chapter_of_yuusha_3_core_voidification_clear.name",
         "more_mod_tetra.effect.chapter_of_yuusha_3_core_voidification_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_chapter_of_yuusha_3_core_voidification_clear_Effect,
         "more_mod_tetra.effect.curios_chapter_of_yuusha_3_core_voidification_clear.name",
         "more_mod_tetra.effect.curios_chapter_of_yuusha_3_core_voidification_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.goety_burn_hex_clear_Effect, "more_mod_tetra.effect.goety_burn_hex_clear.name", "more_mod_tetra.effect.goety_burn_hex_clear.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curios_goety_burn_hex_clear_Effect,
         "more_mod_tetra.effect.curios_goety_burn_hex_clear.name",
         "more_mod_tetra.effect.curios_goety_burn_hex_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.goety_sapped_clear_Effect, "more_mod_tetra.effect.goety_sapped_clear.name", "more_mod_tetra.effect.goety_sapped_clear.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curios_goety_sapped_clear_Effect,
         "more_mod_tetra.effect.curios_goety_sapped_clear.name",
         "more_mod_tetra.effect.curios_goety_sapped_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.goety_freezing_clear_Effect, "more_mod_tetra.effect.goety_freezing_clear.name", "more_mod_tetra.effect.goety_freezing_clear.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curios_goety_freezing_clear_Effect,
         "more_mod_tetra.effect.curios_goety_freezing_clear.name",
         "more_mod_tetra.effect.curios_goety_freezing_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.alexscaves_magnetizing_clear_Effect,
         "more_mod_tetra.effect.alexscaves_magnetizing_clear.name",
         "more_mod_tetra.effect.alexscaves_magnetizing_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_alexscaves_magnetizing_clear_Effect,
         "more_mod_tetra.effect.curios_alexscaves_magnetizing_clear.name",
         "more_mod_tetra.effect.curios_alexscaves_magnetizing_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.alexscaves_irradiated_clear_Effect,
         "more_mod_tetra.effect.alexscaves_irradiated_clear.name",
         "more_mod_tetra.effect.alexscaves_irradiated_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_alexscaves_irradiated_clear_Effect,
         "more_mod_tetra.effect.curios_alexscaves_irradiated_clear.name",
         "more_mod_tetra.effect.curios_alexscaves_irradiated_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.aether_inebriation_clear_Effect,
         "more_mod_tetra.effect.aether_inebriation_clear.name",
         "more_mod_tetra.effect.aether_inebriation_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_aether_inebriation_clear_Effect,
         "more_mod_tetra.effect.curios_aether_inebriation_clear.name",
         "more_mod_tetra.effect.curios_aether_inebriation_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.cataclysm_blazing_brand_clear_Effect,
         "more_mod_tetra.effect.cataclysm_blazing_brand_clear.name",
         "more_mod_tetra.effect.cataclysm_blazing_brand_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_cataclysm_blazing_brand_clear_Effect,
         "more_mod_tetra.effect.curios_cataclysm_blazing_brand_clear.name",
         "more_mod_tetra.effect.curios_cataclysm_blazing_brand_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.cataclysm_curse_of_desert_clear_Effect,
         "more_mod_tetra.effect.cataclysm_curse_of_desert_clear.name",
         "more_mod_tetra.effect.cataclysm_curse_of_desert_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_cataclysm_curse_of_desert_clear_Effect,
         "more_mod_tetra.effect.curios_cataclysm_curse_of_desert_clear.name",
         "more_mod_tetra.effect.curios_cataclysm_curse_of_desert_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.born_in_chaos_v1_bone_fracture_clear_Effect,
         "more_mod_tetra.effect.born_in_chaos_v1_bone_fracture_clear.name",
         "more_mod_tetra.effect.born_in_chaos_v1_bone_fracture_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_born_in_chaos_v1_bone_fracture_clear_Effect,
         "more_mod_tetra.effect.curios_born_in_chaos_v1_bone_fracture_clear.name",
         "more_mod_tetra.effect.curios_born_in_chaos_v1_bone_fracture_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.born_in_chaos_v1_intoxicating_decoction_clear_Effect,
         "more_mod_tetra.effect.born_in_chaos_v1_intoxicating_decoction_clear.name",
         "more_mod_tetra.effect.born_in_chaos_v1_intoxicating_decoction_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_born_in_chaos_v1_intoxicating_decoction_clear_Effect,
         "more_mod_tetra.effect.curios_born_in_chaos_v1_intoxicating_decoction_clear.name",
         "more_mod_tetra.effect.curios_born_in_chaos_v1_intoxicating_decoction_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.born_in_chaos_v1_magic_depletion_clear_Effect,
         "more_mod_tetra.effect.born_in_chaos_v1_magic_depletion_clear.name",
         "more_mod_tetra.effect.born_in_chaos_v1_magic_depletion_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_born_in_chaos_v1_magic_depletion_clear_Effect,
         "more_mod_tetra.effect.curios_born_in_chaos_v1_magic_depletion_clear.name",
         "more_mod_tetra.effect.curios_born_in_chaos_v1_magic_depletion_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.born_in_chaos_v1_myiasis_clear_Effect,
         "more_mod_tetra.effect.born_in_chaos_v1_myiasis_clear.name",
         "more_mod_tetra.effect.born_in_chaos_v1_myiasis_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_born_in_chaos_v1_myiasis_clear_Effect,
         "more_mod_tetra.effect.curios_born_in_chaos_v1_myiasis_clear.name",
         "more_mod_tetra.effect.curios_born_in_chaos_v1_myiasis_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.born_in_chaos_v1_rotten_smell_clear_Effect,
         "more_mod_tetra.effect.born_in_chaos_v1_rotten_smell_clear.name",
         "more_mod_tetra.effect.born_in_chaos_v1_rotten_smell_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_born_in_chaos_v1_rotten_smell_clear_Effect,
         "more_mod_tetra.effect.curios_born_in_chaos_v1_rotten_smell_clear.name",
         "more_mod_tetra.effect.curios_born_in_chaos_v1_rotten_smell_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.apotheosis_grievous_clear_Effect,
         "more_mod_tetra.effect.apotheosis_grievous_clear.name",
         "more_mod_tetra.effect.apotheosis_grievous_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_apotheosis_grievous_clear_Effect,
         "more_mod_tetra.effect.curios_apotheosis_grievous_clear.name",
         "more_mod_tetra.effect.curios_apotheosis_grievous_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.apotheosis_bleeding_clear_Effect,
         "more_mod_tetra.effect.apotheosis_bleeding_clear.name",
         "more_mod_tetra.effect.apotheosis_bleeding_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_apotheosis_bleeding_clear_Effect,
         "more_mod_tetra.effect.curios_apotheosis_bleeding_clear.name",
         "more_mod_tetra.effect.curios_apotheosis_bleeding_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.apotheosis_sundering_clear_Effect,
         "more_mod_tetra.effect.apotheosis_sundering_clear.name",
         "more_mod_tetra.effect.apotheosis_sundering_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_apotheosis_sundering_clear_Effect,
         "more_mod_tetra.effect.curios_apotheosis_sundering_clear.name",
         "more_mod_tetra.effect.curios_apotheosis_sundering_clear.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.alexsmobs_mosquito_repellent_Effect,
         "more_mod_tetra.effect.alexsmobs_mosquito_repellent.name",
         "more_mod_tetra.effect.alexsmobs_mosquito_repellent.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_alexsmobs_mosquito_repellent_Effect,
         "more_mod_tetra.effect.curios_alexsmobs_mosquito_repellent.name",
         "more_mod_tetra.effect.curios_alexsmobs_mosquito_repellent.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.quark_resilience_Effect, "more_mod_tetra.effect.quark_resilience.name", "more_mod_tetra.effect.quark_resilience.tooltip", 1);
      addSingleBar(
         EffectGuiStats.curios_quark_resilience_Effect,
         "more_mod_tetra.effect.curios_quark_resilience.name",
         "more_mod_tetra.effect.curios_quark_resilience.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.alexsmobs_bug_pheromones_Effect,
         "more_mod_tetra.effect.alexsmobs_bug_pheromones.name",
         "more_mod_tetra.effect.alexsmobs_bug_pheromones.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_alexsmobs_bug_pheromones_Effect,
         "more_mod_tetra.effect.curios_alexsmobs_bug_pheromones.name",
         "more_mod_tetra.effect.curios_alexsmobs_bug_pheromones.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.alexsmobs_mosquito_repellent_Effect,
         "more_mod_tetra.effect.alexsmobs_mosquito_repellent.name",
         "more_mod_tetra.effect.alexsmobs_mosquito_repellent.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_alexsmobs_mosquito_repellent_Effect,
         "more_mod_tetra.effect.curios_alexsmobs_mosquito_repellent.name",
         "more_mod_tetra.effect.curios_alexsmobs_mosquito_repellent.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.alexsmobs_clinging_Effect, "more_mod_tetra.effect.alexsmobs_clinging.name", "more_mod_tetra.effect.alexsmobs_clinging.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curios_alexsmobs_clinging_Effect,
         "more_mod_tetra.effect.curios_alexsmobs_clinging.name",
         "more_mod_tetra.effect.curios_alexsmobs_clinging.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.alexsmobs_knockback_resistance_Effect,
         "more_mod_tetra.effect.alexsmobs_knockback_resistance.name",
         "more_mod_tetra.effect.alexsmobs_knockback_resistance.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_alexsmobs_knockback_resistance_Effect,
         "more_mod_tetra.effect.curios_alexsmobs_knockback_resistance.name",
         "more_mod_tetra.effect.curios_alexsmobs_knockback_resistance.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.alexsmobs_soulsteal_Effect, "more_mod_tetra.effect.alexsmobs_soulsteal.name", "more_mod_tetra.effect.alexsmobs_soulsteal.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curios_alexsmobs_soulsteal_Effect,
         "more_mod_tetra.effect.curios_alexsmobs_soulsteal.name",
         "more_mod_tetra.effect.curios_alexsmobs_soulsteal.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.alexscaves_deepsight_Effect, "more_mod_tetra.effect.alexscaves_deepsight.name", "more_mod_tetra.effect.alexscaves_deepsight.tooltip", 1
      );
      addSingleBar(
         EffectGuiStats.curios_alexscaves_deepsight_Effect,
         "more_mod_tetra.effect.curios_alexscaves_deepsight.name",
         "more_mod_tetra.effect.curios_alexscaves_deepsight.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.cataclysm_blessing_of_amethyst_Effect,
         "more_mod_tetra.effect.cataclysm_blessing_of_amethyst.name",
         "more_mod_tetra.effect.cataclysm_blessing_of_amethyst.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_cataclysm_blessing_of_amethyst_Effect,
         "more_mod_tetra.effect.curios_cataclysm_blessing_of_amethyst.name",
         "more_mod_tetra.effect.curios_cataclysm_blessing_of_amethyst.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.goety_soul_spell_cooldown_Effect,
         "more_mod_tetra.effect.goety_soul_spell_cooldown.name",
         "more_mod_tetra.effect.goety_soul_spell_cooldown.tooltip",
         10
      );
      addSingleBar(
         EffectGuiStats.curios_goety_soul_spell_cooldown_Effect,
         "more_mod_tetra.effect.curios_goety_soul_spell_cooldown.name",
         "more_mod_tetra.effect.curios_goety_soul_spell_cooldown.tooltip",
         10
      );
      addSingleBar(EffectGuiStats.orders_Effect, "more_mod_tetra.effect.orders.name", "more_mod_tetra.effect.orders.tooltip", 100);
      addSingleBar(
         EffectGuiStats.white_minecraft_weakness_attack_Effect,
         "more_mod_tetra.effect.white_minecraft_weakness_attack.name",
         "more_mod_tetra.effect.white_minecraft_weakness_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_minecraft_poison_attack_Effect,
         "more_mod_tetra.effect.white_minecraft_poison_attack.name",
         "more_mod_tetra.effect.white_minecraft_poison_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_goety_cursed_attack_Effect,
         "more_mod_tetra.effect.white_goety_cursed_attack.name",
         "more_mod_tetra.effect.white_goety_cursed_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_minecraft_levitation_attack_Effect,
         "more_mod_tetra.effect.white_minecraft_levitation_attack.name",
         "more_mod_tetra.effect.white_minecraft_levitation_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_minecraft_slowness_attack_Effect,
         "more_mod_tetra.effect.white_minecraft_slowness_attack.name",
         "more_mod_tetra.effect.white_minecraft_slowness_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_minecraft_wither_attack_Effect,
         "more_mod_tetra.effect.white_minecraft_wither_attack.name",
         "more_mod_tetra.effect.white_minecraft_wither_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_minecraft_glowing_attack_Effect,
         "more_mod_tetra.effect.white_minecraft_glowing_attack.name",
         "more_mod_tetra.effect.white_minecraft_glowing_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_minecraft_blindness_attack_Effect,
         "more_mod_tetra.effect.white_minecraft_blindness_attack.name",
         "more_mod_tetra.effect.white_minecraft_blindness_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_goety_freezing_attack_Effect,
         "more_mod_tetra.effect.white_goety_freezing_attack.name",
         "more_mod_tetra.effect.white_goety_freezing_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_goety_sapped_attack_Effect,
         "more_mod_tetra.effect.white_goety_sapped_attack.name",
         "more_mod_tetra.effect.white_goety_sapped_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_goety_wane_attack_Effect,
         "more_mod_tetra.effect.white_goety_wane_attack.name",
         "more_mod_tetra.effect.white_goety_wane_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_goety_busted_attack_Effect,
         "more_mod_tetra.effect.white_goety_busted_attack.name",
         "more_mod_tetra.effect.white_goety_busted_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_goety_ender_ground_attack_Effect,
         "more_mod_tetra.effect.white_goety_ender_ground_attack.name",
         "more_mod_tetra.effect.white_goety_ender_ground_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_goety_plunge_attack_Effect,
         "more_mod_tetra.effect.white_goety_plunge_attack.name",
         "more_mod_tetra.effect.white_goety_plunge_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_goety_flammable_attack_Effect,
         "more_mod_tetra.effect.white_goety_flammable_attack.name",
         "more_mod_tetra.effect.white_goety_flammable_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_goety_wild_rage_attack_Effect,
         "more_mod_tetra.effect.white_goety_wild_rage_attack.name",
         "more_mod_tetra.effect.white_goety_wild_rage_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_goety_acid_venom_attack_Effect,
         "more_mod_tetra.effect.white_goety_acid_venom_attack.name",
         "more_mod_tetra.effect.white_goety_acid_venom_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_goety_tangled_attack_Effect,
         "more_mod_tetra.effect.white_goety_tangled_attack.name",
         "more_mod_tetra.effect.white_goety_tangled_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.curios_goety_doom_clear_Effect,
         "more_mod_tetra.effect.curios_goety_doom_clear.name",
         "more_mod_tetra.effect.curios_goety_doom_clear.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.goety_doom_clear_Effect, "more_mod_tetra.effect.goety_doom_clear.name", "more_mod_tetra.effect.goety_doom_clear.tooltip", 1);
      addSingleBar(
         EffectGuiStats.white_goety_void_touched_attack_Effect,
         "more_mod_tetra.effect.white_goety_void_touched_attack.name",
         "more_mod_tetra.effect.white_goety_void_touched_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_rend_3_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_rend_3_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_rend_3_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_rend_4_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_rend_4_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_rend_4_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_rend_5_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_rend_5_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_rend_5_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_rend_6_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_rend_6_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_rend_6_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_rend_7_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_rend_7_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_rend_7_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_rend_8_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_rend_8_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_rend_8_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_rend_9_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_rend_9_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_rend_9_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_rend_10_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_rend_10_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_rend_10_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_rend_11_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_rend_11_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_rend_11_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_rend_12_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_rend_12_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_rend_12_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_rend_13_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_rend_13_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_rend_13_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_blight_1_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_blight_1_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_blight_1_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_blight_2_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_blight_2_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_blight_2_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_blight_3_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_blight_3_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_blight_3_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_blight_4_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_blight_4_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_blight_4_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_blight_5_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_blight_5_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_blight_5_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_blight_6_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_blight_6_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_blight_6_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_blight_7_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_blight_7_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_blight_7_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_irons_spellbooks_blight_8_attack_Effect,
         "more_mod_tetra.effect.white_irons_spellbooks_blight_8_attack.name",
         "more_mod_tetra.effect.white_irons_spellbooks_blight_8_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_attributeslib_bleeding_attack_Effect,
         "more_mod_tetra.effect.white_attributeslib_bleeding_attack.name",
         "more_mod_tetra.effect.white_attributeslib_bleeding_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_attributeslib_sundering_attack_Effect,
         "more_mod_tetra.effect.white_attributeslib_sundering_attack.name",
         "more_mod_tetra.effect.white_attributeslib_sundering_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_attributeslib_grievous_attack_Effect,
         "more_mod_tetra.effect.white_attributeslib_grievous_attack.name",
         "more_mod_tetra.effect.white_attributeslib_grievous_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_cataclysm_blazing_brand_attack_Effect,
         "more_mod_tetra.effect.white_cataclysm_blazing_brand_attack.name",
         "more_mod_tetra.effect.white_cataclysm_blazing_brand_attack.tooltip",
         1
      );
      addSingleBar(
         EffectGuiStats.white_cataclysm_abyssal_curse_attack_Effect,
         "more_mod_tetra.effect.white_cataclysm_abyssal_curse_attack.name",
         "more_mod_tetra.effect.white_cataclysm_abyssal_curse_attack.tooltip",
         1
      );
      addSingleBar(EffectGuiStats.titan_slayer_Effect, "more_mod_tetra.effect.titan_slayer.name", "more_mod_tetra.effect.titan_slayer.tooltip", 100);
      addSingleBar(
         EffectGuiStats.command_block_book_Effect, "more_mod_tetra.effect.command_block_book.name", "more_mod_tetra.effect.command_block_book.tooltip", 100
      );
   }

   private static void addSingleBar(ItemEffect effect, String name, String tooltip, int max) {
      IStatGetter getter = new StatGetterEffectLevel(effect, 1.0);
      GuiStatBar bar = new GuiStatBar(
         0, 0, 59, name, 0.0, (double)max, false, false, false, getter, LabelGetterBasic.integerLabel, new TooltipGetterDecimalSingle(tooltip, getter)
      );
      WorkbenchStatsGui.addBar(bar);
      HoloStatsGui.addBar(bar);
   }

   private static void addMultiBar(ItemEffect effect, String name, String tooltip, int max) {
      IStatGetter levelGetter = new StatGetterEffectLevel(effect, 1.0);
      IStatGetter effGetter = new StatGetterEffectEfficiency(effect, 1.0);
      IStatGetter[] getters = new IStatGetter[]{levelGetter, effGetter};
      IStatFormat[] formats = new IStatFormat[]{StatFormat.noDecimal, StatFormat.noDecimal};
      GuiStatBar bar = new GuiStatBar(
         0,
         0,
         59,
         name,
         0.0,
         (double)max,
         false,
         false,
         false,
         levelGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterMultiValue(tooltip, getters, formats)
      );
      WorkbenchStatsGui.addBar(bar);
      HoloStatsGui.addBar(bar);
   }
}
