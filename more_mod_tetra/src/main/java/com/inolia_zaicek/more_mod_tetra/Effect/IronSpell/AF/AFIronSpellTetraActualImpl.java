package com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.AF;

import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.MMTFreezeTetraEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.MMTManaSiphonTetraEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.MMTStatGetterPercentAttribute;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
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

public class AFIronSpellTetraActualImpl {
   private static final ResourceLocation SOUND_MAGIC_RESIST = ResourceLocation.fromNamespaceAndPath("familiarslib", "sound_magic_resist");
   private static final ResourceLocation SOUND_SPELL_POWER = ResourceLocation.fromNamespaceAndPath("familiarslib", "sound_spell_power");

   @OnlyIn(Dist.CLIENT)
   public static void initClient() {
      MMTFreezeTetraEffect.addGuiBars();
      MMTManaSiphonTetraEffect.addGuiBars();
      createPercentAttributeBar(BuiltInRegistries.ATTRIBUTE.get(SOUND_MAGIC_RESIST), "sound_magic_resist");
      createPercentAttributeBar(BuiltInRegistries.ATTRIBUTE.get(SOUND_SPELL_POWER), "sound_spell_power");
   }

   public boolean canImbue(ItemStack itemStack) {
      return itemStack.getItem() instanceof ModularBladedItem;
   }

   @OnlyIn(Dist.CLIENT)
   private static void createPercentAttributeBar(Attribute attribute, String languageKey) {
      if (attribute == null) {
         return;
      }
      IStatGetter statGetter = new MMTStatGetterPercentAttribute(attribute);
      GuiStatBar statBar = new GuiStatBar(0, 0, 59, attribute.getDescriptionId(), 0.0, 100.0, false,
         statGetter, LabelGetterBasic.percentageLabel,
         new TooltipGetterPercentage("more_mod_tetra.tetra_bar." + languageKey + ".tooltip", statGetter));
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }
}
