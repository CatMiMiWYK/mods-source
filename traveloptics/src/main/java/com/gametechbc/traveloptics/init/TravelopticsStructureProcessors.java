package com.gametechbc.traveloptics.init;

import com.gametechbc.traveloptics.worldgen.ClearForeignLiquidsProcessor;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class TravelopticsStructureProcessors {
   public static final DeferredRegister<StructureProcessorType<?>> REGISTRY = DeferredRegister.create(
      Registries.STRUCTURE_PROCESSOR, "traveloptics"
   );

   public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<ClearForeignLiquidsProcessor>> CLEAR_FOREIGN_LIQUIDS = REGISTRY.register(
      "clear_foreign_liquids", () -> () -> ClearForeignLiquidsProcessor.CODEC
   );

   public static void register(IEventBus eventBus) {
      REGISTRY.register(eventBus);
   }
}
