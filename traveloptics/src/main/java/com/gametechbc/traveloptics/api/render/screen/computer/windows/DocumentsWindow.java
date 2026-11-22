package com.gametechbc.traveloptics.api.render.screen.computer.windows;

import com.gametechbc.traveloptics.api.render.screen.computer.ComputerWindow;
import com.gametechbc.traveloptics.api.utils.TORenderUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DocumentsWindow extends ComputerWindow {
   private static final int DEFAULT_WIDTH = 640;
   private static final int DEFAULT_HEIGHT = 420;
   private static final int MIN_WIDTH = 340;
   private static final int MIN_HEIGHT = 200;
   private static final int INNER_GAP = 8;
   private static final int PANEL_CLIP = 4;
   private static final int PANEL_INSET = 6;
   private static final int PANEL_HEADER_HEIGHT = 22;
   private static final int ENTRY_HEIGHT = 32;
   private static final int LIST_ICON_SIZE = 16;
   private static final int ICON_FRAME_SIZE = 22;
   private static final int ACCENT_BAR_WIDTH = 2;
   private static final int DOC_HEADER_ICON_SIZE = 18;
   private static final int SCROLLBAR_WIDTH = 3;
   private static final int SCROLL_STEP = 14;
   private static final int DOC_LINE_GAP = 2;
   private static final int DOC_PARAGRAPH_GAP = 7;
   private static final int HEADER_GAP = 8;
   private static final int MARGIN_RULE_GAP = 10;
   private static final int MAX_READING_WIDTH = 440;
   private static final int GLYPH_HEIGHT = 8;
   private static final int PANEL_BG_TOP = -871100662;
   private static final int PANEL_BG_BOT = -871757818;
   private static final int BAND_BG_TOP = -534307567;
   private static final int BAND_BG_BOT = -535425015;
   private static final int ICON_FRAME_TOP = -870706164;
   private static final int ICON_FRAME_BOT = -871560697;
   private static final int ENTRY_DIVIDER = 872409212;
   private static final int TEXT_SOFT = -3360648;
   private final List<DocumentsWindow.LoreEntry> entries = new ArrayList<>();
   private DocumentsWindow.LoreEntry selectedEntry;
   private float leftScrollOffset;
   private float leftMaxScroll;
   private float rightScrollOffset;
   private float rightMaxScroll;

   public DocumentsWindow() {
      super(0, 0, 640, 420, 340, 200);
      this.registerEntries();
   }

   @Override
   public Component getTitle() {
      return Component.translatable("gui.traveloptics.computer.documents.title");
   }

   @Override
   public ResourceLocation getIcon() {
      return ResourceLocation.withDefaultNamespace("textures/item/writable_book.png");
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button != 0) {
         return false;
      } else {
         int innerX = this.listX();
         int innerY = this.listY();
         int innerW = this.listWidth();
         int innerH = this.listHeight();
         if (!isPointInside(mouseX, mouseY, innerX, innerY, innerW, innerH)) {
            return false;
         } else {
            int drawY = innerY - (int)this.leftScrollOffset;

            for (DocumentsWindow.LoreEntry entry : this.entries) {
               if (mouseY >= (double)drawY && mouseY <= (double)(drawY + 32)) {
                  this.selectedEntry = entry;
                  this.rightScrollOffset = 0.0F;
                  return true;
               }

               drawY += 32;
            }

            return false;
         }
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
      int contentY = this.contentY();
      int contentH = this.contentHeight();
      if (isPointInside(mouseX, mouseY, this.contentX(), contentY, this.leftPaneWidth(), contentH)) {
         this.leftScrollOffset = Mth.clamp(this.leftScrollOffset - (float)delta * 14.0F, 0.0F, this.leftMaxScroll);
         return true;
      } else if (isPointInside(mouseX, mouseY, this.rightPaneX(), contentY, this.rightPaneWidth(), contentH)) {
         this.rightScrollOffset = Mth.clamp(this.rightScrollOffset - (float)delta * 14.0F, 0.0F, this.rightMaxScroll);
         return true;
      } else {
         return false;
      }
   }

   private int contentX() {
      return this.x + 6;
   }

   private int contentY() {
      return this.y + this.getTitleBarHeight() + 6;
   }

   private int contentWidth() {
      return this.width - 12;
   }

   private int contentHeight() {
      return this.height - this.getTitleBarHeight() - 12;
   }

   private int leftPaneWidth() {
      return Math.max(170, (this.contentWidth() - 8) / 4);
   }

   private int rightPaneX() {
      return this.contentX() + this.leftPaneWidth() + 8;
   }

   private int rightPaneWidth() {
      return this.contentWidth() - this.leftPaneWidth() - 8;
   }

   private int listX() {
      return this.contentX() + 6;
   }

   private int listY() {
      return this.contentY() + 22 + 6;
   }

   private int listWidth() {
      return this.leftPaneWidth() - 12 - 3 - 3;
   }

   private int listHeight() {
      return this.contentHeight() - 22 - 12;
   }

   @Override
   public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      int contentY = this.contentY();
      int contentH = this.contentHeight();
      int leftW = this.leftPaneWidth();
      int rightX = this.rightPaneX();
      int rightW = this.rightPaneWidth();
      this.renderPanelBackground(graphics, this.contentX(), contentY, leftW, contentH);
      this.renderPanelBackground(graphics, rightX, contentY, rightW, contentH);
      this.renderPanelHeader(
         graphics,
         this.contentX(),
         contentY,
         leftW,
         Component.translatable("gui.traveloptics.computer.documents.title"),
         Component.literal(String.valueOf(this.entries.size()))
      );
      this.renderLeftPane(graphics, mouseX, mouseY);
      this.renderRightPane(graphics, rightX, contentY, rightW, contentH);
   }

   private void renderPanelBackground(GuiGraphics graphics, int x, int y, int width, int height) {
      TORenderUtils.drawClippedGradientRect(graphics, x, y, width, height, 4, -871100662, -871757818);
      TORenderUtils.drawClippedBorder(graphics, x, y, width, height, 4, -6020, -4684277);
   }

   private void renderPanelHeader(GuiGraphics graphics, int x, int y, int width, Component label, Component trailing) {
      Font font = Minecraft.getInstance().font;
      TORenderUtils.drawClippedGradientRect(graphics, x, y, width, 22, 4, -534307567, -535425015);
      TORenderUtils.drawClippedBorder(graphics, x, y, width, 22, 4, -6020, -4684277);
      int textY = y + 7;
      graphics.drawString(font, label, x + 6 + 2, textY, -6020, false);
      if (trailing != null) {
         graphics.drawString(font, trailing, x + width - 6 - 2 - font.width(trailing), textY, -6715307, false);
      }
   }

   private void renderLeftPane(GuiGraphics graphics, int mouseX, int mouseY) {
      Font font = Minecraft.getInstance().font;
      int innerX = this.listX();
      int innerY = this.listY();
      int innerW = this.listWidth();
      int innerH = this.listHeight();
      int totalHeight = this.entries.size() * 32;
      this.leftMaxScroll = (float)Math.max(0, totalHeight - innerH);
      TORenderUtils.enableScissor(graphics, innerX, innerY, innerX + innerW, innerY + innerH);
      int drawY = innerY - (int)this.leftScrollOffset;

      for (int i = 0; i < this.entries.size(); i++) {
         DocumentsWindow.LoreEntry entry = this.entries.get(i);
         if (drawY + 32 >= innerY && drawY <= innerY + innerH) {
            boolean hovered = mouseX >= innerX && mouseX <= innerX + innerW && mouseY >= drawY && mouseY <= drawY + 32;
            this.renderEntryCard(graphics, font, entry, innerX, drawY, innerW, hovered, entry == this.selectedEntry, i > 0);
         }

         drawY += 32;
      }

      graphics.disableScissor();
      if (this.leftMaxScroll > 0.0F) {
         int scrollbarX = this.contentX() + this.leftPaneWidth() - 6 - 3;
         this.renderScrollbar(graphics, scrollbarX, innerY, innerH, this.leftScrollOffset, this.leftMaxScroll);
      }
   }

   private void renderEntryCard(
      GuiGraphics graphics, Font font, DocumentsWindow.LoreEntry entry, int x, int y, int width, boolean hovered, boolean selected, boolean drawDivider
   ) {
      if (drawDivider && !selected && !hovered) {
         TORenderUtils.drawSolidRect(graphics, x + 6, y, width - 12, 1, 872409212);
      }

      if (selected) {
         TORenderUtils.drawVerticalGradient(graphics, x, y, width, 32, -534044654, -535425014);
         TORenderUtils.drawSolidRect(graphics, x, y, 2, 32, -6020);
      } else if (hovered) {
         TORenderUtils.drawVerticalGradient(graphics, x, y, width, 32, -1071441136, -1072558584);
      }

      int frameX = x + 6;
      int frameY = y + 5;
      TORenderUtils.drawClippedGradientRect(graphics, frameX, frameY, 22, 22, 3, -870706164, -871560697);
      TORenderUtils.drawClippedBorder(graphics, frameX, frameY, 22, 22, 3, !selected && !hovered ? -4684277 : -86, -4684277);
      if (entry.icon != null) {
         int iconOffset = 3;
         TORenderUtils.drawTexturedRect(graphics, entry.icon, frameX + iconOffset, frameY + iconOffset, 16, 16, 255);
      }

      int textX = frameX + 22 + 7;
      int availableTextWidth = width - (textX - x) - 6;
      int nameColor = selected ? -1 : -6020;
      int descColor = !selected && !hovered ? -6715307 : -3360648;
      Component preview = (Component)(entry.lines.isEmpty() ? Component.empty() : entry.lines.get(0));
      if (!preview.getString().isEmpty()) {
         graphics.drawString(font, trimToWidth(font, entry.name, availableTextWidth), textX, y + 7, nameColor, false);
         graphics.drawString(font, trimToWidth(font, preview, availableTextWidth), textX, y + 18, descColor, false);
      } else {
         graphics.drawString(font, trimToWidth(font, entry.name, availableTextWidth), textX, y + 12, nameColor, false);
      }
   }

   private void renderRightPane(GuiGraphics graphics, int x, int y, int width, int height) {
      Font font = Minecraft.getInstance().font;
      int innerX = x + 6;
      int innerW = width - 12 - 3 - 3;
      if (this.selectedEntry == null) {
         this.renderPanelHeader(graphics, x, y, width, Component.translatable("gui.traveloptics.computer.documents.title"), null);
         Component empty = Component.translatable("gui.traveloptics.computer.documents.no_selection");
         graphics.drawString(font, empty, innerX + 2, y + 22 + 6 + 4, -6715307, false);
      } else {
         this.renderDocumentHeader(graphics, font, x, y, width);
         int bodyY = y + 22 + 6;
         int bodyH = height - 22 - 12;
         int textX = innerX + 10;
         int textWidth = Math.min(innerW - 10, 440);
         List<DocumentsWindow.WrappedDocumentLine> wrappedLines = this.buildDocumentLines(font, this.selectedEntry, textWidth);
         this.rightMaxScroll = (float)Math.max(0, this.calculateDocumentHeight(font, wrappedLines) - bodyH);
         TORenderUtils.enableScissor(graphics, innerX, bodyY, innerX + innerW, bodyY + bodyH);
         int drawY = bodyY - (int)this.rightScrollOffset;

         for (DocumentsWindow.WrappedDocumentLine line : wrappedLines) {
            if (line.spacer()) {
               drawY += 7;
            } else {
               if (drawY + 9 >= bodyY && drawY <= bodyY + bodyH) {
                  graphics.drawString(font, line.text(), textX, drawY, -1, false);
               }

               drawY += 9 + 2;
            }
         }

         graphics.disableScissor();
         if (this.rightMaxScroll > 0.0F) {
            int scrollbarX = x + width - 6 - 3;
            this.renderScrollbar(graphics, scrollbarX, bodyY, bodyH, this.rightScrollOffset, this.rightMaxScroll);
         }
      }
   }

   private void renderDocumentHeader(GuiGraphics graphics, Font font, int x, int y, int width) {
      TORenderUtils.drawClippedGradientRect(graphics, x, y, width, 22, 4, -534307567, -535425015);
      TORenderUtils.drawClippedBorder(graphics, x, y, width, 22, 4, -6020, -4684277);
      int iconSize = Math.min(18, 16);
      int iconX = x + 6;
      int iconY = y + (22 - iconSize) / 2;
      if (this.selectedEntry.icon != null) {
         TORenderUtils.drawTexturedRect(graphics, this.selectedEntry.icon, iconX, iconY, iconSize, iconSize, 255);
      }

      int titleX = iconX + iconSize + 6;
      int titleY = y + 7;
      int available = width - (titleX - x) - 6;
      graphics.drawString(font, trimToWidth(font, this.selectedEntry.name, available), titleX, titleY, -1, false);
   }

   private List<DocumentsWindow.WrappedDocumentLine> buildDocumentLines(Font font, DocumentsWindow.LoreEntry entry, int maxWidth) {
      List<DocumentsWindow.WrappedDocumentLine> result = new ArrayList<>();

      for (int i = 0; i < entry.lines.size(); i++) {
         List<FormattedCharSequence> wrapped = font.split((FormattedText)entry.lines.get(i), maxWidth);
         if (!wrapped.isEmpty()) {
            for (FormattedCharSequence line : wrapped) {
               result.add(new DocumentsWindow.WrappedDocumentLine(line, false));
            }

            if (i < entry.lines.size() - 1) {
               result.add(new DocumentsWindow.WrappedDocumentLine(FormattedCharSequence.EMPTY, true));
            }
         }
      }

      return result;
   }

   private int calculateDocumentHeight(Font font, List<DocumentsWindow.WrappedDocumentLine> wrappedLines) {
      int total = 0;

      for (DocumentsWindow.WrappedDocumentLine line : wrappedLines) {
         total += line.spacer() ? 7 : 9 + 2;
      }

      return total + 8;
   }

   private void renderScrollbar(GuiGraphics graphics, int x, int y, int height, float scrollOffset, float maxScroll) {
      TORenderUtils.drawSolidRect(graphics, x, y, 3, height, 1431189777);
      int thumbHeight = Math.max(14, (int)((float)height * ((float)height / ((float)height + maxScroll))));
      int thumbY = y + (int)((float)(height - thumbHeight) * (scrollOffset / maxScroll));
      TORenderUtils.drawVerticalGradient(graphics, x, thumbY, 3, thumbHeight, -6020, -4684277);
   }

   private static boolean isPointInside(double mouseX, double mouseY, int boxX, int boxY, int boxWidth, int boxHeight) {
      return mouseX >= (double)boxX && mouseX <= (double)(boxX + boxWidth) && mouseY >= (double)boxY && mouseY <= (double)(boxY + boxHeight);
   }

   private static Component trimToWidth(Font font, Component component, int maxWidth) {
      String text = component.getString();
      return (Component)(font.width(text) <= maxWidth ? component : Component.literal(font.plainSubstrByWidth(text, maxWidth - font.width("...")) + "..."));
   }

   private void registerEntries() {
      this.registerEntry(Component.literal("Persistence Required"), ResourceLocation.withDefaultNamespace("textures/item/knowledge_book.png"))
         .addLine(
            Component.literal(
               "Through research on multiple living beings, including humans, volunteer or not, the facility pursued a solution for continuous survival. The objective was not to create a unbreakable life, but one that would not end through age, illness, decay, or any other natural cause."
            )
         )
         .addLine(
            Component.literal(
               "A cursed like Immortality was rejected early in development. The required result was a subject that could continue living unless termination was chosen by the subject or caused by outside force. Nature was not to be allowed final control over a treated body."
            )
         )
         .addLine(
            Component.literal(
               "Multiple iterations failed. Subjects survived in part, survived incorrectly, or remained alive in states that could not be accepted as success. Those failures were retained for study and used to refine the next stage."
            )
         )
         .addLine(
            Component.literal(
               "A stable solution was eventually produced and given the designation Persistence-1b. Persistence-1b prevents natural death - a treated subject does not die by aging, disease or natural bodily failure."
            )
         )
         .addLine(
            Component.literal(
               "Persistence-1b is not intended to trap a subject in permanent existence. The treated may still choose death, and death may still be delivered by external mean. For that reason, the result is classified as a controlled continuity state."
            )
         );
      this.registerEntry(Component.literal("Water Droplets"), ResourceLocation.withDefaultNamespace("textures/item/knowledge_book.png"))
         .addLine(
            Component.literal(
               "Every living being in this world is built from two parts of a single self: the body that moves, and the soul that remembers. The soul is place where all memories, choices, and the things that make a living being truly \"living\" are stored, even when the body fails."
            )
         )
         .addLine(
            Component.literal(
               "Wrapped around that soul is a second layer, formed from countless unseen water droplets. These droplets act as a secondary part of the soul, clinging to it like a thin, invisible shell. As long as they remain, they shield the soul from outside disturbances, holding it together the way a bubble holds air."
            )
         )
         .addLine(
            Component.literal(
               "When a body is disintegrated or a living bieng dies, the droplets do not vanish with the flesh. They carry the soul away from the ruined body, still wrapped in their fragile shell. A soul held in this way is not gone; it is displaced, suspended, but potentially reachable."
            )
         )
         .addLine(
            Component.literal(
               "Without these droplets, a soul stands bare against the pressure of the world. Without protection, it is slowly crushed, its memories scattered and its identity erased. That state is what we define as true death: the moment the soul is broken beyond recall."
            )
         )
         .addLine(
            Component.literal(
               "As long as the soul remains intact inside its droplets, a living being can, in theory, be reconstructed through many processes, whether magical, scientific, or something between."
            )
         );
      this.registerEntry(Component.literal("Hysteresis"), ResourceLocation.withDefaultNamespace("textures/item/knowledge_book.png"))
         .addLine(
            Component.literal(
               "While reviewing records that predate the facility, a pattern was found. Certain large events: the rise and fall of magical events, and the conditions left behind afterward do not appear only once in history. They appear again, spaced apart by long periods, holding the same shape each time."
            )
         )
         .addLine(
            Component.literal(
               "A system can depend on its own history rather than only its present conditions. When strain builds slowly and is released all at once, the system does not return cleanly to where it began. It follows the same path back, over and over, and the shape of that path does not change no matter how the strain first started."
            )
         )
         .addLine(
            Component.literal(
               "This behaviour is recorded here as Hysteresis. Left undisturbed, such a system does not settel into something new. It settles into what it already knows, and it arrives there by the same route it has always taken."
            )
         )
         .addLine(
            Component.literal(
               "Whether this state can be broken, or whether every attempt to break it is only another turn along the same path, is beyond the current work. It is recorded here so that the question, at least, is not lost with everything else."
            )
         );
   }

   public DocumentsWindow.LoreEntry registerEntry(Component name, ResourceLocation icon) {
      DocumentsWindow.LoreEntry entry = new DocumentsWindow.LoreEntry(name, icon);
      this.entries.add(entry);
      if (this.selectedEntry == null) {
         this.selectedEntry = entry;
      }

      return entry;
   }

   public static class LoreEntry {
      private final Component name;
      private final ResourceLocation icon;
      private final List<Component> lines = new ArrayList<>();

      public LoreEntry(Component name, ResourceLocation icon) {
         this.name = name;
         this.icon = icon;
      }

      public DocumentsWindow.LoreEntry addLine(Component line) {
         this.lines.add(line);
         return this;
      }
   }

   private static record WrappedDocumentLine(FormattedCharSequence text, boolean spacer) {
   }
}
