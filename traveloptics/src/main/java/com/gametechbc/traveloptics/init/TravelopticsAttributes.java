package com.gametechbc.traveloptics.init;


import net.minecraft.core.registries.BuiltInRegistries;
import io.redspace.ironsspellbooks.api.attribute.MagicRangedAttribute;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

@EventBusSubscriber(
   modid = "traveloptics",
   bus = EventBusSubscriber.Bus.MOD
)
public class TravelopticsAttributes {
   public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, "traveloptics");
   public static final DeferredHolder<Attribute, Attribute> AQUA_MAGIC_RESIST = aquaResistanceAttribute("aqua");
   public static final DeferredHolder<Attribute, Attribute> AQUA_SPELL_POWER = aquaPowerAttribute("aqua");

   public static DeferredHolder<Attribute, Attribute> aquaResistanceAttribute(String id) {
      return ATTRIBUTES.register(
         id + "_magic_resist", () -> new MagicRangedAttribute("attribute.traveloptics." + id + "_magic_resist", 1.0, -100.0, 100.0).setSyncable(true)
      );
   }

   public static DeferredHolder<Attribute, Attribute> aquaPowerAttribute(String id) {
      return ATTRIBUTES.register(
         id + "_spell_power", () -> new MagicRangedAttribute("attribute.traveloptics." + id + "_spell_power", 1.0, -100.0, 100.0).setSyncable(true)
      );
   }

   @SubscribeEvent
   public static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
      event.getTypes().forEach(entity -> {
         event.add(entity, AQUA_SPELL_POWER);
         event.add(entity, AQUA_MAGIC_RESIST);
      });
   }
}
