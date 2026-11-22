package com.gametechbc.traveloptics.api.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class TOAdvancementTrigger extends SimpleCriterionTrigger<TOAdvancementTrigger.TriggerInstance> {
   private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("traveloptics", "event_trigger");

   public ResourceLocation getId() {
      return ID;
   }

   public Codec<TOAdvancementTrigger.TriggerInstance> codec() {
      return TOAdvancementTrigger.TriggerInstance.CODEC;
   }

   public void trigger(ServerPlayer player, String eventId) {
      this.trigger(player, instance -> instance.matches(eventId));
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, String eventId) implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<TOAdvancementTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
                  EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TOAdvancementTrigger.TriggerInstance::player),
                  Codec.STRING.fieldOf("event_id").forGetter(TOAdvancementTrigger.TriggerInstance::eventId)
               )
               .apply(instance, TOAdvancementTrigger.TriggerInstance::new)
      );

      public static TOAdvancementTrigger.TriggerInstance forEvent(String eventId) {
         return new TOAdvancementTrigger.TriggerInstance(Optional.empty(), eventId);
      }

      public boolean matches(String triggeredId) {
         return this.eventId.equals(triggeredId);
      }
   }
}
