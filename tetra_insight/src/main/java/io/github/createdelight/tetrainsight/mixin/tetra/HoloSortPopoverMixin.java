package io.github.createdelight.tetrainsight.mixin.tetra;

import io.github.createdelight.tetrainsight.TetraInsight;
import io.github.createdelight.tetrainsight.client.ClearSorterOption;
import io.github.createdelight.tetrainsight.client.HoloSortPageControls;
import io.github.createdelight.tetrainsight.client.HoloSortPaginationAccess;
import io.github.createdelight.tetrainsight.client.PaginationWindow;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import net.minecraft.client.resources.language.I18n;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiString;
import se.mickelus.mutil.gui.GuiStringOutline;
import se.mickelus.mutil.gui.impl.GuiVerticalLayoutGroup;
import se.mickelus.tetra.gui.ZOffsetGui;
import se.mickelus.tetra.gui.stats.sorting.IStatSorter;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloFilterButton;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloSortPopover;

@Mixin(
   value = {HoloSortPopover.class},
   remap = false
)
public abstract class HoloSortPopoverMixin extends ZOffsetGui implements HoloSortPaginationAccess {
   @Unique
   private static final int tetraInsight$PAGE_SIZE = 9;
   @Unique
   private static final int tetraInsight$ITEM_HEIGHT = 10;
   @Unique
   private static final int tetraInsight$ITEM_SPACING = 3;
   @Shadow
   @Final
   private GuiVerticalLayoutGroup items;
   @Shadow
   @Final
   private GuiElement backdrop;
   @Shadow
   @Final
   private Consumer<IStatSorter> onSelect;
   @Unique
   private int tetraInsight$currentPage;
   @Unique
   private int tetraInsight$totalPages = 1;
   @Unique
   private int tetraInsight$baseWidth;
   @Unique
   private IStatSorter[] tetraInsight$sorters = new IStatSorter[0];
   @Unique
   private HoloSortPageControls tetraInsight$pageControls;
   @Unique
   private HoloFilterButton tetraInsight$searchField;
   @Unique
   private GuiString tetraInsight$searchHint;
   @Unique
   private GuiStringOutline tetraInsight$noResults;
   @Unique
   private String tetraInsight$query = "";
   @Unique
   private int tetraInsight$lastLoggedSorterCount = -1;

   protected HoloSortPopoverMixin(int x, int y, double z) {
      super(x, y, z);
   }

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$addPageControls(int x, int y, Consumer<IStatSorter> onSelect, CallbackInfo ci) {
      this.tetraInsight$pageControls = new HoloSortPageControls(() -> this.tetraInsight$changePage(-1), () -> this.tetraInsight$changePage(1));
      this.tetraInsight$searchField = new HoloFilterButton(6, 6, this.tetraInsight$setQueryInternal());
      this.tetraInsight$searchHint = new GuiString(17, 6, I18n.get("tetra_insight.holo.sort.search_hint", new Object[0]));
      this.tetraInsight$searchHint.setColor(8355711);
      this.tetraInsight$noResults = new GuiStringOutline(6, 19, I18n.get("tetra_insight.holo.sort.no_results", new Object[0]));
      this.tetraInsight$noResults.setVisible(false);
      this.items.setY(19);
      this.addChild(this.tetraInsight$searchField);
      this.addChild(this.tetraInsight$searchHint);
      this.addChild(this.tetraInsight$noResults);
      this.addChild(this.tetraInsight$pageControls);
      this.tetraInsight$updateSearchHint();
   }

   @Inject(
      method = {"update"},
      at = {@At("HEAD")},
      remap = false
   )
   private void tetraInsight$rememberSorters(IStatSorter[] sorters, CallbackInfo ci) {
      this.tetraInsight$currentPage = 0;
      IStatSorter[] copiedSorters = new IStatSorter[sorters.length];
      System.arraycopy(sorters, 0, copiedSorters, 0, sorters.length);
      this.tetraInsight$sorters = copiedSorters;
      this.tetraInsight$query = "";
      if (this.tetraInsight$searchField != null) {
         this.tetraInsight$searchField.reset();
      }
   }

   @Inject(
      method = {"update"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$paginate(IStatSorter[] sorters, CallbackInfo ci) {
      this.tetraInsight$baseWidth = this.getWidth();
      this.tetraInsight$applyPage();
      if (sorters.length > 9 && sorters.length != this.tetraInsight$lastLoggedSorterCount) {
         TetraInsight.LOGGER.info("Paginated Tetra sorter popover: {} sorters across {} pages", sorters.length, this.tetraInsight$totalPages);
         this.tetraInsight$lastLoggedSorterCount = sorters.length;
      }
   }

   @Inject(
      method = {"onSelect"},
      at = {@At("HEAD")},
      remap = false
   )
   private void tetraInsight$clearSearchAfterMouseSelection(IStatSorter sorter, CallbackInfo ci) {
      this.tetraInsight$resetSearchAfterSelection();
   }

   @Inject(
      method = {"onKeyPress"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void tetraInsight$changePageByKey(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
      if (!this.tetraInsight$isSearchInputFocused() && this.tetraInsight$query.isEmpty() || keyCode != 259 && keyCode != 261) {
         if (!this.tetraInsight$isSearchInputFocused()) {
            if (keyCode == 262 || keyCode == 267 || keyCode == 334 || keyCode == 61) {
               cir.setReturnValue(this.tetraInsight$changePage(1));
            } else if (keyCode == 263 || keyCode == 266 || keyCode == 333 || keyCode == 45) {
               cir.setReturnValue(this.tetraInsight$changePage(-1));
            }
         }
      } else {
         cir.setReturnValue(this.tetraInsight$searchField.onKeyPress(259, scanCode, modifiers));
      }
   }

   public boolean onMouseScroll(double mouseX, double mouseY, double amount) {
      return this.tetraInsight$totalPages > 1 && this.hasFocus() && amount != 0.0
         ? this.tetraInsight$changePage(amount < 0.0 ? 1 : -1)
         : super.onMouseScroll(mouseX, mouseY, amount);
   }

   public boolean onMouseClick(int mouseX, int mouseY, int button) {
      boolean handled = super.onMouseClick(mouseX, mouseY, button);
      this.tetraInsight$updateSearchHint();
      return handled;
   }

   public boolean onKeyRelease(int keyCode, int scanCode, int modifiers) {
      if (this.tetraInsight$isSearchInputFocused()) {
         return super.onKeyRelease(keyCode, scanCode, modifiers);
      } else {
         int localIndex = tetraInsight$numericIndex(keyCode);
         if (localIndex >= 0) {
            List<Integer> filteredIndices = this.tetraInsight$filteredIndices();
            int filteredIndex = this.tetraInsight$currentPage * 9 + localIndex;
            if (filteredIndex < filteredIndices.size()) {
               IStatSorter sorter = this.tetraInsight$sorters[filteredIndices.get(filteredIndex)];
               this.tetraInsight$resetSearchAfterSelection();
               this.onSelect.accept(sorter);
               this.setVisible(false);
               return true;
            }
         }

         return super.onKeyRelease(keyCode, scanCode, modifiers);
      }
   }

   @Unique
   private boolean tetraInsight$changePage(int delta) {
      int nextPage = PaginationWindow.of(this.tetraInsight$filteredIndices().size(), this.tetraInsight$currentPage + delta, 9).currentPage();
      if (nextPage == this.tetraInsight$currentPage) {
         return false;
      } else {
         this.tetraInsight$currentPage = nextPage;
         this.tetraInsight$applyPage();
         return true;
      }
   }

   @Unique
   private void tetraInsight$applyPage() {
      this.tetraInsight$updateSearchHint();
      List<GuiElement> children = this.items.getChildren();
      List<Integer> filteredIndices = this.tetraInsight$filteredIndices();
      PaginationWindow window = PaginationWindow.of(filteredIndices.size(), this.tetraInsight$currentPage, 9);
      this.tetraInsight$totalPages = window.totalPages();
      this.tetraInsight$currentPage = window.currentPage();
      children.forEach(child -> child.setVisible(false));
      int row = 0;

      for (int filteredIndex = window.startIndex(); filteredIndex < window.endIndex(); filteredIndex++) {
         int childIndex = filteredIndices.get(filteredIndex);
         if (childIndex < children.size()) {
            GuiElement child = children.get(childIndex);
            child.setVisible(true);
            child.setY(row * 13);
            row++;
         }
      }

      int itemsHeight = row == 0 ? 0 : row * 13 - 3;
      this.items.setHeight(itemsHeight);
      this.tetraInsight$noResults.setVisible(filteredIndices.isEmpty());
      int contentHeight = filteredIndices.isEmpty() ? 10 : itemsHeight;
      int popoverWidth = Math.max(
         this.tetraInsight$baseWidth, Math.max(this.tetraInsight$searchField.getWidth() + 12, this.tetraInsight$noResults.getWidth() + 12)
      );
      this.setWidth(popoverWidth);
      children.forEach(child -> child.setWidth(popoverWidth - 12));
      boolean hasMultiplePages = this.tetraInsight$totalPages > 1;
      this.tetraInsight$pageControls.update(this.getWidth() - 12, this.tetraInsight$currentPage + 1, this.tetraInsight$totalPages);
      this.tetraInsight$pageControls.setY(19 + contentHeight + 2);
      int popoverHeight = 19 + contentHeight + 6 + (hasMultiplePages ? 12 : 0);
      this.setHeight(popoverHeight);
      this.backdrop.setHeight(popoverHeight);
      this.backdrop.setWidth(this.getWidth());
   }

   @Unique
   private boolean tetraInsight$isSearchInputFocused() {
      if (this.tetraInsight$searchField instanceof HoloFilterButtonAccessor accessor && accessor.tetraInsight$isInputFocused()) {
         return true;
      }

      return false;
   }

   @Unique
   private static int tetraInsight$numericIndex(int keyCode) {
      if (keyCode >= 49 && keyCode <= 57) {
         return keyCode - 49;
      } else {
         return keyCode >= 321 && keyCode <= 329 ? keyCode - 321 : -1;
      }
   }

   @Override
   public int tetraInsight$currentPage() {
      return this.tetraInsight$currentPage;
   }

   @Override
   public int tetraInsight$totalPages() {
      return this.tetraInsight$totalPages;
   }

   @Override
   public int tetraInsight$visibleItemCount() {
      return (int)this.items.getChildren().stream().filter(GuiElement::isVisible).count();
   }

   @Override
   public int tetraInsight$filteredItemCount() {
      return this.tetraInsight$filteredIndices().size();
   }

   @Override
   public void tetraInsight$setPage(int page) {
      this.tetraInsight$currentPage = page;
      this.tetraInsight$applyPage();
   }

   @Override
   public void tetraInsight$setQuery(String query) {
      this.tetraInsight$query = query == null ? "" : query;
      this.tetraInsight$currentPage = 0;
      this.tetraInsight$applyPage();
   }

   @Unique
   private Consumer<String> tetraInsight$setQueryInternal() {
      return query -> {
         this.tetraInsight$setQuery(query);
         this.tetraInsight$updateSearchHint();
      };
   }

   @Unique
   private void tetraInsight$updateSearchHint() {
      if (this.tetraInsight$searchField != null && this.tetraInsight$searchHint != null) {
         boolean visible = this.tetraInsight$query.isEmpty() && !this.tetraInsight$isSearchInputFocused();
         this.tetraInsight$searchHint.setVisible(visible);
         if (visible) {
            this.tetraInsight$searchField.setWidth(11 + this.tetraInsight$searchHint.getWidth());
         } else if (this.tetraInsight$query.isEmpty()) {
            this.tetraInsight$searchField.setWidth(11);
         }
      }
   }

   @Unique
   private List<Integer> tetraInsight$filteredIndices() {
      String normalizedQuery = this.tetraInsight$query.trim().toLowerCase(Locale.ROOT);
      return normalizedQuery.isEmpty()
         ? IntStream.range(0, this.tetraInsight$sorters.length).boxed().toList()
         : IntStream.range(0, this.tetraInsight$sorters.length)
            .filter(
               index -> this.tetraInsight$sorters[index] == ClearSorterOption.INSTANCE
                     || this.tetraInsight$sorters[index].getName().toLowerCase(Locale.ROOT).contains(normalizedQuery)
            )
            .boxed()
            .toList();
   }

   @Unique
   private void tetraInsight$resetSearchAfterSelection() {
      this.tetraInsight$query = "";
      this.tetraInsight$currentPage = 0;
      this.tetraInsight$searchField.reset();
      this.tetraInsight$applyPage();
   }
}
