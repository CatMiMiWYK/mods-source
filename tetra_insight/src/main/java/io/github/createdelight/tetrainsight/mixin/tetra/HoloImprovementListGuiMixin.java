package io.github.createdelight.tetrainsight.mixin.tetra;

import io.github.createdelight.tetrainsight.TetraInsight;
import io.github.createdelight.tetrainsight.client.HoloDisplaySchematicAccess;
import io.github.createdelight.tetrainsight.client.HoloImprovementBackButtonGui;
import io.github.createdelight.tetrainsight.client.HoloImprovementGuiExtension;
import io.github.createdelight.tetrainsight.client.HoloImprovementOverviewEntryGui;
import io.github.createdelight.tetrainsight.client.HoloSortPageControls;
import io.github.createdelight.tetrainsight.client.ImprovementChainEntry;
import io.github.createdelight.tetrainsight.client.ImprovementDisplayEntry;
import io.github.createdelight.tetrainsight.client.PaginationWindow;
import io.github.createdelight.tetrainsight.integration.tetra.MaterialGlyphTintResolver;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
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
import se.mickelus.mutil.gui.animation.Applier.TranslateX;
import se.mickelus.mutil.gui.impl.GuiHorizontalLayoutGroup;
import se.mickelus.mutil.gui.impl.GuiHorizontalScrollable;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloImprovementGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloImprovementListGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloToggleVisibilityButtonGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.OutcomeStack;
import se.mickelus.tetra.module.schematic.ConfigSchematic;
import se.mickelus.tetra.module.schematic.OutcomePreview;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;
import se.mickelus.tetra.module.schematic.requirement.AndRequirement;
import se.mickelus.tetra.module.schematic.requirement.CraftingRequirement;
import se.mickelus.tetra.module.schematic.requirement.HasImprovementRequirement;
import se.mickelus.tetra.module.schematic.requirement.NotRequirement;
import se.mickelus.tetra.module.schematic.requirement.OrRequirement;

@Mixin(
   value = {HoloImprovementListGui.class},
   remap = false
)
public abstract class HoloImprovementListGuiMixin {
   @Unique
   private static final int tetraInsight$PAGE_SIZE = 9;
   @Unique
   private static final int tetraInsight$TOOLBAR_GAP = 6;
   @Unique
   private static final int tetraInsight$DETAIL_HEADER_HEIGHT = 14;
   @Unique
   private HoloToggleVisibilityButtonGui tetraInsight$visibilityToggle;
   @Unique
   private HoloSortPageControls tetraInsight$pageControls;
   @Unique
   private HoloImprovementBackButtonGui tetraInsight$backButton;
   @Unique
   private boolean tetraInsight$showApplicable = true;
   @Unique
   private ItemStack tetraInsight$itemStack = ItemStack.EMPTY;
   @Unique
   private String tetraInsight$slot = "";
   @Unique
   private UpgradeSchematic[] tetraInsight$allSchematics = new UpgradeSchematic[0];
   @Unique
   private List<OutcomeStack> tetraInsight$selectedOutcomes = List.of();
   @Unique
   private int tetraInsight$currentPage;
   @Unique
   private boolean tetraInsight$renderDirty;
   @Unique
   private List<ImprovementDisplayEntry> tetraInsight$displayEntries = List.of();
   @Unique
   private boolean tetraInsight$displayEntriesDirty = true;
   @Unique
   private final List<HoloImprovementOverviewEntryGui> tetraInsight$overviewEntries = new ArrayList<>();
   @Unique
   private ImprovementDisplayEntry tetraInsight$detailEntry;
   @Unique
   private KeyframeAnimation tetraInsight$transitionAnimation;
   @Unique
   private boolean tetraInsight$transitioning;
   @Shadow
   @Final
   private List<HoloImprovementGui> improvements;
   @Shadow
   @Final
   private GuiHorizontalScrollable container;
   @Shadow
   @Final
   private GuiHorizontalLayoutGroup[] groups;
   @Shadow
   @Final
   private Consumer<OutcomePreview> onVariantHover;
   @Shadow
   @Final
   private Consumer<OutcomePreview> onVariantBlur;
   @Shadow
   @Final
   private Consumer<OutcomeStack> onVariantSelect;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$addVisibilityToggle(
      int x,
      int y,
      int width,
      int height,
      Consumer<OutcomePreview> onVariantHover,
      Consumer<OutcomePreview> onVariantBlur,
      Consumer<OutcomeStack> onVariantSelect,
      CallbackInfo ci
   ) {
      this.tetraInsight$visibilityToggle = new HoloToggleVisibilityButtonGui(0, -16, this::tetraInsight$toggleVisibility);
      this.tetraInsight$visibilityToggle.update(true);
      this.tetraInsight$visibilityToggle.setVisible(false);
      ((GuiElement)(Object)this).addChild(this.tetraInsight$visibilityToggle);
      this.tetraInsight$pageControls = new HoloSortPageControls(() -> this.tetraInsight$changePage(-1), () -> this.tetraInsight$changePage(1));
      this.tetraInsight$pageControls.setY(-16);
      this.tetraInsight$updatePageControls(1, 1);
      ((GuiElement)(Object)this).addChild(this.tetraInsight$pageControls);
      this.tetraInsight$backButton = new HoloImprovementBackButtonGui(this::tetraInsight$closeDetail);
      ((GuiElement)(Object)this).addChild(this.tetraInsight$backButton);
   }

   @Inject(
      method = {"updateSchematics"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void tetraInsight$groupImprovementChains(ItemStack itemStack, String slot, UpgradeSchematic[] schematics, CallbackInfo ci) {
      this.tetraInsight$itemStack = itemStack.copy();
      this.tetraInsight$slot = slot;
      this.tetraInsight$allSchematics = Arrays.copyOf(schematics, schematics.length);
      this.tetraInsight$detailEntry = null;
      this.tetraInsight$visibilityToggle.setVisible(Arrays.stream(schematics).anyMatch(UpgradeSchematic::isHoning));
      this.tetraInsight$currentPage = 0;
      this.tetraInsight$renderDirty = true;
      this.tetraInsight$displayEntriesDirty = true;
      this.tetraInsight$clearRows();
      this.tetraInsight$updatePageControls(1, 1);
      if (((GuiElement)(Object)this).isVisible()) {
         this.tetraInsight$renderSchematics();
      }

      ci.cancel();
   }

   @Inject(
      method = {"show"},
      at = {@At("HEAD")},
      remap = false
   )
   private void tetraInsight$renderBeforeShow(CallbackInfo ci) {
      if (this.tetraInsight$renderDirty) {
         this.tetraInsight$renderSchematics();
      }
   }

   @Inject(
      method = {"updateSelection"},
      at = {@At("HEAD")},
      remap = false
   )
   private void tetraInsight$rememberSelection(ItemStack itemStack, List<OutcomeStack> selectedOutcomes, CallbackInfo ci) {
      this.tetraInsight$itemStack = itemStack.copy();
      this.tetraInsight$selectedOutcomes = List.copyOf(selectedOutcomes);
   }

   @Inject(
      method = {"updateSelection"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$relayoutAfterSelection(ItemStack itemStack, List<OutcomeStack> selectedOutcomes, CallbackInfo ci) {
      this.tetraInsight$overviewEntries.forEach(entry -> entry.updateSelection(this.tetraInsight$selectedOutcomes));
      this.tetraInsight$refreshImprovementLayout();
   }

   @Unique
   private void tetraInsight$toggleVisibility() {
      this.tetraInsight$transitionSwap(0, () -> {
         this.tetraInsight$showApplicable = !this.tetraInsight$showApplicable;
         this.tetraInsight$visibilityToggle.update(this.tetraInsight$showApplicable);
         this.tetraInsight$currentPage = 0;
         this.tetraInsight$displayEntriesDirty = true;
         this.tetraInsight$renderSchematics();
      });
   }

   @Unique
   private void tetraInsight$renderSchematics() {
      long started = System.nanoTime();
      if (this.tetraInsight$detailEntry != null) {
         this.tetraInsight$renderDetail();
      } else {
         this.container.setY(0);
         if (this.tetraInsight$displayEntriesDirty) {
            this.tetraInsight$rebuildDisplayEntries();
         }

         this.tetraInsight$backButton.setVisible(false);
         this.tetraInsight$visibilityToggle.setVisible(Arrays.stream(this.tetraInsight$allSchematics).anyMatch(UpgradeSchematic::isHoning));
         PaginationWindow window = PaginationWindow.of(this.tetraInsight$displayEntries.size(), this.tetraInsight$currentPage, 9);
         this.tetraInsight$currentPage = window.currentPage();
         this.tetraInsight$clearRows();

         for (int index = window.startIndex(); index < window.endIndex(); index++) {
            ImprovementDisplayEntry displayEntry = this.tetraInsight$displayEntries.get(index);
            GuiHorizontalLayoutGroup targetGroup = this.tetraInsight$shortestRow();
            boolean var10000;
            if (displayEntry.isChain()) {
               var10000 = displayEntry.chain().stream().anyMatch(ImprovementChainEntry::available);
            } else {
               label40: {
                  if (displayEntry.schematic() instanceof HoloDisplaySchematicAccess display && !display.tetraInsight$isAvailable()) {
                     var10000 = false;
                     break label40;
                  }

                  var10000 = true;
               }
            }

            boolean available = var10000;
            HoloImprovementOverviewEntryGui overview = new HoloImprovementOverviewEntryGui(
               0, 0, displayEntry, available, () -> this.tetraInsight$openDetail(displayEntry)
            );
            overview.updateSelection(this.tetraInsight$selectedOutcomes);
            this.tetraInsight$overviewEntries.add(overview);
            targetGroup.addChild(overview);
            targetGroup.forceLayout();
         }

         for (GuiHorizontalLayoutGroup group : this.groups) {
            group.forceLayout();
         }

         this.container.markDirty();
         this.tetraInsight$updatePageControls(this.tetraInsight$currentPage + 1, window.totalPages());
         this.tetraInsight$renderDirty = false;
         long elapsedMillis = (System.nanoTime() - started) / 1000000L;
         if (elapsedMillis >= 10L) {
            TetraInsight.LOGGER
               .info(
                  "Rendered Tetra improvement page {}/{} in {} ms: groups={}, visible={}",
                  new Object[]{
                     this.tetraInsight$currentPage + 1,
                     window.totalPages(),
                     elapsedMillis,
                     this.tetraInsight$displayEntries.size(),
                     this.tetraInsight$overviewEntries.size()
                  }
               );
         }
      }
   }

   @Unique
   private void tetraInsight$rebuildDisplayEntries() {
      UpgradeSchematic[] schematics = this.tetraInsight$showApplicable
         ? this.tetraInsight$allSchematics
         : Arrays.stream(this.tetraInsight$allSchematics).filter(schematic -> {
            if (schematic instanceof HoloDisplaySchematicAccess displayx && !displayx.tetraInsight$isAvailable()) {
               return false;
            }

            return true;
         }).toArray(UpgradeSchematic[]::new);
      Map<UpgradeSchematic, OutcomePreview[]> previewsBySchematic = new IdentityHashMap<>();
      Map<UpgradeSchematic, List<ImprovementChainEntry>> entriesBySchematic = new IdentityHashMap<>();
      Map<String, List<ImprovementChainEntry>> entriesByKey = new LinkedHashMap<>();

      for (UpgradeSchematic schematic : schematics) {
         OutcomePreview[] previews;
         boolean var10000;
         label54: {
            previews = Arrays.stream(schematic.getPreviews(this.tetraInsight$itemStack, this.tetraInsight$slot))
               .filter(preview -> MaterialGlyphTintResolver.shouldDisplay(schematic, preview))
               .toArray(OutcomePreview[]::new);
            previewsBySchematic.put(schematic, previews);
            if (schematic instanceof HoloDisplaySchematicAccess display && !display.tetraInsight$isAvailable()) {
               var10000 = false;
               break label54;
            }

            var10000 = true;
         }

         boolean available = var10000;

         for (OutcomePreview preview : previews) {
            if (preview.variantKey != null && preview.level > 0) {
               ImprovementChainEntry entry = new ImprovementChainEntry(schematic, preview, available);
               entriesBySchematic.computeIfAbsent(schematic, ignored -> new ArrayList<>()).add(entry);
               entriesByKey.computeIfAbsent(preview.variantKey, ignored -> new ArrayList<>()).add(entry);
            }
         }
      }

      Set<String> chainKeys = new HashSet<>();
      entriesByKey.forEach(
         (key, entries) -> {
            long levels = entries.stream().mapToInt(entry -> entry.preview().level).distinct().count();
            boolean honingChain = entries.stream().anyMatch(entry -> entry.schematic().isHoning());
            boolean dependencyChain = entries.stream()
               .map(ImprovementChainEntry::schematic)
               .distinct()
               .anyMatch(schematic -> tetraInsight$dependsOnImprovement(schematic, key));
            if (levels > 1L && (honingChain || dependencyChain)) {
               chainKeys.add(key);
            }
         }
      );
      Map<UpgradeSchematic, String> chainKeyBySchematic = new IdentityHashMap<>();
      entriesBySchematic.forEach(
         (schematic, entries) -> entries.stream()
               .map(entry -> entry.preview().variantKey)
               .filter(chainKeys::contains)
               .findFirst()
               .ifPresent(key -> chainKeyBySchematic.put(schematic, key))
      );
      Set<String> renderedChains = new HashSet<>();
      List<ImprovementDisplayEntry> displayEntries = new ArrayList<>();

      for (UpgradeSchematic schematic : schematics) {
         OutcomePreview[] schematicPreviews = previewsBySchematic.getOrDefault(schematic, new OutcomePreview[0]);
         if (schematicPreviews.length != 0 || !MaterialGlyphTintResolver.requiresUsableMaterial(schematic)) {
            String improvementKey = chainKeyBySchematic.get(schematic);
            if (improvementKey == null) {
               displayEntries.add(ImprovementDisplayEntry.single(schematic, schematicPreviews));
            } else if (renderedChains.add(improvementKey)) {
               List<ImprovementChainEntry> chain = entriesByKey.get(improvementKey)
                  .stream()
                  .sorted(
                     Comparator.<ImprovementChainEntry>comparingInt(value -> value.preview().level)
                        .thenComparing(value -> value.schematic().isHoning())
                        .thenComparing(value -> value.schematic().getKey())
                  )
                  .toList();
               displayEntries.add(ImprovementDisplayEntry.chain(improvementKey, chain));
            }
         }
      }

      this.tetraInsight$displayEntries = List.copyOf(displayEntries);
      this.tetraInsight$displayEntriesDirty = false;
   }

   @Unique
   private static boolean tetraInsight$dependsOnImprovement(UpgradeSchematic schematic, String improvementKey) {
      UpgradeSchematic delegate = schematic instanceof HoloDisplaySchematicAccess display ? display.tetraInsight$delegate() : schematic;
      if (!(delegate instanceof ConfigSchematic)) {
         return false;
      } else {
         CraftingRequirement requirement = ((ConfigSchematicAccessor)delegate).tetraInsight$getDefinition().requirement;
         return tetraInsight$containsPositiveImprovementRequirement(requirement, improvementKey, false);
      }
   }

   @Unique
   private static boolean tetraInsight$containsPositiveImprovementRequirement(CraftingRequirement requirement, String improvementKey, boolean negated) {
      if (requirement == null) {
         return false;
      } else if (requirement instanceof NotRequirement) {
         return tetraInsight$containsPositiveImprovementRequirement(
            ((NotRequirementAccessor)requirement).tetraInsight$getRequirement(), improvementKey, !negated
         );
      } else if (requirement instanceof AndRequirement) {
         return Arrays.stream(((AndRequirementAccessor)requirement).tetraInsight$getRequirements())
            .anyMatch(child -> tetraInsight$containsPositiveImprovementRequirement(child, improvementKey, negated));
      } else {
         return requirement instanceof OrRequirement
            ? Arrays.stream(((OrRequirementAccessor)requirement).tetraInsight$getRequirements())
               .anyMatch(child -> tetraInsight$containsPositiveImprovementRequirement(child, improvementKey, negated))
            : !negated
               && requirement instanceof HasImprovementRequirement
               && Objects.equals(((HasImprovementRequirementAccessor)requirement).tetraInsight$getImprovement(), improvementKey);
      }
   }

   @Unique
   private void tetraInsight$openDetail(ImprovementDisplayEntry entry) {
      this.tetraInsight$transitionSwap(1, () -> {
         this.tetraInsight$detailEntry = entry;
         this.tetraInsight$renderSchematics();
      });
   }

   @Unique
   private void tetraInsight$closeDetail() {
      this.tetraInsight$transitionSwap(-1, () -> {
         this.tetraInsight$detailEntry = null;
         this.tetraInsight$renderSchematics();
      });
   }

   @Unique
   private void tetraInsight$renderDetail() {
      this.tetraInsight$clearRows();
      this.tetraInsight$visibilityToggle.setVisible(false);
      this.tetraInsight$pageControls.setVisible(false);
      this.tetraInsight$backButton.setY(0);
      this.tetraInsight$backButton.setVisible(true);
      this.container.setY(14);
      HoloImprovementGui improvement = this.tetraInsight$addImprovement(
         this.groups[0], this.tetraInsight$detailEntry.schematic(), this.tetraInsight$itemStack, this.tetraInsight$slot
      );
      if (this.tetraInsight$detailEntry.isChain()) {
         ((HoloImprovementGuiExtension)improvement)
            .tetraInsight$setImprovementChain(
               this.tetraInsight$detailEntry.improvementKey(), this.tetraInsight$detailEntry.chain(), this.tetraInsight$itemStack
            );
      }

      improvement.updateSelection(this.tetraInsight$itemStack, this.tetraInsight$selectedOutcomes);
      this.tetraInsight$refreshImprovementLayout();
      this.tetraInsight$renderDirty = false;
   }

   @Unique
   private boolean tetraInsight$changePage(int delta) {
      int nextPage = PaginationWindow.of(this.tetraInsight$displayEntries.size(), this.tetraInsight$currentPage + delta, 9).currentPage();
      if (nextPage == this.tetraInsight$currentPage) {
         return false;
      } else {
         int direction = Integer.compare(nextPage, this.tetraInsight$currentPage);
         this.tetraInsight$transitionSwap(direction, () -> {
            this.tetraInsight$currentPage = nextPage;
            this.tetraInsight$renderSchematics();
         });
         return true;
      }
   }

   @Unique
   private void tetraInsight$transitionSwap(int direction, Runnable swap) {
      if (!this.tetraInsight$transitioning) {
         this.tetraInsight$transitioning = true;
         this.tetraInsight$resetContainerTransform();
         int exitOffset = direction == 0 ? 0 : -direction * 2;
         this.tetraInsight$transitionAnimation = new KeyframeAnimation(45, this.container)
            .applyTo(new Applier[]{new Opacity(1.0F, 0.0F), new TranslateX(0.0F, (float)exitOffset)})
            .onStop(
               completed -> {
                  if (!completed) {
                     this.tetraInsight$transitioning = false;
                     this.tetraInsight$resetContainerTransform();
                  } else {
                     swap.run();
                     int enterOffset = direction == 0 ? 0 : direction * 2;
                     this.tetraInsight$transitionAnimation = new KeyframeAnimation(65, this.container)
                        .applyTo(new Applier[]{new Opacity(0.0F, 1.0F), new TranslateX((float)enterOffset, 0.0F)})
                        .onStop(entered -> {
                           this.tetraInsight$transitioning = false;
                           this.tetraInsight$resetContainerTransform();
                        });
                     this.tetraInsight$transitionAnimation.start();
                  }
               }
            );
         this.tetraInsight$transitionAnimation.start();
      }
   }

   @Unique
   private void tetraInsight$resetContainerTransform() {
      this.container.setX(0);
      this.container.setOpacity(1.0F);
   }

   @Unique
   private void tetraInsight$clearRows() {
      this.improvements.clear();
      this.tetraInsight$overviewEntries.clear();

      for (GuiHorizontalLayoutGroup group : this.groups) {
         group.clearChildren();
         group.setWidth(0);
      }
   }

   @Unique
   private void tetraInsight$refreshImprovementLayout() {
      for (HoloImprovementGui improvement : this.improvements) {
         ((HoloImprovementGuiExtension)improvement).tetraInsight$refreshLayoutWidth();
      }

      for (GuiHorizontalLayoutGroup group : this.groups) {
         group.forceLayout();
      }

      this.container.markDirty();
   }

   @Unique
   private void tetraInsight$updatePageControls(int currentPage, int totalPages) {
      int pageStart = 0;
      if (this.tetraInsight$visibilityToggle.isVisible()) {
         int toggleContentExtent = this.tetraInsight$visibilityToggle
            .getChildren()
            .stream()
            .mapToInt(child -> child.getX() + child.getWidth())
            .max()
            .orElse(this.tetraInsight$visibilityToggle.getWidth());
         pageStart = this.tetraInsight$visibilityToggle.getX() + Math.max(this.tetraInsight$visibilityToggle.getWidth(), toggleContentExtent) + 6;
      }

      this.tetraInsight$pageControls.setX(pageStart);
      this.tetraInsight$pageControls.update(Math.max(40, this.container.getWidth() - pageStart), currentPage, totalPages);
   }

   @Unique
   private GuiHorizontalLayoutGroup tetraInsight$shortestRow() {
      return Arrays.stream(this.groups).min(Comparator.comparingInt(GuiElement::getWidth)).orElse(this.groups[0]);
   }

   @Unique
   private HoloImprovementGui tetraInsight$addImprovement(GuiHorizontalLayoutGroup group, UpgradeSchematic schematic, ItemStack itemStack, String slot) {
      HoloImprovementGui improvement = new HoloImprovementGui(0, 0, schematic, itemStack, slot, this.onVariantHover, this.onVariantBlur, this.onVariantSelect);
      this.improvements.add(improvement);
      group.addChild(improvement);
      group.forceLayout();
      return improvement;
   }
}
