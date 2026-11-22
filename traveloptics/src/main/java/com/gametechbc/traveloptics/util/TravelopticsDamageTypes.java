package com.gametechbc.traveloptics.util;

import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class TravelopticsDamageTypes {
   public static final ResourceKey<DamageType> NULLFLARE_BLAST = register("nullflare_blast");
   public static final ResourceKey<DamageType> NULLFLARE_FIRE = register("nullflare_fire");
   public static final ResourceKey<DamageType> NULLFLARE_ICE = register("nullflare_ice");
   public static final ResourceKey<DamageType> VOIDSTRIKE_REAPER_BONUS_DAMAGE = register("voidstrike_reaper_bonus_damage");
   public static final ResourceKey<DamageType> REVERSAL = register("reversal");
   public static final ResourceKey<DamageType> VOID_UPPERCUT = register("void_uppercut");
   public static final ResourceKey<DamageType> AERIAL_COLLAPSE = register("aerial_collapse");
   public static final ResourceKey<DamageType> EXTENDED_WATER_BOLT = register("extended_water_bolt");
   public static final ResourceKey<DamageType> BLACKOUT = register("blackout");
   public static final ResourceKey<DamageType> ASTEROID_IMPACT_CRATER = register("asteroid_impact_crater");
   public static final ResourceKey<DamageType> AQUA_MAGIC = register("aqua_magic");
   public static final ResourceKey<DamageType> LINGERING_STRAIN = register("lingering_strain");
   public static final ResourceKey<DamageType> PRIMORDIAL_CREST = register("primordial_crest");
   public static final ResourceKey<DamageType> TECTONIC_CREST = register("tectonic_crest");
   public static final ResourceKey<DamageType> BLIZZARD_DAMAGE = register("blizzard_damage");
   public static final ResourceKey<DamageType> LAMENT_OF_THE_MOON = register("lament_of_the_moon");
   public static final ResourceKey<DamageType> ETERNAL_HUNGER = register("eternal_hunger");
   public static final ResourceKey<DamageType> PHANTOM_BLOOM = register("phantom_bloom");
   public static final ResourceKey<DamageType> ZAEVORATH_MAGIC = register("zaevorath_magic");

   public static ResourceKey<DamageType> register(String name) {
      return ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("traveloptics", name));
   }

   public static DamageSource causeLamentOfTheMoonDamage(LivingEntity target, LivingEntity attacker) {
      return new DamageSource(DamageSources.getHolderFromResource(target, LAMENT_OF_THE_MOON), attacker);
   }

   public static DamageSource causeEternalHungerDamage(LivingEntity target, LivingEntity attacker) {
      return new DamageSource(DamageSources.getHolderFromResource(target, ETERNAL_HUNGER), attacker);
   }

   public static DamageSource causeZaevorathMagicDamage(Entity target, Entity attacker) {
      return new DamageSource(DamageSources.getHolderFromResource(target, ZAEVORATH_MAGIC), attacker);
   }
}
