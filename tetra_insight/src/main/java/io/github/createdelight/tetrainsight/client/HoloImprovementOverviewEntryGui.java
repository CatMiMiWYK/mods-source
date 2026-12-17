package io.github.createdelight.tetrainsight.client;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import se.mickelus.mutil.gui.GuiClickable;
import se.mickelus.mutil.gui.GuiString;
import se.mickelus.mutil.gui.GuiTexture;
import se.mickelus.tetra.blocks.workbench.gui.GuiModuleGlyph;
import se.mickelus.tetra.gui.GuiTextures;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.OutcomeStack;
import se.mickelus.tetra.module.schematic.OutcomePreview;

public final class HoloImprovementOverviewEntryGui extends GuiClickable {
   private static final int WIDTH = 96;
   private static final int LABEL_X = 24;
   private static final int SUMMARY_RIGHT = 94;
   private static final int NORMAL_COLOR = 16777215;
   private static final int HOVER_COLOR = 16777164;
   private static final int SELECTED_COLOR = 9408463;
   private static final int MUTED_COLOR = 8355711;
   private final ImprovementDisplayEntry entry;
   private final boolean available;
   private final GuiTexture backdrop;
   private final GuiTexture plus;
   private final GuiString label;
   private final GuiString summary;
   private boolean selected;
   private String selectedSummary = "";

   public HoloImprovementOverviewEntryGui(int x, int y, ImprovementDisplayEntry entry, boolean available, Runnable onClick) {
      super(x, y, 96, 16, onClick);
      this.entry = entry;
      this.available = available;
      this.backdrop = new GuiTexture(1, 5, 16, 9, 52, 3, GuiTextures.workbench);
      this.addChild(this.backdrop);
      this.addChild(new GuiModuleGlyph(0, 2, 16, 16, entry.schematic().getGlyph()).setShift(false));
      this.plus = new GuiTexture(7, 10, 7, 7, 68, 16, GuiTextures.workbench);
      this.addChild(this.plus);
      this.summary = new GuiString(0, 0, this.tetraInsight$defaultSummary());
      this.summary.setColor(8355711);
      this.summary.setX(94 - this.summary.getWidth());
      this.addChild(this.summary);
      int labelWidth = Math.max(12, this.summary.getX() - 24 - 4);
      String title = this.tetraInsight$title();
      this.label = new GuiString(24, 0, Minecraft.getInstance().font.plainSubstrByWidth(title, labelWidth));
      this.addChild(this.label);
      this.tetraInsight$updateStyling();
   }

   public void updateSelection(List<OutcomeStack> selectedOutcomes) {
      this.selected = false;
      this.selectedSummary = "";
      if (this.entry.isChain()) {
         for (ImprovementChainEntry chainEntry : this.entry.chain()) {
            if (selectedOutcomes.stream().anyMatch(stack -> stack.schematicEquals(chainEntry.schematic()) && stack.previewEquals(chainEntry.preview()))) {
               this.selected = true;
               this.selectedSummary = tetraInsight$formatLevel(chainEntry.preview().level);
               break;
            }
         }
      } else {
         for (OutcomePreview preview : this.entry.previews()) {
            if (selectedOutcomes.stream().anyMatch(stack -> stack.schematicEquals(this.entry.schematic()) && stack.previewEquals(preview))) {
               this.selected = true;
               this.selectedSummary = preview.level > 0 ? tetraInsight$formatLevel(preview.level) : "";
               break;
            }
         }
      }

      String value = this.selectedSummary.isEmpty() ? this.tetraInsight$defaultSummary() : this.selectedSummary;
      this.summary.setString(value);
      this.summary.setX(94 - this.summary.getWidth());
      this.tetraInsight$updateStyling();
   }

   protected void onFocus() {
      super.onFocus();
      this.tetraInsight$updateStyling();
   }

   protected void onBlur() {
      super.onBlur();
      this.tetraInsight$updateStyling();
   }

   public List<Component> getTooltipLines() {
      if (!this.hasFocus()) {
         return null;
      } else {
         Component type = Component.translatable(this.tetraInsight$typeTranslation()).withStyle(ChatFormatting.GRAY);
         Component action = Component.translatable("tetra_insight.holo.improvement.open_detail").withStyle(ChatFormatting.DARK_GRAY);
         return List.of(Component.literal(this.tetraInsight$title()), type, action);
      }
   }

   private void tetraInsight$updateStyling() {
      int color = !this.available ? 8355711 : (this.hasFocus() ? 16777164 : (this.selected ? 9408463 : 16777215));
      int textColor = this.hasFocus() ? 16777164 : (this.selected ? 16777164 : color);
      this.backdrop.setColor(color);
      this.plus.setColor(this.selected ? 16777164 : 8355711);
      this.label.setColor(textColor);
      this.summary.setColor(this.selected ? 16777164 : 8355711);
   }

   private String tetraInsight$title() {
      if (!this.entry.isChain()) {
         return this.entry.schematic().getName();
      } else {
         OutcomePreview[] previews = this.entry.previews();
         ItemStack stack = previews.length > 0 && previews[0].itemStack != null ? previews[0].itemStack : ItemStack.EMPTY;
         return IModularItem.getImprovementName(this.entry.improvementKey(), 0, stack);
      }
   }

   private String tetraInsight$defaultSummary() {
      OutcomePreview[] previews = this.entry.previews();
      if (this.entry.isChain()) {
         int maximum = this.entry.chain().stream().map(ImprovementChainEntry::preview).mapToInt(preview -> preview.level).max().orElse(0);
         return maximum > 0 ? tetraInsight$formatLevel(maximum) : "";
      } else {
         return previews.length == 1 && previews[0].level > 0 ? tetraInsight$formatLevel(previews[0].level) : Integer.toString(previews.length);
      }
   }

   private String tetraInsight$typeTranslation() {
      if (this.entry.schematic().isHoning() || this.entry.chain().stream().anyMatch(chainEntry -> chainEntry.schematic().isHoning())) {
         return "tetra_insight.holo.improvement.type.honing";
      } else if (Objects.equals(this.entry.schematic().getKey(), "book_enchant")) {
         return "tetra_insight.holo.improvement.type.enchantment";
      } else {
         return Arrays.stream(this.entry.previews()).anyMatch(preview -> preview.materials != null && preview.materials.length > 0)
            ? "tetra_insight.holo.improvement.type.material"
            : "tetra_insight.holo.improvement.type.improvement";
      }
   }

   private static String tetraInsight$formatLevel(int level) {
      return level >= 1 && level <= 10 ? Component.translatable("enchantment.level." + level).getString() : Integer.toString(level);
   }
}
