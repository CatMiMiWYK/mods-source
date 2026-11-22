package com.gametechbc.traveloptics.api.render.screen.computer.windows.system_hack;

import com.gametechbc.traveloptics.api.render.screen.computer.ComputerWindow;
import com.gametechbc.traveloptics.api.system_hack.SystemHackClientData;
import com.gametechbc.traveloptics.api.system_hack.SystemHackGame;
import com.gametechbc.traveloptics.api.system_hack.SystemHackLevel;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.network.SystemHackCompletePacket;
import com.gametechbc.traveloptics.network.SystemHackLootRequestPacket;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SystemHackWindow extends ComputerWindow {
   private static final int PREFERRED_WIDTH = 1920;
   private static final int PREFERRED_HEIGHT = 1080;
   private static final int MIN_WIDTH = 420;
   private static final int MIN_HEIGHT = 300;
   private static final float SCROLL_STEP = 26.0F;
   private final long openedAtMillis = System.currentTimeMillis();
   private long lastFrameMillis = System.currentTimeMillis();
   private final SystemHackAnimator animator = new SystemHackAnimator();
   private SystemHackWindow.View view = SystemHackWindow.View.LEVEL_SELECT;
   private SystemHackGame game;
   private boolean submitted;
   private boolean overlayVisible;
   private float[] animatedAnchors = new float[0];
   private float scrollOffset;
   private float rulesScroll;
   private float sequenceScroll;

   public SystemHackWindow() {
      super(0, 0, 1920, 1080, 420, 300);
      this.requestLootPreviews();
   }

   private void requestLootPreviews() {
      if (SystemHackClientData.hasTerminalLink()) {
         TravelopticsMessages.sendToServer(new SystemHackLootRequestPacket(SystemHackClientData.getTerminalEntityId()));
      }
   }

   @Override
   public Component getTitle() {
      return Component.translatable("gui.traveloptics.computer.system_hack.title");
   }

   @Override
   public ResourceLocation getIcon() {
      return ResourceLocation.fromNamespaceAndPath("alexscavesup", "textures/item/remote_detonator_active.png");
   }

   private float animSeconds() {
      return (float)(System.currentTimeMillis() - this.openedAtMillis) / 1000.0F;
   }

   private float consumeFrameDelta() {
      long now = System.currentTimeMillis();
      float delta = (float)(now - this.lastFrameMillis) / 1000.0F;
      this.lastFrameMillis = now;
      return Math.min(delta, 0.1F);
   }

   @Override
   public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      float frameDelta = this.consumeFrameDelta();
      this.animator.update(frameDelta);
      SystemHackLayout layout = this.layout();
      boolean locked = this.animator.isTransitioning();
      int hoverX = locked ? -1 : mouseX;
      int hoverY = locked ? -1 : mouseY;
      if (this.view == SystemHackWindow.View.RULES) {
         this.clampRulesScroll(layout);
         SystemHackRenderer.renderRules(graphics, layout, hoverX, hoverY, this.rulesScroll, this.animSeconds(), this.animator);
      } else if (this.view != SystemHackWindow.View.LEVEL_SELECT && this.game != null) {
         this.game.update();
         this.updateOverlayState();
         this.updateAnchorAnimation(frameDelta);
         this.clampSequenceScroll(layout);
         SystemHackRenderer.renderPuzzle(
            graphics, layout, this.game, this.submitted, hoverX, hoverY, this.animSeconds(), this.animatedAnchors, this.sequenceScroll, this.animator
         );
      } else {
         this.clampScroll(layout);
         SystemHackRenderer.renderLevelSelect(graphics, layout, hoverX, hoverY, this.animSeconds(), this.scrollOffset, this.animator);
      }

      if (locked) {
         SystemHackRenderer.renderTransition(
            graphics,
            this.getContentX(),
            this.getContentY(),
            this.getContentWidth(),
            this.getContentHeight(),
            this.animator.getTransitionProgress(),
            this.animator.getTransitionPhase(),
            this.animator.getFocusX(),
            this.animator.getFocusY()
         );
      }
   }

   private void updateOverlayState() {
      boolean visible = this.game.getState() == SystemHackGame.State.FAILED || this.submitted;
      if (visible != this.overlayVisible) {
         this.overlayVisible = visible;
         if (visible) {
            this.animator.resetOverlayReveal();
         }
      }
   }

   private void updateAnchorAnimation(float frameDelta) {
      float factor = Math.min(1.0F, frameDelta * 14.0F);

      for (int i = 0; i < this.animatedAnchors.length; i++) {
         float target = (float)this.game.getSequenceAnchor(i);
         this.animatedAnchors[i] = this.animatedAnchors[i] + (target - this.animatedAnchors[i]) * factor;
         if (Math.abs(target - this.animatedAnchors[i]) < 0.002F) {
            this.animatedAnchors[i] = target;
         }
      }
   }

   private void clampScroll(SystemHackLayout layout) {
      this.scrollOffset = Mth.clamp(this.scrollOffset, 0.0F, layout.maxTileScroll(SystemHackLevels.count()));
   }

   private void clampRulesScroll(SystemHackLayout layout) {
      this.rulesScroll = Mth.clamp(this.rulesScroll, 0.0F, this.maxRulesScroll(layout));
   }

   private void clampSequenceScroll(SystemHackLayout layout) {
      this.sequenceScroll = Mth.clamp(this.sequenceScroll, 0.0F, layout.maxSequenceScroll(this.game.getSequences().size()));
   }

   private float maxRulesScroll(SystemHackLayout layout) {
      return Math.max(0.0F, (float)(SystemHackRenderer.measureRulesHeight(layout) - layout.rulesAreaHeight()));
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
      if (this.animator.isTransitioning()) {
         return true;
      } else {
         SystemHackLayout layout = this.layout();
         if (this.view == SystemHackWindow.View.RULES) {
            float maxRules = this.maxRulesScroll(layout);
            if (maxRules <= 0.0F) {
               return false;
            } else {
               this.rulesScroll = Mth.clamp(this.rulesScroll - (float)delta * 26.0F, 0.0F, maxRules);
               return true;
            }
         } else if (this.view == SystemHackWindow.View.PUZZLE && this.game != null) {
            float maxSequence = layout.maxSequenceScroll(this.game.getSequences().size());
            if (!(maxSequence <= 0.0F) && layout.isTargetPanelHovered(mouseX, mouseY)) {
               this.sequenceScroll = Mth.clamp(this.sequenceScroll - (float)delta * 26.0F, 0.0F, maxSequence);
               return true;
            } else {
               return false;
            }
         } else if (this.view == SystemHackWindow.View.LEVEL_SELECT && this.game == null) {
            float maxScroll = layout.maxTileScroll(SystemHackLevels.count());
            if (maxScroll <= 0.0F) {
               return false;
            } else {
               this.scrollOffset = Mth.clamp(this.scrollOffset - (float)delta * 26.0F, 0.0F, maxScroll);
               return true;
            }
         } else {
            return false;
         }
      }
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button != 0) {
         return false;
      } else if (this.animator.isTransitioning()) {
         return true;
      } else {
         SystemHackLayout layout = this.layout();
         if (this.view == SystemHackWindow.View.RULES) {
            return this.handleRulesClick(layout, mouseX, mouseY);
         } else {
            return this.view != SystemHackWindow.View.LEVEL_SELECT && this.game != null
               ? this.handlePuzzleClick(layout, mouseX, mouseY)
               : this.handleLevelSelectClick(layout, mouseX, mouseY);
         }
      }
   }

   private boolean handleRulesClick(SystemHackLayout layout, double mouseX, double mouseY) {
      if (layout.isBackButtonHovered(mouseX, mouseY)) {
         this.animator.pressButton(4);
         this.view = SystemHackWindow.View.LEVEL_SELECT;
         this.animator.resetIndexReveal();
         this.playSound(0.9F);
      }

      return true;
   }

   private boolean handleLevelSelectClick(SystemHackLayout layout, double mouseX, double mouseY) {
      if (layout.isInfoButtonHovered(mouseX, mouseY)) {
         this.animator.pressButton(3);
         this.view = SystemHackWindow.View.RULES;
         this.rulesScroll = 0.0F;
         this.animator.resetRulesReveal();
         this.playSound(1.05F);
         return true;
      } else if (!SystemHackClientData.hasTerminalLink()) {
         return false;
      } else {
         List<SystemHackLevel> levels = SystemHackLevels.all();
         int tileIndex = layout.tileAt(mouseX, mouseY, levels.size(), this.scrollOffset);
         if (tileIndex < 0) {
            return false;
         } else {
            SystemHackLevel level = levels.get(tileIndex);
            if (!SystemHackClientData.isUnlocked(level.index())) {
               this.playSound(0.7F);
               return true;
            } else {
               this.beginLevel(level, mouseX, mouseY);
               return true;
            }
         }
      }
   }

   private boolean handlePuzzleClick(SystemHackLayout layout, double mouseX, double mouseY) {
      if (this.game.getState() != SystemHackGame.State.FAILED && !this.submitted) {
         if (layout.isAbortHovered(mouseX, mouseY)) {
            this.animator.pressButton(1);
            this.beginReturnToIndex(mouseX, mouseY);
            this.playSound(0.8F);
            return true;
         } else if (this.game.getState() == SystemHackGame.State.SOLVED) {
            if (layout.isCompleteHovered(mouseX, mouseY)) {
               this.animator.pressButton(2);
               this.submitLevel();
            }

            return true;
         } else {
            int cellIndex = layout.cellAt(mouseX, mouseY);
            if (cellIndex >= 0) {
               this.selectCell(cellIndex);
            }

            return true;
         }
      } else {
         if (layout.isOverlayPrimaryHovered(mouseX, mouseY)) {
            this.animator.pressButton(5);
            if (this.submitted) {
               this.beginReturnToIndex(mouseX, mouseY);
            } else {
               this.beginLevel(this.game.getLevel(), mouseX, mouseY);
            }

            this.playSound(1.0F);
         } else if (layout.isOverlaySecondaryHovered(mouseX, mouseY)) {
            this.animator.pressButton(6);
            if (this.submitted) {
               this.close();
            } else {
               this.beginReturnToIndex(mouseX, mouseY);
            }

            this.playSound(0.9F);
         }

         return true;
      }
   }

   private void selectCell(int cellIndex) {
      int gridSize = this.game.getLevel().gridSize();
      int row = cellIndex / gridSize;
      int column = cellIndex % gridSize;
      SystemHackGame.CellModifier modifier = this.game.getModifier(row, column);
      boolean[] solvedBefore = this.solvedSnapshot();
      if (this.game.select(row, column)) {
         this.animator.pressCell(cellIndex, false);
         this.animator.popSlot(this.game.getBuffer().size() - 1);
         this.flashNewlySolved(solvedBefore);
         this.playShelfSound(modifier);
      } else {
         this.animator.pressCell(cellIndex, true);
         this.playSound(0.6F);
      }
   }

   private boolean[] solvedSnapshot() {
      boolean[] solved = new boolean[this.game.getSequences().size()];

      for (int i = 0; i < solved.length; i++) {
         solved[i] = this.game.isSequenceSolved(i);
      }

      return solved;
   }

   private void flashNewlySolved(boolean[] before) {
      for (int i = 0; i < before.length; i++) {
         if (!before[i] && this.game.isSequenceSolved(i)) {
            this.animator.flashRow(i);
         }
      }
   }

   private void playShelfSound(SystemHackGame.CellModifier modifier) {
      SoundEvent sound = modifier == SystemHackGame.CellModifier.CORRUPTED ? (SoundEvent)SoundEvents.NOTE_BLOCK_BASS.value() : (SoundEvent)SoundEvents.NOTE_BLOCK_XYLOPHONE.value();
      Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
   }

   private void beginLevel(SystemHackLevel level, double originX, double originY) {
      this.animator.beginTransition(this.focusX(originX), this.focusY(originY), () -> this.startLevel(level));
      this.playSound(1.1F);
   }

   private void beginReturnToIndex(double originX, double originY) {
      this.animator.beginTransition(this.focusX(originX), this.focusY(originY), this::returnToIndex);
   }

   private void startLevel(SystemHackLevel level) {
      this.game = new SystemHackGame(level);
      this.submitted = false;
      this.overlayVisible = false;
      this.view = SystemHackWindow.View.PUZZLE;
      this.animatedAnchors = new float[this.game.getSequences().size()];
      this.sequenceScroll = 0.0F;
      this.lastFrameMillis = System.currentTimeMillis();
      this.animator.prepareLevel(level.gridSize() * level.gridSize(), level.bufferSize(), this.game.getSequences().size());
   }

   private void returnToIndex() {
      this.view = SystemHackWindow.View.LEVEL_SELECT;
      this.game = null;
      this.submitted = false;
      this.overlayVisible = false;
      this.animatedAnchors = new float[0];
      this.sequenceScroll = 0.0F;
      this.animator.resetIndexReveal();
   }

   private void submitLevel() {
      if (SystemHackClientData.hasTerminalLink()) {
         TravelopticsMessages.sendToServer(new SystemHackCompletePacket(SystemHackClientData.getTerminalEntityId(), this.game.getLevel().index()));
         this.submitted = true;
         this.playSound(1.4F);
      }
   }

   private float focusX(double screenX) {
      return Mth.clamp((float)(screenX - (double)this.getContentX()) / (float)Math.max(1, this.getContentWidth()), 0.0F, 1.0F);
   }

   private float focusY(double screenY) {
      return Mth.clamp((float)(screenY - (double)this.getContentY()) / (float)Math.max(1, this.getContentHeight()), 0.0F, 1.0F);
   }

   private SystemHackLayout layout() {
      int gridSize = this.game != null ? this.game.getLevel().gridSize() : 5;
      int bufferSize = this.game != null ? this.game.getLevel().bufferSize() : 8;
      return new SystemHackLayout(this.getContentX(), this.getContentY(), this.getContentWidth(), this.getContentHeight(), gridSize, bufferSize);
   }

   private void playSound(float pitch) {
      Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, pitch));
   }

   private static enum View {
      LEVEL_SELECT,
      PUZZLE,
      RULES;
   }
}
