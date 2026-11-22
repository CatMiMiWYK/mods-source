package com.gametechbc.traveloptics.api.render.screen.computer.windows;

import com.gametechbc.traveloptics.api.render.screen.computer.ComputerWindow;
import com.gametechbc.traveloptics.api.utils.TORenderUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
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
public class LogWindow extends ComputerWindow {
   private static final int DEFAULT_WIDTH = 420;
   private static final int DEFAULT_HEIGHT = 300;
   private static final int MIN_WIDTH = 260;
   private static final int MIN_HEIGHT = 160;
   private static final int PANEL_CLIP = 4;
   private static final int PANEL_INSET = 6;
   private static final int SCROLLBAR_WIDTH = 3;
   private static final int SCROLL_STEP = 14;
   private static final int LINE_GAP = 2;
   private static final int PANEL_BG_TOP = -871100662;
   private static final int PANEL_BG_BOT = -871757818;
   private static final int TRACK_COLOR = 1431189777;
   private static final int INFO_COLOR = -7811926;
   private static final int WARN_COLOR = -43691;
   private static final int DEBUG_COLOR = -8412968;
   private final List<LogWindow.LogEntry> logLines = new ArrayList<>();
   private List<LogWindow.LogLine> wrappedLines;
   private int wrappedWidth;
   private float scrollOffset;
   private float maxScroll;
   private boolean pinnedToBottom = true;

   public LogWindow() {
      super(0, 0, 420, 300, 260, 160);
      this.system(Component.literal("POST check complete"));
      this.system(Component.literal("T.O Magic 'n Extras OS v7.0.0 loaded"));
      this.info(Component.literal("Lab Terminal online"));
      this.info(Component.literal("Target containment link established"));
      this.debug(Component.literal("Initial subject transfer completed"));
      this.debug(Component.literal("Containment chamber locked sedation holding"));
      this.info(Component.literal("Observation started"));
      this.debug(Component.literal("Baseline readings recorded"));
      this.info(Component.literal("Target response within expected range"));
      this.info(Component.literal("All 3 elemental channels active"));
      this.debug(Component.literal("Injection sequence prepared"));
      this.info(Component.literal("First compound delivered"));
      this.info(Component.literal("Target stable"));
      this.debug(Component.literal("Response elevated"));
      this.warn(Component.literal("Subject fever rising!"));
      this.warn(Component.literal("Target unstable!!"));
      this.debug(Component.literal("Live mutation in progress..."));
      this.info(Component.literal("Mutation response confirmed"));
      this.warn(Component.literal("Subject pain levels increasing..."));
      this.warn(Component.literal("System tolerance exceeded"));
      this.debug(Component.literal("Secondary compound engaged"));
      this.warn(Component.literal("Human baseline deviation detected"));
      this.warn(Component.literal("Target unstable!!"));
      this.warn(Component.literal("Containment strain increasing"));
      this.debug(Component.literal("Binding subject..."));
      this.warn(Component.literal("Subject movement restricted"));
      this.warn(Component.literal("Internal warnings escalating!!"));
      this.debug(Component.literal("Transport route opened..."));
      this.debug(Component.literal("Relocation attempt failed"));
      this.warn(Component.literal("Target unstable!!"));
      this.warn(Component.literal("Target breaking through restraints"));
      this.warn(Component.literal("Containment failure"));
      this.warn(Component.literal("Termination failed"));
      this.warn(Component.literal("Emergency seal engaged"));
      this.warn(Component.literal("Project moved below cave network"));
      this.warn(Component.literal("Target control interface still active"));
      this.warn(Component.literal("HUNGERRR!!!!!!!!"));
      this.debug(Component.literal("HUNGERRR!!!!!!!!"));
      this.info(Component.literal("HUNGERRR!!!!!!!!"));
      this.info(Component.literal("HUNGERRR!!!!!!!!"));
      this.debug(Component.literal("HUNGERRR!!!!!!!!"));
      this.debug(Component.literal("HUNGERRR!!!!!!!!").withStyle(ChatFormatting.OBFUSCATED));
      this.system(Component.literal("HUNGERRR!!!!!!!!").withStyle(ChatFormatting.OBFUSCATED));
   }

   @Override
   public Component getTitle() {
      return Component.translatable("gui.traveloptics.computer.log.title");
   }

   @Override
   public ResourceLocation getIcon() {
      return ResourceLocation.withDefaultNamespace("textures/item/bamboo_hanging_sign.png");
   }

   @Override
   public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      Font font = Minecraft.getInstance().font;
      int panelX = this.panelX();
      int panelY = this.panelY();
      int panelWidth = this.panelWidth();
      int panelHeight = this.panelHeight();
      TORenderUtils.drawClippedGradientRect(graphics, panelX, panelY, panelWidth, panelHeight, 4, -871100662, -871757818);
      TORenderUtils.drawClippedBorder(graphics, panelX, panelY, panelWidth, panelHeight, 4, -6020, -4684277);
      int bodyX = this.bodyX();
      int bodyY = this.bodyY();
      int bodyWidth = this.bodyWidth();
      int bodyHeight = this.bodyHeight();
      int lineHeight = 9 + 2;
      List<LogWindow.LogLine> lines = this.wrappedLines(font, bodyWidth);
      this.maxScroll = (float)Math.max(0, lines.size() * lineHeight - bodyHeight);
      if (this.pinnedToBottom) {
         this.scrollOffset = this.maxScroll;
      }

      TORenderUtils.enableScissor(graphics, bodyX, bodyY, bodyX + bodyWidth, bodyY + bodyHeight);

      for (int i = 0; i < lines.size(); i++) {
         int lineY = bodyY + i * lineHeight - (int)this.scrollOffset;
         if (lineY + lineHeight >= bodyY && lineY <= bodyY + bodyHeight) {
            LogWindow.LogLine line = lines.get(i);
            graphics.drawString(font, line.text(), bodyX, lineY, line.color(), false);
         }
      }

      graphics.disableScissor();
      if (this.maxScroll > 0.0F) {
         this.renderScrollbar(graphics, panelX + panelWidth - 6 - 3, bodyY, bodyHeight);
      }
   }

   private List<LogWindow.LogLine> wrappedLines(Font font, int maxWidth) {
      if (this.wrappedLines == null || this.wrappedWidth != maxWidth) {
         this.wrappedLines = this.buildLines(font, maxWidth);
         this.wrappedWidth = maxWidth;
      }

      return this.wrappedLines;
   }

   private List<LogWindow.LogLine> buildLines(Font font, int maxWidth) {
      List<LogWindow.LogLine> lines = new ArrayList<>();

      for (LogWindow.LogEntry entry : this.logLines) {
         Component full = Component.literal(entry.type().label + " ").append(entry.message());

         for (FormattedCharSequence wrapped : font.split(full, maxWidth)) {
            lines.add(new LogWindow.LogLine(wrapped, entry.type().color));
         }
      }

      return lines;
   }

   private void renderScrollbar(GuiGraphics graphics, int x, int y, int height) {
      TORenderUtils.drawSolidRect(graphics, x, y, 3, height, 1431189777);
      int thumbHeight = Math.max(14, (int)((float)height * ((float)height / ((float)height + this.maxScroll))));
      int thumbY = y + (int)((float)(height - thumbHeight) * (this.scrollOffset / this.maxScroll));
      TORenderUtils.drawVerticalGradient(graphics, x, thumbY, 3, thumbHeight, -6020, -4684277);
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
      if (this.isInsideContentArea(mouseX, mouseY)) {
         this.scrollOffset = Mth.clamp(this.scrollOffset - (float)delta * 14.0F, 0.0F, this.maxScroll);
         this.pinnedToBottom = this.scrollOffset >= this.maxScroll;
         return true;
      } else {
         return false;
      }
   }

   private void system(Component message) {
      this.logLines.add(new LogWindow.LogEntry(LogWindow.LogType.SYSTEM, message));
   }

   private void info(Component message) {
      this.logLines.add(new LogWindow.LogEntry(LogWindow.LogType.INFO, message));
   }

   private void warn(Component message) {
      this.logLines.add(new LogWindow.LogEntry(LogWindow.LogType.WARN, message));
   }

   private void debug(Component message) {
      this.logLines.add(new LogWindow.LogEntry(LogWindow.LogType.DEBUG, message));
   }

   private int panelX() {
      return this.x + 6;
   }

   private int panelY() {
      return this.y + this.getTitleBarHeight() + 6;
   }

   private int panelWidth() {
      return this.width - 12;
   }

   private int panelHeight() {
      return this.height - this.getTitleBarHeight() - 12;
   }

   private int bodyX() {
      return this.panelX() + 6;
   }

   private int bodyY() {
      return this.panelY() + 6;
   }

   private int bodyWidth() {
      return this.panelWidth() - 12 - 3 - 3;
   }

   private int bodyHeight() {
      return this.panelHeight() - 12;
   }

   private static record LogEntry(LogWindow.LogType type, Component message) {
   }

   private static record LogLine(FormattedCharSequence text, int color) {
   }

   private static enum LogType {
      SYSTEM("[ SYSTEM ]", -6020),
      INFO("[ INFO ]", -7811926),
      WARN("[ WARN ]", -43691),
      DEBUG("[ DEBUG ]", -8412968);

      private final String label;
      private final int color;

      private LogType(String label, int color) {
         this.label = label;
         this.color = color;
      }
   }
}
