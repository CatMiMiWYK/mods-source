package com.gametechbc.traveloptics.loot;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

public class TravelopticsLootModifiers {
   public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS = DeferredRegister.create(
      Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, "traveloptics"
   );
   public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<? extends IGlobalLootModifier>> KEY_LOOT = LOOT_MODIFIER_SERIALIZERS.register(
      "key_loot", () -> MapCodec.assumeMapUnsafe(KeyLootModifier.CODEC.get())
   );
   public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<? extends IGlobalLootModifier>> UNIVERSAL_LOOT = LOOT_MODIFIER_SERIALIZERS.register(
      "universal_loot", () -> MapCodec.assumeMapUnsafe(UniversalLootModifier.CODEC.get())
   );

   public static void register(IEventBus bus) {
      LOOT_MODIFIER_SERIALIZERS.register(bus);
   }
}
