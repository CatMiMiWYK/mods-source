package com.gametechbc.traveloptics.item.imbued_echo;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;

import com.gametechbc.traveloptics.api.item.AdvancedEchoCurioLegacy;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item.Properties;

public class HolyEchoCurio extends AdvancedEchoCurioLegacy {
   public HolyEchoCurio(Properties properties) {
      super(properties, getAttributes());
   }

   @Override
   protected Map<AbstractSpell, AdvancedEchoCurioLegacy.SpellAttributes> getSpellAttributes() {
      Map<AbstractSpell, AdvancedEchoCurioLegacy.SpellAttributes> spells = new LinkedHashMap<>();
      spells.put((AbstractSpell)SpellRegistry.ANGEL_WINGS_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(1, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.BLESSING_OF_LIFE_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(10, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.CLOUD_OF_REGENERATION_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(8, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.DIVINE_SMITE_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(10, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.FORTIFY_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(6, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.GREATER_HEAL_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(5, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.GUIDING_BOLT_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(15, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.HASTE_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(3, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.HEAL_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(6, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.HEALING_CIRCLE_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(5, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.WISP_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(13, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.NULLFLARE_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(2, false, 0.1F, 1.0F));
      return spells;
   }

   @Override
   protected Component getUnassignedHoverText() {
      return Component.translatable("item.traveloptics.random_imbue_curio.holy_unassigned.tooltip");
   }

   @Override
   protected Component getAssignedHoverText() {
      return Component.translatable("item.traveloptics.random_imbue_curio.holy_assigned.tooltip").withStyle(ChatFormatting.DARK_GREEN);
   }

   @Override
   protected SoundEvent getAssignSound() {
      return (SoundEvent)SoundRegistry.HOLY_CAST.get();
   }

   private static Map<Holder<Attribute>, AttributeModifier> getAttributes() {
      Map<Holder<Attribute>, AttributeModifier> attributes = new LinkedHashMap<>();
      attributes.put(
         AttributeRegistry.HOLY_SPELL_POWER,
         new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), 0.15, Operation.ADD_MULTIPLIED_BASE)
      );
      return attributes;
   }
}
