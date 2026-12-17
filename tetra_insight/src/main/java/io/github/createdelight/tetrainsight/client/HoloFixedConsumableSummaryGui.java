package io.github.createdelight.tetrainsight.client;

import io.github.createdelight.tetrainsight.integration.tetra.FixedConsumableMaterialResolver;
import io.github.createdelight.tetrainsight.integration.tetra.model.FixedConsumableOutcomeSnapshot;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiString;
import se.mickelus.tetra.gui.GuiItemRolling;

public class HoloFixedConsumableSummaryGui extends GuiElement {
   private static final int ITEM_SPACING = 17;
   private static final int MAX_TOOLTIP_MATERIALS = 6;
   private final List<FixedConsumableOutcomeSnapshot> outcomes;
   private final List<GuiItemRolling> itemGroups;
   private final GuiString shiftHint;
   private final boolean shiftOnly;

   public HoloFixedConsumableSummaryGui(int x, int y, List<FixedConsumableOutcomeSnapshot> outcomes) {
      super(x, y, getSummaryWidth(outcomes), 16);
      this.outcomes = List.copyOf(outcomes);
      this.shiftOnly = outcomes.size() > 1;
      this.itemGroups = new ArrayList<>();

      for (int index = 0; index < outcomes.size(); index++) {
         GuiItemRolling item = new GuiItemRolling(index * 17, 0).setItems(FixedConsumableMaterialResolver.resolve(outcomes.get(index))).setTooltip(false);
         this.itemGroups.add(item);
         this.addChild(item);
      }

      this.shiftHint = new GuiString(0, 3, "Shift");
      this.shiftHint.setColor(8355711);
      this.addChild(this.shiftHint);
      this.tetraInsight$updateVisibility();
   }

   public void updateFocusState(int parentX, int parentY, int mouseX, int mouseY) {
      this.tetraInsight$updateVisibility();
      super.updateFocusState(parentX, parentY, mouseX, mouseY);
   }

   protected void drawChildren(GuiGraphics graphics, int x, int y, int mouseX, int mouseY, int guiLeft, int guiTop, float partialTicks) {
      this.tetraInsight$updateVisibility();
      super.drawChildren(graphics, x, y, mouseX, mouseY, guiLeft, guiTop, partialTicks);
   }

   public List<Component> getTooltipLines() {
      if (!this.hasFocus()) {
         return null;
      } else if (this.shiftOnly && !Screen.hasShiftDown()) {
         return List.of(Component.translatable("tetra_insight.holo.improvement.hold_shift_consumables").withStyle(ChatFormatting.DARK_GRAY));
      } else {
         List<ItemStack> materials = this.outcomes.stream().flatMap(outcome -> Arrays.stream(FixedConsumableMaterialResolver.resolve(outcome))).toList();
         List<Component> tooltip = new ArrayList<>();
         tooltip.add(Component.translatable("tetra_insight.holo.improvement.consumables").withStyle(ChatFormatting.GRAY));
         int shown = Math.min(materials.size(), 6);

         for (int index = 0; index < shown; index++) {
            ItemStack stack = materials.get(index);
            tooltip.add(Component.literal("  ").append(stack.getHoverName()).append(stack.getCount() > 1 ? " x" + stack.getCount() : ""));
         }

         if (materials.size() > shown) {
            tooltip.add(
               Component.translatable("tetra_insight.holo.improvement.more_consumables", new Object[]{materials.size() - shown})
                  .withStyle(ChatFormatting.DARK_GRAY)
            );
         }

         return tooltip;
      }
   }

   private void tetraInsight$updateVisibility() {
      boolean showItems = !this.shiftOnly || Screen.hasShiftDown();

      for (GuiItemRolling item : this.itemGroups) {
         item.setVisible(showItems);
      }

      this.shiftHint.setVisible(this.shiftOnly && !showItems);
   }

   private static int getSummaryWidth(List<FixedConsumableOutcomeSnapshot> outcomes) {
      return outcomes.size() <= 1 ? 16 : Math.max(24, outcomes.size() * 17 - 1);
   }
}
