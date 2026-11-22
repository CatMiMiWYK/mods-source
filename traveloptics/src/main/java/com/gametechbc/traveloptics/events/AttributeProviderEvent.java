package com.gametechbc.traveloptics.events;

import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.entity.EquipmentSlotGroup;

import com.gametechbc.traveloptics.config.DependantItemsAttributeConfig;
import com.gametechbc.traveloptics.init.TravelopticsAttributes;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import java.util.UUID;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "traveloptics")
public class AttributeProviderEvent {
   @SubscribeEvent
   public static void onItemAttributeModification(ItemAttributeModifierEvent event) {
      if ((Boolean)DependantItemsAttributeConfig.attributeProviderSystemActive.get()) {
         if (true) {
            ItemStack itemStack = event.getItemStack();
            if (itemStack.getItem() == ModItems.IGNITIUM_HELMET.get()) {
               event.addModifier(
                  AttributeRegistry.FIRE_SPELL_POWER,
                  new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), (Double)DependantItemsAttributeConfig.ignitiumSetFireSpellPower.get(),
                     Operation.ADD_MULTIPLIED_BASE
                  ),
                  EquipmentSlotGroup.ARMOR
               );
               event.addModifier(
                  AttributeRegistry.MAX_MANA,
                  new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), 75.0, Operation.ADD_VALUE),
                  EquipmentSlotGroup.ARMOR
               );
            }
         }

         if (true) {
            ItemStack itemStack = event.getItemStack();
            if (itemStack.getItem() == ModItems.IGNITIUM_CHESTPLATE.get()) {
               event.addModifier(
                  AttributeRegistry.FIRE_SPELL_POWER,
                  new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), (Double)DependantItemsAttributeConfig.ignitiumSetFireSpellPower.get(),
                     Operation.ADD_MULTIPLIED_BASE
                  ),
                  EquipmentSlotGroup.ARMOR
               );
               event.addModifier(
                  AttributeRegistry.MAX_MANA,
                  new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), 75.0, Operation.ADD_VALUE),
                  EquipmentSlotGroup.ARMOR
               );
            }

            if (itemStack.getItem() == ModItems.IGNITIUM_ELYTRA_CHESTPLATE.get()) {
               event.addModifier(
                  AttributeRegistry.FIRE_SPELL_POWER,
                  new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), (Double)DependantItemsAttributeConfig.ignitiumSetFireSpellPower.get(),
                     Operation.ADD_MULTIPLIED_BASE
                  ),
                  EquipmentSlotGroup.ARMOR
               );
               event.addModifier(
                  AttributeRegistry.MAX_MANA,
                  new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), 75.0, Operation.ADD_VALUE),
                  EquipmentSlotGroup.ARMOR
               );
            }
         }

         if (true) {
            ItemStack itemStackx = event.getItemStack();
            if (itemStackx.getItem() == ModItems.IGNITIUM_LEGGINGS.get()) {
               event.addModifier(
                  AttributeRegistry.FIRE_SPELL_POWER,
                  new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), (Double)DependantItemsAttributeConfig.ignitiumSetFireSpellPower.get(),
                     Operation.ADD_MULTIPLIED_BASE
                  ),
                  EquipmentSlotGroup.ARMOR
               );
               event.addModifier(
                  AttributeRegistry.MAX_MANA,
                  new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), 75.0, Operation.ADD_VALUE),
                  EquipmentSlotGroup.ARMOR
               );
            }
         }

         if (true) {
            ItemStack itemStackx = event.getItemStack();
            if (itemStackx.getItem() == ModItems.IGNITIUM_BOOTS.get()) {
               event.addModifier(
                  AttributeRegistry.FIRE_SPELL_POWER,
                  new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), (Double)DependantItemsAttributeConfig.ignitiumSetFireSpellPower.get(),
                     Operation.ADD_MULTIPLIED_BASE
                  ),
                  EquipmentSlotGroup.ARMOR
               );
               event.addModifier(
                  AttributeRegistry.MAX_MANA,
                  new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), 75.0, Operation.ADD_VALUE),
                  EquipmentSlotGroup.ARMOR
               );
            }
         }
      }
   }

   @SubscribeEvent
   public static void onItemAttributeModificationNoConfig(ItemAttributeModifierEvent event) {
      if (true) {
         ItemStack itemStack = event.getItemStack();
         if (itemStack.getItem() == ACItemRegistry.SEA_STAFF.get()) {
            event.addModifier(
               TravelopticsAttributes.AQUA_SPELL_POWER,
               new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), 0.15, Operation.ADD_MULTIPLIED_BASE),
                  EquipmentSlotGroup.ARMOR
            );
         }

         if (itemStack.getItem() == ACItemRegistry.ORTHOLANCE.get()) {
            event.addModifier(
               TravelopticsAttributes.AQUA_SPELL_POWER,
               new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), 0.1, Operation.ADD_MULTIPLIED_BASE),
                  EquipmentSlotGroup.ARMOR
            );
            event.addModifier(
               AttributeRegistry.COOLDOWN_REDUCTION,
               new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), 0.05, Operation.ADD_MULTIPLIED_BASE),
                  EquipmentSlotGroup.ARMOR
            );
         }
      }

      if (true) {
         ItemStack itemStackx = event.getItemStack();
         if (itemStackx.getItem() == ACItemRegistry.MAGIC_CONCH.get()) {
            event.addModifier(
               AttributeRegistry.SUMMON_DAMAGE,
               new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), 0.05, Operation.ADD_MULTIPLIED_BASE),
                  EquipmentSlotGroup.ARMOR
            );
            event.addModifier(
               TravelopticsAttributes.AQUA_SPELL_POWER,
               new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), 0.1, Operation.ADD_MULTIPLIED_BASE),
                  EquipmentSlotGroup.ARMOR
            );
         }
      }
   }
}
