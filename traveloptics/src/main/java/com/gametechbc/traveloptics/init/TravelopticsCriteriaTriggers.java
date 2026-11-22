package com.gametechbc.traveloptics.init;

import com.gametechbc.traveloptics.api.advancements.TOAdvancementTrigger;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class TravelopticsCriteriaTriggers {
   public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, "traveloptics");
   public static final DeferredHolder<CriterionTrigger<?>, TOAdvancementTrigger> EVENT = TRIGGERS.register("event_trigger", TOAdvancementTrigger::new);

   public static void register(IEventBus bus) {
      TRIGGERS.register(bus);
   }
}
