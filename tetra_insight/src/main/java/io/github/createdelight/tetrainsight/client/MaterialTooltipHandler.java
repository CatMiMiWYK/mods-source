package io.github.createdelight.tetrainsight.client;

import io.github.createdelight.tetrainsight.TetraInsight;
import io.github.createdelight.tetrainsight.integration.tetra.MaterialInsightIndex;
import io.github.createdelight.tetrainsight.integration.tetra.TetraDataProbe;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialProfileSnapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

public final class MaterialTooltipHandler {
   private static final int MAX_AMBIGUOUS_ENTRIES = 4;
   private static final AtomicBoolean PROBED = new AtomicBoolean();

   private MaterialTooltipHandler() {
   }

   public static void onTooltip(ItemTooltipEvent event) {
      if (PROBED.compareAndSet(false, true)) {
         ResourceLocation probedItemId = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
         String probedItem = probedItemId != null ? probedItemId.toString() : "unknown";
         TetraInsight.LOGGER
            .info(
               "Material tooltip probe: item={}, profiles={}, candidates={}, tooltipLines={}",
               new Object[]{
                  probedItem,
                  MaterialInsightIndex.findProfiles(event.getItemStack()).size(),
                  MaterialInsightIndex.candidateCount(probedItem),
                  event.getToolTip().size()
               }
            );
      }

      List<MaterialProfileSnapshot> profiles = MaterialInsightIndex.findProfiles(event.getItemStack());
      int specialUsages = TetraDataProbe.findSpecialMaterialSchematicKeys(event.getItemStack()).size();
      MaterialDossierShortcut.setHoveredProfiles(profiles, event.getItemStack(), specialUsages > 0);
      if (profiles.isEmpty()) {
         if (specialUsages > 0) {
            List<Component> insight = List.of(
               Component.translatable("tetra_insight.material.tooltip.special_identity", new Object[]{specialUsages}).withStyle(ChatFormatting.WHITE),
               Component.translatable("tetra_insight.material.tooltip.holosphere", new Object[]{MaterialDossierShortcut.keyName()}).withStyle(ChatFormatting.GRAY)
            );
            int insertion = Math.min(1, event.getToolTip().size());
            event.getToolTip().addAll(insertion, insight);
         }
      } else {
         List<Component> insight = profiles.size() == 1 ? singleProfile(profiles.get(0), specialUsages) : multipleProfiles(profiles, specialUsages);
         int insertion = Math.min(1, event.getToolTip().size());
         event.getToolTip().addAll(insertion, insight);
      }
   }

   private static List<Component> singleProfile(MaterialProfileSnapshot profile, int specialUsages) {
      List<Component> result = new ArrayList<>();
      int usages = MaterialInsightIndex.usageCount(profile.materialKey());
      addSpecialUsageHint(result, specialUsages);
      result.add(
         Component.translatable("tetra_insight.material.tooltip.identity", new Object[]{MaterialInsightText.categoryName(profile), usages})
            .withStyle(ChatFormatting.WHITE)
      );
      result.add(MaterialInsightText.tendency(profile));
      if (Screen.hasShiftDown()) {
         result.add(
            Component.translatable(
                  "tetra_insight.material.tooltip.axes",
                  new Object[]{
                     MaterialInsightText.number(profile.primary()),
                     MaterialInsightText.number(profile.secondary()),
                     MaterialInsightText.number(profile.tertiary())
                  }
               )
               .withStyle(ChatFormatting.GRAY)
         );
         result.add(
            Component.translatable(
                  "tetra_insight.material.tooltip.capacity",
                  new Object[]{
                     MaterialInsightText.number(profile.durability()),
                     MaterialInsightText.number(profile.integrityGain()),
                     MaterialInsightText.number(profile.integrityCost()),
                     profile.magicCapacity()
                  }
               )
               .withStyle(ChatFormatting.GRAY)
         );
         result.add(
            Component.translatable(
                  "tetra_insight.material.tooltip.intrinsic",
                  new Object[]{profile.attributeCount(), profile.effectCount(), profile.aspectCount(), profile.featureCount(), profile.improvementCount()}
               )
               .withStyle(ChatFormatting.DARK_GRAY)
         );
      } else {
         result.add(
            Component.translatable("tetra_insight.material.tooltip.shift").withStyle(new ChatFormatting[]{ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC})
         );
      }

      result.add(
         Component.translatable("tetra_insight.material.tooltip.holosphere", new Object[]{MaterialDossierShortcut.keyName()}).withStyle(ChatFormatting.GRAY)
      );
      return List.copyOf(result);
   }

   private static List<Component> multipleProfiles(List<MaterialProfileSnapshot> profiles, int specialUsages) {
      List<Component> result = new ArrayList<>();
      int usageCount = profiles.stream().mapToInt(profile -> MaterialInsightIndex.usageCount(profile.materialKey())).sum();
      addSpecialUsageHint(result, specialUsages);
      result.add(Component.translatable("tetra_insight.material.tooltip.multiple", new Object[]{profiles.size(), usageCount}).withStyle(ChatFormatting.WHITE));
      if (Screen.hasShiftDown()) {
         profiles.stream()
            .limit(4L)
            .forEach(
               profile -> result.add(
                     Component.literal("  ")
                        .append(MaterialInsightText.materialName(profile))
                        .append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY))
                        .append(MaterialInsightText.categoryName(profile).copy().withStyle(ChatFormatting.GRAY))
                  )
            );
         if (profiles.size() > 4) {
            result.add(Component.translatable("tetra_insight.material.tooltip.more", new Object[]{profiles.size() - 4}).withStyle(ChatFormatting.DARK_GRAY));
         }
      } else {
         result.add(
            Component.translatable("tetra_insight.material.tooltip.shift_multiple")
               .withStyle(new ChatFormatting[]{ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC})
         );
      }

      result.add(
         Component.translatable("tetra_insight.material.tooltip.holosphere", new Object[]{MaterialDossierShortcut.keyName()}).withStyle(ChatFormatting.GRAY)
      );
      return List.copyOf(result);
   }

   private static void addSpecialUsageHint(List<Component> result, int specialUsages) {
      if (specialUsages > 0) {
         result.add(Component.translatable("tetra_insight.material.tooltip.special_usages", new Object[]{specialUsages}).withStyle(ChatFormatting.GRAY));
      }
   }
}
