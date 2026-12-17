package io.github.createdelight.tetrainsight.client;

import io.github.createdelight.tetrainsight.TetraInsight;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiStringSmall;
import se.mickelus.mutil.gui.animation.KeyframeAnimation;

public final class HoloGroupFoldController<T> {
   private static final Set<String> LOGGED_IMPLEMENTATIONS = ConcurrentHashMap.newKeySet();
   private final GuiElement owner;
   private final GuiElement entriesContainer;
   private final String implementation;
   private final String category;
   private final List<T> entries;
   private final List<GuiElement> items;
   private final KeyframeAnimation[] itemAnimations;
   private final int compactCount;
   private final int entryCount;
   private final int[] nativeX;
   private final int[] nativeY;
   private final int nativeWidth;
   private final GuiStringSmall categoryLabel;
   private final HoloVariantGroupFoldButtonGui expandButton;
   private final HoloVariantGroupFoldButtonGui collapseButton;
   private Runnable onToggle = () -> {
   };
   private T selected;
   private boolean expanded;

   public HoloGroupFoldController(
      GuiElement owner,
      GuiElement entriesContainer,
      String implementation,
      String category,
      List<T> entries,
      KeyframeAnimation[] itemAnimations,
      int compactCount
   ) {
      this.owner = owner;
      this.entriesContainer = entriesContainer;
      this.implementation = implementation;
      this.category = category;
      this.entries = List.copyOf(entries);
      this.items = List.copyOf(entriesContainer.getChildren());
      this.itemAnimations = itemAnimations != null ? itemAnimations : new KeyframeAnimation[0];
      this.compactCount = Math.max(1, compactCount);
      this.entryCount = Math.min(this.entries.size(), this.items.size());
      this.nativeX = new int[this.items.size()];
      this.nativeY = new int[this.items.size()];

      for (int index = 0; index < this.items.size(); index++) {
         this.nativeX[index] = this.items.get(index).getX();
         this.nativeY[index] = this.items.get(index).getY();
      }

      this.nativeWidth = owner.getWidth();
      this.categoryLabel = (GuiStringSmall)owner.getChildren(GuiStringSmall.class).stream().findFirst().orElse(null);
      if (this.isCollapsible()) {
         int controlSlot = Math.min(compactCount, this.entryCount - 1);
         this.expandButton = HoloVariantGroupFoldButtonGui.expandSlot(this.items.get(controlSlot), this::requestToggle);
         entriesContainer.addChild(this.expandButton);
         this.collapseButton = HoloVariantGroupFoldButtonGui.collapseLink(this::requestToggle);
         owner.addChild(this.collapseButton);
         this.applyLayout();
      } else {
         this.expandButton = null;
         this.collapseButton = null;
      }
   }

   public void configureFold(Runnable onToggle) {
      this.onToggle = onToggle != null ? onToggle : () -> {
      };
      if (this.isCollapsible() && LOGGED_IMPLEMENTATIONS.add(this.implementation)) {
         TetraInsight.LOGGER
            .info(
               "Enabled collapsible holo material groups: implementation={}, compact={}, sampleCategory={}, entries={}, items={}, visible={}",
               new Object[]{this.implementation, this.compactCount, this.category, this.entries.size(), this.items.size(), this.countVisibleItems()}
            );
      }
   }

   public boolean isExpanded() {
      return this.expanded;
   }

   public void setExpanded(boolean expanded) {
      if (this.isCollapsible() && this.expanded != expanded) {
         this.expanded = expanded;
         this.applyLayout();
      }
   }

   public void updateSelection(T selected) {
      this.selected = selected != null && this.entries.contains(selected) ? selected : null;
      if (this.isCollapsible() && !this.expanded) {
         this.applyLayout();
      }
   }

   public void reapplyLayout() {
      this.applyLayout();
   }

   private boolean isCollapsible() {
      return this.entryCount > 8;
   }

   private void requestToggle() {
      this.onToggle.run();
   }

   private void applyLayout() {
      if (this.isCollapsible()) {
         int selectedIndex = this.selected == null ? -1 : this.entries.indexOf(this.selected);
         if (selectedIndex >= this.entryCount) {
            selectedIndex = -1;
         }

         MaterialGroupWindow window = MaterialGroupWindow.of(this.entryCount, selectedIndex, this.expanded, this.compactCount);

         for (int index = 0; index < this.items.size(); index++) {
            GuiElement item = this.items.get(index);
            item.setVisible(false);
            if (index < this.entryCount && !window.visibleIndices().contains(index)) {
               this.restoreHiddenItem(index, item);
            }
         }

         int contentWidth = 0;

         for (int slot = 0; slot < window.visibleIndices().size(); slot++) {
            int entryIndex = window.visibleIndices().get(slot);
            if (entryIndex >= 0 && entryIndex < this.entryCount && slot < this.nativeX.length) {
               GuiElement item = this.items.get(entryIndex);
               if (entryIndex != slot) {
                  this.stopRelocatedAnimation(entryIndex, item);
               }

               item.setX(this.nativeX[slot]);
               item.setY(this.nativeY[slot]);
               item.setVisible(true);
               contentWidth = Math.max(contentWidth, item.getX() + item.getWidth());
            }
         }

         int labelWidth = this.categoryLabel != null ? this.categoryLabel.getWidth() : 28;
         int headerWidth = labelWidth;
         if (this.expanded) {
            this.expandButton.setVisible(false);
            this.collapseButton.placeCollapseLink(labelWidth + 3, 0);
            headerWidth = labelWidth + 3 + this.collapseButton.getWidth();
         } else {
            this.collapseButton.setVisible(false);
            int controlSlot = Math.min(this.compactCount, this.entryCount - 1);
            this.expandButton.placeExpandSlot(this.nativeX[controlSlot], this.nativeY[controlSlot], window.hiddenCount());
            contentWidth = Math.max(contentWidth, this.expandButton.getX() + this.expandButton.getWidth());
         }

         int width = this.expanded ? Math.max(Math.max(this.nativeWidth, contentWidth), headerWidth) : Math.max(contentWidth, headerWidth);
         this.entriesContainer.setWidth(width);
         this.owner.setWidth(width);
      }
   }

   private void stopRelocatedAnimation(int entryIndex, GuiElement item) {
      if (entryIndex < this.itemAnimations.length && this.itemAnimations[entryIndex] != null && this.itemAnimations[entryIndex].isActive()) {
         this.itemAnimations[entryIndex].stop();
      }

      item.setOpacity(1.0F);
   }

   private void restoreHiddenItem(int entryIndex, GuiElement item) {
      this.stopRelocatedAnimation(entryIndex, item);
      item.setX(this.nativeX[entryIndex]);
      item.setY(this.nativeY[entryIndex]);
   }

   private long countVisibleItems() {
      return this.items.stream().filter(GuiElement::isVisible).count();
   }
}
