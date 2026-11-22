package com.gametechbc.traveloptics.init;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

@EventBusSubscriber(
   modid = "traveloptics",
   bus = EventBusSubscriber.Bus.MOD
)
public class TravelopticsTabs {
   public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "traveloptics");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TRAVELOPTICS_ITEMS = REGISTRY.register(
      "traveloptics_items",
      () -> CreativeModeTab.builder()
            .title(Component.translatable("item_group.traveloptics.traveloptics"))
            .icon(() -> new ItemStack((ItemLike)TravelopticsItems.CRADLE_OF_WILL.get()))
            .displayItems((parameters, tabData) -> {
               tabData.accept((ItemLike)TravelopticsItems.RUNED_PURPUR_BLOCK.get());
               tabData.accept((ItemLike)TravelopticsItems.DUSKWOOD_BOOKSHELF.get());
               tabData.accept((ItemLike)TravelopticsItems.OBSIDIAN_BOOKSHELF.get());
               tabData.accept((ItemLike)TravelopticsItems.FLICKER_REDSTONE_LAMP.get());
               tabData.accept((ItemLike)TravelopticsItems.SPECTRAL_SPELL_SLOT_UPGRADE.get());
               tabData.accept((ItemLike)TravelopticsItems.SANCTIFIED_SPELL_SLOT_UPGRADE.get());
               tabData.accept((ItemLike)TravelopticsItems.AQUA_UPGRADE_ORB.get());
               tabData.accept((ItemLike)TravelopticsItems.ELDRITCH_UPGRADE_ORB.get());
               tabData.accept((ItemLike)TravelopticsItems.AQUA_RUNE.get());
               tabData.accept((ItemLike)TravelopticsItems.TECTONIC_UPGRADE_SMITHING_TEMPLATE.get());
               tabData.accept((ItemLike)TravelopticsItems.DARKNESS_UPGRADE_SMITHING_TEMPLATE.get());
               tabData.accept((ItemLike)TravelopticsItems.ABYSSAL_UPGRADE_SMITHING_TEMPLATE.get());
               tabData.accept((ItemLike)TravelopticsItems.WITHERITE_UPGRADE_SMITHING_TEMPLATE.get());
               tabData.accept((ItemLike)TravelopticsItems.OCEAN_SOVEREIGN_UPGRADE_SMITHING_TEMPLATE.get());
               tabData.accept((ItemLike)TravelopticsItems.WANING_TRILUNE_ACCORD.get());
               tabData.accept((ItemLike)TravelopticsItems.SHATTERED_HYDROCHARGE_BRACELET.get());
               tabData.accept((ItemLike)TravelopticsItems.FROSTED_CRYOSTORM_BRACELET.get());
               tabData.accept((ItemLike)TravelopticsItems.WITHERED_CHLOROSIS_BRACELET.get());
               tabData.accept((ItemLike)TravelopticsItems.VOID_MANUSCRIPT.get());
               tabData.accept((ItemLike)TravelopticsItems.CATALYTIC_AQUA_GEL.get());
               tabData.accept((ItemLike)TravelopticsItems.CATALYTIC_FIRE_GEL.get());
               tabData.accept((ItemLike)TravelopticsItems.CATALYTIC_NATURE_GEL.get());
               tabData.accept((ItemLike)TravelopticsItems.HULLBREAKER_SCALES.get());
               tabData.accept((ItemLike)TravelopticsItems.TREMOR_CORE.get());
               tabData.accept((ItemLike)TravelopticsItems.DARKNESS_CLOTH.get());
               tabData.accept((ItemLike)TravelopticsItems.DARK_GEM_OF_THE_LIVING_VOID.get());
               tabData.accept((ItemLike)TravelopticsItems.ABYSSAL_TENTACLE.get());
               tabData.accept((ItemLike)TravelopticsItems.ECHO_WINGLET.get());
               tabData.accept((ItemLike)TravelopticsItems.FLAME_TEMPERED_HANDGUARD.get());
               tabData.accept((ItemLike)TravelopticsItems.LAST_GLOW.get());
               tabData.accept((ItemLike)TravelopticsItems.ELYTRA_JETPACK_COMPONENT.get());
               tabData.accept((ItemLike)TravelopticsItems.PLASMA_POWER_CELL.get());
               tabData.accept((ItemLike)TravelopticsItems.MECHANIZED_CATALYST.get());
               tabData.accept((ItemLike)TravelopticsItems.NEODYMIUM_INFUSED_MECHANIZED_CATALYST.get());
               tabData.accept((ItemLike)TravelopticsItems.DESERT_JEWEL_FRAGMENT.get());
               tabData.accept((ItemLike)TravelopticsItems.KYREXI_CLAWS.get());
               tabData.accept((ItemLike)TravelopticsItems.CATALYTIC_WEAPON_PARTS.get());
               tabData.accept((ItemLike)TravelopticsItems.ANCIENT_METAL_WEAPON_PARTS.get());
               tabData.accept((ItemLike)TravelopticsItems.RESONANT_SCRAP.get());
               tabData.accept((ItemLike)TravelopticsItems.HULLBREAKER_STEEL.get());
               tabData.accept((ItemLike)TravelopticsItems.TECTONIC_INGOT.get());
               tabData.accept((ItemLike)TravelopticsItems.ABYSSAL_SPELLWEAVE_INGOT.get());
               tabData.accept((ItemLike)TravelopticsItems.PYRO_SPELLWEAVE_INGOT.get());
               tabData.accept((ItemLike)TravelopticsItems.VERDANT_SPELLWEAVE_INGOT.get());
               tabData.accept((ItemLike)TravelopticsItems.VOID_SPELLWEAVE_INGOT.get());
               tabData.accept((ItemLike)TravelopticsItems.EYE_OF_NOTHINGNESS.get());
               tabData.accept((ItemLike)TravelopticsItems.EYE_OF_MOONLIGHT.get());
               tabData.accept((ItemLike)TravelopticsItems.CRADLE_OF_WILL.get());
               tabData.accept((ItemLike)TravelopticsItems.WITHERED_EXCRUCIS.get());
               tabData.accept((ItemLike)TravelopticsItems.EXCRUCIS.get());
               tabData.accept((ItemLike)TravelopticsItems.SCALE_OF_RUINED_REVERIE.get());
               tabData.accept((ItemLike)TravelopticsItems.DORSAL_OF_RUINED_REVERIE.get());
               tabData.accept((ItemLike)TravelopticsItems.MUSIC_DISC_NIGHTWARDEN.get());
               tabData.accept((ItemLike)TravelopticsItems.MUSIC_DISC_169.get());
               tabData.accept((ItemLike)TravelopticsItems.AQUAMANCER_SPAWN_EGG.get());
               tabData.accept((ItemLike)TravelopticsItems.AQUA_GRANDMASTER_SPAWN_EGG.get());
               tabData.accept((ItemLike)TravelopticsItems.ENRAGED_DEAD_KING_SPAWN_EGG.get());
               tabData.accept((ItemLike)TravelopticsItems.VOID_TOME_SPAWN_EGG.get());
               tabData.accept((ItemLike)TravelopticsItems.VOIDSHELF_GOLEM_SPAWN_EGG.get());
               tabData.accept((ItemLike)TravelopticsItems.CONFLUCT_SPAWN_EGG.get());
               tabData.accept((ItemLike)TravelopticsItems.FADING_MAGE_SPAWN_EGG.get());
               tabData.accept((ItemLike)TravelopticsItems.FADING_MAGE_FRAGMENT_2_SPAWN_EGG.get());
               tabData.accept((ItemLike)TravelopticsItems.THE_NIGHTWARDEN_SPAWN_EGG.get());
               tabData.accept((ItemLike)TravelopticsItems.ZAEVORATH_SPAWN_EGG.get());
            })
            .build()
   );
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TRAVELOPTICS_EQUIPMENTS = REGISTRY.register(
      "traveloptics_equipments",
      () -> CreativeModeTab.builder()
            .title(Component.translatable("item_group.traveloptics.traveloptics_equipment"))
            .icon(() -> new ItemStack((ItemLike)TravelopticsItems.ARCHIVE_OF_ABYSSAL_SECRETS.get()))
            .withTabsBefore(new ResourceKey[]{TRAVELOPTICS_ITEMS.getKey()})
            .displayItems((parameters, tabData) -> {
               tabData.accept((ItemLike)TravelopticsItems.GUIDE_TO_WATERY_WHISPERS.get());
               tabData.accept((ItemLike)TravelopticsItems.CODEX_OF_THE_CRUSHING_DEPTHS.get());
               tabData.accept((ItemLike)TravelopticsItems.ARCHIVE_OF_ABYSSAL_SECRETS.get());
               tabData.accept((ItemLike)TravelopticsItems.THE_ACCUSED_CODEX.get());
               tabData.accept((ItemLike)TravelopticsItems.CHRONICLES_OF_THE_FIRELORD.get());
               tabData.accept((ItemLike)TravelopticsItems.TOME_OF_ABYSSAL_FLORA.get());
               tabData.accept((ItemLike)TravelopticsItems.THE_DIAMANTIC_ARCHIVE.get());
               tabData.accept((ItemLike)TravelopticsItems.WAND_OF_FINAL_LIGHT.get());
               tabData.accept((ItemLike)TravelopticsItems.STAFF_OF_THE_STORM_EMPRESS.get());
               tabData.accept((ItemLike)TravelopticsItems.TITANLORD_SCEPTER.get());
               tabData.accept((ItemLike)TravelopticsItems.TITANLORD_SCEPTER_RETRO.get());
               tabData.accept((ItemLike)TravelopticsItems.TITANLORD_SCEPTER_TECTONIC.get());
               tabData.accept((ItemLike)TravelopticsItems.STELLOTHORN.get());
               tabData.accept((ItemLike)TravelopticsItems.LAMENT_OF_THE_MOON.get());
               tabData.accept((ItemLike)TravelopticsItems.RECKONING_OF_THE_ETERNAL_HUNGER.get());
               tabData.accept((ItemLike)TravelopticsItems.ETERNAL_MAELSTROM_TRIDENT.get());
               tabData.accept((ItemLike)TravelopticsItems.GAUNTLET_OF_EXTINCTION.get());
               tabData.accept((ItemLike)TravelopticsItems.ABYSSAL_TIDECALLER.get());
               tabData.accept((ItemLike)TravelopticsItems.THE_OBLITERATOR.get());
               tabData.accept((ItemLike)TravelopticsItems.CURSED_WRAITHBLADE.get());
               tabData.accept((ItemLike)TravelopticsItems.MECHANIZED_WRAITHBLADE.get());
               tabData.accept((ItemLike)TravelopticsItems.FLAMES_OF_ELDRITCH.get());
               tabData.accept((ItemLike)TravelopticsItems.HARBINGERS_WRATH.get());
               tabData.accept((ItemLike)TravelopticsItems.SCOURGE_OF_THE_SANDS.get());
               tabData.accept((ItemLike)TravelopticsItems.THORNS_OF_OBLIVION.get());
               tabData.accept((ItemLike)TravelopticsItems.VOIDSTRIKE_REAPER.get());
               tabData.accept((ItemLike)TravelopticsItems.INFERNAL_DEVASTATOR.get());
               tabData.accept((ItemLike)TravelopticsItems.GALENIC_POLARIZER.get());
               tabData.accept((ItemLike)TravelopticsItems.CHARGED_SANDS.get());
               tabData.accept((ItemLike)TravelopticsItems.DEEPLING_MAGE_ARMOR_HELMET.get());
               tabData.accept((ItemLike)TravelopticsItems.DEEPLING_MAGE_ARMOR_ROBE.get());
               tabData.accept((ItemLike)TravelopticsItems.DEEPLING_MAGE_ARMOR_LEGGINGS.get());
               tabData.accept((ItemLike)TravelopticsItems.DEEPLING_MAGE_ARMOR_BOOTS.get());
               tabData.accept((ItemLike)TravelopticsItems.RIPTIDE_SOVEREIGN_ARMOR_HAT.get());
               tabData.accept((ItemLike)TravelopticsItems.RIPTIDE_SOVEREIGN_ARMOR_FINCLOAK.get());
               tabData.accept((ItemLike)TravelopticsItems.RIPTIDE_SOVEREIGN_ARMOR_LEGGINGS.get());
               tabData.accept((ItemLike)TravelopticsItems.RIPTIDE_SOVEREIGN_ARMOR_BOOTS.get());
               tabData.accept((ItemLike)TravelopticsItems.FORLORN_HARBINGER_ARMOR_HOOD.get());
               tabData.accept((ItemLike)TravelopticsItems.FORLORN_HARBINGER_ARMOR_ROBE.get());
               tabData.accept((ItemLike)TravelopticsItems.FORLORN_HARBINGER_ARMOR_LEGGINGS.get());
               tabData.accept((ItemLike)TravelopticsItems.FORLORN_HARBINGER_ARMOR_BOOTS.get());
               tabData.accept((ItemLike)TravelopticsItems.PRIMORDIAL_CREST_ARMOR_HELMET.get());
               tabData.accept((ItemLike)TravelopticsItems.PRIMORDIAL_CREST_ARMOR_CHESTPLATE.get());
               tabData.accept((ItemLike)TravelopticsItems.PRIMORDIAL_CREST_ARMOR_LEGGINGS.get());
               tabData.accept((ItemLike)TravelopticsItems.PRIMORDIAL_CREST_ARMOR_BOOTS.get());
               tabData.accept((ItemLike)TravelopticsItems.TECTONIC_CREST_ARMOR_HELMET.get());
               tabData.accept((ItemLike)TravelopticsItems.TECTONIC_CREST_ARMOR_CHESTPLATE.get());
               tabData.accept((ItemLike)TravelopticsItems.TECTONIC_CREST_ARMOR_LEGGINGS.get());
               tabData.accept((ItemLike)TravelopticsItems.TECTONIC_CREST_ARMOR_BOOTS.get());
               tabData.accept((ItemLike)TravelopticsItems.ABYSSAL_HIDE_ARMOR_HAT.get());
               tabData.accept((ItemLike)TravelopticsItems.ABYSSAL_HIDE_ARMOR_ROBE.get());
               tabData.accept((ItemLike)TravelopticsItems.ABYSSAL_HIDE_ARMOR_LEGGINGS.get());
               tabData.accept((ItemLike)TravelopticsItems.ABYSSAL_HIDE_ARMOR_BOOTS.get());
               tabData.accept((ItemLike)TravelopticsItems.CURSED_WRAITHGUARD_ARMOR_CROWN.get());
               tabData.accept((ItemLike)TravelopticsItems.CURSED_WRAITHGUARD_ARMOR_CHESTPLATE.get());
               tabData.accept((ItemLike)TravelopticsItems.CURSED_WRAITHGUARD_ARMOR_SPECTRAL_WRAPPING.get());
               tabData.accept((ItemLike)TravelopticsItems.CURSED_WRAITHGUARD_ARMOR_BOOTS.get());
               tabData.accept((ItemLike)TravelopticsItems.MECHANIZED_EXOSKELETON_ARMOR_HELMET.get());
               tabData.accept((ItemLike)TravelopticsItems.MECHANIZED_EXOSKELETON_ARMOR_CHESTPLATE.get());
               tabData.accept((ItemLike)TravelopticsItems.MECHANIZED_EXOSKELETON_ARMOR_LEGGINGS.get());
               tabData.accept((ItemLike)TravelopticsItems.MECHANIZED_EXOSKELETON_ARMOR_BOOTS.get());
               tabData.accept((ItemLike)TravelopticsItems.POCKET_BLACK_HOLE_BELT.get());
               tabData.accept((ItemLike)TravelopticsItems.NECKLACE_OF_TRILUNE_ACCORD.get());
               tabData.accept((ItemLike)TravelopticsItems.AETHERIAL_DESPAIR_RING.get());
               tabData.accept((ItemLike)TravelopticsItems.FIRESTORM_RING.get());
               tabData.accept((ItemLike)TravelopticsItems.GUIDED_CURRENTS_RING.get());
               tabData.accept((ItemLike)TravelopticsItems.SALTED_DEPTHS_RING.get());
               tabData.accept((ItemLike)TravelopticsItems.HYDROCHARGE_BRACELET.get());
               tabData.accept((ItemLike)TravelopticsItems.CRYOSTORM_BRACELET.get());
               tabData.accept((ItemLike)TravelopticsItems.CHLOROSIS_BRACELET.get());
               tabData.accept((ItemLike)TravelopticsItems.AZURE_IGNITION_BRACELET.get());
               tabData.accept((ItemLike)TravelopticsItems.NIGHTSTALKERS_BAND.get());
               tabData.accept((ItemLike)TravelopticsItems.ENERGY_UNBOUND_NECKLACE.get());
               tabData.accept((ItemLike)TravelopticsItems.SIGIL_OF_THE_SPIDER_SORCERER.get());
               tabData.accept((ItemLike)TravelopticsItems.AMULET_OF_SPECTRAL_SHIFT.get());
               tabData.accept((ItemLike)TravelopticsItems.COLLAR_OF_THE_TURNING_TIDE.get());
               tabData.accept((ItemLike)TravelopticsItems.BOTTLED_RAINCLOUD.get());
               tabData.accept((ItemLike)TravelopticsItems.ELYTRA_JETPACK_COMPONENT.get());
               tabData.accept((ItemLike)TravelopticsItems.AQUA_ECHO.get());
               tabData.accept((ItemLike)TravelopticsItems.BLOOD_ECHO.get());
               tabData.accept((ItemLike)TravelopticsItems.ELDRITCH_ECHO.get());
               tabData.accept((ItemLike)TravelopticsItems.ENDER_ECHO.get());
               tabData.accept((ItemLike)TravelopticsItems.EVOCATION_ECHO.get());
               tabData.accept((ItemLike)TravelopticsItems.FIRE_ECHO.get());
               tabData.accept((ItemLike)TravelopticsItems.HOLY_ECHO.get());
               tabData.accept((ItemLike)TravelopticsItems.ICE_ECHO.get());
               tabData.accept((ItemLike)TravelopticsItems.LIGHTNING_ECHO.get());
               tabData.accept((ItemLike)TravelopticsItems.NATURE_ECHO.get());
               tabData.accept((ItemLike)TravelopticsItems.END_ERUPTION_BOMB_ITEM.get());
            })
            .build()
   );
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TRAVELOPTICS_SCROLLS = REGISTRY.register(
      "traveloptics_scrolls",
      () -> CreativeModeTab.builder()
            .title(Component.translatable("item_group.traveloptics.traveloptics_scrolls"))
            .icon(() -> new ItemStack((ItemLike)TravelopticsItems.AQUA_SCROLL_DUMMY.get()))
            .withTabsAfter(new ResourceKey[]{TRAVELOPTICS_ITEMS.getKey()})
            .build()
   );
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TRAVELOPTICS_LORE = REGISTRY.register(
      "traveloptics_lore",
      () -> CreativeModeTab.builder()
            .title(Component.translatable("item_group.traveloptics.traveloptics_lore"))
            .icon(() -> new ItemStack((ItemLike)TravelopticsItems.ANCIENT_EXPERIMENT_LORE_SCROLL.get()))
            .withTabsBefore(new ResourceKey[]{TRAVELOPTICS_EQUIPMENTS.getKey()})
            .displayItems((parameters, tabData) -> {
               TravelopticsLoreBooks.all().forEach(book -> tabData.accept(book.createStack()));
               tabData.accept((ItemLike)TravelopticsItems.SAELUNES_DIARY_1.get());
               tabData.accept((ItemLike)TravelopticsItems.SAELUNES_DIARY_2.get());
               tabData.accept((ItemLike)TravelopticsItems.SAELUNES_DIARY_3.get());
               tabData.accept((ItemLike)TravelopticsItems.SAELUNES_DIARY_4.get());
               tabData.accept((ItemLike)TravelopticsItems.SAELUNES_DIARY_5.get());
               tabData.accept((ItemLike)TravelopticsItems.SAELUNES_DIARY_6.get());
               tabData.accept((ItemLike)TravelopticsItems.WRONG_DIRECTION_1.get());
               tabData.accept((ItemLike)TravelopticsItems.WRONG_DIRECTION_2.get());
               tabData.accept((ItemLike)TravelopticsItems.WRONG_DIRECTION_3.get());
               tabData.accept((ItemLike)TravelopticsItems.WRONG_DIRECTION_4.get());
               tabData.accept((ItemLike)TravelopticsItems.DEVYNS_LAST_ENTRY.get());
               tabData.accept((ItemLike)TravelopticsItems.PREDETERMINED.get());
               tabData.accept((ItemLike)TravelopticsItems.ANCIENT_EXPERIMENT_LORE_SCROLL.get());
               tabData.accept((ItemLike)TravelopticsItems.PAINTING_ELDRITCH_MAGE.get());
               tabData.accept((ItemLike)TravelopticsItems.PAINTING_MOONLESS_NIGHT.get());
            })
            .build()
   );

   @SubscribeEvent
   public static void fillCreativeTabs(BuildCreativeModeTabContentsEvent event) {
      if (event.getTab() == CreativeModeTabs.searchTab() || event.getTab() == TRAVELOPTICS_SCROLLS.get()) {
         SpellRegistry.getEnabledSpells()
            .stream()
            .filter(spellType -> spellType != SpellRegistry.none())
            .filter(spell -> spell.getSpellResource().getNamespace().equals("traveloptics"))
            .forEach(spell -> {
               for (int i = spell.getMinLevel(); i <= spell.getMaxLevel(); i++) {
                  ItemStack itemstack = new ItemStack((ItemLike)ItemRegistry.SCROLL.get());
                  ISpellContainer.createScrollContainer(spell, i, itemstack);
                  if (!event.getParentEntries().contains(itemstack)) {
                     event.accept(itemstack, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
                  }
                  if (!event.getSearchEntries().contains(itemstack)) {
                     event.accept(itemstack, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
                  }
               }
            });
      }
   }
}
