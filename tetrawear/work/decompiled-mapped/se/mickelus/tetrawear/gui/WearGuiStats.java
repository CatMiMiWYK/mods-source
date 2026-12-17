/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraftforge.common.ForgeMod
 *  se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui
 *  se.mickelus.tetra.gui.stats.bar.GuiStatBar
 *  se.mickelus.tetra.gui.stats.bar.GuiStatBase
 *  se.mickelus.tetra.gui.stats.getter.IStatGetter
 *  se.mickelus.tetra.gui.stats.getter.ITooltipGetter
 *  se.mickelus.tetra.gui.stats.getter.LabelGetterBasic
 *  se.mickelus.tetra.gui.stats.getter.StatGetterAttribute
 *  se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel
 *  se.mickelus.tetra.gui.stats.getter.TooltipGetterDecimalSingle
 *  se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger
 *  se.mickelus.tetra.gui.stats.getter.TooltipGetterNone
 *  se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui
 */
package se.mickelus.tetrawear.gui;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeMod;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.bar.GuiStatBase;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.ITooltipGetter;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterAttribute;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterDecimalSingle;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterNone;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;
import se.mickelus.tetrawear.ArmorItemEffect;
import se.mickelus.tetrawear.systems.temperature.TemperatureAttributes;

public class WearGuiStats {
    public static void init() {
        StatGetterAttribute coldResGetter = new StatGetterAttribute((Attribute)TemperatureAttributes.coldResistance.get(), true);
        GuiStatBar coldRes = new GuiStatBar(0, 0, 59, "tetra.stats.cold_res", 0.0, 4.0, true, false, false, (IStatGetter)coldResGetter, LabelGetterBasic.integerLabel, (ITooltipGetter)new TooltipGetterInteger("tetra.stats.cold_res.tooltip", (IStatGetter)coldResGetter));
        WorkbenchStatsGui.addBar((GuiStatBase)coldRes);
        HoloStatsGui.addBar((GuiStatBase)coldRes);
        StatGetterAttribute heatResGetter = new StatGetterAttribute((Attribute)TemperatureAttributes.heatResistance.get(), true);
        GuiStatBar heatRes = new GuiStatBar(0, 0, 59, "tetra.stats.heat_res", 0.0, 4.0, true, false, false, (IStatGetter)heatResGetter, LabelGetterBasic.integerLabel, (ITooltipGetter)new TooltipGetterInteger("tetra.stats.heat_res.tooltip", (IStatGetter)heatResGetter));
        WorkbenchStatsGui.addBar((GuiStatBase)heatRes);
        HoloStatsGui.addBar((GuiStatBase)heatRes);
        StatGetterAttribute knockbackResistanceGetter = new StatGetterAttribute(Attributes.KNOCKBACK_RESISTANCE, true);
        GuiStatBar knockbackResistance = new GuiStatBar(0, 0, 59, "tetra.stats.knockback_resistance", 0.0, 10.0, true, false, false, (IStatGetter)knockbackResistanceGetter, LabelGetterBasic.integerLabel, (ITooltipGetter)new TooltipGetterInteger("tetra.stats.knockback_resistance.tooltip", (IStatGetter)knockbackResistanceGetter));
        WorkbenchStatsGui.addBar((GuiStatBase)knockbackResistance);
        HoloStatsGui.addBar((GuiStatBase)knockbackResistance);
        StatGetterEffectLevel dazzlingGetter = new StatGetterEffectLevel(ArmorItemEffect.dazzling, 1.0);
        GuiStatBar dazzling = new GuiStatBar(0, 0, 59, "tetra.stats.dazzling", 0.0, 1.0, false, false, false, (IStatGetter)dazzlingGetter, LabelGetterBasic.noLabel, (ITooltipGetter)new TooltipGetterNone("tetra.stats.dazzling.tooltip"));
        WorkbenchStatsGui.addBar((GuiStatBase)dazzling);
        HoloStatsGui.addBar((GuiStatBase)dazzling);
        StatGetterEffectLevel insulatingGetter = new StatGetterEffectLevel(ArmorItemEffect.insulating, 1.0);
        GuiStatBar insulating = new GuiStatBar(0, 0, 59, "tetra.stats.insulating", 0.0, 1.0, false, false, false, (IStatGetter)insulatingGetter, LabelGetterBasic.noLabel, (ITooltipGetter)new TooltipGetterNone("tetra.stats.insulating.tooltip"));
        WorkbenchStatsGui.addBar((GuiStatBase)insulating);
        HoloStatsGui.addBar((GuiStatBase)insulating);
        StatGetterEffectLevel waterBreathingGetter = new StatGetterEffectLevel(ArmorItemEffect.waterBreathing, 1.0);
        GuiStatBar waterBreathing = new GuiStatBar(0, 0, 59, "tetra.stats.water_breathing", 0.0, 20.0, false, false, false, (IStatGetter)waterBreathingGetter, LabelGetterBasic.integerLabel, (ITooltipGetter)new TooltipGetterInteger("tetra.stats.water_breathing.tooltip", (IStatGetter)waterBreathingGetter));
        WorkbenchStatsGui.addBar((GuiStatBase)waterBreathing);
        HoloStatsGui.addBar((GuiStatBase)waterBreathing);
        StatGetterEffectLevel snowWalkerGetter = new StatGetterEffectLevel(ArmorItemEffect.snowWalker, 1.0);
        GuiStatBar snowWalker = new GuiStatBar(0, 0, 59, "tetra.stats.snow_walker", 0.0, 1.0, true, false, false, (IStatGetter)snowWalkerGetter, LabelGetterBasic.noLabel, (ITooltipGetter)new TooltipGetterNone("tetra.stats.snow_walker.tooltip"));
        WorkbenchStatsGui.addBar((GuiStatBase)snowWalker);
        HoloStatsGui.addBar((GuiStatBase)snowWalker);
        StatGetterAttribute stepHeightGetter = new StatGetterAttribute((Attribute)ForgeMod.STEP_HEIGHT_ADDITION.get(), true);
        GuiStatBar stepHeight = new GuiStatBar(0, 0, 59, "tetra.stats.stepHeight", 0.0, 8.0, false, false, false, (IStatGetter)stepHeightGetter, LabelGetterBasic.singleDecimalLabel, (ITooltipGetter)new TooltipGetterDecimalSingle("tetra.stats.stepHeight.tooltip", (IStatGetter)stepHeightGetter));
        WorkbenchStatsGui.addBar((GuiStatBase)stepHeight);
        HoloStatsGui.addBar((GuiStatBase)stepHeight);
    }
}

