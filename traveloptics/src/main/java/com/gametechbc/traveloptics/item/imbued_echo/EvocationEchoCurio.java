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

public class EvocationEchoCurio extends AdvancedEchoCurioLegacy {
   public EvocationEchoCurio(Properties properties) {
      super(properties, getAttributes());
   }

   @Override
   protected Map<AbstractSpell, AdvancedEchoCurioLegacy.SpellAttributes> getSpellAttributes() {
      Map<AbstractSpell, AdvancedEchoCurioLegacy.SpellAttributes> spells = new LinkedHashMap<>();
      spells.put((AbstractSpell)SpellRegistry.ARROW_VOLLEY_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(14, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.CHAIN_CREEPER_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(13, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.FANG_STRIKE_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(11, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.FANG_WARD_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(12, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.FIRECRACKER_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(10, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.GUST_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(8, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.INVISIBILITY_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(2, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.LOB_CREEPER_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(12, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.SHIELD_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(15, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.SLOW_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(3, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.SPECTRAL_HAMMER_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(7, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.SUMMON_HORSE_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(7, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.SUMMON_VEX_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(6, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)SpellRegistry.WOLOLO_SPELL.get(), new AdvancedEchoCurioLegacy.SpellAttributes(1, false, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.ASHEN_BREATH.get(), new AdvancedEchoCurioLegacy.SpellAttributes(5, true, 0.1F, 1.0F));
      spells.put((AbstractSpell)TravelopticsSpells.LINGERING_STRAIN.get(), new AdvancedEchoCurioLegacy.SpellAttributes(2, false, 0.1F, 1.0F));
      return spells;
   }

   @Override
   protected Component getUnassignedHoverText() {
      return Component.translatable("item.traveloptics.random_imbue_curio.evocation_unassigned.tooltip");
   }

   @Override
   protected Component getAssignedHoverText() {
      return Component.translatable("item.traveloptics.random_imbue_curio.evocation_assigned.tooltip").withStyle(ChatFormatting.DARK_GREEN);
   }

   @Override
   protected SoundEvent getAssignSound() {
      return (SoundEvent)SoundRegistry.EVOCATION_CAST.get();
   }

   private static Map<Holder<Attribute>, AttributeModifier> getAttributes() {
      Map<Holder<Attribute>, AttributeModifier> attributes = new LinkedHashMap<>();
      attributes.put(
         AttributeRegistry.EVOCATION_SPELL_POWER,
         new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_412b5a662b434c18ab056de0bb4d64d3"), 0.15, Operation.ADD_MULTIPLIED_BASE)
      );
      return attributes;
   }
}
