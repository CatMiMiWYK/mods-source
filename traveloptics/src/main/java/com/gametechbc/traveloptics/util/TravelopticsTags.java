package com.gametechbc.traveloptics.util;


import net.minecraft.core.registries.BuiltInRegistries;
import com.gametechbc.traveloptics.util.LazyTagLookup;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;

public class TravelopticsTags {
   public static final TagKey<Item> CAN_CAST_REVERSAL = TagKey.create(
      Registries.ITEM, ResourceLocation.fromNamespaceAndPath("traveloptics", "can_cast_reversal")
   );
   public static final TagKey<Item> ECHO_CURIO = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("traveloptics", "echo_curio"));
   public static final TagKey<Item> AQUA_FOCUS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua_focus"));
   public static final TagKey<Block> TECTONIC_RIFT_DESTROYABLE = TagKey.create(
      Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("traveloptics", "tectonic_rift_destroyable")
   );
   public static final TagKey<Block> EXTINCTION_BLOCK_BLACKLIST = TagKey.create(
      Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("traveloptics", "extinction_block_blacklist")
   );
   public static final TagKey<Block> EXTREMELY_VALUABLES = TagKey.create(
      Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("traveloptics", "extremely_valuables")
   );
   public static final TagKey<Block> IS_ENDSTONE_CATEGORY = TagKey.create(
      Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("traveloptics", "is_endstone_category")
   );
   public static final TagKey<EntityType<?>> AERIAL_COLLAPSE_DR = TagKey.create(
      Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "aerial_collapse_dr")
   );
   public static final TagKey<EntityType<?>> SPECTRAL_SHIFT_BLACKLIST = TagKey.create(
      Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "spectral_shift_blacklist")
   );
   public static final TagKey<EntityType<?>> SPECTRAL_BLINK_BLACKLIST = TagKey.create(
      Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "spectral_blink_blacklist")
   );
   public static final TagKey<EntityType<?>> ELEMENT_FIRE = TagKey.create(
      Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "element_fire")
   );
   public static final TagKey<EntityType<?>> SENSED_ENTITIES = TagKey.create(
      Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "sensed_entities")
   );
   public static final TagKey<EntityType<?>> APPROACH_ENTITY_BLACKLIST = TagKey.create(
      Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "approach_entity_blacklist")
   );
   public static final TagKey<EntityType<?>> TEAM_THE_NIGHTWARDEN = TagKey.create(
      Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "team_the_nightwarden")
   );
   public static final TagKey<EntityType<?>> SUPERMASSIVE_BLACKHOLE_PULL_BLACKLIST = TagKey.create(
      Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "supermassive_blackhole_pull_blacklist")
   );
   public static final TagKey<EntityType<?>> TEAM_AQUA_GRANDMASTER = TagKey.create(
      Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "team_aqua_grandmaster")
   );
   public static final TagKey<EntityType<?>> BOSS_GLOBAL_ANTI_CC = TagKey.create(
      Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "boss_global_anti_cc")
   );
   public static final TagKey<EntityType<?>> TEAM_ZAEVORATH = TagKey.create(
      Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "team_zaevorath")
   );
   public static final TagKey<DamageType> NIGHTWARDEN_MAGIC_ADAPT = TagKey.create(
      Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_magic_adapt")
   );
   public static final TagKey<DamageType> NIGHTWARDEN_MELEE_PHASE_ACCEPT = TagKey.create(
      Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_melee_phase_accept")
   );
   public static final TagKey<DamageType> BYPASSES_ADAPTATION = TagKey.create(
      Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "bypasses_adaptation")
   );
   public static final TagKey<DamageType> IGNORES_ZAEVORATH_SHIELDS = TagKey.create(
      Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", "ignores_zaevorath_shields")
   );
   public static final TagKey<AbstractSpell> AFFECTED_BY_GLOBAL_SUMMON_COUNT = TagKey.create(
      SpellRegistry.SPELL_REGISTRY_KEY, ResourceLocation.fromNamespaceAndPath("traveloptics", "affected_by_global_summon_count")
   );
   public static final TagKey<Structure> EYE_OF_NOTHINGNESS_DESTINATION = TagKey.create(
      Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath("traveloptics", "eye_of_nothingness_destination")
   );
   public static final TagKey<Structure> CRADLE_OF_WILL_DESTINATION = TagKey.create(
      Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath("traveloptics", "cradle_of_will_destination")
   );
   public static final TagKey<Structure> EYE_OF_MOONLIGHT_DESTINATION = TagKey.create(
      Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath("traveloptics", "eye_of_moonlight_destination")
   );
   public static final TagKey<MobEffect> EFFECTIVE_FOR_NIGHTWARDEN = registerEffectTag("effective_for_nightwarden");
   public static final LazyTagLookup<MobEffect> EFFECTIVE_FOR_NIGHTWARDEN_LOOKUP = LazyTagLookup.create(BuiltInRegistries.MOB_EFFECT, EFFECTIVE_FOR_NIGHTWARDEN);
   public static final TagKey<MobEffect> EFFECTIVE_FOR_ELITE_ENEMIES = registerEffectTag("effective_for_elite_enemies");
   public static final LazyTagLookup<MobEffect> EFFECTIVE_FOR_ELITE_ENEMIES_LOOKUP = LazyTagLookup.create(
      BuiltInRegistries.MOB_EFFECT, EFFECTIVE_FOR_ELITE_ENEMIES
   );
   public static final TagKey<MobEffect> EFFECTIVE_FOR_ZAEVORATH = registerEffectTag("effective_for_zaevorath");
   public static final LazyTagLookup<MobEffect> EFFECTIVE_FOR_ZAEVORATH_LOOKUP = LazyTagLookup.create(BuiltInRegistries.MOB_EFFECT, EFFECTIVE_FOR_ZAEVORATH);
   public static final TagKey<MobEffect> ZAEVORATH_BAD_EFFECTS_REMOVAL = registerEffectTag("zaevorath_bad_effects_removal");
   public static final LazyTagLookup<MobEffect> ZAEVORATH_BAD_EFFECTS_REMOVAL_LOOKUP = LazyTagLookup.create(
      BuiltInRegistries.MOB_EFFECT, ZAEVORATH_BAD_EFFECTS_REMOVAL
   );

   private static TagKey<MobEffect> registerEffectTag(String name) {
      return TagKey.create(Registries.MOB_EFFECT, ResourceLocation.fromNamespaceAndPath("traveloptics", name));
   }

   public static void init() {
   }
}
