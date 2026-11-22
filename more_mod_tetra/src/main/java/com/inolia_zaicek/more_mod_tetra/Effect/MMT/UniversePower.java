package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatFormat;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatFormat;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectEfficiency;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterMultiValue;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class UniversePower {
   private static final String UNIVERSE_POWER_TIME_NBT = "more_mod_tetra:universe_power_time";
   private static final String DAMAGE_TYPE_TAG_PREFIX = "more_mod_tetra_damage_type";

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter1 = new StatGetterEffectLevel(EffectGuiStats.universe_power_Effect, 1.0);
      StatGetterEffectEfficiency statGetter2 = new StatGetterEffectEfficiency(EffectGuiStats.universe_power_Effect, 1.0);
      IStatGetter[] statGetters = new IStatGetter[]{statGetter1, statGetter2};
      IStatFormat[] statFormats = new IStatFormat[]{StatFormat.noDecimal, StatFormat.noDecimal};
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.universe_power.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter1,
         LabelGetterBasic.integerLabel,
         new TooltipGetterMultiValue("more_mod_tetra.effect.universe_power.tooltip", statGetters, statFormats)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
      StatGetterEffectLevel statGetter123456 = new StatGetterEffectLevel(EffectGuiStats.armor_last_stand_Effect, 1.0);
      StatGetterEffectEfficiency statGetter263456 = new StatGetterEffectEfficiency(EffectGuiStats.armor_last_stand_Effect, 1.0);
      IStatGetter[] statGetters123456 = new IStatGetter[]{statGetter123456, statGetter263456};
      IStatFormat[] statFormats263456 = new IStatFormat[]{StatFormat.noDecimal, StatFormat.noDecimal};
      GuiStatBar statBar123456 = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.armor_last_stand.name",
         0.0,
         30.0,
         false,
         false,
         false,
         statGetter123456,
         LabelGetterBasic.integerLabel,
         new TooltipGetterMultiValue("more_mod_tetra.effect.armor_last_stand.tooltip", statGetters123456, statFormats263456)
      );
      WorkbenchStatsGui.addBar(statBar123456);
      HoloStatsGui.addBar(statBar123456);
      StatGetterEffectLevel statGetter123457 = new StatGetterEffectLevel(EffectGuiStats.armor_final_stand_Effect, 1.0);
      StatGetterEffectEfficiency statGetter263457 = new StatGetterEffectEfficiency(EffectGuiStats.armor_final_stand_Effect, 1.0);
      IStatGetter[] statGetters123457 = new IStatGetter[]{statGetter123457, statGetter263457};
      IStatFormat[] statFormats263457 = new IStatFormat[]{StatFormat.noDecimal, StatFormat.noDecimal};
      GuiStatBar statBar123457 = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.armor_final_stand.name",
         0.0,
         30.0,
         false,
         false,
         false,
         statGetter123457,
         LabelGetterBasic.integerLabel,
         new TooltipGetterMultiValue("more_mod_tetra.effect.armor_final_stand.tooltip", statGetters123457, statFormats263457)
      );
      WorkbenchStatsGui.addBar(statBar123457);
      HoloStatsGui.addBar(statBar123457);
      StatGetterEffectLevel statGetter123458 = new StatGetterEffectLevel(EffectGuiStats.mineral_essence_Effect, 1.0);
      StatGetterEffectEfficiency statGetter263458 = new StatGetterEffectEfficiency(EffectGuiStats.mineral_essence_Effect, 1.0);
      IStatGetter[] statGetters123458 = new IStatGetter[]{statGetter123458, statGetter263458};
      IStatFormat[] statFormats263458 = new IStatFormat[]{StatFormat.noDecimal, StatFormat.noDecimal};
      GuiStatBar statBar123458 = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.mineral_essence.name",
         0.0,
         10.0,
         false,
         false,
         false,
         statGetter123458,
         LabelGetterBasic.integerLabel,
         new TooltipGetterMultiValue("more_mod_tetra.effect.mineral_essence.tooltip", statGetters123458, statFormats263458)
      );
      WorkbenchStatsGui.addBar(statBar123458);
      HoloStatsGui.addBar(statBar123458);
      StatGetterEffectLevel statGetter123459 = new StatGetterEffectLevel(EffectGuiStats.archaeology_Effect, 1.0);
      StatGetterEffectEfficiency statGetter263459 = new StatGetterEffectEfficiency(EffectGuiStats.archaeology_Effect, 1.0);
      IStatGetter[] statGetters123459 = new IStatGetter[]{statGetter123459, statGetter263459};
      IStatFormat[] statFormats263459 = new IStatFormat[]{StatFormat.noDecimal, StatFormat.noDecimal};
      GuiStatBar statBar123459 = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.archaeology.name",
         0.0,
         10.0,
         false,
         false,
         false,
         statGetter123459,
         LabelGetterBasic.integerLabel,
         new TooltipGetterMultiValue("more_mod_tetra.effect.archaeology.tooltip", statGetters123459, statFormats263459)
      );
      WorkbenchStatsGui.addBar(statBar123459);
      HoloStatsGui.addBar(statBar123459);
      StatGetterEffectLevel statGetter123460 = new StatGetterEffectLevel(EffectGuiStats.hunting_Effect, 1.0);
      StatGetterEffectEfficiency statGetter263460 = new StatGetterEffectEfficiency(EffectGuiStats.hunting_Effect, 1.0);
      IStatGetter[] statGetters123460 = new IStatGetter[]{statGetter123460, statGetter263460};
      IStatFormat[] statFormats263460 = new IStatFormat[]{StatFormat.noDecimal, StatFormat.noDecimal};
      GuiStatBar statBar123460 = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.hunting.name",
         0.0,
         10.0,
         false,
         false,
         false,
         statGetter123460,
         LabelGetterBasic.integerLabel,
         new TooltipGetterMultiValue("more_mod_tetra.effect.hunting.tooltip", statGetters123460, statFormats263460)
      );
      WorkbenchStatsGui.addBar(statBar123460);
      HoloStatsGui.addBar(statBar123460);
      StatGetterEffectLevel statGetter123461 = new StatGetterEffectLevel(EffectGuiStats.warden_killer_Effect, 1.0);
      StatGetterEffectEfficiency statGetter263461 = new StatGetterEffectEfficiency(EffectGuiStats.warden_killer_Effect, 1.0);
      IStatGetter[] statGetters123461 = new IStatGetter[]{statGetter123461, statGetter263461};
      IStatFormat[] statFormats263461 = new IStatFormat[]{StatFormat.noDecimal, StatFormat.noDecimal};
      GuiStatBar statBar123461 = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.warden_killer.name",
         0.0,
         10.0,
         false,
         false,
         false,
         statGetter123461,
         LabelGetterBasic.integerLabel,
         new TooltipGetterMultiValue("more_mod_tetra.effect.warden_killer.tooltip", statGetters123461, statFormats263461)
      );
      WorkbenchStatsGui.addBar(statBar123461);
      HoloStatsGui.addBar(statBar123461);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity) {
         float damageLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.universe_power_Effect);
         int numberLevel = (int)MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(livingEntity, EffectGuiStats.universe_power_Effect);
         if (damageLevel > 0.0F && numberLevel > 0) {
            CompoundTag compoundTag = livingEntity.getPersistentData();
            compoundTag.putInt("more_mod_tetra:universe_power_time", 200);
            String damageType = event.hurtEvent.getSource().type().toString();
            String nbtKeyForDamageType = damageType + "more_mod_tetra_damage_type";
            compoundTag.putString(nbtKeyForDamageType, nbtKeyForDamageType);
            List<Integer> damageTypeTagsFound = new ArrayList<>();

            for (String existingKey : compoundTag.getAllKeys()) {
               if (existingKey.contains("more_mod_tetra_damage_type")) {
                  damageTypeTagsFound.add(1);
               }
            }

            int numberOfDamageTypes = 0;

            for (int ignored : damageTypeTagsFound) {
               numberOfDamageTypes++;
            }

            int finalNumberOfDamageTypes = Math.min(numberOfDamageTypes, numberLevel);
            event.addNormalMulti(0.0F + (float)finalNumberOfDamageTypes * damageLevel / 100.0F);
         }
      }
   }

   @SubscribeEvent
   public static void tick(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LivingEntity)) {
         return;
      }
      LivingEntity livingEntity = (LivingEntity)event.getEntity();
      float damageLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.universe_power_Effect);
      int numberLevel = (int)MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(livingEntity, EffectGuiStats.universe_power_Effect);
      if (damageLevel > 0.0F && numberLevel > 0) {
         CompoundTag compoundTag = livingEntity.getPersistentData();
         if (compoundTag.contains("more_mod_tetra:universe_power_time")) {
            int currentTime = compoundTag.getInt("more_mod_tetra:universe_power_time");
            if (currentTime > 0) {
               compoundTag.putInt("more_mod_tetra:universe_power_time", currentTime - 1);
            } else {
               Set<String> keys = compoundTag.getAllKeys();
               List<String> keysToRemove = new ArrayList<>();

               for (String key : keys) {
                  if (key.contains("more_mod_tetra_damage_type") && !key.equals("more_mod_tetra:universe_power_time")) {
                     keysToRemove.add(key);
                  }
               }

               for (String keyToRemove : keysToRemove) {
                  compoundTag.remove(keyToRemove);
               }
            }
         }
      }
   }
}
