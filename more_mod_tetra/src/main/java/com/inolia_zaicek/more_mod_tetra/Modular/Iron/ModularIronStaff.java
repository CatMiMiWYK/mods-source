package com.inolia_zaicek.more_mod_tetra.Modular.Iron;
import com.inolia_zaicek.more_mod_tetra.Util.MMTItemTagHelper;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import se.mickelus.tetra.gui.GuiModuleOffsets;
import se.mickelus.tetra.items.modular.ItemModularHandheld;
import se.mickelus.tetra.module.ItemModule;
import se.mickelus.tetra.module.ItemUpgradeRegistry;
import se.mickelus.tetra.module.SchematicRegistry;
import se.mickelus.tetra.module.schematic.RepairSchematic;
import se.mickelus.tetra.properties.AttributeHelper;

public class ModularIronStaff extends ItemModularHandheld {
   public static final String mmt_iron_staff_core = "mmt_iron_staff/core";
   public static final String mmt_iron_staff_head = "mmt_iron_staff/head";
   public static final String mmt_iron_staff_handle = "mmt_iron_staff/handle";
   public static final String mmt_iron_staff_crystals = "mmt_iron_staff/crystals";
   public static final String mmt_iron_staff_inscription = "mmt_iron_staff/inscription";
   public static final String identifier = "modular_mmt_iron_staff";
   private static final GuiModuleOffsets majorOffsets = new GuiModuleOffsets(new int[]{-20, 9, 4, 0, 4, 18, -4, 0});
   private static final GuiModuleOffsets minorOffsets = new GuiModuleOffsets(new int[]{-12, -3, -12, 27});
   public static ModularIronStaff instance;

   public ModularIronStaff() {
      super(new Properties().stacksTo(1).fireResistant());
      this.canHone = true;
      this.majorModuleKeys = new String[]{"mmt_iron_staff/core", "mmt_iron_staff/head", "mmt_iron_staff/handle"};
      this.minorModuleKeys = new String[]{"mmt_iron_staff/inscription", "mmt_iron_staff/crystals"};
      this.requiredModules = new String[]{"mmt_iron_staff/core", "mmt_iron_staff/head", "mmt_iron_staff/handle"};
      SchematicRegistry.instance.registerSchematic(new RepairSchematic(this, "modular_mmt_iron_staff"));
   }

   public Collection<ItemModule> getAllModules(ItemStack stack) {
      CompoundTag stackTag = MMTItemTagHelper.getTag(stack);
      return stackTag != null
         ? Stream.concat(Arrays.stream(this.getMajorModuleKeys(stack)), Arrays.stream(this.getMinorModuleKeys(stack)))
            .map(stackTag::getString)
            .<ItemModule>map(ItemUpgradeRegistry.instance::getModule)
            .filter(Objects::nonNull)
            .collect(Collectors.toList())
         : Collections.emptyList();
   }

   @OnlyIn(Dist.CLIENT)
   public GuiModuleOffsets getMajorGuiOffsets(ItemStack itemStack) {
      return majorOffsets;
   }

   @OnlyIn(Dist.CLIENT)
   public GuiModuleOffsets getMinorGuiOffsets(ItemStack itemStack) {
      return minorOffsets;
   }

   public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack itemStack) {
      if (this.isBroken(itemStack)) {
         return AttributeHelper.emptyMap;
      } else if (slot == EquipmentSlot.MAINHAND) {
         return this.getAttributeModifiersCached(itemStack);
      } else {
         return slot == EquipmentSlot.OFFHAND
            ? this.getAttributeModifiersCached(itemStack)
               .entries()
               .stream()
               .filter(entry -> !((Attribute)entry.getKey()).equals(Attributes.ATTACK_DAMAGE) && !((Attribute)entry.getKey()).equals(Attributes.ATTACK_DAMAGE))
               .collect(Multimaps.toMultimap(Entry::getKey, Entry::getValue, ArrayListMultimap::create))
            : AttributeHelper.emptyMap;
      }
   }
}
