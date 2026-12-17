package io.github.createdelight.tetrainsight.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import se.mickelus.mutil.gui.GuiAttachment;
import se.mickelus.mutil.gui.GuiClickable;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiRect;
import se.mickelus.mutil.gui.GuiStringOutline;
import se.mickelus.tetra.gui.ZOffsetGui;

public final class WorkbenchModuleMetadataPanelGui extends ZOffsetGui {
   private static final int PANEL_WIDTH = 216;
   private static final int PANEL_HEIGHT = 63;
   private static final int CONTENT_WIDTH = 202;
   private static final int LINES_PER_PAGE = 4;
   private final GuiStringOutline title;
   private final WorkbenchModuleMetadataPanelGui.ComponentLinesGui content;
   private final HoloSortPageControls pageControls;
   private final Runnable onClose;
   private List<FormattedCharSequence> lines = List.of();
   private int page;

   public WorkbenchModuleMetadataPanelGui(int x, int y, Runnable onClose) {
      super(x, y, 230.0);
      this.onClose = onClose;
      this.setWidth(216);
      this.setHeight(63);
      GuiRect backdrop = new GuiRect(0, 0, 216, 63, 0);
      backdrop.setOpacity(0.94F);
      this.addChild(backdrop);
      this.addCornerStrokes();
      this.title = new GuiStringOutline(6, 3, "");
      this.addChild(this.title);
      this.addChild(new WorkbenchModuleMetadataPanelGui.PanelTextButton(204, 2, "x", this::close));
      this.content = new WorkbenchModuleMetadataPanelGui.ComponentLinesGui(7, 15, 202, 38);
      this.addChild(this.content);
      this.pageControls = new HoloSortPageControls(this::previousPage, this::nextPage);
      this.pageControls.setX(6);
      this.pageControls.setY(52);
      this.addChild(this.pageControls);
      this.setVisible(false);
   }

   public void open(String titleText, List<Component> components) {
      this.title.setString(titleText);
      this.lines = this.wrap(components);
      this.page = 0;
      this.refreshPage();
      this.setVisible(true);
   }

   public void close() {
      if (this.isVisible()) {
         this.setVisible(false);
         this.onClose.run();
      }
   }

   public boolean onMouseScroll(double mouseX, double mouseY, double amount) {
      if (this.isVisible() && this.hasFocus() && this.totalPages() > 1 && amount != 0.0) {
         int previousPage = this.page;
         if (amount < 0.0) {
            this.nextPage();
         } else {
            this.previousPage();
         }

         return previousPage != this.page;
      } else {
         return super.onMouseScroll(mouseX, mouseY, amount);
      }
   }

   private List<FormattedCharSequence> wrap(List<Component> components) {
      Font font = Minecraft.getInstance().font;
      List<FormattedCharSequence> result = new ArrayList<>();

      for (Component component : components) {
         if (component.getString().isEmpty()) {
            result.add(FormattedCharSequence.EMPTY);
         } else {
            result.addAll(font.split(component, 202));
         }
      }

      if (result.isEmpty()) {
         result.add(FormattedCharSequence.EMPTY);
      }

      return List.copyOf(result);
   }

   private void previousPage() {
      if (this.page > 0) {
         this.page--;
         this.refreshPage();
      }
   }

   private void nextPage() {
      if (this.page + 1 < this.totalPages()) {
         this.page++;
         this.refreshPage();
      }
   }

   private void refreshPage() {
      int from = this.page * 4;
      int to = Math.min(this.lines.size(), from + 4);
      this.content.update(this.lines.subList(from, to));
      this.pageControls.update(204, this.page + 1, this.totalPages());
   }

   private int totalPages() {
      return Math.max(1, (this.lines.size() + 4 - 1) / 4);
   }

   private void addCornerStrokes() {
      this.addChild(new GuiRect(1, 1, 6, 1, 16777215));
      this.addChild((GuiRect)new GuiRect(-1, 1, 6, 1, 16777215).setAttachment(GuiAttachment.topRight));
      this.addChild((GuiRect)new GuiRect(-1, -1, 6, 1, 16777215).setAttachment(GuiAttachment.bottomRight));
      this.addChild((GuiRect)new GuiRect(1, -1, 6, 1, 16777215).setAttachment(GuiAttachment.bottomLeft));
   }

   private static final class ComponentLinesGui extends GuiElement {
      private List<FormattedCharSequence> lines = List.of();

      private ComponentLinesGui(int x, int y, int width, int height) {
         super(x, y, width, height);
      }

      private void update(List<FormattedCharSequence> lines) {
         this.lines = List.copyOf(lines);
      }

      protected void drawChildren(GuiGraphics graphics, int x, int y, int mouseX, int mouseY, int guiLeft, int guiTop, float partialTicks) {
         Font font = Minecraft.getInstance().font;

         for (int index = 0; index < this.lines.size(); index++) {
            graphics.drawString(font, this.lines.get(index), x, y + index * 9, 16777215, true);
         }

         super.drawChildren(graphics, x, y, mouseX, mouseY, guiLeft, guiTop, partialTicks);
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
