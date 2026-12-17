package io.github.createdelight.tetrainsight.client;

import io.github.createdelight.tetrainsight.mixin.tetra.HoloImprovementVariantGuiAccessor;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import se.mickelus.mutil.gui.SimpleColor;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloImprovementVariantGui;
import se.mickelus.tetra.module.schematic.OutcomePreview;

public class HoloImprovementChainLevelGui extends HoloImprovementVariantGui {
   private static final int HOVER_COLOR = 16777164;
   private static final int SELECTED_BACKDROP_COLOR = 9408463;
   private final int tint;
   private final boolean available;
   private final List<Component> tooltip;
   private boolean groupActive;
   private boolean selected;

   public HoloImprovementChainLevelGui(
      int x,
      int y,
      String level,
      OutcomePreview preview,
      boolean nextInSeries,
      Consumer<OutcomePreview> onHover,
      Consumer<OutcomePreview> onBlur,
      Consumer<OutcomePreview> onSelect,
      int tint,
      boolean available,
      List<Component> tooltip
   ) {
      super(x, y, level, 0, preview, nextInSeries, onHover, onBlur, onSelect);
      this.setX(x);
      this.setWidth(19);
      this.tint = tint;
      this.available = available;
      this.tooltip = List.copyOf(tooltip);
      this.tetraInsight$applyTint(false);
   }

   public void tetraInsight$setSelectionState(boolean groupActive, boolean selected) {
      this.groupActive = groupActive;
      this.selected = selected;
      this.tetraInsight$applyTint(this.hasFocus());
   }

   protected void onFocus() {
      super.onFocus();
      this.tetraInsight$applyTint(true);
   }

   protected void onBlur() {
      super.onBlur();
      this.tetraInsight$applyTint(false);
   }

   public boolean onMouseClick(int mouseX, int mouseY, int button) {
      return super.onMouseClick(mouseX, mouseY, button);
   }

   public List<Component> getTooltipLines() {
      return this.hasFocus() ? this.tooltip : null;
   }

   private void tetraInsight$applyTint(boolean focused) {
      int backdropColor;
      int labelColor;
      if (focused) {
         backdropColor = 16777164;
         labelColor = 16777164;
      } else if (this.selected) {
         backdropColor = 9408463;
         labelColor = 16777164;
      } else {
         backdropColor = this.tint;
         labelColor = this.tint;
      }

      if ((!this.available || this.groupActive && !this.selected) && !focused) {
         backdropColor = SimpleColor.withBrightness(backdropColor, 0.55);
         labelColor = SimpleColor.withBrightness(labelColor, 0.55);
      }

      HoloImprovementVariantGuiAccessor access = (HoloImprovementVariantGuiAccessor)this;
      access.tetraInsight$getBackdrop().setColor(backdropColor);
      access.tetraInsight$getLabel().setColor(labelColor);
   }
}
