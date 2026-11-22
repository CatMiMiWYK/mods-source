package com.gametechbc.traveloptics.api.render.screen.computer.windows;

import com.gametechbc.traveloptics.api.render.screen.computer.ComputerWindow;
import com.gametechbc.traveloptics.api.utils.TORenderUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class BmslTrackerWindow extends ComputerWindow {
   private static final int DEFAULT_WIDTH = 640;
   private static final int DEFAULT_HEIGHT = 420;
   private static final int PANEL_CLIP = 4;
   private static final int PANEL_INSET = 6;
   private static final int INNER_GAP = 8;
   private static final int SCROLLBAR_WIDTH = 3;
   private static final int SCROLL_STEP = 14;
   private static final int MARKER_WIDTH = 8;
   private static final int CHIP_HEIGHT = 14;
   private static final int CHIP_PADDING = 7;
   private static final int HEADER_HEIGHT = 42;
   private static final int SIGNAL_MAX_HEIGHT = 104;
   private static final int SIGNAL_MIN_HEIGHT = 62;
   private static final int METRIC_HEIGHT = 106;
   private static final int NOTES_MIN_HEIGHT = 56;
   private static final int MIN_WIDTH = 380;
   private static final int MIN_HEIGHT = 300;
   private static final int TITLE_BLOCK = 15;
   private static final int VITAL_ROW_PITCH = 19;
   private static final int ELEMENT_ROW_PITCH = 26;
   private static final int BAR_HEIGHT = 12;
   private static final int BAR_INSET = 2;
   private static final int SECTION_GAP = 8;
   private static final int LINE_GAP = 2;
   private static final int SPACER_HEIGHT = 5;
   private static final int WAVE_MARGIN = 8;
   private static final int WAVE_STEP = 2;
   private static final int BEAT_LENGTH = 70;
   private static final float WAVE_SCROLL_SPEED = 1.45F;
   private static final int PANEL_BG_TOP = -871100662;
   private static final int PANEL_BG_BOT = -871757818;
   private static final int WELL_BG_TOP = -2012214007;
   private static final int WELL_BG_BOT = 1711867653;
   private static final int WELL_BORDER = -8428771;
   private static final int WELL_BORDER_DARK = -11650544;
   private static final int GRID_LINE = 573710089;
   private static final int BASELINE = 1145977105;
   private static final int TRACK_COLOR = 1431189777;
   private static final int BAR_TRACK_TOP = -2010046966;
   private static final int BAR_TRACK_BOT = 1712457733;
   private static final int BAR_BORDER = -6391263;
   private static final int BAR_BORDER_DARK = -9612783;
   private static final int ROW_RULE = 863195664;
   private static final int NOTE_TEXT = -3556982;
   private static final int ACCENT = -36752;
   private static final int FIRE_TOP = -2654412;
   private static final int FIRE_BOT = -8770032;
   private static final int AQUA_TOP = -9783591;
   private static final int AQUA_BOT = -14659477;
   private static final int NATURE_TOP = -8606134;
   private static final int NATURE_BOT = -13216486;
   private float notesScrollOffset;
   private float notesMaxScroll;
   private int animationTick;
   private int fireValue = 25;
   private int aquaValue = 50;
   private int natureValue = 25;
   private static final Component DESIGNATION = Component.literal("BMSL-01");
   private static final Component GLOBAL_STATE = Component.translatable("gui.traveloptics.computer.bmsl_tracker.state.not_responding");
   private static final Component RHYTHM_STATE = Component.translatable("gui.traveloptics.computer.bmsl_tracker.rhythm.chaotic");
   private static final Component PULSE = Component.translatable("gui.traveloptics.computer.bmsl_tracker.vitals.pulse_value", new Object[]{142});
   private static final Component ARCANE_LOAD = Component.literal("87%");
   private static final Component MORPHOLOGY = Component.translatable("gui.traveloptics.computer.bmsl_tracker.morphology.incomplete");
   private static final Component RESTRAINT = Component.translatable("gui.traveloptics.computer.bmsl_tracker.restraint.bound");
   private static final int FIRE_LEVEL = 25;
   private static final int AQUA_LEVEL = 50;
   private static final int NATURE_LEVEL = 25;
   private static final List<BmslTrackerWindow.TrackerNote> NOTES = List.of(
      new BmslTrackerWindow.TrackerNote(
         Component.literal("07.09.1496"),
         Component.literal(
            "The subject was brought in during the branch anniversary and placed under sedation before the first trials began. She had once been one of the most powerful mages in the region, but the cage had already done its work by then. She was kept in place to be treated as our lab rat."
         )
      ),
      new BmslTrackerWindow.TrackerNote(
         Component.literal("03.10.1496"),
         Component.literal(
            "The first injections were forced through her body to prime it for elemental absorption. She burned through eleven days of fever and survived. Unless the pain ended in death, it was taken as proof that the process was working."
         )
      ),
      new BmslTrackerWindow.TrackerNote(
         Component.literal("18.02.1497"),
         Component.literal(
            "All three elemental compounds were now inside her. The experiment had moved past anything human, and the mutations kept spreading without pause."
         )
      ),
      new BmslTrackerWindow.TrackerNote(
         Component.literal("15.11.1497"),
         Component.literal(
            "A binding array was attached once she became a danger to the facility itself. Her movement was restricted as a side effect: which is acceptable."
         )
      ),
      new BmslTrackerWindow.TrackerNote(
         Component.literal("01.04.1498"),
         Component.literal(
            "Containment partially failed during a special cycle. Termination was attempted three times and produced no result. The experiment had become something the facility no longer had the means to end."
         )
      ),
      new BmslTrackerWindow.TrackerNote(
         Component.literal("29.04.1498"),
         Component.literal(
            "The mage staff had been leaving on their own for months, until none remained. So we abandoned the lab and the project was moved below the cave network and left there."
         )
      )
   );

   public BmslTrackerWindow() {
      super(0, 0, 640, 420, 380, 300);
   }

   @Override
   public Component getTitle() {
      return Component.translatable("gui.traveloptics.computer.bmsl_tracker.title");
   }

   @Override
   public ResourceLocation getIcon() {
      return ResourceLocation.withDefaultNamespace("textures/mob_effect/regeneration.png");
   }

   @Override
   public void tick() {
      this.animationTick++;
      if (this.animationTick % 20 == 0) {
         this.fireValue = this.drift(25, 0.17F, 7);
         this.aquaValue = this.drift(50, 0.23F, 9);
         this.natureValue = this.drift(25, 0.19F, 11);
      }
   }

   @Override
   public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      int panelX = this.panelX();
      int panelWidth = this.panelWidth();
      int notesHeight = this.notesPanelHeight();
      int signalHeight = this.signalPanelHeight();
      this.drawPanel(graphics, panelX, this.headerPanelY(), panelWidth, 42);
      this.drawPanel(graphics, panelX, this.signalPanelY(), panelWidth, signalHeight);
      this.drawPanel(graphics, panelX, this.metricPanelY(), panelWidth, 106);
      this.drawPanel(graphics, panelX, this.notesPanelY(), panelWidth, notesHeight);
      this.renderHeaderPanel(graphics, panelX, this.headerPanelY(), panelWidth);
      this.renderSignalPanel(graphics, panelX, this.signalPanelY(), panelWidth, signalHeight, delta);
      this.renderMetricsPanel(graphics, panelX, this.metricPanelY(), panelWidth);
      this.renderNotesPanel(graphics, panelX, this.notesPanelY(), panelWidth, notesHeight);
   }

   private void drawPanel(GuiGraphics graphics, int x, int y, int width, int height) {
      TORenderUtils.drawClippedGradientRect(graphics, x, y, width, height, 4, -871100662, -871757818);
      TORenderUtils.drawClippedBorder(graphics, x, y, width, height, 4, -6020, -4684277);
   }

   private void drawSectionTitle(GuiGraphics graphics, Font font, Component title, int x, int y) {
      graphics.drawString(font, title, x, y, -6020, false);
   }

   private void drawStatusChip(GuiGraphics graphics, Font font, Component label, int rightX, int y, int accent) {
      int chipWidth = font.width(label) + 14;
      int chipX = rightX - chipWidth;
      TORenderUtils.drawClippedGradientRect(graphics, chipX, y, chipWidth, 14, 3, TORenderUtils.applyAlpha(accent, 51), TORenderUtils.applyAlpha(accent, 22));
      TORenderUtils.drawClippedBorder(graphics, chipX, y, chipWidth, 14, 3, accent, TORenderUtils.applyAlpha(accent, 136));
      graphics.drawString(font, label, chipX + 7, y + (14 - 9) / 2 + 1, accent, false);
   }

   private void renderHeaderPanel(GuiGraphics graphics, int x, int y, int width) {
      Font font = Minecraft.getInstance().font;
      int innerX = x + 6;
      int titleY = y + 8;
      int subjectY = titleY + 13;
      Component title = Component.translatable("gui.traveloptics.computer.bmsl_tracker.header.system");
      Component subject = Component.translatable("gui.traveloptics.computer.bmsl_tracker.header.subject", new Object[]{DESIGNATION});
      graphics.drawString(font, title, innerX, titleY, -6020, false);
      graphics.drawString(font, subject, innerX, subjectY, -6715307, false);
      this.drawStatusChip(graphics, font, GLOBAL_STATE, x + width - 6, titleY + (subjectY + 9 - titleY - 14) / 2, -36752);
   }

   private void renderSignalPanel(GuiGraphics graphics, int x, int y, int width, int height, float delta) {
      Font font = Minecraft.getInstance().font;
      int innerX = x + 6;
      int innerY = y + 6;
      int innerW = width - 12;
      Component title = Component.translatable("gui.traveloptics.computer.bmsl_tracker.signal.title");
      Component rhythm = Component.translatable("gui.traveloptics.computer.bmsl_tracker.signal.rhythm", new Object[]{RHYTHM_STATE});
      Component rate = Component.translatable("gui.traveloptics.computer.bmsl_tracker.signal.rate", new Object[]{PULSE});
      graphics.drawString(font, title, innerX, innerY, -6020, false);
      graphics.drawString(font, rhythm, innerX, innerY + 11, -6715307, false);
      graphics.drawString(font, rate, innerX + innerW - font.width(rate), innerY, -36752, false);
      this.renderWaveField(graphics, innerX, innerY + 24, innerW, height - 12 - 24, delta);
   }

   private void renderWaveField(GuiGraphics graphics, int x, int y, int width, int height, float delta) {
      int fieldX = x + 8;
      int fieldY = y + 8;
      int fieldW = width - 16;
      int fieldH = height - 16;
      int baselineY = fieldY + fieldH / 2;
      TORenderUtils.drawClippedGradientRect(graphics, x, y, width, height, 3, -2012214007, 1711867653);
      TORenderUtils.drawClippedBorder(graphics, x, y, width, height, 3, -8428771, -11650544);

      for (int gridX = fieldX; gridX < fieldX + fieldW; gridX += 12) {
         TORenderUtils.drawSolidRect(graphics, gridX, fieldY, 1, fieldH, 573710089);
      }

      for (int gridY = fieldY; gridY < fieldY + fieldH; gridY += 12) {
         TORenderUtils.drawSolidRect(graphics, fieldX, gridY, fieldW, 1, 573710089);
      }

      TORenderUtils.drawSolidRect(graphics, fieldX, baselineY, fieldW, 1, 1145977105);
      this.drawTrace(graphics, fieldX, fieldW, fieldH, baselineY, delta);
   }

   private void drawTrace(GuiGraphics graphics, int fieldX, int fieldW, int fieldH, int baselineY, float delta) {
      float sampleOffset = ((float)this.animationTick + delta) * 1.45F;
      float amplitude = (float)fieldH * 0.34F;
      Matrix4f matrix = graphics.pose().last().pose();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      BufferBuilder buffer = Tesselator.getInstance().begin(Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);

      for (int drawX = fieldX; drawX < fieldX + fieldW; drawX += 2) {
         float signalY = (float)baselineY - this.computeSignal(Math.round((float)(drawX - fieldX) + sampleOffset)) * amplitude;
         buffer.addVertex(matrix, (float)drawX, signalY, 0.0F).setColor(255, 112, 112, 255);
      }

      BufferUploader.drawWithShader(buffer.build());
      RenderSystem.disableBlend();
   }

   private float computeSignal(int sampleIndex) {
      float t = (float)sampleIndex * 0.06F;
      float wander = Mth.sin(t * 0.3F) * 0.1F + Mth.sin(t * 1.7F) * 0.04F;
      return wander + beat((float)(sampleIndex % 70));
   }

   private static float beat(float phase) {
      if (phase < 10.0F) {
         return Mth.sin(phase * 0.31F) * 0.12F;
      } else if (phase < 13.0F) {
         return -0.15F;
      } else if (phase < 16.0F) {
         return 1.0F - (phase - 13.0F) * 0.35F;
      } else if (phase < 20.0F) {
         return -0.25F + (phase - 16.0F) * 0.06F;
      } else {
         return phase < 34.0F ? Mth.sin((phase - 20.0F) * 0.22F) * 0.2F : 0.0F;
      }
   }

   private void renderMetricsPanel(GuiGraphics graphics, int x, int y, int width) {
      Font font = Minecraft.getInstance().font;
      int innerX = x + 6;
      int innerY = y + 6;
      int innerW = width - 12;
      int columnW = (innerW - 8) / 2;
      int rightX = innerX + columnW + 8;
      this.drawSectionTitle(graphics, font, Component.translatable("gui.traveloptics.computer.bmsl_tracker.vitals.title"), innerX, innerY);
      this.drawSectionTitle(graphics, font, Component.translatable("gui.traveloptics.computer.bmsl_tracker.elements.title"), rightX, innerY);
      int rowY = innerY + 15;
      this.drawVitalRow(graphics, font, innerX, rowY, columnW, "pulse", PULSE);
      this.drawVitalRow(graphics, font, innerX, rowY + 19, columnW, "arcane_load", ARCANE_LOAD);
      this.drawVitalRow(graphics, font, innerX, rowY + 38, columnW, "morphology", MORPHOLOGY);
      this.drawVitalRow(graphics, font, innerX, rowY + 57, columnW, "restraint", RESTRAINT);
      this.drawElementBar(graphics, font, rightX, rowY, columnW, "fire", this.fireValue, -2654412, -8770032);
      this.drawElementBar(graphics, font, rightX, rowY + 26, columnW, "aqua", this.aquaValue, -9783591, -14659477);
      this.drawElementBar(graphics, font, rightX, rowY + 52, columnW, "nature", this.natureValue, -8606134, -13216486);
   }

   private void drawVitalRow(GuiGraphics graphics, Font font, int x, int y, int width, String key, Component value) {
      Component label = Component.translatable("gui.traveloptics.computer.bmsl_tracker.vitals." + key);
      Component text = trimToWidth(font, value, width - font.width(label) - 16);
      graphics.drawString(font, "•", x, y, -6020, false);
      graphics.drawString(font, label, x + 8, y, -6715307, false);
      graphics.drawString(font, text, x + width - font.width(text), y, -1, false);
      TORenderUtils.drawSolidRect(graphics, x, y + 13, width, 1, 863195664);
   }

   private void drawElementBar(GuiGraphics graphics, Font font, int x, int y, int width, String key, int value, int fillTop, int fillBottom) {
      Component label = Component.translatable("gui.traveloptics.computer.bmsl_tracker.elements." + key);
      Component percent = Component.literal(value + "%");
      graphics.drawString(font, "•", x, y, -6020, false);
      graphics.drawString(font, label, x + 8, y, -6715307, false);
      graphics.drawString(font, percent, x + width - font.width(percent), y, -1, false);
      int barY = y + 12;
      int fillWidth = Math.round((float)(width - 4) * ((float)value / 100.0F));
      TORenderUtils.drawClippedGradientRect(graphics, x, barY, width, 12, 2, -2010046966, 1712457733);
      TORenderUtils.drawClippedBorder(graphics, x, barY, width, 12, 2, -6391263, -9612783);
      if (fillWidth > 0) {
         TORenderUtils.drawVerticalGradient(graphics, x + 2, barY + 2, fillWidth, 8, fillTop, fillBottom);
      }
   }

   private void renderNotesPanel(GuiGraphics graphics, int x, int y, int width, int height) {
      Font font = Minecraft.getInstance().font;
      int innerX = x + 6;
      int innerY = y + 6;
      int innerW = width - 12 - 3 - 4;
      int innerH = height - 12;
      TORenderUtils.enableScissor(graphics, innerX, innerY, innerX + innerW, innerY + innerH);
      List<BmslTrackerWindow.TrackerLine> lines = this.buildNotes(font, innerW - 8 - 4);
      int headerHeight = 23;
      this.notesMaxScroll = (float)Math.max(0, headerHeight + this.measureLines(font, lines) - innerH);
      int drawY = innerY - (int)this.notesScrollOffset;
      this.drawSectionTitle(graphics, font, Component.translatable("gui.traveloptics.computer.bmsl_tracker.notes.title"), innerX, drawY);
      drawY += headerHeight;

      for (BmslTrackerWindow.TrackerLine line : lines) {
         int lineHeight = lineHeight(font, line.kind());
         if (line.kind() != BmslTrackerWindow.LineKind.SPACER && drawY + 9 >= innerY && drawY <= innerY + innerH) {
            if (line.kind() == BmslTrackerWindow.LineKind.DATE) {
               TORenderUtils.drawSolidRect(graphics, innerX + 1, drawY + 3, 4, 1, -36752);
               graphics.drawString(font, line.text(), innerX + 8, drawY, -6020, false);
            } else {
               graphics.drawString(font, line.text(), innerX + 8, drawY, -3556982, false);
            }
         }

         drawY += lineHeight;
      }

      graphics.disableScissor();
      if (this.notesMaxScroll > 0.0F) {
         this.renderScrollbar(graphics, x + width - 6 - 3, innerY, innerH, this.notesScrollOffset, this.notesMaxScroll);
      }
   }

   private List<BmslTrackerWindow.TrackerLine> buildNotes(Font font, int maxWidth) {
      List<BmslTrackerWindow.TrackerLine> result = new ArrayList<>();

      for (BmslTrackerWindow.TrackerNote note : NOTES) {
         if (!result.isEmpty()) {
            result.add(new BmslTrackerWindow.TrackerLine(FormattedCharSequence.EMPTY, BmslTrackerWindow.LineKind.SPACER));
         }

         this.appendLines(result, font, note.date(), maxWidth, BmslTrackerWindow.LineKind.DATE);
         this.appendLines(result, font, note.body(), maxWidth, BmslTrackerWindow.LineKind.BODY);
      }

      return result;
   }

   private void appendLines(List<BmslTrackerWindow.TrackerLine> result, Font font, Component component, int maxWidth, BmslTrackerWindow.LineKind kind) {
      for (FormattedCharSequence line : font.split(component, maxWidth)) {
         result.add(new BmslTrackerWindow.TrackerLine(line, kind));
      }
   }

   private int measureLines(Font font, List<BmslTrackerWindow.TrackerLine> lines) {
      int total = 0;

      for (BmslTrackerWindow.TrackerLine line : lines) {
         total += lineHeight(font, line.kind());
      }

      return total;
   }

   private static int lineHeight(Font font, BmslTrackerWindow.LineKind kind) {
      return kind == BmslTrackerWindow.LineKind.SPACER ? 5 : 9 + 2;
   }

   private void renderScrollbar(GuiGraphics graphics, int x, int y, int height, float scrollOffset, float maxScroll) {
      TORenderUtils.drawSolidRect(graphics, x, y, 3, height, 1431189777);
      int thumbHeight = Math.max(14, (int)((float)height * ((float)height / ((float)height + maxScroll))));
      int thumbY = y + (int)((float)(height - thumbHeight) * (scrollOffset / maxScroll));
      TORenderUtils.drawVerticalGradient(graphics, x, thumbY, 3, thumbHeight, -6020, -4684277);
   }

   private int drift(int baseValue, float frequency, int range) {
      float time = (float)this.animationTick * 0.008F;
      float wave = Mth.sin(time * frequency) * 0.65F + Mth.sin(time * frequency * 2.4F + 1.6F) * 0.35F;
      return Mth.clamp(Math.round((float)baseValue + wave * (float)range), 0, 100);
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
      if (isPointInside(mouseX, mouseY, this.panelX(), this.notesPanelY(), this.panelWidth(), this.notesPanelHeight())) {
         this.notesScrollOffset = Mth.clamp(this.notesScrollOffset - (float)delta * 14.0F, 0.0F, this.notesMaxScroll);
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

   private int signalPanelY() {
      return this.headerPanelY() + 42 + 8;
   }

   private int signalPanelHeight() {
      int spare = this.y + this.height - 6 - this.signalPanelY() - 16 - 106 - 56;
      return Mth.clamp(spare, 62, 104);
   }

   private int metricPanelY() {
      return this.signalPanelY() + this.signalPanelHeight() + 8;
   }

   private int notesPanelY() {
      return this.metricPanelY() + 106 + 8;
   }

   private int notesPanelHeight() {
      return Math.max(56, this.y + this.height - 6 - this.notesPanelY());
   }

   private static boolean isPointInside(double mouseX, double mouseY, int x, int y, int boxWidth, int boxHeight) {
      return mouseX >= (double)x && mouseX <= (double)(x + boxWidth) && mouseY >= (double)y && mouseY <= (double)(y + boxHeight);
   }

   private static Component trimToWidth(Font font, Component component, int maxWidth) {
      String text = component.getString();
      return (Component)(font.width(text) <= maxWidth ? component : Component.literal(font.plainSubstrByWidth(text, maxWidth - font.width("...")) + "..."));
   }

   private static enum LineKind {
      DATE,
      BODY,
      SPACER;
   }

   private static record TrackerLine(FormattedCharSequence text, BmslTrackerWindow.LineKind kind) {
   }

   private static record TrackerNote(Component date, Component body) {
   }
}
