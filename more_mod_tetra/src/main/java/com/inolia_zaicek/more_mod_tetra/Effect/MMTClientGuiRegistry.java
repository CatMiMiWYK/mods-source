package com.inolia_zaicek.more_mod_tetra.Effect;
import net.minecraft.core.registries.BuiltInRegistries;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterAttribute;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class MMTClientGuiRegistry {
   @OnlyIn(Dist.CLIENT)
   public static void registerAllBars() {
      registerAttackKnockbackBar();
      registerAttackFlyingSpeedBar();
      registerFollowRangeBar();
      registerKnockbackResistanceBar();
      registerLuckBar();
      registerMaxHealthBar();
      registerMovementSpeedBar();
   }

   private static void registerAttackKnockbackBar() {
      ResourceLocation res = ResourceLocation.parse("minecraft:generic.attack_knockback");
      Attribute attribute = (Attribute)BuiltInRegistries.ATTRIBUTE.get(res);
      if (attribute != null) {
         IStatGetter getter = new StatGetterAttribute(attribute, false);
         GuiStatBar bar = new GuiStatBar(
            0,
            0,
            59,
            "more_mod_tetra.attribute.attack_knockback.name",
            0.0,
            10.0,
            false,
            false,
            false,
            getter,
            LabelGetterBasic.integerLabel,
            new TooltipGetterInteger("more_mod_tetra.attribute.attack_knockback.tooltip", getter)
         );
         WorkbenchStatsGui.addBar(bar);
         HoloStatsGui.addBar(bar);
      }
   }

   private static void registerAttackFlyingSpeedBar() {
      ResourceLocation res = ResourceLocation.parse("minecraft:generic.flying_speed");
      Attribute attribute = (Attribute)BuiltInRegistries.ATTRIBUTE.get(res);
      if (attribute != null) {
         IStatGetter getter = new StatGetterAttribute(attribute, false);
         GuiStatBar bar = new GuiStatBar(
            0,
            0,
            59,
            "more_mod_tetra.attribute.flying_speed.name",
            0.0,
            10.0,
            false,
            false,
            false,
            getter,
            LabelGetterBasic.integerLabel,
            new TooltipGetterInteger("more_mod_tetra.attribute.flying_speed.tooltip", getter)
         );
         WorkbenchStatsGui.addBar(bar);
         HoloStatsGui.addBar(bar);
      }
   }

   private static void registerFollowRangeBar() {
      ResourceLocation res = ResourceLocation.parse("minecraft:generic.follow_range");
      Attribute attribute = (Attribute)BuiltInRegistries.ATTRIBUTE.get(res);
      if (attribute != null) {
         IStatGetter getter = new StatGetterAttribute(attribute, false);
         GuiStatBar bar = new GuiStatBar(
            0,
            0,
            59,
            "more_mod_tetra.attribute.follow_range.name",
            0.0,
            10.0,
            false,
            false,
            false,
            getter,
            LabelGetterBasic.integerLabel,
            new TooltipGetterInteger("more_mod_tetra.attribute.follow_range.tooltip", getter)
         );
         WorkbenchStatsGui.addBar(bar);
         HoloStatsGui.addBar(bar);
      }
   }

   private static void registerKnockbackResistanceBar() {
      ResourceLocation res = ResourceLocation.parse("minecraft:generic.knockback_resistance");
      Attribute attribute = (Attribute)BuiltInRegistries.ATTRIBUTE.get(res);
      if (attribute != null) {
         IStatGetter getter = new StatGetterAttribute(attribute, false);
         GuiStatBar bar = new GuiStatBar(
            0,
            0,
            59,
            "more_mod_tetra.attribute.knockback_resistance.name",
            0.0,
            10.0,
            false,
            false,
            false,
            getter,
            LabelGetterBasic.integerLabel,
            new TooltipGetterInteger("more_mod_tetra.attribute.knockback_resistance.tooltip", getter)
         );
         WorkbenchStatsGui.addBar(bar);
         HoloStatsGui.addBar(bar);
      }
   }

   private static void registerLuckBar() {
      ResourceLocation res = ResourceLocation.parse("minecraft:generic.luck");
      Attribute attribute = (Attribute)BuiltInRegistries.ATTRIBUTE.get(res);
      if (attribute != null) {
         IStatGetter getter = new StatGetterAttribute(attribute, false);
         GuiStatBar bar = new GuiStatBar(
            0,
            0,
            59,
            "more_mod_tetra.attribute.luck.name",
            0.0,
            10.0,
            false,
            false,
            false,
            getter,
            LabelGetterBasic.integerLabel,
            new TooltipGetterInteger("more_mod_tetra.attribute.luck.tooltip", getter)
         );
         WorkbenchStatsGui.addBar(bar);
         HoloStatsGui.addBar(bar);
      }
   }

   private static void registerMaxHealthBar() {
      ResourceLocation res = ResourceLocation.parse("minecraft:generic.max_health");
      Attribute attribute = (Attribute)BuiltInRegistries.ATTRIBUTE.get(res);
      if (attribute != null) {
         IStatGetter getter = new StatGetterAttribute(attribute, false);
         GuiStatBar bar = new GuiStatBar(
            0,
            0,
            59,
            "more_mod_tetra.attribute.max_health.name",
            0.0,
            10.0,
            false,
            false,
            false,
            getter,
            LabelGetterBasic.integerLabel,
            new TooltipGetterInteger("more_mod_tetra.attribute.max_health.tooltip", getter)
         );
         WorkbenchStatsGui.addBar(bar);
         HoloStatsGui.addBar(bar);
      }
   }

   private static void registerMovementSpeedBar() {
      ResourceLocation res = ResourceLocation.parse("minecraft:generic.movement_speed");
      Attribute attribute = (Attribute)BuiltInRegistries.ATTRIBUTE.get(res);
      if (attribute != null) {
         IStatGetter getter = new StatGetterAttribute(attribute, false);
         GuiStatBar bar = new GuiStatBar(
            0,
            0,
            59,
            "more_mod_tetra.attribute.movement_speed.name",
            0.0,
            10.0,
            false,
            false,
            false,
            getter,
            LabelGetterBasic.integerLabel,
            new TooltipGetterInteger("more_mod_tetra.attribute.movement_speed.tooltip", getter)
         );
         WorkbenchStatsGui.addBar(bar);
         HoloStatsGui.addBar(bar);
      }
   }
}
