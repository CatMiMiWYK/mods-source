package com.inolia_zaicek.more_mod_tetra.Util;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public class MMTCuriousHelper implements ICurioItem {
   public static Multimap<Attribute, AttributeModifier> Curios$fixIdentifiers(SlotContext slotContext, Multimap<Attribute, AttributeModifier> modifiers) {
      return (Multimap<Attribute, AttributeModifier>)Optional.ofNullable(modifiers)
         .map(Multimap::entries)
         .map(Collection::stream)
         .map(
            entries -> entries.collect(
                  Multimaps.toMultimap(
                     Entry::getKey,
                     entry -> {
                        ResourceLocation newUUID = ResourceLocation.fromNamespaceAndPath(
                           "more_mod_tetra",
                           UUID.nameUUIDFromBytes(
                                 (((AttributeModifier)entry.getValue()).id().toString() + slotContext.identifier() + slotContext.index())
                                    .getBytes(StandardCharsets.UTF_8)
                              )
                              .toString()
                        );
                        return new AttributeModifier(
                           newUUID,
                           ((AttributeModifier)entry.getValue()).amount(),
                           ((AttributeModifier)entry.getValue()).operation()
                        );
                     },
                     ArrayListMultimap::create
                  )
               )
         )
         .orElse(ArrayListMultimap.create());
   }

   public static Multimap<Holder<Attribute>, AttributeModifier> Curios$toHolders(Multimap<Attribute, AttributeModifier> modifiers) {
      Multimap<Holder<Attribute>, AttributeModifier> result = ArrayListMultimap.create();
      if (modifiers != null) {
         for (Entry<Attribute, AttributeModifier> entry : modifiers.entries()) {
            result.put(BuiltInRegistries.ATTRIBUTE.wrapAsHolder(entry.getKey()), entry.getValue());
         }
      }
      return result;
   }
}
