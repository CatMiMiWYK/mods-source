package com.gametechbc.traveloptics.api.render.screen.computer.windows.system_hack;

import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SystemHackAnimator {
   public static final int BUTTON_NONE = 0;
   public static final int BUTTON_ABORT = 1;
   public static final int BUTTON_COMPLETE = 2;
   public static final int BUTTON_INFO = 3;
   public static final int BUTTON_BACK = 4;
   public static final int BUTTON_OVERLAY_PRIMARY = 5;
   public static final int BUTTON_OVERLAY_SECONDARY = 6;
   private static final float COVER_DURATION = 0.3F;
   private static final float REVEAL_DURATION = 0.42F;
   private static final float CELL_PRESS_DURATION = 0.3F;
   private static final float SLOT_POP_DURATION = 0.26F;
   private static final float ROW_FLASH_DURATION = 0.55F;
   private static final float BUTTON_PRESS_DURATION = 0.22F;
   private float[] cellPress = new float[0];
   private boolean[] cellRejected = new boolean[0];
   private float[] slotPop = new float[0];
   private float[] rowFlash = new float[0];
   private float buttonPress;
   private int pressedButton = 0;
   private float indexReveal;
   private float rulesReveal;
   private float overlayReveal;
   private SystemHackAnimator.Transition transition = SystemHackAnimator.Transition.IDLE;
   private float transitionProgress;
   private float focusX = 0.5F;
   private float focusY = 0.5F;
   private Runnable pendingAction;

   public void update(float delta) {
      this.indexReveal += delta;
      this.rulesReveal += delta;
      this.overlayReveal += delta;
      this.buttonPress = decay(this.buttonPress, delta, 0.22F);
      if (this.buttonPress <= 0.0F) {
         this.pressedButton = 0;
      }

      decayAll(this.cellPress, delta, 0.3F);
      decayAll(this.slotPop, delta, 0.26F);
      decayAll(this.rowFlash, delta, 0.55F);
      this.updateTransition(delta);
   }

   private void updateTransition(float delta) {
      if (this.transition == SystemHackAnimator.Transition.COVER) {
         this.transitionProgress = Math.min(1.0F, this.transitionProgress + delta / 0.3F);
         if (this.transitionProgress >= 1.0F) {
            if (this.pendingAction != null) {
               this.pendingAction.run();
               this.pendingAction = null;
            }

            this.transition = SystemHackAnimator.Transition.REVEAL;
         }
      } else if (this.transition == SystemHackAnimator.Transition.REVEAL) {
         this.transitionProgress = Math.max(0.0F, this.transitionProgress - delta / 0.42F);
         if (this.transitionProgress <= 0.0F) {
            this.transition = SystemHackAnimator.Transition.IDLE;
         }
      }
   }

   public void beginTransition(float originX, float originY, Runnable action) {
      this.focusX = Mth.clamp(originX, 0.0F, 1.0F);
      this.focusY = Mth.clamp(originY, 0.0F, 1.0F);
      this.pendingAction = action;
      this.transition = SystemHackAnimator.Transition.COVER;
      this.transitionProgress = 0.0F;
   }

   public void prepareLevel(int cellCount, int bufferSize, int sequenceCount) {
      this.cellPress = new float[Math.max(0, cellCount)];
      this.cellRejected = new boolean[Math.max(0, cellCount)];
      this.slotPop = new float[Math.max(0, bufferSize)];
      this.rowFlash = new float[Math.max(0, sequenceCount)];
      this.overlayReveal = 0.0F;
   }

   public void pressCell(int index, boolean rejected) {
      if (index >= 0 && index < this.cellPress.length) {
         this.cellPress[index] = 1.0F;
         this.cellRejected[index] = rejected;
      }
   }

   public void popSlot(int index) {
      if (index >= 0 && index < this.slotPop.length) {
         this.slotPop[index] = 1.0F;
      }
   }

   public void flashRow(int index) {
      if (index >= 0 && index < this.rowFlash.length) {
         this.rowFlash[index] = 1.0F;
      }
   }

   public void pressButton(int button) {
      this.pressedButton = button;
      this.buttonPress = 1.0F;
   }

   public void resetIndexReveal() {
      this.indexReveal = 0.0F;
   }

   public void resetRulesReveal() {
      this.rulesReveal = 0.0F;
   }

   public void resetOverlayReveal() {
      this.overlayReveal = 0.0F;
   }

   public float getCellPress(int index) {
      return index >= 0 && index < this.cellPress.length ? this.cellPress[index] : 0.0F;
   }

   public boolean isCellRejected(int index) {
      return index >= 0 && index < this.cellRejected.length && this.cellRejected[index];
   }

   public float getSlotPop(int index) {
      return index >= 0 && index < this.slotPop.length ? this.slotPop[index] : 0.0F;
   }

   public float getRowFlash(int index) {
      return index >= 0 && index < this.rowFlash.length ? this.rowFlash[index] : 0.0F;
   }

   public float getButtonPress(int button) {
      return this.pressedButton == button ? this.buttonPress : 0.0F;
   }

   public float getIndexReveal() {
      return this.indexReveal;
   }

   public float getRulesReveal() {
      return this.rulesReveal;
   }

   public float getOverlayReveal() {
      return this.overlayReveal;
   }

   public boolean isTransitioning() {
      return this.transition != SystemHackAnimator.Transition.IDLE;
   }

   public float getTransitionProgress() {
      return this.transitionProgress;
   }

   public float getTransitionPhase() {
      return this.transition == SystemHackAnimator.Transition.REVEAL ? 1.0F : 0.0F;
   }

   public float getFocusX() {
      return this.focusX;
   }

   public float getFocusY() {
      return this.focusY;
   }

   private static float decay(float value, float delta, float duration) {
      return Math.max(0.0F, value - delta / duration);
   }

   private static void decayAll(float[] values, float delta, float duration) {
      for (int i = 0; i < values.length; i++) {
         values[i] = decay(values[i], delta, duration);
      }
   }

   public static enum Transition {
      IDLE,
      COVER,
      REVEAL;
   }
}
