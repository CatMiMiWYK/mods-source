package com.gametechbc.traveloptics.jei;

import com.gametechbc.traveloptics.init.TravelopticsItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

@mezz.jei.api.JeiPlugin
public class JeiPlugin implements IModPlugin {
   public ResourceLocation getPluginUid() {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "jei_plugin");
   }

   public void registerRecipes(IRecipeRegistration registration) {
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.OBSIDIAN_BOOKSHELF.get()),
         new Component[]{Component.translatable("item.traveloptics.obsidian_bookshelf.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ELDRITCH_UPGRADE_ORB.get()),
         new Component[]{Component.translatable("item.traveloptics.eldritch_upgrade_orb.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.TITANLORD_SCEPTER.get()), new Component[]{Component.translatable("item.traveloptics.titanlord_scepter.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.TITANLORD_SCEPTER_RETRO.get()),
         new Component[]{Component.translatable("item.traveloptics.titanlord_scepter_retro.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.TITANLORD_SCEPTER_TECTONIC.get()),
         new Component[]{Component.translatable("item.traveloptics.titanlord_scepter_tectonic.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.WAND_OF_FINAL_LIGHT.get()),
         new Component[]{Component.translatable("item.traveloptics.wand_of_final_light.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.STAFF_OF_THE_STORM_EMPRESS.get()),
         new Component[]{Component.translatable("item.traveloptics.staff_of_the_storm_empress.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.CHRONICLES_OF_THE_FIRELORD.get()),
         new Component[]{Component.translatable("item.traveloptics.chronicles_of_the_firelord.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.TOME_OF_ABYSSAL_FLORA.get()),
         new Component[]{Component.translatable("item.traveloptics.tome_of_abyssal_flora.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ARCHIVE_OF_ABYSSAL_SECRETS.get()),
         new Component[]{Component.translatable("item.traveloptics.archive_of_abyssal_secrets.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.THE_ACCUSED_CODEX.get()), new Component[]{Component.translatable("item.traveloptics.the_accused_codex.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.GUIDE_TO_WATERY_WHISPERS.get()),
         new Component[]{Component.translatable("item.traveloptics.guide_to_watery_whispers.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.CODEX_OF_THE_CRUSHING_DEPTHS.get()),
         new Component[]{Component.translatable("item.traveloptics.codex_of_the_crushing_depths.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ABYSSAL_SPELLWEAVE_INGOT.get()),
         new Component[]{Component.translatable("item.traveloptics.abyssal_spellweave_ingot.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.VOID_SPELLWEAVE_INGOT.get()),
         new Component[]{Component.translatable("item.traveloptics.void_spellweave_ingot.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.VERDANT_SPELLWEAVE_INGOT.get()),
         new Component[]{Component.translatable("item.traveloptics.verdant_spellweave_ingot.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.TECTONIC_INGOT.get()), new Component[]{Component.translatable("item.traveloptics.tectonic_ingot.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.PYRO_SPELLWEAVE_INGOT.get()),
         new Component[]{Component.translatable("item.traveloptics.pyro_spellweave_ingot.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.TREMOR_CORE.get()), new Component[]{Component.translatable("item.traveloptics.tremor_core.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ABYSSAL_TENTACLE.get()), new Component[]{Component.translatable("item.traveloptics.abyssal_tentacle.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.DESERT_JEWEL_FRAGMENT.get()),
         new Component[]{Component.translatable("item.traveloptics.desert_jewel_fragment.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.FLAME_TEMPERED_HANDGUARD.get()),
         new Component[]{Component.translatable("item.traveloptics.flame_tempered_handguard.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.KYREXI_CLAWS.get()), new Component[]{Component.translatable("item.traveloptics.kyrexi_claws.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.LAST_GLOW.get()), new Component[]{Component.translatable("item.traveloptics.last_glow.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ECHO_WINGLET.get()), new Component[]{Component.translatable("item.traveloptics.echo_winglet.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.PLASMA_POWER_CELL.get()), new Component[]{Component.translatable("item.traveloptics.plasma_power_cell.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.DARKNESS_CLOTH.get()), new Component[]{Component.translatable("item.traveloptics.darkness_cloth.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.DARK_GEM_OF_THE_LIVING_VOID.get()),
         new Component[]{Component.translatable("item.traveloptics.dark_gem_of_the_living_void.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.MUSIC_DISC_169.get()), new Component[]{Component.translatable("item.traveloptics.music_disc_169.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.HULLBREAKER_SCALES.get()),
         new Component[]{Component.translatable("item.traveloptics.hullbreaker_scales.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.RESONANT_SCRAP.get()), new Component[]{Component.translatable("item.traveloptics.resonant_scrap.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.END_ERUPTION_BOMB_ITEM.get()),
         new Component[]{Component.translatable("item.traveloptics.end_eruption_bomb.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.VOID_MANUSCRIPT.get()), new Component[]{Component.translatable("item.traveloptics.void_manuscript.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.VOID_MANUSCRIPT.get()), new Component[]{Component.translatable("item.traveloptics.void_manuscript.guide2")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.CRADLE_OF_WILL.get()), new Component[]{Component.translatable("item.traveloptics.cradle_of_will.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ANCIENT_METAL_WEAPON_PARTS.get()),
         new Component[]{Component.translatable("item.traveloptics.ancient_metal_weapon_parts.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SHATTERED_HYDROCHARGE_BRACELET.get()),
         new Component[]{Component.translatable("item.traveloptics.shattered_hydrocharge_bracelet.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.FROSTED_CRYOSTORM_BRACELET.get()),
         new Component[]{Component.translatable("item.traveloptics.frosted_cryostorm_bracelet.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.MECHANIZED_CATALYST.get()),
         new Component[]{Component.translatable("item.traveloptics.mechanized_catalyst.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.NEODYMIUM_INFUSED_MECHANIZED_CATALYST.get()),
         new Component[]{Component.translatable("item.traveloptics.neodymium_infused_mechanized_catalyst.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SPECTRAL_SPELL_SLOT_UPGRADE.get()),
         new Component[]{Component.translatable("item.traveloptics.spectral_spell_slot_upgrade.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SANCTIFIED_SPELL_SLOT_UPGRADE.get()),
         new Component[]{Component.translatable("item.traveloptics.sanctified_spell_slot_upgrade.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.FLAMES_OF_ELDRITCH.get()),
         new Component[]{Component.translatable("item.traveloptics.flames_of_eldritch.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ABYSSAL_TIDECALLER.get()),
         new Component[]{Component.translatable("item.traveloptics.abyssal_tidecaller.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SCOURGE_OF_THE_SANDS.get()),
         new Component[]{Component.translatable("item.traveloptics.scourge_of_the_sands.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.THORNS_OF_OBLIVION.get()),
         new Component[]{Component.translatable("item.traveloptics.thorns_of_oblivion.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.HARBINGERS_WRATH.get()), new Component[]{Component.translatable("item.traveloptics.harbingers_wrath.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.VOIDSTRIKE_REAPER.get()), new Component[]{Component.translatable("item.traveloptics.voidstrike_reaper.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.CURSED_WRAITHBLADE.get()),
         new Component[]{Component.translatable("item.traveloptics.cursed_wraithblade.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.MECHANIZED_WRAITHBLADE.get()),
         new Component[]{Component.translatable("item.traveloptics.mechanized_wraithblade.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.THE_OBLITERATOR.get()), new Component[]{Component.translatable("item.traveloptics.the_obliterator.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.INFERNAL_DEVASTATOR.get()),
         new Component[]{Component.translatable("item.traveloptics.infernal_devastator.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.GAUNTLET_OF_EXTINCTION.get()),
         new Component[]{Component.translatable("item.traveloptics.gauntlet_of_extinction.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.STELLOTHORN.get()), new Component[]{Component.translatable("item.traveloptics.stellothorn.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ETERNAL_MAELSTROM_TRIDENT.get()),
         new Component[]{Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.GALENIC_POLARIZER.get()), new Component[]{Component.translatable("item.traveloptics.galenic_polarizer.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.CHARGED_SANDS.get()), new Component[]{Component.translatable("item.traveloptics.charged_sands.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.AETHERIAL_DESPAIR_RING.get()),
         new Component[]{Component.translatable("item.traveloptics.aetherial_despair_ring.desc")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.AETHERIAL_DESPAIR_RING.get()),
         new Component[]{Component.translatable("item.traveloptics.aetherial_despair_ring.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.AMULET_OF_SPECTRAL_SHIFT.get()),
         new Component[]{Component.translatable("item.traveloptics.amulet_of_spectral_shift.tooltip.desc")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.AMULET_OF_SPECTRAL_SHIFT.get()),
         new Component[]{Component.translatable("item.traveloptics.amulet_of_spectral_shift.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.NIGHTSTALKERS_BAND.get()),
         new Component[]{Component.translatable("item.traveloptics.nightstalkers_band.tooltip.desc")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.NIGHTSTALKERS_BAND.get()),
         new Component[]{Component.translatable("item.traveloptics.nightstalkers_band.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.AZURE_IGNITION_BRACELET.get()),
         new Component[]{Component.translatable("item.traveloptics.azure_ignition_bracelet.tooltip.desc")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.AZURE_IGNITION_BRACELET.get()),
         new Component[]{Component.translatable("item.traveloptics.azure_ignition_bracelet.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ENERGY_UNBOUND_NECKLACE.get()),
         new Component[]{Component.translatable("item.traveloptics.energy_unbound_necklace.tooltip.desc")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ENERGY_UNBOUND_NECKLACE.get()),
         new Component[]{Component.translatable("item.traveloptics.energy_unbound_necklace.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SIGIL_OF_THE_SPIDER_SORCERER.get()),
         new Component[]{Component.translatable("item.traveloptics.sigil_of_the_spider_sorcerer.tooltip.desc1")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SIGIL_OF_THE_SPIDER_SORCERER.get()),
         new Component[]{Component.translatable("item.traveloptics.sigil_of_the_spider_sorcerer.tooltip.desc2")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SIGIL_OF_THE_SPIDER_SORCERER.get()),
         new Component[]{Component.translatable("item.traveloptics.sigil_of_the_spider_sorcerer.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.FIRESTORM_RING.get()), new Component[]{Component.translatable("item.traveloptics.firestorm_ring.tooltip.desc")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.FIRESTORM_RING.get()), new Component[]{Component.translatable("item.traveloptics.firestorm_ring.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.BOTTLED_RAINCLOUD.get()),
         new Component[]{Component.translatable("item.traveloptics.bottled_raincloud.tooltip.desc")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.BOTTLED_RAINCLOUD.get()), new Component[]{Component.translatable("item.traveloptics.bottled_raincloud.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ELYTRA_JETPACK_COMPONENT.get()),
         new Component[]{Component.translatable("item.traveloptics.elytra_jetpack_component.tooltip")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ELYTRA_JETPACK_COMPONENT.get()),
         new Component[]{Component.translatable("item.traveloptics.elytra_jetpack_component.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.POCKET_BLACK_HOLE_BELT.get()),
         new Component[]{Component.translatable("item.traveloptics.pocket_black_hole.desc")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.POCKET_BLACK_HOLE_BELT.get()),
         new Component[]{Component.translatable("item.traveloptics.pocket_black_hole.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.HYDROCHARGE_BRACELET.get()),
         new Component[]{Component.translatable("item.traveloptics.hydrocharge_bracelet.desc")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.HYDROCHARGE_BRACELET.get()),
         new Component[]{Component.translatable("item.traveloptics.hydrocharge_bracelet.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.CRYOSTORM_BRACELET.get()), new Component[]{Component.translatable("item.traveloptics.cryostorm_bracelet.desc")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.CRYOSTORM_BRACELET.get()),
         new Component[]{Component.translatable("item.traveloptics.cryostorm_bracelet.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.COLLAR_OF_THE_TURNING_TIDE.get()),
         new Component[]{Component.translatable("item.traveloptics.collar_of_the_turning_tide.desc1")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.COLLAR_OF_THE_TURNING_TIDE.get()),
         new Component[]{Component.translatable("item.traveloptics.cryostorm_bracelet.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.GUIDED_CURRENTS_RING.get()),
         new Component[]{Component.translatable("item.traveloptics.guided_currents_ring.desc1")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.GUIDED_CURRENTS_RING.get()),
         new Component[]{Component.translatable("item.traveloptics.cryostorm_bracelet.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SALTED_DEPTHS_RING.get()),
         new Component[]{Component.translatable("item.traveloptics.salted_depths_ring.desc1")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SALTED_DEPTHS_RING.get()),
         new Component[]{Component.translatable("item.traveloptics.cryostorm_bracelet.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.NECKLACE_OF_TRILUNE_ACCORD.get()),
         new Component[]{Component.translatable("item.traveloptics.necklace_of_trilune_accord.desc1")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.NECKLACE_OF_TRILUNE_ACCORD.get()),
         new Component[]{Component.translatable("item.traveloptics.necklace_of_trilune_accord.desc2")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.NECKLACE_OF_TRILUNE_ACCORD.get()),
         new Component[]{Component.translatable("item.traveloptics.necklace_of_trilune_accord.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ANCIENT_EXPERIMENT_LORE_SCROLL.get()),
         new Component[]{Component.translatable("item.traveloptics.ancient_experiment_lore_scroll.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.EVOCATION_ECHO.get()), new Component[]{Component.translatable("item.traveloptics.echo.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ENDER_ECHO.get()), new Component[]{Component.translatable("item.traveloptics.echo.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.NATURE_ECHO.get()), new Component[]{Component.translatable("item.traveloptics.echo.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ICE_ECHO.get()), new Component[]{Component.translatable("item.traveloptics.echo.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.FIRE_ECHO.get()), new Component[]{Component.translatable("item.traveloptics.echo.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.HOLY_ECHO.get()), new Component[]{Component.translatable("item.traveloptics.echo.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.LIGHTNING_ECHO.get()), new Component[]{Component.translatable("item.traveloptics.echo.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.BLOOD_ECHO.get()), new Component[]{Component.translatable("item.traveloptics.echo.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.AQUA_ECHO.get()), new Component[]{Component.translatable("item.traveloptics.echo.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.ELDRITCH_ECHO.get()), new Component[]{Component.translatable("item.traveloptics.eldritch_echo.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.EYE_OF_NOTHINGNESS.get()),
         new Component[]{Component.translatable("item.traveloptics.eye_of_nothingness.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.WITHERED_EXCRUCIS.get()), new Component[]{Component.translatable("item.traveloptics.withered_excrucis.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.EXCRUCIS.get()), new Component[]{Component.translatable("item.traveloptics.excrucis.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_AQUA_GEL.get()), new Component[]{Component.translatable("item.traveloptics.catalytic_gel.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_FIRE_GEL.get()), new Component[]{Component.translatable("item.traveloptics.catalytic_gel.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_NATURE_GEL.get()), new Component[]{Component.translatable("item.traveloptics.catalytic_gel.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.WANING_TRILUNE_ACCORD.get()),
         new Component[]{Component.translatable("item.traveloptics.waning_trilune_accord.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.DORSAL_OF_RUINED_REVERIE.get()),
         new Component[]{Component.translatable("item.traveloptics.dorsal_of_ruined_reverie.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SCALE_OF_RUINED_REVERIE.get()),
         new Component[]{Component.translatable("item.traveloptics.scale_of_ruined_reverie.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.VOID_TOME_SPAWN_EGG.get()),
         new Component[]{Component.translatable("item.traveloptics.void_tome_spawn_egg.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.FADING_MAGE_SPAWN_EGG.get()),
         new Component[]{Component.translatable("item.traveloptics.fading_mage_spawn_egg.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.AQUA_GRANDMASTER_SPAWN_EGG.get()),
         new Component[]{Component.translatable("item.traveloptics.aqua_grandmaster_spawn_egg.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.CONFLUCT_SPAWN_EGG.get()),
         new Component[]{Component.translatable("item.traveloptics.aqua_grandmaster_spawn_egg.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.FADING_MAGE_FRAGMENT_2_SPAWN_EGG.get()),
         new Component[]{Component.translatable("item.traveloptics.fading_mage_fragment_two_spawn_egg.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SAELUNES_DIARY_1.get()), new Component[]{Component.translatable("item.traveloptics.saelune_diary.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SAELUNES_DIARY_2.get()), new Component[]{Component.translatable("item.traveloptics.saelune_diary.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SAELUNES_DIARY_3.get()), new Component[]{Component.translatable("item.traveloptics.saelune_diary.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SAELUNES_DIARY_4.get()), new Component[]{Component.translatable("item.traveloptics.saelune_diary.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SAELUNES_DIARY_5.get()), new Component[]{Component.translatable("item.traveloptics.saelune_diary.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.SAELUNES_DIARY_6.get()), new Component[]{Component.translatable("item.traveloptics.saelune_diary.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.WRONG_DIRECTION_1.get()), new Component[]{Component.translatable("item.traveloptics.wrong_direction.guide1")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.WRONG_DIRECTION_2.get()), new Component[]{Component.translatable("item.traveloptics.wrong_direction.guide1")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.WRONG_DIRECTION_3.get()), new Component[]{Component.translatable("item.traveloptics.wrong_direction.guide1")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.WRONG_DIRECTION_4.get()), new Component[]{Component.translatable("item.traveloptics.wrong_direction.guide2")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.EYE_OF_MOONLIGHT.get()), new Component[]{Component.translatable("item.traveloptics.eye_of_moonlight.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_WEAPON_PARTS.get()),
         new Component[]{Component.translatable("item.traveloptics.catalytic_weapon_parts.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.WITHERED_CHLOROSIS_BRACELET.get()),
         new Component[]{Component.translatable("item.traveloptics.withered_chlorosis_bracelet.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.LAMENT_OF_THE_MOON.get()),
         new Component[]{Component.translatable("item.traveloptics.reckoning_of_the_eternal_hunger.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.RECKONING_OF_THE_ETERNAL_HUNGER.get()),
         new Component[]{Component.translatable("item.traveloptics.lament_of_the_moon.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.PAINTING_MOONLESS_NIGHT.get()),
         new Component[]{Component.translatable("item.traveloptics.painting_moonless_night.guide")}
      );
      registration.addItemStackInfo(
         new ItemStack((ItemLike)TravelopticsItems.PAINTING_ELDRITCH_MAGE.get()),
         new Component[]{Component.translatable("item.traveloptics.painting_eldritch_mage.guide")}
      );
   }
}
