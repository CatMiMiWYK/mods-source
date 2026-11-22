package com.gametechbc.traveloptics.init;

import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TravelopticsSchools {
   public static final DeferredRegister<SchoolType> TRAVELOPTICS_SCHOOLS = DeferredRegister.create(SchoolRegistry.SCHOOL_REGISTRY_KEY, "traveloptics");
   public static final ResourceLocation AQUA_RESOURCE = ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua");
   public static final DeferredHolder<SchoolType, SchoolType> AQUA = registerSchool(
      new SchoolType(
         AQUA_RESOURCE,
         TravelopticsTags.AQUA_FOCUS,
         Component.translatable("school.traveloptics.aqua").withStyle(style -> style.withColor(5745885)),
         TravelopticsAttributes.AQUA_SPELL_POWER,
         TravelopticsAttributes.AQUA_MAGIC_RESIST,
         ACSoundRegistry.SEA_STAFF_CAST,
         TravelopticsDamageTypes.AQUA_MAGIC
      )
   );

   public static DeferredHolder<SchoolType, SchoolType> registerSchool(SchoolType schoolType) {
      return TRAVELOPTICS_SCHOOLS.register(schoolType.getId().getPath(), () -> schoolType);
   }
}
