package com.gametechbc.traveloptics.effects;

import net.minecraft.resources.ResourceLocation;

import com.gametechbc.traveloptics.init.TravelopticsItems;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class AzureFrenzyEffect extends MobEffect {
   private static final ResourceLocation ATTACK_SPEED_UUID = ResourceLocation.fromNamespaceAndPath("traveloptics", "difficulty_modifier");

   public AzureFrenzyEffect() {
      super(MobEffectCategory.BENEFICIAL, 49151);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      ItemStack mainHand = entity.getMainHandItem();
      List<Item> allowedWeapons = List.of(
         (Item)TravelopticsItems.GALENIC_POLARIZER.get(),
         (Item)TravelopticsItems.GALENIC_POLARIZER_LEVEL_ONE.get(),
         (Item)TravelopticsItems.GALENIC_POLARIZER_LEVEL_TWO.get(),
         (Item)TravelopticsItems.GALENIC_POLARIZER_LEVEL_THREE.get()
      );
      AttributeInstance attackSpeedInstance = entity.getAttribute(Attributes.ATTACK_SPEED);
      if (attackSpeedInstance != null) {
         boolean hasModifier = attackSpeedInstance.getModifier(ATTACK_SPEED_UUID) != null;
         boolean shouldHaveModifier = allowedWeapons.contains(mainHand.getItem());
         if (shouldHaveModifier && !hasModifier) {
            double amount = 0.05 * (double)(amplifier + 1);
            AttributeModifier modifier = new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "azure_frenzy_attack_speed"), amount, Operation.ADD_MULTIPLIED_BASE);
            attackSpeedInstance.addTransientModifier(modifier);
         } else if (!shouldHaveModifier && hasModifier) {
            attackSpeedInstance.removeModifier(ATTACK_SPEED_UUID);
         }
      }
      return true;
   }

   public void removeAttributeModifiers(LivingEntity entity) {
      AttributeInstance attackSpeedInstance = entity.getAttribute(Attributes.ATTACK_SPEED);
      if (attackSpeedInstance != null) {
         attackSpeedInstance.removeModifier(ATTACK_SPEED_UUID);
      }

      super.removeAttributeModifiers(entity.getAttributes());
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
