package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss;

import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import java.util.Set;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;

public class ZaevorathShieldInteractionRegistry {
   public static final Set<ResourceKey<DamageType>> ENVIRONMENTAL_IMMUNITIES = Set.of(
      DamageTypes.IN_FIRE,
      DamageTypes.ON_FIRE,
      DamageTypes.LAVA,
      DamageTypes.CACTUS,
      DamageTypes.EXPLOSION,
      DamageTypes.IN_WALL,
      DamageTypes.STARVE,
      DamageTypes.DROWN,
      DamageTypes.SWEET_BERRY_BUSH,
      DamageTypes.FREEZE
   );

   public static boolean canDamageShield(ZaevorathBossEntity.ShieldElement shieldElement, DamageSource source) {
      return switch (shieldElement) {
         case NATURE -> source.is(ISSDamageTypes.FIRE_MAGIC);
         case FIRE -> source.is(TravelopticsDamageTypes.AQUA_MAGIC);
         case AQUA -> source.is(ISSDamageTypes.LIGHTNING_MAGIC);
      };
   }

   public static boolean canHealShield(ZaevorathBossEntity.ShieldElement shieldElement, DamageSource source) {
      return switch (shieldElement) {
         case NATURE -> source.is(ISSDamageTypes.NATURE_MAGIC);
         case FIRE -> source.is(ISSDamageTypes.FIRE_MAGIC);
         case AQUA -> source.is(TravelopticsDamageTypes.AQUA_MAGIC);
      };
   }

   public static boolean canDamageHealth(DamageSource source) {
      return source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK) || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO);
   }

   public static boolean isEnvironmentalDamage(DamageSource source) {
      return ENVIRONMENTAL_IMMUNITIES.stream().anyMatch(source::is);
   }
}
