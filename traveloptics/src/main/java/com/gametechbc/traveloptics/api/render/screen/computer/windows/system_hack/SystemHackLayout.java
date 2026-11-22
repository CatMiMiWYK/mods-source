package com.gametechbc.traveloptics.api.render.screen.computer.windows.system_hack;

import net.minecraft.util.Mth;

public class SystemHackLayout {
   public static final int PAD = 8;
   public static final int GAP = 8;
   public static final int PANEL_CLIP = 4;
   public static final int PANEL_INSET = 8;
   public static final int PANEL_TITLE_HEIGHT = 20;
   public static final int HEADER_HEIGHT = 44;
   public static final int LEGEND_HEIGHT = 18;
   public static final int TILE_WIDTH = 140;
   public static final int TILE_HEIGHT = 112;
   public static final int TILE_GAP = 10;
   public static final int TILE_TOP_BAND = 22;
   public static final int TILE_BOTTOM_BAND = 26;
   public static final int SEQUENCE_ROW_GAP = 6;
   public static final int SEQUENCE_LABEL_RESERVE = 74;
   public static final int INFO_BUTTON_SIZE = 20;
   public static final int BACK_BUTTON_WIDTH = 64;
   public final int x;
   public final int y;
   public final int width;
   public final int height;
   public final int headerY;
   public final int bodyY;
   public final int bodyHeight;
   public final int matrixX;
   public final int matrixWidth;
   public final int rightX;
   public final int rightWidth;
   public final int targetY;
   public final int targetHeight;
   public final int bufferY;
   public final int bufferHeight;
   public final int sequenceOriginX;
   public final int sequenceOriginY;
   public final int bufferSlotOriginX;
   public final int bufferSlotOriginY;
   public final int gridSize;
   public final int cellSize;
   public final int cellGap;
   public final int slotSize;
   public final int slotGap;
   public final int gridX;
   public final int gridY;
   public final int abortX;
   public final int abortY;
   public final int abortWidth;
   public final int abortHeight;
   public final int infoButtonX;
   public final int infoButtonY;
   public final int backButtonX;
   public final int backButtonY;
   public final int completeX;
   public final int completeY;
   public final int completeWidth;
   public final int completeHeight;
   public final int overlayPrimaryX;
   public final int overlayPrimaryY;
   public final int overlaySecondaryX;
   public final int overlaySecondaryY;
   public final int overlayButtonWidth;
   public final int overlayButtonHeight;

   public SystemHackLayout(int contentX, int contentY, int contentWidth, int contentHeight, int gridSize, int bufferSize) {
      this.x = contentX + 8;
      this.y = contentY + 8;
      this.width = contentWidth - 16;
      this.height = contentHeight - 16;
      this.gridSize = Math.max(1, gridSize);
      this.headerY = this.y;
      this.bodyY = this.headerY + 44 + 8;
      this.bodyHeight = Math.max(80, this.y + this.height - this.bodyY);
      this.matrixX = this.x;
      this.matrixWidth = (int)((float)(this.width - 8) * 0.45F);
      this.rightX = this.matrixX + this.matrixWidth + 8;
      this.rightWidth = this.x + this.width - this.rightX;
      int slots = Math.max(1, bufferSize);
      this.slotGap = 4;
      this.slotSize = Mth.clamp((this.rightWidth - 16 - (slots - 1) * this.slotGap) / slots, 12, 24);
      this.completeWidth = 122;
      this.completeHeight = 22;
      int bufferMin = 36 + this.slotSize + this.completeHeight + 44;
      int targetMin = 36 + this.slotSize;
      this.targetY = this.bodyY;
      this.targetHeight = Math.max(targetMin, Math.min((int)((float)this.bodyHeight * 0.45F), this.bodyHeight - 8 - bufferMin));
      this.bufferY = this.targetY + this.targetHeight + 8;
      this.bufferHeight = this.bodyY + this.bodyHeight - this.bufferY;
      this.sequenceOriginX = this.rightX + 8;
      this.sequenceOriginY = this.targetY + 8 + 20;
      this.bufferSlotOriginX = this.rightX + 8;
      this.bufferSlotOriginY = this.bufferY + 8 + 20;
      int gridAreaX = this.matrixX + 8;
      int gridAreaY = this.bodyY + 8 + 20;
      int gridAreaWidth = this.matrixWidth - 16;
      int gridAreaHeight = this.bodyHeight - 16 - 20 - 18;
      this.cellGap = 4;
      int byWidth = (gridAreaWidth - this.cellGap * (this.gridSize - 1)) / this.gridSize;
      int byHeight = (gridAreaHeight - this.cellGap * (this.gridSize - 1)) / this.gridSize;
      this.cellSize = Mth.clamp(Math.min(byWidth, byHeight), 16, 72);
      int gridSpan = this.cellSize * this.gridSize + this.cellGap * (this.gridSize - 1);
      this.gridX = gridAreaX + (gridAreaWidth - gridSpan) / 2;
      this.gridY = gridAreaY + (gridAreaHeight - gridSpan) / 2;
      this.abortWidth = 72;
      this.abortHeight = 20;
      this.abortX = this.x + this.width - 8 - this.abortWidth;
      this.abortY = this.headerY + (44 - this.abortHeight) / 2;
      this.infoButtonX = this.x + this.width - 8 - 20;
      this.infoButtonY = this.headerY + 12;
      this.backButtonX = this.x + this.width - 8 - 64;
      this.backButtonY = this.headerY + 12;
      this.completeX = this.rightX + this.rightWidth - 8 - this.completeWidth;
      this.completeY = this.bufferY + this.bufferHeight - 8 - this.completeHeight;
      this.overlayButtonWidth = 110;
      this.overlayButtonHeight = 22;
      int overlayCenterX = this.x + this.width / 2;
      int overlayCenterY = this.bodyY + this.bodyHeight / 2;
      this.overlayPrimaryX = overlayCenterX - this.overlayButtonWidth - 5;
      this.overlaySecondaryX = overlayCenterX + 5;
      this.overlayPrimaryY = overlayCenterY + 24;
      this.overlaySecondaryY = this.overlayPrimaryY;
   }

   public int cellX(int column) {
      return this.gridX + column * (this.cellSize + this.cellGap);
   }

   public int cellY(int row) {
      return this.gridY + row * (this.cellSize + this.cellGap);
   }

   public int gridSpan() {
      return this.cellSize * this.gridSize + this.cellGap * (this.gridSize - 1);
   }

   public int legendY() {
      return this.bodyY + this.bodyHeight - 8 - 9;
   }

   public int cellAt(double mouseX, double mouseY) {
      for (int row = 0; row < this.gridSize; row++) {
         for (int column = 0; column < this.gridSize; column++) {
            if (inside(mouseX, mouseY, this.cellX(column), this.cellY(row), this.cellSize, this.cellSize)) {
               return row * this.gridSize + column;
            }
         }
      }

      return -1;
   }

   public int slotPitch() {
      return this.slotSize + this.slotGap;
   }

   public int sequenceRowY(int rowIndex, float scrollOffset) {
      return this.sequenceOriginY + rowIndex * (this.slotSize + 6) - Math.round(scrollOffset);
   }

   public int sequenceSlotX(float anchor) {
      return this.sequenceOriginX + Math.round(anchor * (float)this.slotPitch());
   }

   public int sequenceAreaWidth(int bufferSize) {
      int desired = bufferSize * this.slotPitch();
      int available = this.rightWidth - 16 - 74;
      return Math.max(this.slotPitch(), Math.min(desired, available));
   }

   public int sequenceAreaHeight() {
      return Math.max(this.slotSize, this.targetY + this.targetHeight - 8 - this.sequenceOriginY);
   }

   public int sequenceContentHeight(int rowCount) {
      return rowCount <= 0 ? 0 : rowCount * (this.slotSize + 6) - 6;
   }

   public float maxSequenceScroll(int rowCount) {
      return Math.max(0.0F, (float)(this.sequenceContentHeight(rowCount) - this.sequenceAreaHeight()));
   }

   public int sequenceRowAt(double mouseX, double mouseY, int rowCount, float scrollOffset) {
      if (!(mouseY < (double)this.sequenceOriginY) && !(mouseY > (double)(this.sequenceOriginY + this.sequenceAreaHeight()))) {
         int rowX = this.rightX + 8;
         int rowWidth = this.rightWidth - 16;

         for (int i = 0; i < rowCount; i++) {
            if (inside(mouseX, mouseY, rowX, this.sequenceRowY(i, scrollOffset), rowWidth, this.slotSize)) {
               return i;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public int bufferSlotX(int slotIndex) {
      return this.bufferSlotOriginX + slotIndex * this.slotPitch();
   }

   public int tileAreaX() {
      return this.x;
   }

   public int tileAreaY() {
      return this.bodyY;
   }

   public int tileAreaWidth() {
      return this.width;
   }

   public int tileAreaHeight() {
      return this.bodyHeight;
   }

   public int tileColumns() {
      int usable = this.tileAreaWidth() + 10;
      return Math.max(1, usable / 150);
   }

   public int tileGridOriginX(int count) {
      int columns = this.tileColumns();
      int used = Math.min(count, columns);
      int blockWidth = used * 140 + Math.max(0, used - 1) * 10;
      return this.tileAreaX() + Math.max(0, (this.tileAreaWidth() - blockWidth) / 2);
   }

   public int tileX(int index, int columns, int count) {
      return this.tileGridOriginX(count) + index % columns * 150;
   }

   public int tileY(int index, int columns, float scrollOffset) {
      return this.tileAreaY() + index / columns * 122 - Math.round(scrollOffset);
   }

   public int tileContentHeight(int count, int columns) {
      if (count <= 0) {
         return 0;
      } else {
         int rows = (count + columns - 1) / columns;
         return rows * 112 + (rows - 1) * 10;
      }
   }

   public float maxTileScroll(int count) {
      return Math.max(0.0F, (float)(this.tileContentHeight(count, this.tileColumns()) - this.tileAreaHeight()));
   }

   public int tileAt(double mouseX, double mouseY, int count, float scrollOffset) {
      if (!(mouseY < (double)this.tileAreaY()) && !(mouseY > (double)(this.tileAreaY() + this.tileAreaHeight()))) {
         int columns = this.tileColumns();

         for (int i = 0; i < count; i++) {
            if (inside(mouseX, mouseY, this.tileX(i, columns, count), this.tileY(i, columns, scrollOffset), 140, 112)) {
               return i;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public int rulesAreaX() {
      return this.x + 8;
   }

   public int rulesAreaY() {
      return this.bodyY + 8;
   }

   public int rulesAreaWidth() {
      return this.width - 16;
   }

   public int rulesAreaHeight() {
      return this.bodyHeight - 16;
   }

   public boolean isAbortHovered(double mouseX, double mouseY) {
      return inside(mouseX, mouseY, this.abortX, this.abortY, this.abortWidth, this.abortHeight);
   }

   public boolean isCompleteHovered(double mouseX, double mouseY) {
      return inside(mouseX, mouseY, this.completeX, this.completeY, this.completeWidth, this.completeHeight);
   }

   public boolean isTargetPanelHovered(double mouseX, double mouseY) {
      return inside(mouseX, mouseY, this.rightX, this.targetY, this.rightWidth, this.targetHeight);
   }

   public boolean isInfoButtonHovered(double mouseX, double mouseY) {
      return inside(mouseX, mouseY, this.infoButtonX, this.infoButtonY, 20, 20);
   }

   public boolean isBackButtonHovered(double mouseX, double mouseY) {
      return inside(mouseX, mouseY, this.backButtonX, this.backButtonY, 64, 20);
   }

   public boolean isOverlayPrimaryHovered(double mouseX, double mouseY) {
      return inside(mouseX, mouseY, this.overlayPrimaryX, this.overlayPrimaryY, this.overlayButtonWidth, this.overlayButtonHeight);
   }

   public boolean isOverlaySecondaryHovered(double mouseX, double mouseY) {
      return inside(mouseX, mouseY, this.overlaySecondaryX, this.overlaySecondaryY, this.overlayButtonWidth, this.overlayButtonHeight);
   }

   public static boolean inside(double mouseX, double mouseY, int boxX, int boxY, int boxWidth, int boxHeight) {
      return !(mouseX < (double)boxX) && !(mouseX > (double)(boxX + boxWidth)) ? mouseY >= (double)boxY && mouseY <= (double)(boxY + boxHeight) : false;
   }
}
