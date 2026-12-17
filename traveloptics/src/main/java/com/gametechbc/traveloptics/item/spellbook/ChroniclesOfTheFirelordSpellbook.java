package com.gametechbc.traveloptics.item.spellbook;

import net.minecraft.world.item.Item.TooltipContext;

import net.minecraft.resources.ResourceLocation;

import com.gametechbc.traveloptics.config.SpellsConfig;
import com.gametechbc.traveloptics.config.ConfigDefaults;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.ImmutableMultimap.Builder;
import io.redspace.ironsspellbooks.api.item.curios.AffinityData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.item.UniqueSpellBook;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.util.MinecraftInstanceHelper;
import io.redspace.ironsspellbooks.util.TooltipsUtils;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ChroniclesOfTheFirelordSpellbook extends UniqueSpellBook {
   public ChroniclesOfTheFirelordSpellbook() {
      super(
         SpellDataRegistryHolder.of(
            new SpellDataRegistryHolder[]{
               new SpellDataRegistryHolder(SpellRegistry.FLAMING_STRIKE_SPELL, 6), new SpellDataRegistryHolder(TravelopticsSpells.METEOR_STORM, 6)
            }
         ),
         10,
         new Properties()
      );
      this.withSpellbookAttributes(
            new AttributeContainer(AttributeRegistry.MAX_MANA, 300.0 * ConfigDefaults.get(SpellsConfig.SPELLS_SPEC, SpellsConfig.chroniclesFirelordMaxManaMultiplier), Operation.ADD_VALUE),
            new AttributeContainer(AttributeRegistry.FIRE_SPELL_POWER, 0.2 * ConfigDefaults.get(SpellsConfig.SPELLS_SPEC, SpellsConfig.chroniclesFirelordFireSpellPowerMultiplier), Operation.ADD_MULTIPLIED_BASE),
            new AttributeContainer(AttributeRegistry.COOLDOWN_REDUCTION, 0.1 * ConfigDefaults.get(SpellsConfig.SPELLS_SPEC, SpellsConfig.chroniclesFirelordCooldownReductionMultiplier), Operation.ADD_MULTIPLIED_BASE)

      );
   }

   public void appendHoverText(@NotNull ItemStack itemStack, @Nullable TooltipContext level, @NotNull List<Component> lines, @NotNull TooltipFlag flag) {
      super.appendHoverText(itemStack, level, lines, flag);
      AffinityData affinityData = AffinityData.getAffinityData(itemStack);
      AbstractSpell spell = affinityData.getSpell();
      if (spell != SpellRegistry.none()) {
         SchoolType school = spell.getSchoolType();
         int i = TooltipsUtils.indexOfComponent(lines, "tooltip.irons_spellbooks.spellbook_spell_count");
         lines.add(
            i < 0 ? lines.size() : i + 1,
            Component.translatable(
                  "tooltip.irons_spellbooks.enhance_spell_level",
                  new Object[]{spell.getDisplayName(MinecraftInstanceHelper.instance.player()).withStyle(school != null ? school.getDisplayName().getStyle() : Style.EMPTY)}
               )
               .withStyle(ChatFormatting.RED)
         );
      }
   }

   public void initializeSpellContainer(ItemStack itemStack) {
      if (itemStack != null) {
         super.initializeSpellContainer(itemStack);
         AffinityData.setAffinityData(itemStack, (AbstractSpell)TravelopticsSpells.BURNING_JUDGMENT.get());
      }
   }
}
