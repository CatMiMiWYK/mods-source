package com.gametechbc.traveloptics.api.render.screen.computer.windows;

import com.gametechbc.traveloptics.api.render.screen.computer.ComputerWindow;
import com.gametechbc.traveloptics.api.utils.TORenderUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpecimenRegistryWindow extends ComputerWindow {
   private static final int DEFAULT_WIDTH = 640;
   private static final int DEFAULT_HEIGHT = 420;
   private static final int MIN_WIDTH = 360;
   private static final int MIN_HEIGHT = 260;
   private static final int DOSSIER_MIN_HEIGHT = 84;
   private static final int PANEL_CLIP = 4;
   private static final int PANEL_INSET = 6;
   private static final int INNER_GAP = 8;
   private static final int SCROLLBAR_WIDTH = 3;
   private static final int SCROLL_STEP = 14;
   private static final int MARKER_WIDTH = 8;
   private static final int CHIP_HEIGHT = 14;
   private static final int CHIP_PADDING = 7;
   private static final int HEADER_HEIGHT = 42;
   private static final int GRID_MAX_HEIGHT = 176;
   private static final int COLUMNS = 2;
   private static final int CARD_GAP = 6;
   private static final int CARD_HEIGHT = 52;
   private static final int ICON_WELL = 26;
   private static final int CARD_ICON_SIZE = 18;
   private static final int SECTION_GAP = 8;
   private static final int LINE_GAP = 2;
   private static final int SPACER_HEIGHT = 5;
   private static final int NOTE_INDENT = 10;
   private static final int PANEL_BG_TOP = -871100662;
   private static final int PANEL_BG_BOT = -871757818;
   private static final int WELL_BG_TOP = -870706164;
   private static final int WELL_BG_BOT = -871560697;
   private static final int CARD_BORDER = -9612783;
   private static final int TRACK_COLOR = 1431189777;
   private static final int NOTE_TEXT = -3556982;
   public static final int STATUS_OBSERVED = -8585304;
   public static final int STATUS_BOUND = -14756;
   public static final int STATUS_CONTAINED = -36752;
   private final List<SpecimenRegistryWindow.SpecimenEntry> entries = new ArrayList<>();
   private SpecimenRegistryWindow.SpecimenEntry selectedEntry;
   private float gridScrollOffset;
   private float gridMaxScroll;
   private float dossierScrollOffset;
   private float dossierMaxScroll;

   public SpecimenRegistryWindow() {
      super(0, 0, 640, 420, 360, 260);
      this.registerEntries();
   }

   @Override
   public Component getTitle() {
      return Component.translatable("gui.traveloptics.computer.specimen_registry.title");
   }

   @Override
   public ResourceLocation getIcon() {
      return ResourceLocation.withDefaultNamespace("textures/block/bamboo_small_leaves.png");
   }

   @Override
   public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      int panelX = this.panelX();
      int panelWidth = this.panelWidth();
      int gridHeight = this.gridPanelHeight();
      int dossierHeight = this.dossierPanelHeight();
      this.drawPanel(graphics, panelX, this.headerPanelY(), panelWidth, this.gridPanelY() + gridHeight - this.headerPanelY());
      this.drawPanel(graphics, panelX, this.dossierPanelY(), panelWidth, dossierHeight);
      this.renderHeaderPanel(graphics, panelX, this.headerPanelY(), panelWidth);
      this.renderGridPanel(graphics, mouseX, mouseY, panelX, this.gridPanelY(), panelWidth, gridHeight);
      this.renderDossierPanel(graphics, panelX, this.dossierPanelY(), panelWidth, dossierHeight);
   }

   private void drawPanel(GuiGraphics graphics, int x, int y, int width, int height) {
      TORenderUtils.drawClippedGradientRect(graphics, x, y, width, height, 4, -871100662, -871757818);
      TORenderUtils.drawClippedBorder(graphics, x, y, width, height, 4, -6020, -4684277);
   }

   private void drawIconWell(GuiGraphics graphics, ResourceLocation icon, int x, int y, int size, int accent) {
      TORenderUtils.drawClippedGradientRect(graphics, x, y, size, size, 3, -870706164, -871560697);
      TORenderUtils.drawClippedBorder(graphics, x, y, size, size, 3, TORenderUtils.applyAlpha(accent, 153), TORenderUtils.applyAlpha(accent, 68));
      if (icon != null) {
         TORenderUtils.drawTexturedRect(graphics, icon, x + (size - 18) / 2, y + (size - 18) / 2, 18, 18, 255);
      }
   }

   private void drawStatusChip(GuiGraphics graphics, Font font, Component label, int rightX, int y, int accent, int maxWidth) {
      Component text = trimToWidth(font, label, maxWidth - 14);
      int chipWidth = font.width(text) + 14;
      int chipX = rightX - chipWidth;
      TORenderUtils.drawClippedGradientRect(graphics, chipX, y, chipWidth, 14, 3, TORenderUtils.applyAlpha(accent, 51), TORenderUtils.applyAlpha(accent, 22));
      TORenderUtils.drawClippedBorder(graphics, chipX, y, chipWidth, 14, 3, accent, TORenderUtils.applyAlpha(accent, 136));
      graphics.drawString(font, text, chipX + 7, y + (14 - 9) / 2 + 1, accent, false);
   }

   private void renderHeaderPanel(GuiGraphics graphics, int x, int y, int width) {
      Font font = Minecraft.getInstance().font;
      int innerX = x + 6;
      int titleY = y + 8;
      int subtitleY = titleY + 13;
      Component title = Component.translatable("gui.traveloptics.computer.specimen_registry.header.index");
      graphics.drawString(font, title, innerX, titleY, -6020, false);
      if (this.selectedEntry == null) {
         graphics.drawString(
            font, Component.translatable("gui.traveloptics.computer.specimen_registry.header.no_active_dossier"), innerX, subtitleY, -6715307, false
         );
      } else {
         Component subtitle = Component.translatable("gui.traveloptics.computer.specimen_registry.header.active_dossier", new Object[]{this.selectedEntry.name});
         graphics.drawString(font, subtitle, innerX, subtitleY, -6715307, false);
      }

      TORenderUtils.drawSolidRect(graphics, innerX, y + 42 - 1, width - 12, 1, 872415231);
   }

   private void renderGridPanel(GuiGraphics graphics, int mouseX, int mouseY, int x, int y, int width, int height) {
      Font font = Minecraft.getInstance().font;
      int innerX = x + 6;
      int innerY = y + 6;
      int innerW = this.cardAreaWidth();
      int innerH = height - 12;
      int rows = this.rowCount();
      this.gridMaxScroll = (float)Math.max(0, rows * 52 + (rows - 1) * 6 - innerH);
      TORenderUtils.enableScissor(graphics, innerX, innerY, innerX + innerW, innerY + innerH);

      for (int i = 0; i < this.entries.size(); i++) {
         int cardY = this.cardY(i);
         if (cardY + 52 >= innerY && cardY <= innerY + innerH) {
            int cardX = this.cardX(i);
            boolean hovered = mouseX >= cardX && mouseX <= cardX + this.cardWidth() && mouseY >= cardY && mouseY <= cardY + 52;
            this.renderSpecimenCard(graphics, font, this.entries.get(i), cardX, cardY, this.cardWidth(), hovered);
         }
      }

      graphics.disableScissor();
      if (this.gridMaxScroll > 0.0F) {
         this.renderScrollbar(graphics, x + width - 6 - 3, innerY, innerH, this.gridScrollOffset, this.gridMaxScroll);
      }
   }

   private void renderSpecimenCard(GuiGraphics graphics, Font font, SpecimenRegistryWindow.SpecimenEntry entry, int x, int y, int width, boolean hovered) {
      boolean selected = entry == this.selectedEntry;
      boolean lit = selected || hovered;
      int bgTop = selected ? -533913069 : (hovered ? -802874092 : -1072163825);
      int bgBottom = selected ? -535293430 : (hovered ? -804057334 : -1072821496);
      int border = selected ? -86 : (hovered ? -6020 : -9612783);
      TORenderUtils.drawClippedGradientRect(graphics, x, y, width, 52, 3, bgTop, bgBottom);
      if (selected) {
         TORenderUtils.drawHorizontalGradient(
            graphics, x + 3, y + 3, width / 2, 46, TORenderUtils.applyAlpha(entry.accent, 42), TORenderUtils.applyAlpha(entry.accent, 0)
         );
      }

      TORenderUtils.drawClippedBorder(graphics, x, y, width, 52, 3, border, TORenderUtils.applyAlpha(entry.accent, selected ? 204 : 85));
      int wellX = x + 10;
      this.drawIconWell(graphics, entry.icon, wellX, y + 13, 26, entry.accent);
      int textX = wellX + 26 + 8;
      int chipMaxWidth = Math.max(40, width / 3);
      int textWidth = x + width - 8 - chipMaxWidth - textX;
      graphics.drawString(font, trimToWidth(font, entry.name, textWidth), textX, y + 9, selected ? -1 : -6020, false);
      graphics.drawString(font, trimToWidth(font, entry.registryId, textWidth), textX, y + 21, lit ? -3360648 : -6715307, false);
      graphics.drawString(font, trimToWidth(font, entry.category, x + width - 8 - textX), textX, y + 33, -6715307, false);
      this.drawStatusChip(graphics, font, entry.status, x + width - 8, y + 9 + (9 - 14) / 2, entry.accent, chipMaxWidth);
   }

   private void renderDossierPanel(GuiGraphics graphics, int x, int y, int width, int height) {
      Font font = Minecraft.getInstance().font;
      int innerX = x + 6;
      int innerY = y + 6;
      int innerW = this.cardAreaWidth();
      int innerH = height - 12;
      TORenderUtils.enableScissor(graphics, innerX, innerY, innerX + innerW, innerY + innerH);
      if (this.selectedEntry == null) {
         graphics.drawString(font, Component.translatable("gui.traveloptics.computer.specimen_registry.no_selection"), innerX, innerY, -6715307, false);
         graphics.disableScissor();
         this.dossierMaxScroll = 0.0F;
      } else {
         int drawX = innerX + 2;
         int textWidth = innerW - 10 - 4;
         List<SpecimenRegistryWindow.DossierLine> lines = this.buildDossierLines(font, this.selectedEntry, textWidth);
         int headerHeight = 43;
         this.dossierMaxScroll = (float)Math.max(0, headerHeight + this.measureLines(font, lines) - innerH);
         int drawY = innerY - (int)this.dossierScrollOffset;
         this.drawIconWell(graphics, this.selectedEntry.icon, drawX, drawY, 26, this.selectedEntry.accent);
         this.drawScaledString(graphics, font, this.selectedEntry.name, drawX + 26 + 8, drawY + 7, 1.3F, -1);
         this.drawStatusChip(graphics, font, this.selectedEntry.status, innerX + innerW, drawY + 6, this.selectedEntry.accent, innerW / 3);
         drawY += 34;
         TORenderUtils.drawFadedRule(graphics, drawX, drawY, innerW - 4, TORenderUtils.applyAlpha(this.selectedEntry.accent, 170));
         drawY += 9;
         int railColor = TORenderUtils.applyAlpha(this.selectedEntry.accent, 102);

         for (SpecimenRegistryWindow.DossierLine line : lines) {
            int lineHeight = lineHeight(font, line.kind());
            if (line.kind() != SpecimenRegistryWindow.LineKind.SPACER && drawY + 9 >= innerY && drawY <= innerY + innerH) {
               if (line.kind() == SpecimenRegistryWindow.LineKind.LABEL) {
                  graphics.drawString(font, "•", drawX, drawY, -6020, false);
                  graphics.drawString(font, line.text(), drawX + 8, drawY, -6020, false);
               } else if (line.kind() == SpecimenRegistryWindow.LineKind.NOTE) {
                  TORenderUtils.drawSolidRect(graphics, drawX + 3, drawY - 1, 1, lineHeight, railColor);
                  graphics.drawString(font, line.text(), drawX + 10, drawY, -3556982, false);
               } else {
                  graphics.drawString(font, line.text(), drawX + 8, drawY, -1, false);
               }
            }

            drawY += lineHeight;
         }

         graphics.disableScissor();
         if (this.dossierMaxScroll > 0.0F) {
            this.renderScrollbar(graphics, x + width - 6 - 3, innerY, innerH, this.dossierScrollOffset, this.dossierMaxScroll);
         }
      }
   }

   private List<SpecimenRegistryWindow.DossierLine> buildDossierLines(Font font, SpecimenRegistryWindow.SpecimenEntry entry, int maxWidth) {
      List<SpecimenRegistryWindow.DossierLine> result = new ArrayList<>();
      this.appendField(result, font, "registry_id", entry.registryId, maxWidth);
      this.appendField(result, font, "classification", entry.category, maxWidth);
      this.appendField(result, font, "containment_status", entry.status, maxWidth);
      this.appendField(result, font, "recovery_origin", entry.origin, maxWidth);
      this.appendLines(
         result,
         font,
         Component.translatable("gui.traveloptics.computer.specimen_registry.field.observation_notes"),
         maxWidth,
         SpecimenRegistryWindow.LineKind.LABEL
      );

      for (Component note : entry.notes) {
         result.add(new SpecimenRegistryWindow.DossierLine(FormattedCharSequence.EMPTY, SpecimenRegistryWindow.LineKind.SPACER));
         this.appendLines(result, font, note, maxWidth, SpecimenRegistryWindow.LineKind.NOTE);
      }

      return result;
   }

   private void appendField(List<SpecimenRegistryWindow.DossierLine> result, Font font, String key, Component value, int maxWidth) {
      this.appendLines(
         result, font, Component.translatable("gui.traveloptics.computer.specimen_registry.field." + key), maxWidth, SpecimenRegistryWindow.LineKind.LABEL
      );
      this.appendLines(result, font, value, maxWidth, SpecimenRegistryWindow.LineKind.VALUE);
      result.add(new SpecimenRegistryWindow.DossierLine(FormattedCharSequence.EMPTY, SpecimenRegistryWindow.LineKind.SPACER));
   }

   private void appendLines(List<SpecimenRegistryWindow.DossierLine> result, Font font, Component component, int maxWidth, SpecimenRegistryWindow.LineKind kind) {
      for (FormattedCharSequence line : font.split(component, maxWidth)) {
         result.add(new SpecimenRegistryWindow.DossierLine(line, kind));
      }
   }

   private int measureLines(Font font, List<SpecimenRegistryWindow.DossierLine> lines) {
      int total = 0;

      for (SpecimenRegistryWindow.DossierLine line : lines) {
         total += lineHeight(font, line.kind());
      }

      return total;
   }

   private static int lineHeight(Font font, SpecimenRegistryWindow.LineKind kind) {
      return kind == SpecimenRegistryWindow.LineKind.SPACER ? 5 : 9 + 2;
   }

   private void renderScrollbar(GuiGraphics graphics, int x, int y, int height, float scrollOffset, float maxScroll) {
      TORenderUtils.drawSolidRect(graphics, x, y, 3, height, 1431189777);
      int thumbHeight = Math.max(14, (int)((float)height * ((float)height / ((float)height + maxScroll))));
      int thumbY = y + (int)((float)(height - thumbHeight) * (scrollOffset / maxScroll));
      TORenderUtils.drawVerticalGradient(graphics, x, thumbY, 3, thumbHeight, -6020, -4684277);
   }

   private void drawScaledString(GuiGraphics graphics, Font font, Component text, int x, int y, float scale, int color) {
      graphics.pose().pushPose();
      graphics.pose().translate((float)x, (float)y, 0.0F);
      graphics.pose().scale(scale, scale, 1.0F);
      graphics.drawString(font, text, 0, 0, color, false);
      graphics.pose().popPose();
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button != 0) {
         return false;
      } else {
         int innerY = this.gridPanelY() + 6;
         int innerH = this.gridPanelHeight() - 12;
         if (!isPointInside(mouseX, mouseY, this.panelX() + 6, innerY, this.cardAreaWidth(), innerH)) {
            return false;
         } else {
            for (int i = 0; i < this.entries.size(); i++) {
               if (isPointInside(mouseX, mouseY, this.cardX(i), this.cardY(i), this.cardWidth(), 52)) {
                  this.selectedEntry = this.entries.get(i);
                  this.dossierScrollOffset = 0.0F;
                  return true;
               }
            }

            return false;
         }
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
      if (isPointInside(mouseX, mouseY, this.panelX(), this.gridPanelY(), this.panelWidth(), this.gridPanelHeight())) {
         this.gridScrollOffset = Mth.clamp(this.gridScrollOffset - (float)delta * 14.0F, 0.0F, this.gridMaxScroll);
         return true;
      } else if (isPointInside(mouseX, mouseY, this.panelX(), this.dossierPanelY(), this.panelWidth(), this.dossierPanelHeight())) {
         this.dossierScrollOffset = Mth.clamp(this.dossierScrollOffset - (float)delta * 14.0F, 0.0F, this.dossierMaxScroll);
         return true;
      } else {
         return false;
      }
   }

   private int panelX() {
      return this.x + 6;
   }

   private int panelWidth() {
      return this.width - 12;
   }

   private int headerPanelY() {
      return this.y + this.getTitleBarHeight() + 6;
   }

   private int gridPanelY() {
      return this.headerPanelY() + 42;
   }

   private int gridPanelHeight() {
      int rows = this.rowCount();
      int wanted = Math.min(176, 12 + rows * 52 + (rows - 1) * 6);
      int spare = this.y + this.height - 6 - this.gridPanelY() - 8 - 84;
      return Math.max(52, Math.min(wanted, spare));
   }

   private int dossierPanelY() {
      return this.gridPanelY() + this.gridPanelHeight() + 8;
   }

   private int dossierPanelHeight() {
      return Math.max(84, this.y + this.height - 6 - this.dossierPanelY());
   }

   private int rowCount() {
      return Math.max(1, (this.entries.size() + 2 - 1) / 2);
   }

   private int cardAreaWidth() {
      return this.panelWidth() - 12 - 3 - 4;
   }

   private int cardWidth() {
      return (this.cardAreaWidth() - 6) / 2;
   }

   private int cardX(int index) {
      return this.panelX() + 6 + index % 2 * (this.cardWidth() + 6);
   }

   private int cardY(int index) {
      return this.gridPanelY() + 6 + index / 2 * 58 - (int)this.gridScrollOffset;
   }

   private static boolean isPointInside(double mouseX, double mouseY, int x, int y, int boxWidth, int boxHeight) {
      return mouseX >= (double)x && mouseX <= (double)(x + boxWidth) && mouseY >= (double)y && mouseY <= (double)(y + boxHeight);
   }

   private static Component trimToWidth(Font font, Component component, int maxWidth) {
      String text = component.getString();
      return (Component)(font.width(text) <= maxWidth ? component : Component.literal(font.plainSubstrByWidth(text, maxWidth - font.width("...")) + "..."));
   }

   private void registerEntries() {
      this.registerEntry(
            Component.literal("Radgill"),
            Component.literal("AC_RDGL-05"),
            Component.literal("Acidwater Toxic Fish"),
            Component.literal("Observation"),
            Component.literal("Toxic Caves"),
            -8585304,
            ResourceLocation.fromNamespaceAndPath("alexscavesup", "textures/item/radgill.png")
         )
         .addNote(
            Component.literal(
               "Radgill specimens were brought into study after repeated observations confirmed that they could move through toxic acid without visible injury or distress."
            )
         )
         .addNote(
            Component.literal(
               "Unlike other field organisms, the species does not appear to rely on external protection, suggesting that its resistance is biological."
            )
         )
         .addNote(
            Component.literal(
               "Research focused on whether the creature tissues could reveal a path toward resisting acid exposure in the same way magic already allows resistance to fire or extended survival in water."
            )
         );
      this.registerEntry(
            Component.literal("Nucleeper"),
            Component.literal("AC_NUCL-03"),
            Component.literal("Mutated Volatile Creeper"),
            Component.literal("Observation"),
            Component.literal("Toxic Caves"),
            -8585304,
            ResourceLocation.fromNamespaceAndPath("alexscavesup", "textures/block/waste_drum.png")
         )
         .addNote(
            Component.literal(
               "Nucleepers were brought into study after repeated field reports described a creeper variant capable of producing a blast far beyond ordinary explosive behavior. Lab records suggest the mutation is not purely physical."
            )
         )
         .addNote(
            Component.literal(
               "Research interest centered on how a common hostile organism could evolve into a form able to contain such unstable force without immediate self-collapse."
            )
         )
         .addNote(
            Component.literal(
               "The specimen was logged as part of a broader investigation into volatile lifeforms, especially those showing signs that natural evolution has had been altered or accelerated by energies not yet fully understood."
            )
         );
      this.registerEntry(
            Component.literal("Confluct"),
            Component.literal("TO_CFLT-03"),
            Component.literal("Elemental Bio-Mech Slime"),
            Component.literal("Structure Bound"),
            Component.literal("null"),
            -14756,
            ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/item/catalytic_nature_gel.png")
         )
         .addNote(
            Component.literal(
               "Confluct units were developed as an early fusion experiment, combining elemental slime organisms with a reinforced bio-mechanical shell designed to increase combat durability and output."
            )
         )
         .addNote(
            Component.literal(
               "Observed variants include fire, aqua, and nature types. Each unit shows strong resistance to most elemental exposure, including its own alignment, but remains notably weaker when struck by the opposing force."
            )
         )
         .addNote(
            Component.literal(
               "The project appears to have served as a practical test for controlled elemental augmentation, likely intended to measure whether unstable forces could be fused into a living host without immediate collapse."
            )
         )
         .addNote(
            Component.literal(
               "Unlike sealed specimens, Confluct units were embedded inside fox-shaped statues built to bind magical entities and act as lab security across the structure."
            )
         );
      this.registerEntry(
            Component.literal("Zaevorath"),
            Component.literal("BMSL-01"),
            Component.literal("Bio-Magical Synthetic Life"),
            Component.literal("Contained"),
            Component.literal("null"),
            -36752,
            ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/item/dorsal_of_ruined_reverie1.png")
         )
         .addNote(
            Component.literal(
               "BMSL-01 was the first successful attempt to combine different elemental forces within a human body and force them into a single controlled life form."
            )
         )
         .addNote(
            Component.literal(
               "The result proved that magic could be studied, shaped, and weaponized through science when the right host was selected and the right forces were bound together."
            )
         )
         .addNote(
            Component.literal(
               "This specimen marks the first real step toward scientific control over magic, and the first proof that a man-made elemental life form can be built for use."
            )
         )
         .addNote(Component.literal("It is a success. We made it to be used exactly as we please..."));
   }

   public SpecimenRegistryWindow.SpecimenEntry registerEntry(
      Component name, Component registryId, Component category, Component status, Component origin, int accent, ResourceLocation icon
   ) {
      SpecimenRegistryWindow.SpecimenEntry entry = new SpecimenRegistryWindow.SpecimenEntry(name, registryId, category, status, origin, accent, icon);
      this.entries.add(entry);
      if (this.selectedEntry == null) {
         this.selectedEntry = entry;
      }

      return entry;
   }

   private static record DossierLine(FormattedCharSequence text, SpecimenRegistryWindow.LineKind kind) {
   }

   private static enum LineKind {
      LABEL,
      VALUE,
      NOTE,
      SPACER;
   }

   public static class SpecimenEntry {
      private final Component name;
      private final Component registryId;
      private final Component category;
      private final Component status;
      private final Component origin;
      private final int accent;
      private final ResourceLocation icon;
      private final List<Component> notes = new ArrayList<>();

      public SpecimenEntry(Component name, Component registryId, Component category, Component status, Component origin, int accent, ResourceLocation icon) {
         this.name = name;
         this.registryId = registryId;
         this.category = category;
         this.status = status;
         this.origin = origin;
         this.accent = accent;
         this.icon = icon;
      }

      public SpecimenRegistryWindow.SpecimenEntry addNote(Component line) {
         this.notes.add(line);
         return this;
      }
   }
}
