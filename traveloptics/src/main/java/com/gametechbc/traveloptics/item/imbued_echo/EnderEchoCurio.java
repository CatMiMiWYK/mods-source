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

public class EnderEchoCurio extends AdvancedEchoCurioLegacy {
   public EnderEchoCurio(Properties properties) {
      super(properties, getAttributes());
   }

   @Override
   protected Map<AbstractSpell, AdvancedEchoCurioLegacy.SpellAttributes> getSpellAttributes() {
      Map<AbstractSpell, AdvancedEchoCurioLegacy.SpellAttributes> spells = new LinkedHashMap<>();
      spells.put((AbstractSpell)SpellRegistry.BLACK_HOLE_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(1, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.COUNTERSPELL_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(12, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.DRAGON_BREATH_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(13, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.ECHOING_STRIKES_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(4, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.EVASION_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(5, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.MAGIC_ARROW_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(9, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.MAGIC_MISSILE_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(8, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.PORTAL_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(2, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.RECALL_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(4, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.STARFALL_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(15, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.SUMMON_ENDER_CHEST_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(6, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.TELEPORT_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(4, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.CURSED_MINEFIELD_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(6, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.ORBITAL_VOID_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(2, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.VOID_ERUPTION_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(4, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.VORTEX_PUNCH_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(1, false, 0.1F, 1.0F));
      return spells;
   }

   @Override
   protected Component getUnassignedHoverText() {
      return Component.translatable("item.traveloptics.random_imbue_curio.ender_unassigned.tooltip");
   }

   @Override
   protected Component getAssignedHoverText() {
      return Component.translatable("item.traveloptics.random_imbue_curio.ender_assigned.tooltip").withStyle(ChatFormatting.DARK_GREEN);
   }

   @Override
   protected SoundEvent getAssignSound() {
      return (SoundEvent)SoundRegistry.ENDER_CAST.get();
   }

   private static Map<Holder<Attribute>, AttributeModifier> getAttributes() {
      Map<Holder<Attribute>, AttributeModifier> attributes = new LinkedHashMap<>();
      attributes.put(
         AttributeRegistry.ENDER_SPELL_POWER,
         new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), 0.15, Operation.ADD_MULTIPLIED_BASE)
      );
      return attributes;
   }
}
