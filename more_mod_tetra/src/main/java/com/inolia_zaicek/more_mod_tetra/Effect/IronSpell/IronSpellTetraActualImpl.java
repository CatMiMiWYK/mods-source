package com.inolia_zaicek.more_mod_tetra.Effect.IronSpell;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterPercentage;
import se.mickelus.tetra.items.modular.impl.ModularBladedItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class IronSpellTetraActualImpl {
   @OnlyIn(Dist.CLIENT)
   public static void initClient() {
      MMTFreezeTetraEffect.addGuiBars();
      MMTManaSiphonTetraEffect.addGuiBars();
      createPercentAttributeBar(AttributeRegistry.SUMMON_DAMAGE.get(), "summon_damage");
      createPercentAttributeBar(AttributeRegistry.MANA_REGEN.get(), "mana_regen");
      createPercentAttributeBar(AttributeRegistry.CAST_TIME_REDUCTION.get(), "cast_time_reduction");
      createPercentAttributeBar(AttributeRegistry.FIRE_MAGIC_RESIST.get(), "fire_magic_resist");
      createPercentAttributeBar(AttributeRegistry.ICE_MAGIC_RESIST.get(), "ice_magic_resist");
      createPercentAttributeBar(AttributeRegistry.LIGHTNING_MAGIC_RESIST.get(), "lightning_magic_resist");
      createPercentAttributeBar(AttributeRegistry.HOLY_MAGIC_RESIST.get(), "holy_magic_resist");
      createPercentAttributeBar(AttributeRegistry.ENDER_MAGIC_RESIST.get(), "ender_magic_resist");
      createPercentAttributeBar(AttributeRegistry.BLOOD_MAGIC_RESIST.get(), "blood_magic_resist");
      createPercentAttributeBar(AttributeRegistry.EVOCATION_MAGIC_RESIST.get(), "evocation_magic_resist");
      createPercentAttributeBar(AttributeRegistry.NATURE_MAGIC_RESIST.get(), "nature_magic_resist");
      createPercentAttributeBar(AttributeRegistry.ELDRITCH_MAGIC_RESIST.get(), "eldritch_magic_resist");
      createPercentAttributeBar(AttributeRegistry.SPELL_POWER.get(), "spell_power");
      createPercentAttributeBar(AttributeRegistry.ELDRITCH_SPELL_POWER.get(), "eldritch_spell_power");
   }

   public boolean canImbue(ItemStack itemStack) {
      return itemStack.getItem() instanceof ModularBladedItem;
   }

   @OnlyIn(Dist.CLIENT)
   private static void createPercentAttributeBar(net.minecraft.world.entity.ai.attributes.Attribute attribute, String languageKey) {
      IStatGetter statGetter = new MMTStatGetterPercentAttribute(attribute);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         attribute.getDescriptionId(),
         0.0,
         100.0,
         false,
         statGetter,
         LabelGetterBasic.percentageLabel,
         new TooltipGetterPercentage("more_mod_tetra.tetra_bar." + languageKey + ".tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }
}
