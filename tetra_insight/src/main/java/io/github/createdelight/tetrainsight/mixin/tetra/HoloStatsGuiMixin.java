package io.github.createdelight.tetrainsight.mixin.tetra;

import io.github.createdelight.tetrainsight.client.HoloSortPageControls;
import io.github.createdelight.tetrainsight.client.HoloStatsComparisonAccess;
import io.github.createdelight.tetrainsight.client.HoloStatsLayoutAccess;
import io.github.createdelight.tetrainsight.client.ImprovementComparisonMode;
import io.github.createdelight.tetrainsight.client.PaginationWindow;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiStringOutline;
import se.mickelus.mutil.gui.animation.Applier;
import se.mickelus.mutil.gui.animation.KeyframeAnimation;
import se.mickelus.mutil.gui.animation.Applier.Opacity;
import se.mickelus.tetra.gui.stats.bar.GuiStatBase;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

@Mixin(
   value = {HoloStatsGui.class},
   remap = false
)
public abstract class HoloStatsGuiMixin extends GuiElement implements HoloStatsComparisonAccess, HoloStatsLayoutAccess {
   @Unique
   private static final int tetraInsight$PAGER_Y = 36;
   @Unique
   private int tetraInsight$columns = 5;
   @Unique
   private int tetraInsight$columnSpacing = 68;
   @Shadow
   @Final
   private GuiElement barGroup;
   @Unique
   private List<GuiStatBase> tetraInsight$allBars = List.of();
   @Unique
   private HoloSortPageControls tetraInsight$pageControls;
   @Unique
   private GuiStringOutline tetraInsight$comparisonLabel;
   @Unique
   private int tetraInsight$currentPage;
   @Unique
   private KeyframeAnimation tetraInsight$pageAnimation;

   protected HoloStatsGuiMixin(int x, int y, int width, int height) {
      super(x, y, width, height);
   }

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$addPageControls(int x, int y, CallbackInfo ci) {
      this.tetraInsight$pageControls = new HoloSortPageControls(() -> this.tetraInsight$changePage(-1), () -> this.tetraInsight$changePage(1));
      this.tetraInsight$pageControls.setX(this.tetraInsight$pagerX());
      this.tetraInsight$pageControls.setY(36);
      this.tetraInsight$pageControls.update(48, 1, 1);
      this.addChild(this.tetraInsight$pageControls);
      this.tetraInsight$comparisonLabel = new GuiStringOutline(0, -10, "");
      this.tetraInsight$comparisonLabel.setColor(8355711);
      this.tetraInsight$comparisonLabel.setVisible(false);
      this.addChild(this.tetraInsight$comparisonLabel);
   }

   @Inject(
      method = {"update"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$paginateBars(ItemStack currentStack, ItemStack previewStack, String slot, String improvement, Player player, CallbackInfo ci) {
      List<GuiStatBase> visibleBars = new ArrayList<>();

      for (GuiElement child : this.barGroup.getChildren()) {
         if (child instanceof GuiStatBase bar) {
            visibleBars.add(bar);
         }
      }

      this.tetraInsight$allBars = List.copyOf(visibleBars);
      this.tetraInsight$applyPage(false);
   }

   public boolean onMouseScroll(double mouseX, double mouseY, double amount) {
      return this.tetraInsight$pageControls.isVisible() && this.hasFocus() && amount != 0.0
         ? this.tetraInsight$changePage(amount < 0.0 ? 1 : -1)
         : super.onMouseScroll(mouseX, mouseY, amount);
   }

   @Unique
   private boolean tetraInsight$changePage(int delta) {
      int nextPage = PaginationWindow.of(this.tetraInsight$allBars.size(), this.tetraInsight$currentPage + delta, this.tetraInsight$pageSize()).currentPage();
      if (nextPage == this.tetraInsight$currentPage) {
         return false;
      } else {
         this.tetraInsight$currentPage = nextPage;
         this.tetraInsight$applyPage(true);
         return true;
      }
   }

   @Unique
   private void tetraInsight$applyPage(boolean animate) {
      PaginationWindow window = PaginationWindow.of(this.tetraInsight$allBars.size(), this.tetraInsight$currentPage, this.tetraInsight$pageSize());
      this.tetraInsight$currentPage = window.currentPage();
      this.barGroup.clearChildren();

      for (int index = window.startIndex(); index < window.endIndex(); index++) {
         GuiStatBase bar = this.tetraInsight$allBars.get(index);
         int localIndex = index - window.startIndex();
         bar.setX(localIndex % this.tetraInsight$columns * this.tetraInsight$columnSpacing);
         bar.setY(localIndex / this.tetraInsight$columns * 17);
         this.barGroup.addChild(bar);
      }

      this.tetraInsight$pageControls.update(48, this.tetraInsight$currentPage + 1, window.totalPages());
      this.tetraInsight$pageControls.setX(this.tetraInsight$pagerX());
      this.tetraInsight$pageControls.setY(36);
      if (animate) {
         if (this.tetraInsight$pageAnimation != null) {
            this.tetraInsight$pageAnimation.stop();
         }

         this.tetraInsight$pageAnimation = new KeyframeAnimation(55, this.barGroup).applyTo(new Applier[]{new Opacity(0.65F, 1.0F)});
         this.tetraInsight$pageAnimation.start();
      } else {
         this.barGroup.setOpacity(1.0F);
      }
   }

   @Unique
   @Override
   public void tetraInsight$setGridLayout(int columns, int columnSpacing) {
      this.tetraInsight$columns = Math.max(1, columns);
      this.tetraInsight$columnSpacing = Math.max(1, columnSpacing);
      this.tetraInsight$currentPage = 0;
      this.tetraInsight$applyPage(false);
   }

   @Unique
   private int tetraInsight$pageSize() {
      return this.tetraInsight$columns * 3 - 1;
   }

   @Unique
   private int tetraInsight$pagerX() {
      return (this.tetraInsight$columns - 1) * this.tetraInsight$columnSpacing;
   }

   @Unique
   @Override
   public void tetraInsight$setComparisonMode(ImprovementComparisonMode mode) {
      String translation = switch (mode) {
         case BASE_TO_SELECTED -> "tetra_insight.holo.improvement.compare.base_selected";
         case BASE_TO_PREVIEW -> "tetra_insight.holo.improvement.compare.base_preview";
         case SELECTED_TO_PREVIEW -> "tetra_insight.holo.improvement.compare.selected_preview";
         case NONE -> "";
      };
      this.tetraInsight$comparisonLabel.setString(translation.isEmpty() ? "" : I18n.get(translation, new Object[0]));
      this.tetraInsight$comparisonLabel.setX(0);
      this.tetraInsight$comparisonLabel.setVisible(!translation.isEmpty());
   }
}
