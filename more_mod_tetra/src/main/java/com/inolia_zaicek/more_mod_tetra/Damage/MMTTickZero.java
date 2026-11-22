package com.inolia_zaicek.more_mod_tetra.Damage;

import javax.annotation.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class MMTTickZero {
   public static final ResourceKey<DamageType> TRUEDAMAGE = create("truedamage");
   public static final ResourceKey<DamageType> DOTDAMAGE = create("dotdamage");
   public static final ResourceKey<DamageType> TICKAMAGE = create("tickdamage");
   public static final ResourceKey<DamageType> TICKMAMAGE = create("tickmdamage");

   private static ResourceKey<DamageType> create(String name) {
      return ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", name));
   }

   public static DamageSource source(Level level, ResourceKey<DamageType> type, @Nullable Entity direct, @Nullable Entity causing) {
      return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type), direct, causing);
   }

   public static DamageSource hasSource(Level level, ResourceKey<DamageType> type, @Nullable Entity entity) {
      return source(level, type, entity, entity);
   }

   public static DamageSource source(Level level, ResourceKey<DamageType> type) {
      return source(level, type, null, null);
   }
}
