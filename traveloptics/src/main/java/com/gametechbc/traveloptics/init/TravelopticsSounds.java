package com.gametechbc.traveloptics.init;


import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TravelopticsSounds {
   public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, "traveloptics");
   public static final DeferredHolder<SoundEvent, SoundEvent> ELDRITCH_ABYSSAMORPH = REGISTRY.register(
      "eldritch_abyssamorph", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "eldritch_abyssamorph"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ANNIHILATION_CHARGE = REGISTRY.register(
      "annihilation_charge", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "annihilation_charge"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ORBITAL_VOID_PULSE = REGISTRY.register(
      "orbital_void_pulse", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "orbital_void_pulse"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ABYSSAL_STRIKE_TRIGGER = REGISTRY.register(
      "abyssal_strike_trigger", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "abyssal_strike_trigger"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> AERIAL_COLLAPSE = REGISTRY.register(
      "aerial_collapse", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "aerial_collapse"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> SPECTRAL_BLINK_FAILED = REGISTRY.register(
      "spectral_blink", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "spectral_blink"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> SPECTRAL_BLINK_CHARGE = REGISTRY.register(
      "spectral_blink_charge", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "spectral_blink_charge"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> SPECTRAL_BLINK_SUCCESS = REGISTRY.register(
      "spectral_blink_success", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "spectral_blink_success"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> REFINED_ABYSSAL_BLAST_CHARGE = REGISTRY.register(
      "refined_abyss_blast_charge", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "refined_abyss_blast_charge"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> REFINED_ABYSSAL_BLAST_SHOOT = REGISTRY.register(
      "refined_abyssal_blast_shoot", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "refined_abyssal_blast_shoot"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> REFINED_DEATH_LASER_SHOOT = REGISTRY.register(
      "refined_death_laser_shoot", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "refined_death_laser_shoot"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> MANIFESTATION_CHANGE = REGISTRY.register(
      "manifestation", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "manifestation"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NULLFLARE = REGISTRY.register(
      "nullflare", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nullflare"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NULLFLARE_TWO = REGISTRY.register(
      "nullflare_two", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nullflare_two"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> SPIRIT_POINTS_MAX = REGISTRY.register(
      "spirit_points_max", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "spirit_points_max"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> REVERSAL_TRIGGER = REGISTRY.register(
      "reversal_trigger", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "reversal_trigger"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> REVERSAL = REGISTRY.register(
      "reversal", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "reversal"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> REFINED_REVENANT_BREATH = REGISTRY.register(
      "refined_revenant_breath", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "refined_revenant_breath"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> BLAST_STAGE_ONE = REGISTRY.register(
      "blast_stage_one", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "blast_stage_one"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> BLAST_STAGE_TWO = REGISTRY.register(
      "blast_stage_two", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "blast_stage_two"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> BLAST_STAGE_THREE = REGISTRY.register(
      "blast_stage_three", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "blast_stage_three"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> SPIRIT_POINTS_THRESHOLD_ONE = REGISTRY.register(
      "spirit_threshold_one", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "spirit_threshold_one"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> SPIRIT_POINTS_THRESHOLD_TWO = REGISTRY.register(
      "spirit_threshold_two", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "spirit_threshold_two"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> CURSED_BLAST_CHARGE = REGISTRY.register(
      "cursed_blast_charge", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "cursed_blast_charge"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> EEK = REGISTRY.register(
      "eek", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "eek"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ENSNARE_PREPARE = REGISTRY.register(
      "ensnare_prepare", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "ensnare_prepare"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ENSNARE_TRIGGER = REGISTRY.register(
      "ensnare_trigger", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "ensnare_trigger"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> BANISH_CHARGE = REGISTRY.register(
      "banish_charge", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "banish_charge"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> BANISH_CAST = REGISTRY.register(
      "banish_cast", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "banish_cast"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> LASER_SHOOT = REGISTRY.register(
      "laser_shoot", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "laser_shoot"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> LASER_CHARGE = REGISTRY.register(
      "laser_charge", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "laser_charge"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> TECTONIC_RIFT_ERUPTION = REGISTRY.register(
      "tectonic_rift_eruption", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "tectonic_rift_eruption"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> EXTINCTION_CAST = REGISTRY.register(
      "extinction_cast", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "extinction_cast"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> EXTINCTION_FINISH = REGISTRY.register(
      "extinction_finish", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "extinction_finish"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> EXTINCTION_START = REGISTRY.register(
      "extinction_start", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "extinction_start"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> REFINED_ABYSS_BLAST_PORTAL = REGISTRY.register(
      "refined_abyss_blast_portal", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "refined_abyss_blast_portal"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ASTEROID_LOOP = REGISTRY.register(
      "asteroid_loop", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "asteroid_loop"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> DEVASTATOR_CANON_TRANSFORM = REGISTRY.register(
      "devastator_canon_transform", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "devastator_canon_transform"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> DEVASTATOR_CANON_TRANSFORM_OVER = REGISTRY.register(
      "devastator_canon_transformation_over",
      () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "devastator_canon_transformation_over"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> DEVASTATOR_BLADE_TRANSFORM = REGISTRY.register(
      "devastator_blade_transformation", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "devastator_blade_transformation"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> DEVASTATOR_BLADE_TRANSFORM_OVER = REGISTRY.register(
      "devastator_blade_transformation_over",
      () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "devastator_blade_transformation_over"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> AQUA_VORTEX_CAST = REGISTRY.register(
      "aqua_vortex_cast", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua_vortex_cast"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> AQUA_VORTEX_ACTIVE = REGISTRY.register(
      "aqua_vortex_active", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua_vortex_active"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> AQUA_VORTEX_END = REGISTRY.register(
      "aqua_vortex_end", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua_vortex_end"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> HYDROSHOT_IMPACT = REGISTRY.register(
      "hydroshot_impact", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "hydroshot_impact"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> AQUA_CAST_2 = REGISTRY.register(
      "aqua_cast_2", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua_cast_2"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> AQUA_MISSILES_CAST = REGISTRY.register(
      "aqua_missiles_cast", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua_missiles_cast"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> RAINFALL_ACTIVE = REGISTRY.register(
      "rainfall_active", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "rainfall_active"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ACID_RAIN_ACTIVE = REGISTRY.register(
      "acid_rain_active", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "acid_rain_active"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> TIDAL_GRASP_SMACK = REGISTRY.register(
      "tidal_grasp_smack", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "tidal_grasp_smack"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> TIDAL_GRASP_PULL = REGISTRY.register(
      "tidal_grasp_pull", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "tidal_grasp_pull"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> TSUNAMI_CAST = REGISTRY.register(
      "tsunami_cast", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "tsunami_cast"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> JETPACK_THRUST = REGISTRY.register(
      "jetpack_thrust", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "jetpack_thrust"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> JETPACK_WARNING = REGISTRY.register(
      "jetpack_warning", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "jetpack_warning"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> JETPACK_FUEL_FULL = REGISTRY.register(
      "jetpack_fuel_full", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "jetpack_fuel_full"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> JETPACK_THRUSTER_LOOP = REGISTRY.register(
      "jetpack_thruster_loop", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "jetpack_thruster_loop"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> FORLORN_FLAP = REGISTRY.register(
      "forlorn_flap", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "forlorn_flap"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NOCTURNAL_UPLIFT = REGISTRY.register(
      "nocturnal_uplift", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nocturnal_uplift"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> CRIMSON_DESCEND = REGISTRY.register(
      "crimson_descend", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "crimson_descend"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> CRIMSON_DESCEND_IMPACT = REGISTRY.register(
      "crimson_dive_impact", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "crimson_dive_impact"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> MAELSTROM_TRIDENT_THROW = REGISTRY.register(
      "maelstrom_trident_throw", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "maelstrom_trident_throw"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> MAELSTROM_TRIDENT_IMPACT = REGISTRY.register(
      "maelstrom_trident_impact", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "maelstrom_trident_impact"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> MAELSTROM_TRIDENT_RETURN = REGISTRY.register(
      "maelstrom_trident_return", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "maelstrom_trident_return"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NIGHTWARDEN_MUSIC_START = REGISTRY.register(
      "nightwarden_main_start", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_main_start"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NIGHTWARDEN_MUSIC_LOOP = REGISTRY.register(
      "nightwarden_main_loop", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_main_loop"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NIGHTWARDEN_MUSIC_FULL = REGISTRY.register(
      "nightwarden_full", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_full"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NIGHTWARDEN_SCYTHE_SPIN = REGISTRY.register(
      "nightwarden_scythespin", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_scythespin"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> FLYING_BOOK_PAGE_TURN = REGISTRY.register(
      "flying_book_page_turn", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "flying_book_page_turn"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> FLYING_BOOK_BOOK_CLOSE = REGISTRY.register(
      "flying_book_close", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "flying_book_close"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> FLYING_BOOK_DEATH_FALL = REGISTRY.register(
      "flying_book_death_fall", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "flying_book_death_fall"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> FLYING_BOOK_HURT = REGISTRY.register(
      "flying_book_hurt", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "flying_book_hurt"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NIGHTWARDEN_WALK = REGISTRY.register(
      "nightwarden_walk", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_walk"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NIGHTWARDEN_SWING = REGISTRY.register(
      "nightwarden_swing", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_swing"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NIGHTWARDEN_SWING_1 = REGISTRY.register(
      "nightwarden_swing_1", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_swing_1"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NIGHTWARDEN_SWING_HEAVY = REGISTRY.register(
      "nightwarden_swing_heavy", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_swing_heavy"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NIGHTWARDEN_FINGER_SNAP = REGISTRY.register(
      "nightwarden_finger_snap", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_finger_snap"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> DRAGON_SPIRIT_SPAWN = REGISTRY.register(
      "dragon_spirit_spawn", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "dragon_spirit_spawn"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> DRAGON_SPIRIT_AMBIENT = REGISTRY.register(
      "dragon_spirit_ambient", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "dragon_spirit_ambient"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NIGHTWARDEN_BIG_SLAM = REGISTRY.register(
      "nightwarden_big_slam", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_big_slam"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NIGHTWARDEN_BIG_SLAM_CLONES = REGISTRY.register(
      "nightwarden_big_slam_clones", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_big_slam_clones"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NIGHTWARDEN_DEFEATED_DEATH_STARE = REGISTRY.register(
      "nightwarden_defeated_death_stare", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_defeated_death_stare"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> END_ERUPTION_AMBIENT = REGISTRY.register(
      "end_eruption_ambient", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "end_eruption_ambient"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> END_ERUPTION_BLAST = REGISTRY.register(
      "end_eruption_blast", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "end_eruption_blast"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_BREAK = REGISTRY.register(
      "boss_break", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "boss_break"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_ATTACK_WARNING = REGISTRY.register(
      "boss_attack_warning", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "boss_attack_warning"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> DYING_STAR_AMBIENT = REGISTRY.register(
      "dying_star_ambient", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "dying_star_ambient"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> SUPERNOVA_EXPLODE = REGISTRY.register(
      "supernova_explode", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "supernova_explode"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NIGHTWARDEN_SUMMON_CLONE = REGISTRY.register(
      "nightwarden_summon_clone", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_summon_clone"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> NIGHTWARDEN_SUMMON_CLONE_1 = REGISTRY.register(
      "nightwarden_summon_clone_1", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_summon_clone_1"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> BLIZZARD_AOE_IDLE = REGISTRY.register(
      "blizzard_aoe_idle", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "blizzard_aoe_idle"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> FLAMES_REBORN_REVIVE = REGISTRY.register(
      "flames_reborn_revive", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "flames_reborn_revive"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> FLAMES_REBORN_REAPPEAR = REGISTRY.register(
      "flames_reborn_reappear", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "flames_reborn_reappear"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> RADIOACTIVE_TREE_DISSOLVE = REGISTRY.register(
      "radioactive_tree_dissolve", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "radioactive_tree_dissolve"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> WILHELM_SCREAM = REGISTRY.register(
      "wilhelm_scream", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "wilhelm_scream"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> CATALYTIC_SAWBLADE_LAUNCH_AQUA = REGISTRY.register(
      "catalytic_sawblade_cast_aqua", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_sawblade_cast_aqua"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> CATALYTIC_SAWBLADE_LAUNCH_FIRE = REGISTRY.register(
      "catalytic_sawblade_cast_fire", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_sawblade_cast_fire"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> CATALYTIC_SAWBLADE_LAUNCH_NATURE = REGISTRY.register(
      "catalytic_sawblade_cast_nature", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_sawblade_cast_nature"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> CATALYTIC_SAWBLADE_LAUNCH_ALL = REGISTRY.register(
      "catalytic_sawblade_cast_all", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_sawblade_cast_all"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> LAMENT_OF_THE_MOON_LOOP = REGISTRY.register(
      "lament_of_the_moon_loop", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "lament_of_the_moon_loop"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> LAMENT_OF_THE_MOON_ACID_START = REGISTRY.register(
      "lament_of_the_moon_acid_start", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "lament_of_the_moon_acid_start"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> LAMENT_OF_THE_MOON_FIRE_START = REGISTRY.register(
      "lament_of_the_moon_fire_start", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "lament_of_the_moon_fire_start"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> RECKONING_OF_THE_ETERNAL_HUNGER_LOOP = REGISTRY.register(
      "reckoning_of_the_eternal_hunger_loop",
      () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "reckoning_of_the_eternal_hunger_loop"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> CONFLUCT_LASER_SHOOT = REGISTRY.register(
      "confluct_laser_shoot", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "confluct_laser_shoot"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> CONFLUCT_LASER_CHARGE = REGISTRY.register(
      "confluct_laser_charge", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "confluct_laser_charge"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> CONFLUCT_SWIPE_MECHANICAL = REGISTRY.register(
      "confluct_swipe_mechanical", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "confluct_swipe_mechanical"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_DEVOUR_END = REGISTRY.register(
      "zaevorath_devour_end", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_devour_end"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_DEVOUR_INTERRUPTED = REGISTRY.register(
      "zaevorath_devour_interrupted", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_devour_interrupted"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_DEVOUR_ROAR = REGISTRY.register(
      "zaevorath_devour_roar", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_devour_roar"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_CATALYTIC_BEAM_NOROAR_AQUA = REGISTRY.register(
      "zaevorath_catalytic_beam_noroar_aqua",
      () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_catalytic_beam_noroar_aqua"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_CATALYTIC_BEAM_NOROAR_FIRE = REGISTRY.register(
      "zaevorath_catalytic_beam_noroar_fire",
      () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_catalytic_beam_noroar_fire"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_CATALYTIC_BEAM_NOROAR_NATURE = REGISTRY.register(
      "zaevorath_catalytic_beam_noroar_nature",
      () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_catalytic_beam_noroar_nature"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_CATALYTIC_BEAM_ROAR_AQUA = REGISTRY.register(
      "zaevorath_catalytic_beam_roar_aqua",
      () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_catalytic_beam_roar_aqua"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_CATALYTIC_BEAM_ROAR_FIRE = REGISTRY.register(
      "zaevorath_catalytic_beam_roar_fire",
      () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_catalytic_beam_roar_fire"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_CATALYTIC_BEAM_ROAR_NATURE = REGISTRY.register(
      "zaevorath_catalytic_beam_roar_nature",
      () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_catalytic_beam_roar_nature"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_CATALYTIC_BLAST_AQUA = REGISTRY.register(
      "zaevorath_catalytic_blast_aqua", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_catalytic_blast_aqua"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_CATALYTIC_BLAST_FIRE = REGISTRY.register(
      "zaevorath_catalytic_blast_fire", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_catalytic_blast_fire"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_CATALYTIC_BLAST_NATURE = REGISTRY.register(
      "zaevorath_catalytic_blast_nature", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_catalytic_blast_nature"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_CHARGE_LASER = REGISTRY.register(
      "zaevorath_charge_laser", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_charge_laser"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_HEAD_SLAM = REGISTRY.register(
      "zaevorath_head_slam", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_head_slam"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_VERY_SHORT_GROWL = REGISTRY.register(
      "zaevorath_very_short_growl", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_very_short_growl"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_STOMP = REGISTRY.register(
      "zaevorath_stomp", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_stomp"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_CATALYTIC_STRIKE_SEQUENCE = REGISTRY.register(
      "zaevorath_catalytic_strike", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_catalytic_strike"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_SHORT_ROAR = REGISTRY.register(
      "zaevorath_short_roar", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_short_roar"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_BITE = REGISTRY.register(
      "zaevorath_bite", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_bite"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_SHORT_ROAR_2 = REGISTRY.register(
      "zaevorath_short_roar2", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_short_roar2"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_LONG_ROAR = REGISTRY.register(
      "zaevorath_long_roar", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_long_roar"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_SHORT_GROWL_TENSE = REGISTRY.register(
      "zaevorath_short_growl_tense", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_short_growl_tense"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_LONG_ROAR_2 = REGISTRY.register(
      "zaevorath_long_roar2", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_long_roar2"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_LONG_ROAR_V2 = REGISTRY.register(
      "zaevorath_long_roar_v2", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_long_roar_v2"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_PHASE_CHANGE = REGISTRY.register(
      "zaevorath_phase_change", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_phase_change"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_BURROW_STRIKE_LOOP = REGISTRY.register(
      "zaevorath_burrow_strike_loop", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_burrow_strike_loop"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_MUSIC_LOOP = REGISTRY.register(
      "zaevorath_boss_music_loop", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_boss_music_loop"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_MUSIC_START = REGISTRY.register(
      "zaevorath_boss_music_start", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_boss_music_start"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_HEAD_SWIPE = REGISTRY.register(
      "zaevorath_head_swipe", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_head_swipe"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> ZAEVORATH_SHORT_GROWL = REGISTRY.register(
      "zaevorath_short_growl", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("traveloptics", "zaevorath_short_growl"))
   );
}
