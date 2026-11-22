package com.gametechbc.traveloptics.api.render.screen.computer.windows.system_hack;

import com.gametechbc.traveloptics.api.system_hack.SystemHackClientData;
import com.gametechbc.traveloptics.api.system_hack.SystemHackGame;
import com.gametechbc.traveloptics.api.system_hack.SystemHackLevel;
import com.gametechbc.traveloptics.api.utils.TORenderUtils;
import com.gametechbc.traveloptics.shaders.NodeLatticeBackdrop;
import com.gametechbc.traveloptics.shaders.SystemTransitionOverlay;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class SystemHackRenderer {
   public static final int ACCENT_CYAN = -10230046;
   public static final int ACCENT_GREEN = -8585304;
   public static final int ACCENT_RED = -36752;
   private static final int PANEL_BG_TOP = -871100662;
   private static final int PANEL_BG_BOT = -871757818;
   private static final int CELL_BG_TOP = -870706164;
   private static final int CELL_BG_BOT = -871560697;
   private static final int CELL_BORDER_IDLE = 1723368971;
   private static final int ACTIVE_LINE_TINT = 587196540;
   private static final int HINT_BG_TOP = -871157729;
   private static final int HINT_BG_BOT = -871753198;
   private static final int ROW_TINT_SOLVED = 712834984;
   private static final int ROW_TINT_HOVER = 576972514;
   private static final int SCRIM = -167509246;
   private static final int ICON_MUTED = -6652870;
   private static final int ICON_DISABLED = -11911388;
   private static final int TRACK_COLOR = 1428429320;
   private static final int SEPARATOR = 1711276032;
   private static final int LOCKED_RED = -4959926;
   private static final int TILE_BODY_TOP = -150205686;
   private static final int TILE_BODY_BOT = -150665979;
   private static final int GLYPH_HEIGHT = 8;
   private static final int ICON_SIZE = 7;
   private static final int ICON_MARGIN = 4;
   private static final int ICON_MIN_CELL = 22;
   private static final int MARKER_WIDTH = 8;
   private static final int SEGMENT_STEP = 10;
   private static final int BAR_LABEL_GAP = 8;
   private static final int TOOLTIP_WIDTH = 198;
   private static final int TOOLTIP_PADDING = 8;
   private static final int TOOLTIP_GAP_SMALL = 5;
   private static final int TOOLTIP_GAP_LARGE = 14;
   private static final int NOTICE_COLOR = -9741768;
   private static final int LOOT_ICON_SIZE = 16;
   private static final int LOOT_ICON_PITCH = 20;
   private static final int LOOT_ROW_PITCH = 19;
   private static final int LOOT_MAX_ROWS = 4;
   private static final int SCROLLBAR_WIDTH = 4;
   private static final int RULE_INDENT = 12;
   private static final int RULE_TITLE_GAP = 4;
   private static final int RULE_LINE_GAP = 2;
   private static final int RULE_BLOCK_GAP = 13;
   private static final String[] RULE_KEYS = new String[]{"code_shelf", "lock", "buffer", "sequence", "corrupted", "proxy"};
   private static final float APPEAR_DURATION = 0.3F;
   private static final float APPEAR_STAGGER = 0.05F;
   private static final int APPEAR_SLIDE = 12;

   private SystemHackRenderer() {
   }

   public static void renderTransition(GuiGraphics graphics, int x, int y, int width, int height, float progress, float phase, float focusX, float focusY) {
      boolean drawn = SystemTransitionOverlay.render(graphics, x, y, width, height, progress, phase, focusX, focusY, -10230046, 1.0F);
      if (!drawn) {
         TORenderUtils.drawSolidRect(graphics, x, y, width, height, TORenderUtils.applyAlpha(-16382715, Mth.clamp(progress, 0.0F, 1.0F) * 0.95F));
      }
   }

   public static void renderLevelSelect(
      GuiGraphics graphics, SystemHackLayout layout, int mouseX, int mouseY, float animSeconds, float scrollOffset, SystemHackAnimator animator
   ) {
      Font font = Minecraft.getInstance().font;
      List<SystemHackLevel> levels = SystemHackLevels.all();
      renderHeader(graphics, layout, font, mouseX, mouseY, animSeconds, animator);
      if (!SystemHackClientData.hasTerminalLink()) {
         Component warning = Component.translatable("gui.traveloptics.computer.system_hack.no_link");
         graphics.drawString(font, warning, layout.x + 8, layout.bodyY + 10, -36752, false);
      } else {
         int columns = layout.tileColumns();
         int hoveredIndex = layout.tileAt((double)mouseX, (double)mouseY, levels.size(), scrollOffset);
         float reveal = animator.getIndexReveal();
         TORenderUtils.enableScissor(
            graphics, layout.tileAreaX(), layout.tileAreaY(), layout.tileAreaX() + layout.tileAreaWidth(), layout.tileAreaY() + layout.tileAreaHeight()
         );

         for (int i = 0; i < levels.size(); i++) {
            renderLevelTile(graphics, layout, levels.get(i), i, columns, levels.size(), scrollOffset, i == hoveredIndex, animSeconds, reveal);
         }

         graphics.disableScissor();
         renderTileScrollbar(graphics, layout, levels.size(), columns, scrollOffset);
         if (hoveredIndex >= 0) {
            renderLevelTooltip(graphics, layout, levels.get(hoveredIndex), mouseX, mouseY);
         }
      }
   }

   private static void renderHeader(
      GuiGraphics graphics, SystemHackLayout layout, Font font, int mouseX, int mouseY, float animSeconds, SystemHackAnimator animator
   ) {
      drawPanel(graphics, layout.x, layout.headerY, layout.width, 44);
      int textX = layout.x + 8;
      int titleY = layout.headerY + 9;
      int completed = SystemHackClientData.getCompletedLevels();
      int total = Math.max(1, SystemHackLevels.count());
      Component counter = Component.translatable("gui.traveloptics.computer.system_hack.breached", new Object[]{completed, SystemHackLevels.count()});
      int counterRight = layout.infoButtonX - 10;
      int barHeight = 5;
      int labelY = barStackY(layout.headerY, barHeight);
      int barY = labelY + 8 + 8;
      int barWidth = Mth.clamp(counterRight - textX - 8 - 12, 80, 150);
      int textWidth = Math.max(24, counterRight - barWidth - 12 - textX - 8);
      float fraction = (float)completed / (float)total;
      drawScaledString(graphics, font, Component.translatable("gui.traveloptics.computer.system_hack.title"), textX, titleY, 1.4F, -6020);
      Component subtitle = Component.translatable("gui.traveloptics.computer.system_hack.subtitle");
      drawMarqueeString(graphics, font, subtitle, textX, layout.headerY + 26, textWidth, -6715307, animSeconds);
      graphics.drawString(font, counter, counterRight - font.width(counter), labelY, -1, false);
      drawSegmentedBar(graphics, counterRight - barWidth, barY, barWidth, barHeight, fraction, -8585304, 1428429320);
      drawInfoButton(graphics, layout, layout.isInfoButtonHovered((double)mouseX, (double)mouseY), animator.getButtonPress(3));
   }

   private static void renderLevelTile(
      GuiGraphics graphics,
      SystemHackLayout layout,
      SystemHackLevel level,
      int index,
      int columns,
      int count,
      float scrollOffset,
      boolean hovered,
      float animSeconds,
      float reveal
   ) {
      float appear = appearFactor(reveal, (float)index * 0.05F, 0.3F);
      if (!(appear <= 0.0F)) {
         Font font = Minecraft.getInstance().font;
         int tileX = layout.tileX(index, columns, count);
         int tileY = layout.tileY(index, columns, scrollOffset) + Math.round((1.0F - appear) * 12.0F);
         int tileWidth = 140;
         int tileHeight = 112;
         boolean unlocked = SystemHackClientData.isUnlocked(level.index());
         boolean completed = SystemHackClientData.isCompleted(level.index());
         boolean lit = hovered && unlocked;
         int accent;
         Component status;
         float activity;
         float corruption;
         float settled;
         if (completed) {
            accent = -8585304;
            status = Component.translatable("gui.traveloptics.computer.system_hack.status.breached");
            activity = 0.3F;
            corruption = 0.0F;
            settled = 1.0F;
         } else if (unlocked) {
            accent = -10230046;
            status = Component.translatable("gui.traveloptics.computer.system_hack.status.available");
            activity = lit ? 1.0F : 0.72F;
            corruption = 0.0F;
            settled = 0.0F;
         } else {
            accent = -4959926;
            status = Component.translatable("gui.traveloptics.computer.system_hack.status.locked");
            activity = 0.06F;
            corruption = 0.85F;
            settled = 0.0F;
         }

         boolean masked = appear < 1.0F;
         int revealHeight = Math.max(1, Math.round((float)tileHeight * appear));
         if (masked) {
            TORenderUtils.enableScissor(graphics, tileX, tileY, tileX + tileWidth, tileY + revealHeight);
         }

         int inset = 10;
         int chipHeight = 14;
         TORenderUtils.drawClippedGradientRect(graphics, tileX, tileY, tileWidth, tileHeight, 4, lit ? -149745135 : -150205686, -150665979);
         NodeLatticeBackdrop.render(
            graphics, tileX, tileY, tileWidth, tileHeight, lit ? 1.0F : 0.75F, accent, activity, corruption, settled, (float)level.index() * 7.0F
         );
         TORenderUtils.drawClippedBorder(
            graphics, tileX, tileY, tileWidth, tileHeight, 4, TORenderUtils.applyAlpha(accent, lit ? 255 : 119), TORenderUtils.applyAlpha(accent, 51)
         );
         if (lit) {
            String indexLabel = String.format("%02d", level.index());
            float watermarkScale = 3.4F;
            int watermarkWidth = (int)((float)font.width(indexLabel) * watermarkScale);
            int watermarkHeight = (int)(8.0F * watermarkScale);
            drawScaledString(
               graphics,
               font,
               Component.literal(indexLabel),
               tileX + tileWidth - inset - watermarkWidth,
               tileY + tileHeight - 26 - watermarkHeight - 2,
               watermarkScale,
               TORenderUtils.applyAlpha(accent, 46)
            );
         }

         Component node = Component.translatable("gui.traveloptics.computer.system_hack.node", new Object[]{String.format("%02d", level.index())});
         graphics.drawString(font, node, tileX + inset, tileY + inset, TORenderUtils.applyAlpha(accent, unlocked ? 221 : 153), false);
         int badgeX = tileX + tileWidth - inset - 7;
         int badgeY = tileY + inset;
         if (completed) {
            drawCheckIcon(graphics, badgeX, badgeY, -8585304);
         } else if (!unlocked) {
            drawLockIcon(graphics, badgeX, badgeY, -4959926);
         } else {
            TORenderUtils.drawSolidRect(graphics, badgeX + 1, badgeY + 1, 5, 5, pulseColor(accent, animSeconds));
         }

         int nameAreaY = tileY + inset + 8 + 6;
         int nameAreaHeight = tileHeight - (nameAreaY - tileY) - 26;
         int nameColor = unlocked ? -1 : -7707296;
         List<FormattedCharSequence> nameLines = font.split(level.title(), tileWidth - inset * 2);
         int lineCount = Math.min(nameLines.size(), 3);
         int blockHeight = lineCount * (9 + 1) - 1;
         int lineY = nameAreaY + (nameAreaHeight - blockHeight) / 2;

         for (int line = 0; line < lineCount; line++) {
            FormattedCharSequence sequence = nameLines.get(line);
            graphics.drawString(font, sequence, tileX + (tileWidth - font.width(sequence)) / 2, lineY + line * (9 + 1), nameColor, false);
         }

         int chipWidth = font.width(status) + 16;
         drawStatusChip(graphics, font, status, tileX + (tileWidth - chipWidth) / 2, tileY + tileHeight - 26 + 4, chipWidth, chipHeight, accent, lit);
         if (masked) {
            graphics.disableScissor();
            TORenderUtils.drawSolidRect(graphics, tileX, tileY + revealHeight - 1, tileWidth, 1, TORenderUtils.applyAlpha(accent, 0.85F));
         }
      }
   }

   private static void drawStatusChip(GuiGraphics graphics, Font font, Component label, int x, int y, int chipWidth, int chipHeight, int accent, boolean lit) {
      TORenderUtils.drawClippedGradientRect(
         graphics, x, y, chipWidth, chipHeight, 2, TORenderUtils.applyAlpha(accent, lit ? 68 : 40), TORenderUtils.applyAlpha(accent, lit ? 34 : 18)
      );
      TORenderUtils.drawClippedBorder(
         graphics, x, y, chipWidth, chipHeight, 2, TORenderUtils.applyAlpha(accent, lit ? 238 : 136), TORenderUtils.applyAlpha(accent, 68)
      );
      graphics.drawString(font, label, x + (chipWidth - font.width(label)) / 2, y + (chipHeight - 8) / 2, accent, false);
   }

   private static void drawScrollbar(GuiGraphics graphics, int barX, int barY, int areaHeight, int contentHeight, float scrollOffset) {
      TORenderUtils.drawSolidRect(graphics, barX, barY, 4, areaHeight, 1428429320);
      int thumbHeight = Math.max(24, (int)((float)areaHeight * (float)areaHeight / (float)contentHeight));
      float percent = scrollOffset / Math.max(1.0F, (float)(contentHeight - areaHeight));
      int thumbY = barY + (int)((float)(areaHeight - thumbHeight) * Mth.clamp(percent, 0.0F, 1.0F));
      TORenderUtils.drawVerticalGradient(graphics, barX, thumbY, 4, thumbHeight, -6020, -4684277);
   }

   private static void renderTileScrollbar(GuiGraphics graphics, SystemHackLayout layout, int count, int columns, float scrollOffset) {
      int contentHeight = layout.tileContentHeight(count, columns);
      int areaHeight = layout.tileAreaHeight();
      if (contentHeight > areaHeight) {
         drawScrollbar(graphics, layout.tileAreaX() + layout.tileAreaWidth() - 4, layout.tileAreaY(), areaHeight, contentHeight, scrollOffset);
      }
   }

   private static void renderLevelTooltip(GuiGraphics graphics, SystemHackLayout layout, SystemHackLevel level, int mouseX, int mouseY) {
      Font font = Minecraft.getInstance().font;
      int innerWidth = 182;
      List<ItemStack> rewards = SystemHackClientData.getLootPreview(level.id());
      int perRow = Math.max(1, innerWidth / 20);
      int shown = Math.min(rewards.size(), perRow * 4);
      int rows = (shown + perRow - 1) / perRow;
      boolean showItems = shown > 0;
      int hidden = rewards.size() - shown;
      Component stats = Component.translatable(
         "gui.traveloptics.computer.system_hack.tooltip.stats", new Object[]{level.gridSize(), level.gridSize(), level.bufferSize(), level.timeSeconds()}
      );
      Component rewardHeader = Component.translatable("gui.traveloptics.computer.system_hack.tooltip.rewards");
      Component emptyNotice = Component.translatable("gui.traveloptics.computer.system_hack.tooltip.empty");
      int height = 16 + 9 * 3 + 10 + 28 + 1;
      height += showItems ? rows * 19 : 9;
      int tooltipX = mouseX + 12;
      int tooltipY = mouseY + 10;
      if (tooltipX + 198 > layout.x + layout.width) {
         tooltipX = mouseX - 12 - 198;
      }

      if (tooltipY + height > layout.y + layout.height) {
         tooltipY = layout.y + layout.height - height;
      }

      tooltipX = Math.max(layout.x, tooltipX);
      tooltipY = Math.max(layout.y, tooltipY);
      TORenderUtils.drawClippedGradientRect(graphics, tooltipX, tooltipY, 198, height, 4, -182840567, -183826426);
      TORenderUtils.drawClippedBorder(graphics, tooltipX, tooltipY, 198, height, 4, -6020, -4684277);
      int textX = tooltipX + 8;
      int cursorY = tooltipY + 8;
      graphics.drawString(font, level.title(), textX, cursorY, -6020, false);
      cursorY += 9 + 5;
      graphics.drawString(font, stats, textX, cursorY, -6715307, false);
      cursorY += 9 + 14;
      TORenderUtils.drawHorizontalGradient(graphics, textX, cursorY, innerWidth, 1, -1996494724, 16771196);
      cursorY += 15;
      graphics.drawString(font, rewardHeader, textX, cursorY, -1, false);
      if (hidden > 0) {
         String more = "+" + hidden;
         graphics.drawString(font, more, tooltipX + 198 - 8 - font.width(more), cursorY, -9741768, false);
      }

      cursorY += 9 + 5;
      if (!showItems) {
         graphics.drawString(font, emptyNotice, textX, cursorY, -6715307, false);
      } else {
         for (int i = 0; i < shown; i++) {
            int itemX = textX + i % perRow * 20;
            int itemY = cursorY + i / perRow * 19;
            TORenderUtils.drawSolidRect(graphics, itemX - 1, itemY - 1, 18, 18, 855638016);
            graphics.renderItem(rewards.get(i), itemX, itemY);
         }
      }
   }

   public static void renderRules(
      GuiGraphics graphics, SystemHackLayout layout, int mouseX, int mouseY, float scrollOffset, float animSeconds, SystemHackAnimator animator
   ) {
      Font font = Minecraft.getInstance().font;
      float reveal = animator.getRulesReveal();
      float headerAppear = appearFactor(reveal, 0.0F, 0.3F);
      int headerSlide = Math.round((1.0F - headerAppear) * 12.0F);
      drawPanel(graphics, layout.x, layout.headerY, layout.width, 44);
      int textX = layout.x + 8 - headerSlide;
      int lineGap = 4;
      int blockHeight = 16 + lineGap;
      int titleY = layout.headerY + (44 - blockHeight) / 2;
      int textWidth = Math.max(24, layout.backButtonX - 12 - textX - 8);
      drawMarqueeString(
         graphics,
         font,
         Component.translatable("gui.traveloptics.computer.system_hack.rules.title"),
         textX,
         titleY,
         textWidth,
         TORenderUtils.applyAlpha(-6020, headerAppear),
         animSeconds
      );
      drawMarqueeString(
         graphics,
         font,
         Component.translatable("gui.traveloptics.computer.system_hack.rules.subtitle"),
         textX,
         titleY + 8 + lineGap,
         textWidth,
         TORenderUtils.applyAlpha(-6715307, headerAppear),
         animSeconds
      );
      drawButton(
         graphics,
         layout.backButtonX,
         layout.backButtonY,
         64,
         20,
         Component.translatable("gui.traveloptics.computer.system_hack.rules.back"),
         layout.isBackButtonHovered((double)mouseX, (double)mouseY),
         true,
         -10230046,
         animator.getButtonPress(4)
      );
      drawPanel(graphics, layout.x, layout.bodyY, layout.width, layout.bodyHeight);
      int areaX = layout.rulesAreaX();
      int areaY = layout.rulesAreaY();
      int areaWidth = layout.rulesAreaWidth();
      int areaHeight = layout.rulesAreaHeight();
      int wrapWidth = rulesWrapWidth(layout);
      TORenderUtils.enableScissor(graphics, areaX, areaY, areaX + areaWidth, areaY + areaHeight);
      int cursorY = areaY - Math.round(scrollOffset);

      for (int i = 0; i < RULE_KEYS.length; i++) {
         String rule = RULE_KEYS[i];
         float appear = appearFactor(reveal, (float)(i + 1) * 0.05F, 0.3F);
         int slide = Math.round((1.0F - appear) * 12.0F);
         int iconColor = ruleIconColor(rule);
         int titleX = areaX + 8 - slide;
         if (appear > 0.01F) {
            graphics.drawString(font, "•", areaX - slide, cursorY, TORenderUtils.applyAlpha(-6020, appear), false);
            if (iconColor != 0) {
               drawRuleIcon(graphics, rule, titleX, cursorY, TORenderUtils.applyAlpha(iconColor, appear));
               titleX += 12;
            }

            graphics.drawString(font, Component.translatable(ruleKey(rule, "name")), titleX, cursorY, TORenderUtils.applyAlpha(-6020, appear), false);
         }

         cursorY += 9 + 4;

         for (FormattedCharSequence line : font.split(Component.translatable(ruleKey(rule, "desc")), wrapWidth)) {
            if (appear > 0.01F) {
               graphics.drawString(font, line, areaX + 12 - slide, cursorY, TORenderUtils.applyAlpha(-6715307, appear), false);
            }

            cursorY += 9 + 2;
         }

         cursorY += 13;
      }

      graphics.disableScissor();
      renderRulesScrollbar(graphics, layout, scrollOffset);
   }

   public static int measureRulesHeight(SystemHackLayout layout) {
      Font font = Minecraft.getInstance().font;
      int wrapWidth = rulesWrapWidth(layout);
      int total = 0;

      for (String rule : RULE_KEYS) {
         total += 9 + 4;
         total += font.split(Component.translatable(ruleKey(rule, "desc")), wrapWidth).size() * (9 + 2);
         total += 13;
      }

      return Math.max(0, total - 13);
   }

   private static int rulesWrapWidth(SystemHackLayout layout) {
      return Math.max(60, layout.rulesAreaWidth() - 12 - 4 - 6);
   }

   private static String ruleKey(String rule, String suffix) {
      return "gui.traveloptics.computer.system_hack.rules." + rule + "." + suffix;
   }

   private static int ruleIconColor(String rule) {
      if (rule.equals("corrupted")) {
         return -36752;
      } else {
         return rule.equals("proxy") ? -8585304 : 0;
      }
   }

   private static void drawRuleIcon(GuiGraphics graphics, String rule, int x, int y, int color) {
      if (rule.equals("corrupted")) {
         drawClockIcon(graphics, x, y, color);
      } else {
         drawProxyIcon(graphics, x, y, color);
      }
   }

   private static void renderRulesScrollbar(GuiGraphics graphics, SystemHackLayout layout, float scrollOffset) {
      int contentHeight = measureRulesHeight(layout);
      int areaHeight = layout.rulesAreaHeight();
      if (contentHeight > areaHeight) {
         drawScrollbar(graphics, layout.rulesAreaX() + layout.rulesAreaWidth() - 4, layout.rulesAreaY(), areaHeight, contentHeight, scrollOffset);
      }
   }

   public static void renderPuzzle(
      GuiGraphics graphics,
      SystemHackLayout layout,
      SystemHackGame game,
      boolean submitted,
      int mouseX,
      int mouseY,
      float animSeconds,
      float[] animatedAnchors,
      float sequenceScroll,
      SystemHackAnimator animator
   ) {
      boolean interactive = game.getState() == SystemHackGame.State.READY || game.getState() == SystemHackGame.State.RUNNING;
      int hoveredSequence = -1;
      if (interactive && !submitted) {
         hoveredSequence = layout.sequenceRowAt((double)mouseX, (double)mouseY, game.getSequences().size(), sequenceScroll);
         if (hoveredSequence >= 0 && game.isSequenceSolved(hoveredSequence)) {
            hoveredSequence = -1;
         }
      }

      renderPuzzleHeader(graphics, layout, game, mouseX, mouseY, animSeconds, animator);
      renderShelfPanel(graphics, layout, game, mouseX, mouseY, animSeconds, hoveredSequence, animator);
      renderTargetPanel(graphics, layout, game, animatedAnchors, hoveredSequence, sequenceScroll, animator);
      renderBufferPanel(graphics, layout, game, submitted, mouseX, mouseY, animSeconds, animator);
      if (game.getState() == SystemHackGame.State.FAILED || submitted) {
         renderOverlay(graphics, layout, game, submitted, mouseX, mouseY, animator);
      }
   }

   private static void renderPuzzleHeader(
      GuiGraphics graphics, SystemHackLayout layout, SystemHackGame game, int mouseX, int mouseY, float animSeconds, SystemHackAnimator animator
   ) {
      Font font = Minecraft.getInstance().font;
      SystemHackLevel level = game.getLevel();
      drawPanel(graphics, layout.x, layout.headerY, layout.width, 44);
      int textX = layout.x + 8;
      int lineGap = 4;
      int blockHeight = 16 + lineGap;
      int titleY = layout.headerY + (44 - blockHeight) / 2;
      int descriptionY = titleY + 8 + lineGap;
      int timerRight = layout.abortX - 16;
      int timerWidth = Mth.clamp(timerRight - textX - 8 - 12, 80, 190);
      int timerX = timerRight - timerWidth;
      int barHeight = 5;
      int labelY = barStackY(layout.headerY, barHeight);
      int barY = labelY + 8 + 8;
      int textWidth = Math.max(24, timerX - 8 - textX - 8);
      drawMarqueeString(graphics, font, level.title(), textX, titleY, textWidth, -6020, animSeconds);
      drawMarqueeString(graphics, font, level.description(), textX, descriptionY, textWidth, -6715307, animSeconds);
      float fraction = game.getTimeFraction();
      int timerColor = fraction > 0.5F ? -8585304 : (fraction > 0.2F ? -6020 : -36752);
      Component timerLabel = Component.translatable("gui.traveloptics.computer.system_hack.timer");
      graphics.drawString(font, timerLabel, timerX, labelY, -6715307, false);
      String timeText = String.format("%.1fs", game.getRemainingSeconds());
      graphics.drawString(font, timeText, timerX + timerWidth - font.width(timeText), labelY, timerColor, false);
      drawSegmentedBar(graphics, timerX, barY, timerWidth, barHeight, fraction, timerColor, 1428429320);
      drawButton(
         graphics,
         layout.abortX,
         layout.abortY,
         layout.abortWidth,
         layout.abortHeight,
         Component.translatable("gui.traveloptics.computer.system_hack.abort"),
         layout.isAbortHovered((double)mouseX, (double)mouseY),
         true,
         -36752,
         animator.getButtonPress(1)
      );
   }

   private static void renderShelfPanel(
      GuiGraphics graphics,
      SystemHackLayout layout,
      SystemHackGame game,
      int mouseX,
      int mouseY,
      float animSeconds,
      int hoveredSequence,
      SystemHackAnimator animator
   ) {
      Font font = Minecraft.getInstance().font;
      int size = game.getLevel().gridSize();
      drawPanel(graphics, layout.matrixX, layout.bodyY, layout.matrixWidth, layout.bodyHeight);
      drawPanelTitle(
         graphics, layout.matrixX, layout.bodyY, layout.matrixWidth, Component.translatable("gui.traveloptics.computer.system_hack.code_shelf"), null, 0
      );
      int span = layout.gridSpan();
      boolean rowAxis = game.getAxis() == SystemHackGame.Axis.ROW;
      boolean interactive = game.getState() == SystemHackGame.State.READY || game.getState() == SystemHackGame.State.RUNNING;
      if (interactive) {
         if (rowAxis) {
            TORenderUtils.drawSolidRect(graphics, layout.gridX - 3, layout.cellY(game.getLockedIndex()) - 2, span + 6, layout.cellSize + 4, 587196540);
         } else {
            TORenderUtils.drawSolidRect(graphics, layout.cellX(game.getLockedIndex()) - 2, layout.gridY - 3, layout.cellSize + 4, span + 6, 587196540);
         }
      }

      for (int row = 0; row < size; row++) {
         for (int column = 0; column < size; column++) {
            renderCell(graphics, layout, game, font, row, column, mouseX, mouseY, animSeconds, interactive, hoveredSequence, animator);
         }
      }

      renderShelfLegend(graphics, layout, font);
   }

   private static void renderCell(
      GuiGraphics graphics,
      SystemHackLayout layout,
      SystemHackGame game,
      Font font,
      int row,
      int column,
      int mouseX,
      int mouseY,
      float animSeconds,
      boolean interactive,
      int hoveredSequence,
      SystemHackAnimator animator
   ) {
      int cellX = layout.cellX(column);
      int cellY = layout.cellY(row);
      int cellSize = layout.cellSize;
      int cellIndex = row * game.getLevel().gridSize() + column;
      String code = game.getCode(row, column);
      SystemHackGame.CellModifier modifier = game.getModifier(row, column);
      boolean used = game.isUsed(row, column);
      boolean selectable = interactive && game.isSelectable(row, column);
      boolean hovered = selectable && SystemHackLayout.inside((double)mouseX, (double)mouseY, cellX, cellY, cellSize, cellSize);
      boolean hinted = !used && hoveredSequence >= 0 && game.sequenceContainsCode(hoveredSequence, code);
      int backgroundTop;
      int backgroundBottom;
      if (hovered) {
         backgroundTop = -871157702;
         backgroundBottom = -871753184;
      } else if (hinted) {
         backgroundTop = -871157729;
         backgroundBottom = -871753198;
      } else {
         backgroundTop = -870706164;
         backgroundBottom = -871560697;
      }

      TORenderUtils.drawClippedGradientRect(graphics, cellX, cellY, cellSize, cellSize, 3, backgroundTop, backgroundBottom);
      int borderColor;
      int textColor;
      if (used) {
         borderColor = 1148408336;
         textColor = -10727890;
      } else if (hovered) {
         borderColor = -10230046;
         textColor = -1;
      } else if (hinted) {
         borderColor = -8585304;
         textColor = -8585304;
      } else if (selectable) {
         borderColor = pulseColor(-6020, animSeconds);
         textColor = -6020;
      } else {
         borderColor = 1723368971;
         textColor = -6715307;
      }

      float press = animator.getCellPress(cellIndex);
      if (press > 0.0F) {
         int flashColor = animator.isCellRejected(cellIndex) ? -36752 : -10230046;
         borderColor = mixColor(borderColor, flashColor, press);
         textColor = mixColor(textColor, -1, press);
      }

      TORenderUtils.drawClippedBorder(graphics, cellX, cellY, cellSize, cellSize, 3, borderColor, borderColor);
      graphics.drawString(font, code, cellX + (cellSize - font.width(code)) / 2, centeredTextY(cellY, cellSize), textColor, false);
      if (press > 0.0F) {
         drawCellRipple(graphics, cellX, cellY, cellSize, press, animator.isCellRejected(cellIndex));
      }

      if (modifier != SystemHackGame.CellModifier.NONE && cellSize >= 22) {
         int iconX = cellX + cellSize - 7 - 4;
         int iconY = cellY + 4;
         int iconColor;
         if (used) {
            iconColor = -11911388;
         } else if (hovered) {
            iconColor = modifier == SystemHackGame.CellModifier.CORRUPTED ? -36752 : -8585304;
         } else {
            iconColor = -6652870;
         }

         if (modifier == SystemHackGame.CellModifier.CORRUPTED) {
            drawClockIcon(graphics, iconX, iconY, iconColor);
         } else {
            drawProxyIcon(graphics, iconX, iconY, iconColor);
         }
      }
   }

   private static void drawCellRipple(GuiGraphics graphics, int cellX, int cellY, int cellSize, float press, boolean rejected) {
      int color = rejected ? -36752 : -10230046;
      int spread = Math.round((1.0F - press) * 4.0F);
      TORenderUtils.drawSolidRect(graphics, cellX + 1, cellY + 1, cellSize - 2, cellSize - 2, TORenderUtils.applyAlpha(color, press * 0.2F));
      TORenderUtils.drawClippedBorder(
         graphics,
         cellX - spread,
         cellY - spread,
         cellSize + spread * 2,
         cellSize + spread * 2,
         3,
         TORenderUtils.applyAlpha(color, press * 0.8F),
         TORenderUtils.applyAlpha(color, press * 0.35F)
      );
   }

   private static void renderShelfLegend(GuiGraphics graphics, SystemHackLayout layout, Font font) {
      Component corrupted = Component.translatable("gui.traveloptics.computer.system_hack.legend.corrupted");
      Component proxy = Component.translatable("gui.traveloptics.computer.system_hack.legend.proxy");
      int iconGap = 5;
      int entryGap = 18;
      int corruptedWidth = 7 + iconGap + font.width(corrupted);
      int proxyWidth = 7 + iconGap + font.width(proxy);
      int totalWidth = corruptedWidth + entryGap + proxyWidth;
      int startX = Math.max(layout.matrixX + 8, layout.matrixX + (layout.matrixWidth - totalWidth) / 2);
      int legendY = layout.legendY();
      drawClockIcon(graphics, startX, legendY, -36752);
      graphics.drawString(font, corrupted, startX + 7 + iconGap, legendY, -6715307, false);
      int proxyX = startX + corruptedWidth + entryGap;
      drawProxyIcon(graphics, proxyX, legendY, -8585304);
      graphics.drawString(font, proxy, proxyX + 7 + iconGap, legendY, -6715307, false);
   }

   private static void renderTargetPanel(
      GuiGraphics graphics,
      SystemHackLayout layout,
      SystemHackGame game,
      float[] animatedAnchors,
      int hoveredSequence,
      float sequenceScroll,
      SystemHackAnimator animator
   ) {
      Font font = Minecraft.getInstance().font;
      List<SystemHackLevel.Sequence> sequences = game.getSequences();
      int bufferSize = game.getLevel().bufferSize();
      drawPanel(graphics, layout.rightX, layout.targetY, layout.rightWidth, layout.targetHeight);
      drawPanelTitle(
         graphics,
         layout.rightX,
         layout.targetY,
         layout.rightWidth,
         Component.translatable("gui.traveloptics.computer.system_hack.upload_sequence"),
         Component.literal(countSolved(game) + " / " + sequences.size()),
         -1
      );
      int areaY = layout.sequenceOriginY;
      int areaHeight = layout.sequenceAreaHeight();
      int contentHeight = layout.sequenceContentHeight(sequences.size());
      boolean scrollable = contentHeight > areaHeight;
      int slotAreaX = layout.sequenceOriginX;
      int slotAreaWidth = layout.sequenceAreaWidth(bufferSize);
      int slotPitch = layout.slotPitch();
      int scrollbarX = layout.rightX + layout.rightWidth - 8 - 4;
      int rowX = layout.rightX + 4;
      int rowRight = layout.rightX + layout.rightWidth - 4;
      int labelRight = layout.rightX + layout.rightWidth - 8;
      if (scrollable) {
         rowRight = scrollbarX - 3;
         labelRight = scrollbarX - 4;
      }

      TORenderUtils.enableScissor(graphics, layout.rightX, areaY, layout.rightX + layout.rightWidth, areaY + areaHeight);

      for (int i = 0; i < sequences.size(); i++) {
         SystemHackLevel.Sequence sequence = sequences.get(i);
         boolean solved = game.isSequenceSolved(i);
         int matched = game.getSequenceProgress(i);
         int rowY = layout.sequenceRowY(i, sequenceScroll);
         boolean hovered = i == hoveredSequence;
         float flash = animator.getRowFlash(i);
         if (rowY + layout.slotSize >= areaY && rowY <= areaY + areaHeight) {
            if (solved) {
               TORenderUtils.drawSolidRect(graphics, rowX, rowY - 2, rowRight - rowX, layout.slotSize + 4, 712834984);
            } else if (hovered) {
               TORenderUtils.drawSolidRect(graphics, rowX, rowY - 2, rowRight - rowX, layout.slotSize + 4, 576972514);
            }

            if (flash > 0.0F) {
               drawRowFlash(graphics, layout, rowX, rowRight - rowX, rowY, flash);
            }

            float anchor = animatedAnchors != null && i < animatedAnchors.length ? animatedAnchors[i] : (float)game.getSequenceAnchor(i);
            anchor = Math.min(anchor, Math.max(0.0F, (float)(bufferSize - sequence.length())));
            anchor = Math.max(0.0F, anchor);
            TORenderUtils.enableScissor(graphics, slotAreaX, rowY, slotAreaX + slotAreaWidth, rowY + layout.slotSize);
            int rowOriginX = layout.sequenceSlotX(anchor);

            for (int slot = 0; slot < sequence.length(); slot++) {
               int boxX = rowOriginX + slot * slotPitch;
               boolean filled = solved || slot < matched;
               int accent = solved ? -8585304 : (filled ? -10230046 : 1723368971);
               int textColor = solved ? -8585304 : (filled ? -1 : -6715307);
               if (flash > 0.0F) {
                  accent = mixColor(accent, -1, flash * 0.8F);
               }

               TORenderUtils.drawClippedGradientRect(graphics, boxX, rowY, layout.slotSize, layout.slotSize, 3, -870706164, -871560697);
               TORenderUtils.drawClippedBorder(graphics, boxX, rowY, layout.slotSize, layout.slotSize, 3, accent, accent);
               String code = sequence.code(slot);
               graphics.drawString(font, code, boxX + (layout.slotSize - font.width(code)) / 2, centeredTextY(rowY, layout.slotSize), textColor, false);
            }

            graphics.disableScissor();
            Component label = game.getLevel().sequenceLabel(i);
            int labelColor = solved ? -8585304 : (hovered ? -10230046 : -6715307);
            graphics.drawString(font, label, labelRight - font.width(label), centeredTextY(rowY, layout.slotSize), labelColor, false);
         }
      }

      graphics.disableScissor();
      if (scrollable) {
         drawScrollbar(graphics, scrollbarX, areaY, areaHeight, contentHeight, sequenceScroll);
      }
   }

   private static void drawRowFlash(GuiGraphics graphics, SystemHackLayout layout, int rowX, int rowWidth, int rowY, float flash) {
      int rowHeight = layout.slotSize + 4;
      int sweepWidth = 30;
      int sweepX = rowX + Math.round((1.0F - flash) * (float)rowWidth);
      TORenderUtils.drawSolidRect(graphics, rowX, rowY - 2, rowWidth, rowHeight, TORenderUtils.applyAlpha(-8585304, flash * 0.3F));
      TORenderUtils.enableScissor(graphics, rowX, rowY - 2, rowX + rowWidth, rowY - 2 + rowHeight);
      TORenderUtils.drawHorizontalGradient(
         graphics,
         sweepX - sweepWidth,
         rowY - 2,
         sweepWidth,
         rowHeight,
         TORenderUtils.applyAlpha(-8585304, 0.0F),
         TORenderUtils.applyAlpha(-8585304, flash * 0.55F)
      );
      graphics.disableScissor();
   }

   private static void renderBufferPanel(
      GuiGraphics graphics,
      SystemHackLayout layout,
      SystemHackGame game,
      boolean submitted,
      int mouseX,
      int mouseY,
      float animSeconds,
      SystemHackAnimator animator
   ) {
      Font font = Minecraft.getInstance().font;
      SystemHackLevel level = game.getLevel();
      List<String> buffer = game.getBuffer();
      drawPanel(graphics, layout.rightX, layout.bufferY, layout.rightWidth, layout.bufferHeight);
      drawPanelTitle(
         graphics,
         layout.rightX,
         layout.bufferY,
         layout.rightWidth,
         Component.translatable("gui.traveloptics.computer.system_hack.buffer"),
         Component.literal(buffer.size() + " / " + level.bufferSize()),
         -1
      );
      int slotY = layout.bufferSlotOriginY;

      for (int slot = 0; slot < level.bufferSize(); slot++) {
         renderBufferSlot(graphics, layout, font, buffer, slot, slotY, animator.getSlotPop(slot));
      }

      int decodedY = slotY + layout.slotSize + 14;
      int decodedRoom = layout.completeY - 6 - decodedY;
      if (decodedRoom >= 24) {
         graphics.drawString(font, Component.translatable("gui.traveloptics.computer.system_hack.decoded"), layout.rightX + 8, decodedY, -6715307, false);
         decodedY += 13;
         decodedRoom -= 13;
      }

      if (decodedRoom >= 8) {
         drawScaledString(
            graphics,
            font,
            Component.literal(game.getDecodedText()),
            layout.rightX + 8,
            decodedY,
            decodedRoom >= 12 ? 1.4F : 1.0F,
            game.allSolved() ? -8585304 : -6020
         );
      }

      boolean ready = game.getState() == SystemHackGame.State.SOLVED && !submitted;
      boolean hovered = ready && layout.isCompleteHovered((double)mouseX, (double)mouseY);
      int accent = ready ? pulseColor(-8585304, animSeconds) : 1718833680;
      drawButton(
         graphics,
         layout.completeX,
         layout.completeY,
         layout.completeWidth,
         layout.completeHeight,
         Component.translatable("gui.traveloptics.computer.system_hack.complete"),
         hovered,
         ready,
         accent,
         animator.getButtonPress(2)
      );
   }

   private static void renderBufferSlot(GuiGraphics graphics, SystemHackLayout layout, Font font, List<String> buffer, int slot, int slotY, float pop) {
      int slotX = layout.bufferSlotX(slot);
      boolean filled = slot < buffer.size();
      int accent = filled ? -10230046 : 1148408336;
      if (pop > 0.0F) {
         float scale = 1.0F + 0.28F * pop;
         float centerX = (float)slotX + (float)layout.slotSize / 2.0F;
         float centerY = (float)slotY + (float)layout.slotSize / 2.0F;
         accent = mixColor(accent, -1, pop);
         graphics.pose().pushPose();
         graphics.pose().translate(centerX, centerY, 0.0F);
         graphics.pose().scale(scale, scale, 1.0F);
         graphics.pose().translate(-centerX, -centerY, 0.0F);
      }

      TORenderUtils.drawClippedGradientRect(graphics, slotX, slotY, layout.slotSize, layout.slotSize, 3, -870706164, -871560697);
      TORenderUtils.drawClippedBorder(graphics, slotX, slotY, layout.slotSize, layout.slotSize, 3, accent, accent);
      if (filled) {
         String code = buffer.get(slot);
         graphics.drawString(font, code, slotX + (layout.slotSize - font.width(code)) / 2, centeredTextY(slotY, layout.slotSize), -1, false);
      } else {
         int dashWidth = layout.slotSize / 2;
         TORenderUtils.drawSolidRect(graphics, slotX + (layout.slotSize - dashWidth) / 2, slotY + layout.slotSize / 2, dashWidth, 1, 1718833680);
      }

      if (pop > 0.0F) {
         graphics.pose().popPose();
      }
   }

   private static void renderOverlay(
      GuiGraphics graphics, SystemHackLayout layout, SystemHackGame game, boolean submitted, int mouseX, int mouseY, SystemHackAnimator animator
   ) {
      Font font = Minecraft.getInstance().font;
      float appear = appearFactor(animator.getOverlayReveal(), 0.0F, 0.3F);
      TORenderUtils.drawSolidRect(graphics, layout.x, layout.bodyY, layout.width, layout.bodyHeight, TORenderUtils.applyAlpha(-167509246, appear * 0.96F));
      int centerX = layout.x + layout.width / 2;
      int centerY = layout.bodyY + layout.bodyHeight / 2;
      int rise = Math.round((1.0F - appear) * 12.0F);
      Component headline;
      Component detail;
      int color;
      if (submitted) {
         headline = Component.translatable("gui.traveloptics.computer.system_hack.overlay.success");
         detail = Component.literal(game.getLevel().word());
         color = -8585304;
      } else {
         headline = Component.translatable("gui.traveloptics.computer.system_hack.overlay.failed");
         detail = Component.translatable("gui.traveloptics.computer.system_hack.overlay.failed_hint");
         color = -36752;
      }

      drawCenteredScaledString(graphics, font, headline, centerX, centerY - 42 + rise, 1.7F + 0.3F * appear, TORenderUtils.applyAlpha(color, appear));
      int ruleWidth = Math.max(2, Math.round(120.0F * appear));
      TORenderUtils.drawHorizontalGradient(graphics, centerX - ruleWidth / 2, centerY - 18, ruleWidth / 2, 1, 16771196, TORenderUtils.applyAlpha(color, 0.67F));
      TORenderUtils.drawHorizontalGradient(graphics, centerX, centerY - 18, ruleWidth / 2, 1, TORenderUtils.applyAlpha(color, 0.67F), 16771196);
      graphics.drawString(font, detail, centerX - font.width(detail) / 2, centerY - 6 + rise, TORenderUtils.applyAlpha(-1, appear), false);
      Component primaryLabel = submitted
         ? Component.translatable("gui.traveloptics.computer.system_hack.overlay.return")
         : Component.translatable("gui.traveloptics.computer.system_hack.overlay.retry");
      drawButton(
         graphics,
         layout.overlayPrimaryX,
         layout.overlayPrimaryY,
         layout.overlayButtonWidth,
         layout.overlayButtonHeight,
         primaryLabel,
         layout.isOverlayPrimaryHovered((double)mouseX, (double)mouseY),
         true,
         submitted ? -8585304 : -10230046,
         animator.getButtonPress(5)
      );
      Component secondaryLabel = submitted
         ? Component.translatable("gui.traveloptics.computer.system_hack.overlay.close")
         : Component.translatable("gui.traveloptics.computer.system_hack.overlay.exit");
      drawButton(
         graphics,
         layout.overlaySecondaryX,
         layout.overlaySecondaryY,
         layout.overlayButtonWidth,
         layout.overlayButtonHeight,
         secondaryLabel,
         layout.isOverlaySecondaryHovered((double)mouseX, (double)mouseY),
         true,
         -6020,
         animator.getButtonPress(6)
      );
   }

   private static void drawClockIcon(GuiGraphics graphics, int x, int y, int color) {
      graphics.drawString(Minecraft.getInstance().font, "⏱", x, y, color, false);
   }

   private static void drawProxyIcon(GuiGraphics graphics, int x, int y, int color) {
      graphics.drawString(Minecraft.getInstance().font, "\ud83d\udcf6", x, y, color, false);
   }

   private static void drawLockIcon(GuiGraphics graphics, int x, int y, int color) {
      graphics.drawString(Minecraft.getInstance().font, "\ud83d\udd12", x, y, color, false);
   }

   private static void drawCheckIcon(GuiGraphics graphics, int x, int y, int color) {
      graphics.drawString(Minecraft.getInstance().font, "✔", x, y, color, false);
   }

   private static void drawInfoButton(GuiGraphics graphics, SystemHackLayout layout, boolean hovered, float press) {
      int x = layout.infoButtonX;
      int y = layout.infoButtonY;
      int size = 20;
      int top = hovered ? -533516763 : -534634987;
      int bottom = hovered ? -534634984 : -535687160;
      int accent = hovered ? -1 : -6020;
      if (press > 0.0F) {
         accent = mixColor(accent, -86, press);
         beginPressPose(graphics, x, y, size, size, press);
      }

      TORenderUtils.drawClippedGradientRect(graphics, x, y, size, size, 3, top, bottom);
      TORenderUtils.drawClippedBorder(graphics, x, y, size, size, 3, accent, accent);
      drawInfoIcon(graphics, x + (size - 4) / 2, y + (size - 8) / 2, accent);
      if (press > 0.0F) {
         graphics.pose().popPose();
      }
   }

   private static void drawInfoIcon(GuiGraphics graphics, int x, int y, int color) {
      TORenderUtils.drawSolidRect(graphics, x + 1, y, 2, 2, color);
      TORenderUtils.drawSolidRect(graphics, x + 1, y + 3, 2, 5, color);
   }

   private static void drawSegmentedBar(GuiGraphics graphics, int x, int y, int width, int height, float fraction, int fillColor, int trackColor) {
      TORenderUtils.drawSolidRect(graphics, x, y, width, height, trackColor);
      int filled = (int)((float)width * Mth.clamp(fraction, 0.0F, 1.0F));
      if (filled > 0) {
         TORenderUtils.drawSolidRect(graphics, x, y, filled, height, fillColor);
      }

      for (int notch = 10; notch < width; notch += 10) {
         TORenderUtils.drawSolidRect(graphics, x + notch, y, 1, height, 1711276032);
      }
   }

   public static void drawPanel(GuiGraphics graphics, int x, int y, int width, int height) {
      TORenderUtils.drawClippedGradientRect(graphics, x, y, width, height, 4, -871100662, -871757818);
      TORenderUtils.drawClippedBorder(graphics, x, y, width, height, 4, -6020, -4684277);
   }

   public static void drawPanelTitle(GuiGraphics graphics, int x, int y, int width, Component title, Component right, int rightColor) {
      Font font = Minecraft.getInstance().font;
      int textY = y + 8;
      graphics.drawString(font, title, x + 8, textY, -6020, false);
      if (right != null) {
         graphics.drawString(font, right, x + width - 8 - font.width(right), textY, rightColor, false);
      }

      TORenderUtils.drawHorizontalGradient(graphics, x + 8, textY + 8 + 4, width - 16, 1, -1426069380, 16771196);
   }

   public static void drawButton(
      GuiGraphics graphics, int x, int y, int width, int height, Component label, boolean hovered, boolean enabled, int accent, float press
   ) {
      Font font = Minecraft.getInstance().font;
      int top = enabled ? (hovered ? -533516763 : -534634987) : -1609297911;
      int bottom = enabled ? (hovered ? -534634984 : -535687160) : -1609889787;
      int border = enabled ? accent : 1433621008;
      int textColor = enabled ? (hovered ? -1 : accent) : -9741778;
      if (press > 0.0F) {
         border = mixColor(border, -86, press);
         textColor = mixColor(textColor, -1, press);
         beginPressPose(graphics, x, y, width, height, press);
      }

      TORenderUtils.drawClippedGradientRect(graphics, x, y, width, height, 3, top, bottom);
      TORenderUtils.drawClippedBorder(graphics, x, y, width, height, 3, border, border);
      if (press > 0.0F) {
         TORenderUtils.drawHorizontalGradient(
            graphics, x + 1, y + 1, width - 2, height - 2, TORenderUtils.applyAlpha(border, press * 0.3F), TORenderUtils.applyAlpha(border, 0.0F)
         );
      }

      graphics.drawString(font, label, x + (width - font.width(label)) / 2, centeredTextY(y, height), textColor, false);
      if (press > 0.0F) {
         graphics.pose().popPose();
      }
   }

   private static void beginPressPose(GuiGraphics graphics, int x, int y, int width, int height, float press) {
      float scale = 1.0F - 0.05F * press;
      float centerX = (float)x + (float)width / 2.0F;
      float centerY = (float)y + (float)height / 2.0F;
      graphics.pose().pushPose();
      graphics.pose().translate(centerX, centerY, 0.0F);
      graphics.pose().scale(scale, scale, 1.0F);
      graphics.pose().translate(-centerX, -centerY, 0.0F);
   }

   private static int centeredTextY(int boxY, int boxHeight) {
      return boxY + (boxHeight - 8) / 2;
   }

   private static int barStackY(int headerY, int barHeight) {
      return headerY + (44 - (16 + barHeight)) / 2;
   }

   private static void drawScaledString(GuiGraphics graphics, Font font, Component text, int x, int y, float scale, int color) {
      graphics.pose().pushPose();
      graphics.pose().translate((float)x, (float)y, 0.0F);
      graphics.pose().scale(scale, scale, 1.0F);
      graphics.drawString(font, text, 0, 0, color, false);
      graphics.pose().popPose();
   }

   private static void drawCenteredScaledString(GuiGraphics graphics, Font font, Component text, int centerX, int y, float scale, int color) {
      int scaledWidth = (int)((float)font.width(text) * scale);
      drawScaledString(graphics, font, text, centerX - scaledWidth / 2, y, scale, color);
   }

   private static void drawMarqueeString(GuiGraphics graphics, Font font, Component text, int x, int y, int maxWidth, int color, float animSeconds) {
      int textWidth = font.width(text);
      if (textWidth <= maxWidth) {
         graphics.drawString(font, text, x, y, color, false);
      } else {
         int span = textWidth + 30;
         int offset = Math.round(animSeconds * 22.0F) % span;
         TORenderUtils.enableScissor(graphics, x, y, x + maxWidth, y + 9);
         graphics.drawString(font, text, x - offset, y, color, false);
         graphics.drawString(font, text, x - offset + span, y, color, false);
         graphics.disableScissor();
      }
   }

   private static float appearFactor(float elapsed, float delay, float duration) {
      return easeOutCubic(Mth.clamp((elapsed - delay) / duration, 0.0F, 1.0F));
   }

   private static float easeOutCubic(float t) {
      float inverted = 1.0F - t;
      return 1.0F - inverted * inverted * inverted;
   }

   private static int mixColor(int from, int to, float factor) {
      float t = Mth.clamp(factor, 0.0F, 1.0F);
      int alpha = (int)((float)(from >>> 24) + (float)((to >>> 24) - (from >>> 24)) * t);
      int red = (int)((float)(from >> 16 & 0xFF) + (float)((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * t);
      int green = (int)((float)(from >> 8 & 0xFF) + (float)((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * t);
      int blue = (int)((float)(from & 0xFF) + (float)((to & 0xFF) - (from & 0xFF)) * t);
      return alpha << 24 | red << 16 | green << 8 | blue;
   }

   private static int countSolved(SystemHackGame game) {
      int solved = 0;

      for (int i = 0; i < game.getSequences().size(); i++) {
         if (game.isSequenceSolved(i)) {
            solved++;
         }
      }

      return solved;
   }

   private static int pulseColor(int color, float animSeconds) {
      float wave = 0.7F + 0.3F * Mth.sin(animSeconds * 3.0F);
      int red = (int)((float)(color >> 16 & 0xFF) * wave);
      int green = (int)((float)(color >> 8 & 0xFF) * wave);
      int blue = (int)((float)(color & 0xFF) * wave);
      return color & 0xFF000000 | red << 16 | green << 8 | blue;
   }
}
