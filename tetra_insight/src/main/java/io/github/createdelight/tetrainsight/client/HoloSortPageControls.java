package io.github.createdelight.tetrainsight.client;

import se.mickelus.mutil.gui.GuiClickable;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiStringOutline;

public final class HoloSortPageControls extends GuiElement {
   private final HoloSortPageControls.PageButton previous;
   private final HoloSortPageControls.PageButton next;
   private final GuiStringOutline pageLabel;

   public HoloSortPageControls(Runnable onPrevious, Runnable onNext) {
      super(6, 0, 40, 10);
      this.previous = new HoloSortPageControls.PageButton(0, 0, "<", onPrevious);
      this.next = new HoloSortPageControls.PageButton(32, 0, ">", onNext);
      this.pageLabel = new GuiStringOutline(0, 0, "1 / 1");
      this.addChild(this.previous);
      this.addChild(this.pageLabel);
      this.addChild(this.next);
      this.setVisible(false);
   }

   public void update(int availableWidth, int currentPage, int totalPages) {
      this.setWidth(Math.max(24, availableWidth));
      this.pageLabel.setString(currentPage + " / " + totalPages);
      this.pageLabel.setX((this.getWidth() - this.pageLabel.getWidth()) / 2);
      this.next.setX(this.getWidth() - this.next.getWidth());
      this.previous.setVisible(currentPage > 1);
      this.next.setVisible(currentPage < totalPages);
      this.setVisible(totalPages > 1);
   }

   private static final class PageButton extends GuiClickable {
      private final GuiStringOutline label;

      private PageButton(int x, int y, String text, Runnable onClick) {
         super(x, y, 8, 10, onClick);
         this.label = new GuiStringOutline(1, 0, text);
         this.addChild(this.label);
      }

      protected void onFocus() {
         this.label.setColor(16777164);
         super.onFocus();
      }

      protected void onBlur() {
         this.label.setColor(16777215);
         super.onBlur();
      }
   }
}
