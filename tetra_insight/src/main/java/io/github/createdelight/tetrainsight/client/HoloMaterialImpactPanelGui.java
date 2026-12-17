package io.github.createdelight.tetrainsight.client;

import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialInputChannel;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialSchematicSnapshot;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialTranslationEntry;
import io.github.createdelight.tetrainsight.integration.tetra.model.TranslationProvenance;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import se.mickelus.mutil.gui.GuiAttachment;
import se.mickelus.mutil.gui.GuiClickable;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiRect;
import se.mickelus.mutil.gui.GuiStringOutline;
import se.mickelus.tetra.gui.ZOffsetGui;

public final class HoloMaterialImpactPanelGui extends ZOffsetGui {
   private static final int PANEL_WIDTH = 180;
   private static final int PANEL_HEIGHT = 100;
   private static final int LINES_PER_PAGE = 7;
   private final GuiElement content;
   private final GuiStringOutline provenanceLabel;
   private final HoloSortPageControls pageControls;
   private final Runnable onClose;
   private List<HoloMaterialImpactPanelGui.DisplayLine> lines = List.of();
   private int page;

   public HoloMaterialImpactPanelGui(int x, int y, Runnable onClose) {
      super(x, y, 210.0);
      this.onClose = onClose;
      this.setWidth(180);
      this.setHeight(100);
      GuiRect backdrop = new GuiRect(0, 0, 180, 100, 0);
      backdrop.setOpacity(0.9F);
      this.addChild(backdrop);
      this.addCornerStrokes();
      GuiStringOutline title = new GuiStringOutline(6, 4, I18n.get("tetra_insight.holo.material_impact.title", new Object[0]));
      this.addChild(title);
      this.provenanceLabel = new GuiStringOutline(0, 4, "");
      this.provenanceLabel.setColor(8355711);
      this.addChild(this.provenanceLabel);
      this.addChild(new HoloMaterialImpactPanelGui.PanelTextButton(168, 3, "x", this::close));
      this.content = new GuiElement(0, 0, 180, 100);
      this.addChild(this.content);
      this.pageControls = new HoloSortPageControls(this::previousPage, this::nextPage);
      this.pageControls.setX(6);
      this.pageControls.setY(88);
      this.addChild(this.pageControls);
      this.setVisible(false);
   }

   public void update(MaterialSchematicSnapshot snapshot) {
      this.lines = buildLines(snapshot);
      this.page = 0;
      this.provenanceLabel.setString(provenanceText(snapshot.displayTranslation().provenance()));
      this.provenanceLabel.setX(162 - this.provenanceLabel.getWidth());
      this.refreshPage();
   }

   public void toggle() {
      if (this.isVisible()) {
         this.close();
      } else {
         this.setVisible(true);
      }
   }

   public void close() {
      this.setVisible(false);
      this.onClose.run();
   }

   public boolean onMouseScroll(double mouseX, double mouseY, double amount) {
      if (this.isVisible() && this.totalPages() > 1 && this.hasFocus() && amount != 0.0) {
         int previousPage = this.page;
         if (amount < 0.0) {
            this.nextPage();
         } else {
            this.previousPage();
         }

         return this.page != previousPage;
      } else {
         return super.onMouseScroll(mouseX, mouseY, amount);
      }
   }

   private void previousPage() {
      if (this.page > 0) {
         this.page--;
         this.refreshPage();
      }
   }

   private void nextPage() {
      int totalPages = this.totalPages();
      if (this.page + 1 < totalPages) {
         this.page++;
         this.refreshPage();
      }
   }

   private void refreshPage() {
      this.content.clearChildren();
      int from = this.page * 7;
      int to = Math.min(this.lines.size(), from + 7);

      for (int index = from; index < to; index++) {
         HoloMaterialImpactPanelGui.DisplayLine line = this.lines.get(index);
         this.content.addChild(new HoloMaterialImpactPanelGui.PanelLineGui(7, 16 + (index - from) * 10, 166, line));
      }

      this.pageControls.update(168, this.page + 1, this.totalPages());
   }

   private int totalPages() {
      return Math.max(1, (this.lines.size() + 7 - 1) / 7);
   }

   private static List<HoloMaterialImpactPanelGui.DisplayLine> buildLines(MaterialSchematicSnapshot snapshot) {
      List<HoloMaterialImpactPanelGui.DisplayLine> result = new ArrayList<>();
      if (snapshot.displayTranslation().provenance() == TranslationProvenance.NO_MATERIAL_SCALING) {
         result.add(HoloMaterialImpactPanelGui.DisplayLine.message(I18n.get("tetra_insight.holo.translation.no_scaling", new Object[0])));
         return List.copyOf(result);
      } else {
         appendInput(result, snapshot, MaterialInputChannel.PRIMARY, "tetra.holo.craft.materials.stat.primary");
         appendInput(result, snapshot, MaterialInputChannel.SECONDARY, "tetra.holo.craft.materials.stat.secondary");
         appendInput(result, snapshot, MaterialInputChannel.TERTIARY, "tetra.holo.craft.materials.stat.tertiary");
         appendInput(result, snapshot, MaterialInputChannel.DURABILITY, "tetra.holo.craft.materials.stat.durability");
         appendInput(result, snapshot, MaterialInputChannel.INTEGRITY, "tetra.holo.craft.materials.stat.integrity");
         appendInput(result, snapshot, MaterialInputChannel.MAGIC_CAPACITY, "tetra.holo.craft.materials.stat.magic_capacity");
         appendInput(result, snapshot, MaterialInputChannel.TOOL, "tetra_insight.holo.material_impact.tool_input");
         return List.copyOf(result);
      }
   }

   private static void appendInput(
      List<HoloMaterialImpactPanelGui.DisplayLine> target, MaterialSchematicSnapshot snapshot, MaterialInputChannel input, String labelKey
   ) {
      List<MaterialTranslationEntry> entries = snapshot.displayTranslation().entries().stream().filter(entry -> entry.input() == input).toList();
      String inputName = I18n.get(labelKey, new Object[0]);
      if (entries.isEmpty()) {
         target.add(HoloMaterialImpactPanelGui.DisplayLine.unused(inputName));
      } else {
         target.add(HoloMaterialImpactPanelGui.DisplayLine.heading(inputName));
         entries.stream().map(HoloMaterialImpactPanelGui::entryLine).forEach(target::add);
      }
   }

   private static HoloMaterialImpactPanelGui.DisplayLine entryLine(MaterialTranslationEntry entry) {
      int level = entry.generatedDisplayLevel();
      String sign = level >= 0 ? "+" : "-";
      String numeral = MaterialTranslationTooltipFormatter.toRomanNumeral(Math.abs(level));
      return new HoloMaterialImpactPanelGui.DisplayLine(
         "  " + MaterialTranslationTooltipFormatter.entryName(entry).getString(), 11184810, sign + numeral, level >= 0 ? 5635925 : 16733525
      );
   }

   private static String provenanceText(TranslationProvenance provenance) {
      return I18n.get(switch (provenance) {
         case AUTHOR -> "tetra_insight.holo.material_impact.provenance.author";
         case GENERATED_FROM_EXTRACT -> "tetra_insight.holo.material_impact.provenance.generated";
         case INFERRED_FROM_PREVIEW -> "tetra_insight.holo.material_impact.provenance.inferred";
         case NO_MATERIAL_SCALING -> "tetra_insight.holo.material_impact.provenance.none";
         case UNAVAILABLE -> "tetra_insight.holo.material_impact.provenance.unavailable";
      }, new Object[0]);
   }

   private void addCornerStrokes() {
      this.addChild(new GuiRect(1, 1, 6, 1, 16777215));
      this.addChild((GuiRect)new GuiRect(-1, 1, 6, 1, 16777215).setAttachment(GuiAttachment.topRight));
      this.addChild((GuiRect)new GuiRect(-1, -1, 6, 1, 16777215).setAttachment(GuiAttachment.bottomRight));
      this.addChild((GuiRect)new GuiRect(1, -1, 6, 1, 16777215).setAttachment(GuiAttachment.bottomLeft));
   }

   private static record DisplayLine(String left, int leftColor, String right, int rightColor) {
      private static HoloMaterialImpactPanelGui.DisplayLine heading(String text) {
         return new HoloMaterialImpactPanelGui.DisplayLine(text, 16777215, "", 16777215);
      }

      private static HoloMaterialImpactPanelGui.DisplayLine unused(String text) {
         return new HoloMaterialImpactPanelGui.DisplayLine(text, 8355711, I18n.get("tetra_insight.holo.material_impact.unused", new Object[0]), 4210752);
      }

      private static HoloMaterialImpactPanelGui.DisplayLine message(String text) {
         return new HoloMaterialImpactPanelGui.DisplayLine(text, 8355711, "", 8355711);
      }
   }

   private static final class PanelLineGui extends GuiElement {
      private final GuiStringOutline left;
      private final GuiStringOutline right;

      private PanelLineGui(int x, int y, int width, HoloMaterialImpactPanelGui.DisplayLine line) {
         super(x, y, width, 9);
         this.right = new GuiStringOutline(0, 0, line.right());
         this.right.setColor(line.rightColor());
         this.right.setX(width - this.right.getWidth());
         this.addChild(this.right);
         int leftWidth = Math.max(0, width - this.right.getWidth() - 4);
         String leftText = Minecraft.getInstance().font.plainSubstrByWidth(line.left(), leftWidth);
         this.left = new GuiStringOutline(0, 0, leftText);
         this.left.setColor(line.leftColor());
         this.addChild(this.left);
      }
   }

   private static final class PanelTextButton extends GuiClickable {
      private final GuiStringOutline label;

      private PanelTextButton(int x, int y, String text, Runnable onClick) {
         super(x, y, 9, 9, onClick);
         this.label = new GuiStringOutline(1, 0, text);
         this.addChild(this.label);
      }

      protected void onFocus() {
         this.label.setColor(16777164);
      }

      protected void onBlur() {
         this.label.setColor(16777215);
      }
   }
}
