package io.github.createdelight.tetrainsight.mixin.tetra;

import io.github.createdelight.tetrainsight.client.HoloSortPageControls;
import io.github.createdelight.tetrainsight.client.PaginationWindow;
import java.util.ArrayList;
import java.util.List;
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
import se.mickelus.mutil.gui.animation.Applier;
import se.mickelus.mutil.gui.animation.KeyframeAnimation;
import se.mickelus.mutil.gui.animation.Applier.Opacity;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBase;

@Mixin(
   value = {WorkbenchStatsGui.class},
   remap = false
)
public abstract class WorkbenchStatsGuiMixin extends GuiElement {
   @Unique
   private static final int tetraInsight$PAGE_SIZE = 18;
   @Shadow
   @Final
   private GuiElement barGroup;
   @Unique
   private List<GuiStatBase> tetraInsight$allBars = List.of();
   @Unique
   private HoloSortPageControls tetraInsight$pageControls;
   @Unique
   private int tetraInsight$currentPage;
   @Unique
   private KeyframeAnimation tetraInsight$pageAnimation;

   @Shadow
   public abstract void realignBars();

   protected WorkbenchStatsGuiMixin(int x, int y, int width, int height) {
      super(x, y, width, height);
   }

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$addPageControls(int x, int y, CallbackInfo ci) {
      this.tetraInsight$pageControls = new HoloSortPageControls(() -> this.tetraInsight$changePage(-1), () -> this.tetraInsight$changePage(1));
      this.tetraInsight$pageControls.setX(80);
      this.tetraInsight$pageControls.setY(-12);
      this.tetraInsight$pageControls.update(40, 1, 1);
      this.addChild(this.tetraInsight$pageControls);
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
      int nextPage = PaginationWindow.of(this.tetraInsight$allBars.size(), this.tetraInsight$currentPage + delta, 18).currentPage();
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
      PaginationWindow window = PaginationWindow.of(this.tetraInsight$allBars.size(), this.tetraInsight$currentPage, 18);
      this.tetraInsight$currentPage = window.currentPage();
      this.barGroup.clearChildren();

      for (int index = window.startIndex(); index < window.endIndex(); index++) {
         this.barGroup.addChild((GuiElement)(Object)this.tetraInsight$allBars.get(index));
      }

      this.realignBars();
      this.tetraInsight$pageControls.update(40, this.tetraInsight$currentPage + 1, window.totalPages());
      this.tetraInsight$pageControls.setX(80);
      this.tetraInsight$pageControls.setY(-12);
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
}
