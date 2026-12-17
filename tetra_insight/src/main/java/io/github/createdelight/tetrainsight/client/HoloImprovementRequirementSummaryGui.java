package io.github.createdelight.tetrainsight.client;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbility;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.tetra.blocks.workbench.gui.GuiExperience;
import se.mickelus.tetra.blocks.workbench.gui.GuiTool;
import se.mickelus.tetra.module.schematic.OutcomePreview;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;

public class HoloImprovementRequirementSummaryGui extends GuiElement {
   private static final int ENTRY_SPACING = 18;
   private final UpgradeSchematic schematic;
   private final String slot;

   public HoloImprovementRequirementSummaryGui(int x, int y, UpgradeSchematic schematic, ItemStack itemStack, String slot, OutcomePreview[] previews) {
      super(x, y, 0, 16);
      this.schematic = schematic;
      this.slot = slot;
      this.update(itemStack, previews);
   }

   public void update(ItemStack itemStack, OutcomePreview[] previews) {
      this.clearChildren();
      Map<ItemAbility, Integer> requiredTools = new LinkedHashMap<>();
      int experienceCost = 0;

      for (OutcomePreview preview : previews) {
         ItemStack[] materials = preview.materials != null ? preview.materials : new ItemStack[0];

         try {
            this.schematic.getRequiredToolLevels(itemStack, materials).forEach((toolx, level) -> requiredTools.merge(toolx, level, Math::max));
            experienceCost = Math.max(experienceCost, this.schematic.getExperienceCost(itemStack, materials, this.slot));
         } catch (RuntimeException var11) {
         }
      }

      int cursor = 0;

      for (Entry<ItemAbility, Integer> entry : requiredTools.entrySet()) {
         if (entry.getValue() > 0) {
            GuiTool tool = new GuiTool(cursor, -2, entry.getKey());
            tool.update(entry.getValue(), 16777215);
            this.addChild(tool);
            cursor += 18;
         }
      }

      if (experienceCost > 0) {
         boolean available = Minecraft.getInstance().player != null && Minecraft.getInstance().player.experienceLevel >= experienceCost;
         GuiExperience experience = new GuiExperience(cursor, -2, "tetra_insight.holo.improvement.experience_cost_max");
         experience.update(experienceCost, available);
         this.addChild(experience);
         cursor += 18;
      }

      this.setWidth(Math.max(0, cursor - (cursor > 0 ? 2 : 0)));
      this.setVisible(cursor > 0);
   }
}
