package com.gametechbc.traveloptics.item.imbued_echo;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;

import com.gametechbc.traveloptics.api.item.AdvancedEchoCurioLegacy;
import com.gametechbc.traveloptics.init.TravelopticsAttributes;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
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

public class AquaEchoCurio extends AdvancedEchoCurioLegacy {
   public AquaEchoCurio(Properties properties) {
      super(properties, getAttributes());
   }

   @Override
   protected Map<AbstractSpell, AdvancedEchoCurioLegacy.SpellAttributes> getSpellAttributes() {
      Map<AbstractSpell, AdvancedEchoCurioLegacy.SpellAttributes> spells = new LinkedHashMap<>();
      spells.put((AbstractSpell)TravelopticsSpells.AQUA_MISSILES_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(6, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.BUBBLE_SPRAY_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(13, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.CORAL_BARRAGE_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(8, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.FLOODGATE_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(3, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.FLOOD_SLASH_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(10, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.HYDROSHOT_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(15, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.JET_STREAM_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(14, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.RAINFALL_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(2, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.TIDAL_GRASP_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(4, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.TSUNAMI_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(5, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.VORTEX_OF_THE_DEEP_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(1, false, 0.1F, 1.0F));
      return spells;
   }

   @Override
   protected Component getUnassignedHoverText() {
      return Component.translatable("item.traveloptics.random_imbue_curio.aqua_unassigned.tooltip");
   }

   @Override
   protected Component getAssignedHoverText() {
      return Component.translatable("item.traveloptics.random_imbue_curio.aqua_assigned.tooltip").withStyle(ChatFormatting.DARK_GREEN);
   }

   @Override
   protected SoundEvent getAssignSound() {
      return (SoundEvent)TravelopticsSounds.AQUA_CAST_2.get();
   }

   private static Map<Holder<Attribute>, AttributeModifier> getAttributes() {
      Map<Holder<Attribute>, AttributeModifier> attributes = new LinkedHashMap<>();
      attributes.put(
         TravelopticsAttributes.AQUA_SPELL_POWER,
         new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), 0.15, Operation.ADD_MULTIPLIED_BASE)
      );
      return attributes;
   }
}
