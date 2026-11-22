package com.gametechbc.traveloptics.init;

import net.minecraft.network.codec.StreamCodec;

import net.minecraft.network.RegistryFriendlyByteBuf;


import net.minecraft.core.registries.BuiltInRegistries;
import com.gametechbc.traveloptics.particle.animated_star.AnimatedStarAquaParticleOptions;
import com.gametechbc.traveloptics.particle.animated_star.AnimatedStarFireParticleOptions;
import com.gametechbc.traveloptics.particle.animated_star.AnimatedStarLunaParticleOptions;
import com.gametechbc.traveloptics.particle.animated_star.AnimatedStarNatureParticleOptions;
import com.gametechbc.traveloptics.particle.charging_trail.ChargingTrailParticleOptions;
import com.gametechbc.traveloptics.particle.charging_trail_depth.ChargingTrailDepthParticleOptions;
import com.gametechbc.traveloptics.particle.colorful_bubble.ColorfulBubbleParticleOptions;
import com.gametechbc.traveloptics.particle.custom_cozy_smoke.CustomCozySmokeParticleOptions;
import com.gametechbc.traveloptics.particle.energy_dust.EnergyDustParticleOptions;
import com.gametechbc.traveloptics.particle.glowing_enchantment.GlowingEnchantmentParticleOptions;
import com.gametechbc.traveloptics.particle.jump_indicator.JumpIndicatorParticleOptions;
import com.gametechbc.traveloptics.particle.jump_indicator.JumpIndicatorPurpleParticleOptions;
import com.gametechbc.traveloptics.particle.nightwarden_slash.NightwardenSlashParticleOptions;
import com.gametechbc.traveloptics.particle.reaction_text.ReactionTextParticleOptions;
import com.gametechbc.traveloptics.particle.reverse_blastwave.ReverseBlastwaveParticleOptions;
import com.gametechbc.traveloptics.particle.sleep_z.SleepZParticleOptions;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TravelopticsParticles {
   public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, "traveloptics");
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> CURSED_BLAST = PARTICLE_TYPES.register("cursed_blast", () -> new SimpleParticleType(true));
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ABYSS_SPIKE_PARTICLE = PARTICLE_TYPES.register("abyss_spike", () -> new SimpleParticleType(false));
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WATER_PARTICLE = PARTICLE_TYPES.register("water", () -> new SimpleParticleType(false));
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WATER_BUBBLE_PARTICLE = PARTICLE_TYPES.register("water_bubble", () -> new SimpleParticleType(false));
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WATER_DROP_PARTICLE = PARTICLE_TYPES.register("water_drop", () -> new SimpleParticleType(false));
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ACID_DROP_PARTICLE = PARTICLE_TYPES.register("acid_drop", () -> new SimpleParticleType(false));
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BLUE_CORAL_BUBBLE_PARTICLE = PARTICLE_TYPES.register(
      "blue_coral_bubble", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PINK_CORAL_BUBBLE_PARTICLE = PARTICLE_TYPES.register(
      "pink_coral_bubble", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> RED_CORAL_BUBBLE_PARTICLE = PARTICLE_TYPES.register(
      "red_coral_bubble", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> YELLOW_CORAL_BUBBLE_PARTICLE = PARTICLE_TYPES.register(
      "yellow_coral_bubble", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GLOWING_REVERSE_PORTAL_PARTICLE = PARTICLE_TYPES.register(
      "glowing_reverse_particle", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PURPLE_STAR_INWARD_PARTICLE = PARTICLE_TYPES.register(
      "purple_star_inward", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PURPLE_STAR_OUTWARD_PARTICLE = PARTICLE_TYPES.register(
      "purple_star_outward", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> RED_STAR_INWARD_PARTICLE = PARTICLE_TYPES.register(
      "red_star_inward", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> RED_STAR_OUTWARD_PARTICLE = PARTICLE_TYPES.register(
      "red_star_outward", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ACID_BUBBLE_ENERGY_PARTICLE = PARTICLE_TYPES.register(
      "acid_bubble_energy", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WATER_BUBBLE_ENERGY_PARTICLE = PARTICLE_TYPES.register(
      "water_bubble_energy", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ACIDIC_SMOKE_PARTICLE = PARTICLE_TYPES.register("acidic_smoke", () -> new SimpleParticleType(false));
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ACID_DROP_ENERGY_PARTICLE = PARTICLE_TYPES.register(
      "acid_drop_energy", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WATER_DROP_ENERGY_PARTICLE = PARTICLE_TYPES.register(
      "water_drop_energy", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LAVA_DROP_ENERGY_PARTICLE = PARTICLE_TYPES.register(
      "lava_drop_energy", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> MOON_BUBBLE_ENERGY = PARTICLE_TYPES.register(
      "moon_bubble_energy", () -> new SimpleParticleType(false)
   );
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SANDSTORM = PARTICLE_TYPES.register("sandstorm", () -> new SimpleParticleType(true));
   public static final DeferredHolder<ParticleType<?>, ParticleType<GlowingEnchantmentParticleOptions>> GLOWING_ENCHANT = PARTICLE_TYPES.register(
      "glowing_enchant", () -> new ParticleType<GlowingEnchantmentParticleOptions>(true) {
            public MapCodec<GlowingEnchantmentParticleOptions> codec() {
               return GlowingEnchantmentParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, GlowingEnchantmentParticleOptions> streamCodec() {
               return GlowingEnchantmentParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<ColorfulBubbleParticleOptions>> COLORFUL_BUBBLE = PARTICLE_TYPES.register(
      "colorful_bubble", () -> new ParticleType<ColorfulBubbleParticleOptions>(true) {
            public MapCodec<ColorfulBubbleParticleOptions> codec() {
               return ColorfulBubbleParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, ColorfulBubbleParticleOptions> streamCodec() {
               return ColorfulBubbleParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<ReverseBlastwaveParticleOptions>> REVERSE_BLASTWAVE = PARTICLE_TYPES.register(
      "reverse_blastwave", () -> new ParticleType<ReverseBlastwaveParticleOptions>(true) {
            public MapCodec<ReverseBlastwaveParticleOptions> codec() {
               return ReverseBlastwaveParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, ReverseBlastwaveParticleOptions> streamCodec() {
               return ReverseBlastwaveParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<NightwardenSlashParticleOptions>> NIGHTWARDEN_SLASH_PARTICLE = PARTICLE_TYPES.register(
      "nightwarden_slash_particle", () -> new ParticleType<NightwardenSlashParticleOptions>(true) {
            public MapCodec<NightwardenSlashParticleOptions> codec() {
               return NightwardenSlashParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, NightwardenSlashParticleOptions> streamCodec() {
               return NightwardenSlashParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<ChargingTrailParticleOptions>> CHARGING_TRAIL = PARTICLE_TYPES.register(
      "charging_trail", () -> new ParticleType<ChargingTrailParticleOptions>(false) {
            public MapCodec<ChargingTrailParticleOptions> codec() {
               return ChargingTrailParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, ChargingTrailParticleOptions> streamCodec() {
               return ChargingTrailParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<ChargingTrailDepthParticleOptions>> CHARGING_TRAIL_DEPTH = PARTICLE_TYPES.register(
      "charging_trail_depth", () -> new ParticleType<ChargingTrailDepthParticleOptions>(false) {
            public MapCodec<ChargingTrailDepthParticleOptions> codec() {
               return ChargingTrailDepthParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, ChargingTrailDepthParticleOptions> streamCodec() {
               return ChargingTrailDepthParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<CustomCozySmokeParticleOptions>> CUSTOM_COZY_SMOKE = PARTICLE_TYPES.register(
      "custom_cozy_smoke", () -> new ParticleType<CustomCozySmokeParticleOptions>(false) {
            public MapCodec<CustomCozySmokeParticleOptions> codec() {
               return CustomCozySmokeParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, CustomCozySmokeParticleOptions> streamCodec() {
               return CustomCozySmokeParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<AnimatedStarFireParticleOptions>> ANIMATED_STAR_FIRE = PARTICLE_TYPES.register(
      "animated_star_fire", () -> new ParticleType<AnimatedStarFireParticleOptions>(false) {
            public MapCodec<AnimatedStarFireParticleOptions> codec() {
               return AnimatedStarFireParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, AnimatedStarFireParticleOptions> streamCodec() {
               return AnimatedStarFireParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<AnimatedStarNatureParticleOptions>> ANIMATED_STAR_NATURE = PARTICLE_TYPES.register(
      "animated_star_nature", () -> new ParticleType<AnimatedStarNatureParticleOptions>(false) {
            public MapCodec<AnimatedStarNatureParticleOptions> codec() {
               return AnimatedStarNatureParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, AnimatedStarNatureParticleOptions> streamCodec() {
               return AnimatedStarNatureParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<AnimatedStarAquaParticleOptions>> ANIMATED_STAR_AQUA = PARTICLE_TYPES.register(
      "animated_star_aqua", () -> new ParticleType<AnimatedStarAquaParticleOptions>(false) {
            public MapCodec<AnimatedStarAquaParticleOptions> codec() {
               return AnimatedStarAquaParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, AnimatedStarAquaParticleOptions> streamCodec() {
               return AnimatedStarAquaParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<AnimatedStarLunaParticleOptions>> ANIMATED_STAR_LUNA = PARTICLE_TYPES.register(
      "animated_star_luna", () -> new ParticleType<AnimatedStarLunaParticleOptions>(false) {
            public MapCodec<AnimatedStarLunaParticleOptions> codec() {
               return AnimatedStarLunaParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, AnimatedStarLunaParticleOptions> streamCodec() {
               return AnimatedStarLunaParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<JumpIndicatorParticleOptions>> JUMP_INDICATOR = PARTICLE_TYPES.register(
      "jump_indicator", () -> new ParticleType<JumpIndicatorParticleOptions>(false) {
            public MapCodec<JumpIndicatorParticleOptions> codec() {
               return JumpIndicatorParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, JumpIndicatorParticleOptions> streamCodec() {
               return JumpIndicatorParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<JumpIndicatorPurpleParticleOptions>> JUMP_INDICATOR_PURPLE = PARTICLE_TYPES.register(
      "jump_indicator_purple", () -> new ParticleType<JumpIndicatorPurpleParticleOptions>(false) {
            public MapCodec<JumpIndicatorPurpleParticleOptions> codec() {
               return JumpIndicatorPurpleParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, JumpIndicatorPurpleParticleOptions> streamCodec() {
               return JumpIndicatorPurpleParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<SleepZParticleOptions>> SLEEP_Z = PARTICLE_TYPES.register(
      "sleep_z", () -> new ParticleType<SleepZParticleOptions>(false) {
            public MapCodec<SleepZParticleOptions> codec() {
               return SleepZParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, SleepZParticleOptions> streamCodec() {
               return SleepZParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<ReactionTextParticleOptions>> REACTION_TEXT = PARTICLE_TYPES.register(
      "reaction_text", () -> new ParticleType<ReactionTextParticleOptions>(false) {
            public MapCodec<ReactionTextParticleOptions> codec() {
               return ReactionTextParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, ReactionTextParticleOptions> streamCodec() {
               return ReactionTextParticleOptions.STREAM_CODEC;
            }
         }
   );
   public static final DeferredHolder<ParticleType<?>, ParticleType<EnergyDustParticleOptions>> ENERGY_DUST = PARTICLE_TYPES.register(
      "energy_dust", () -> new ParticleType<EnergyDustParticleOptions>(false) {
            public MapCodec<EnergyDustParticleOptions> codec() {
               return EnergyDustParticleOptions.CODEC;
            }
            public StreamCodec<? super RegistryFriendlyByteBuf, EnergyDustParticleOptions> streamCodec() {
               return EnergyDustParticleOptions.STREAM_CODEC;
            }
         }
   );

   public static void register(IEventBus eventBus) {
      PARTICLE_TYPES.register(eventBus);
   }
}
