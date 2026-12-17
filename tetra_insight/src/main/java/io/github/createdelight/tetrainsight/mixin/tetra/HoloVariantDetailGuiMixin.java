package io.github.createdelight.tetrainsight.mixin.tetra;

import io.github.createdelight.tetrainsight.TetraInsight;
import io.github.createdelight.tetrainsight.client.HoloDisplaySchematic;
import io.github.createdelight.tetrainsight.client.HoloDisplaySchematicAccess;
import io.github.createdelight.tetrainsight.client.HoloHoningOutcomeStack;
import io.github.createdelight.tetrainsight.client.HoloHoningTargetAccess;
import io.github.createdelight.tetrainsight.client.HoloImprovementCountAccess;
import io.github.createdelight.tetrainsight.client.HoloStatsComparisonAccess;
import io.github.createdelight.tetrainsight.client.ImprovementComparisonMode;
import io.github.createdelight.tetrainsight.client.ImprovementPreviewContext;
import io.github.createdelight.tetrainsight.integration.tetra.TetraDataProbe;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloImprovementButton;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloImprovementListGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloVariantDetailGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.OutcomeStack;
import se.mickelus.tetra.module.SchematicRegistry;
import se.mickelus.tetra.module.schematic.ConfigSchematic;
import se.mickelus.tetra.module.schematic.CraftingContext;
import se.mickelus.tetra.module.schematic.OutcomePreview;
import se.mickelus.tetra.module.schematic.SchematicType;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;
import se.mickelus.tetra.module.schematic.requirement.AndRequirement;
import se.mickelus.tetra.module.schematic.requirement.CraftingRequirement;
import se.mickelus.tetra.module.schematic.requirement.HasImprovementRequirement;
import se.mickelus.tetra.module.schematic.requirement.ModuleRequirement;
import se.mickelus.tetra.module.schematic.requirement.NotRequirement;
import se.mickelus.tetra.module.schematic.requirement.OrRequirement;

@Mixin(
   value = {HoloVariantDetailGui.class},
   remap = false
)
public abstract class HoloVariantDetailGuiMixin implements HoloImprovementCountAccess, HoloHoningTargetAccess {
   @Shadow
   @Final
   private HoloImprovementListGui improvements;
   @Shadow
   @Final
   private List<OutcomeStack> selectedOutcomes;
   @Shadow
   private OutcomePreview variantOutcome;
   @Shadow
   private OutcomePreview currentOutcome;
   @Shadow
   private String slot;
   @Shadow
   @Final
   private HoloStatsGui stats;
   @Shadow
   private OutcomePreview hoveredImprovement;
   @Unique
   private int tetraInsight$improvementCount;
   @Unique
   private UpgradeSchematic[] tetraInsight$displaySchematics = new UpgradeSchematic[0];
   @Unique
   private ItemStack tetraInsight$honingTarget = ItemStack.EMPTY;
   @Unique
   private ItemStack tetraInsight$displayStack = ItemStack.EMPTY;
   @Unique
   private String tetraInsight$displaySlot = "";
   @Unique
   private final List<HoloHoningOutcomeStack> tetraInsight$selectedHoning = new ArrayList<>();
   @Unique
   private static final String tetraInsight$BOOK_ENCHANT = "book_enchant";

   @Shadow
   public abstract void updateStats(OutcomePreview var1, OutcomePreview var2);

   @Inject(
      method = {"updateVariant"},
      at = {@At("HEAD")},
      remap = false
   )
   private void tetraInsight$resetImprovementCount(OutcomePreview variant, OutcomePreview hovered, String slot, CallbackInfo ci) {
      this.tetraInsight$improvementCount = 0;
      this.tetraInsight$displaySchematics = new UpgradeSchematic[0];
      this.tetraInsight$displayStack = ItemStack.EMPTY;
      this.tetraInsight$displaySlot = "";
      this.tetraInsight$selectedHoning.clear();
      this.hoveredImprovement = null;
      ImprovementPreviewContext.clear();
      ((HoloStatsComparisonAccess)this.stats).tetraInsight$setComparisonMode(ImprovementComparisonMode.NONE);
   }

   @Inject(
      method = {"hideImprovements"},
      at = {@At("HEAD")},
      remap = false
   )
   private void tetraInsight$clearTransientImprovementState(CallbackInfo ci) {
      this.tetraInsight$selectedHoning.clear();
      this.hoveredImprovement = null;
      ImprovementPreviewContext.clear();
      ((HoloStatsComparisonAccess)this.stats).tetraInsight$setComparisonMode(ImprovementComparisonMode.NONE);
   }

   @Inject(
      method = {"onImprovementSelect"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void tetraInsight$selectCombinedPreview(OutcomeStack selected, CallbackInfo ci) {
      if (selected instanceof HoloHoningOutcomeStack honing) {
         int selectedIndex = this.tetraInsight$findHoningSelection(honing);
         if (selectedIndex >= 0) {
            this.tetraInsight$selectedHoning.remove(selectedIndex);
         } else {
            this.tetraInsight$selectedHoning.removeIf(selectedHoning -> tetraInsight$sameSelectionFamily(selectedHoning, honing));
            this.tetraInsight$selectedHoning.add(honing);
            this.tetraInsight$selectedHoning
               .sort(Comparator.<HoloHoningOutcomeStack>comparingInt(outcome -> outcome.preview().level).thenComparing(outcome -> outcome.schematic().getKey()));
         }
      } else {
         int selectedIndex = this.tetraInsight$findOrdinarySelection(selected);
         if (selectedIndex >= 0) {
            this.selectedOutcomes.remove(selectedIndex);
         } else {
            this.selectedOutcomes.removeIf(existing -> tetraInsight$sameSelectionFamily(existing, selected));
            this.selectedOutcomes.add(selected);
         }
      }

      this.tetraInsight$rebuildCurrentOutcome();
      this.tetraInsight$refreshCombinedSelection();
      ci.cancel();
   }

   @Unique
   private void tetraInsight$rebuildCurrentOutcome() {
      List<OutcomeStack> selections = new ArrayList<>(this.selectedOutcomes);
      selections.addAll(this.tetraInsight$selectedHoning);
      this.currentOutcome = this.tetraInsight$composeOutcome(selections);
   }

   @Unique
   private OutcomePreview tetraInsight$composeOutcome(List<? extends OutcomeStack> selections) {
      OutcomePreview outcome = this.variantOutcome.clone();
      List<OutcomeStack> nonEnchantments = selections.stream()
         .filter(selection -> !tetraInsight$isBookEnchant(selection))
         .map(selection -> (OutcomeStack)selection)
         .toList();
      List<OutcomeStack> enchantments = selections.stream()
         .filter(HoloVariantDetailGuiMixin::tetraInsight$isBookEnchant)
         .map(selection -> (OutcomeStack)selection)
         .toList();
      outcome = this.tetraInsight$applySelections(nonEnchantments, outcome);
      return this.tetraInsight$applySelections(enchantments, outcome);
   }

   @Unique
   private OutcomePreview tetraInsight$applySelections(List<? extends OutcomeStack> selections, OutcomePreview base) {
      OutcomePreview outcome = base;
      List<OutcomeStack> pending = new ArrayList<>(selections);

      boolean progressed;
      do {
         progressed = false;

         for (int index = 0; index < pending.size(); index++) {
            OutcomePreview resolved = this.tetraInsight$resolveOutcome(pending.get(index), outcome);
            if (resolved != null) {
               outcome = resolved;
               pending.remove(index--);
               progressed = true;
            }
         }
      } while (progressed && !pending.isEmpty());

      if (!pending.isEmpty()) {
         TetraInsight.LOGGER.debug("Could not recompose {} improvement selections on the current preview", pending.size());
      }

      return outcome;
   }

   @Unique
   private static boolean tetraInsight$isBookEnchant(OutcomeStack selection) {
      OutcomeStackAccessor access = (OutcomeStackAccessor)selection;
      return "book_enchant".equals(tetraInsight$unwrapDisplaySchematic(access.tetraInsight$getSchematic()).getKey());
   }

   @Unique
   private OutcomePreview tetraInsight$resolveOutcome(OutcomeStack selected, OutcomePreview base) {
      OutcomeStackAccessor access = (OutcomeStackAccessor)selected;
      OutcomePreview requested = access.tetraInsight$getPreview();
      UpgradeSchematic schematic = tetraInsight$unwrapDisplaySchematic(access.tetraInsight$getSchematic());

      for (OutcomePreview candidate : schematic.getPreviews(base.itemStack, this.slot)) {
         if (tetraInsight$matchesSelection(candidate, requested)) {
            return candidate;
         }
      }

      return null;
   }

   @Unique
   private static UpgradeSchematic tetraInsight$unwrapDisplaySchematic(UpgradeSchematic schematic) {
      return schematic instanceof HoloDisplaySchematicAccess display ? display.tetraInsight$delegate() : schematic;
   }

   @Unique
   private void tetraInsight$refreshCombinedSelection() {
      List<OutcomeStack> displaySelection = new ArrayList<>(this.selectedOutcomes);
      displaySelection.addAll(this.tetraInsight$selectedHoning);
      this.improvements.updateSelection(this.currentOutcome.itemStack, displaySelection);
      this.tetraInsight$showSelectedComparison();
   }

   @Unique
   private int tetraInsight$findOrdinarySelection(OutcomeStack candidate) {
      for (int index = 0; index < this.selectedOutcomes.size(); index++) {
         if (tetraInsight$sameSelection(this.selectedOutcomes.get(index), candidate)) {
            return index;
         }
      }

      return -1;
   }

   @Unique
   private int tetraInsight$findHoningSelection(HoloHoningOutcomeStack candidate) {
      for (int index = 0; index < this.tetraInsight$selectedHoning.size(); index++) {
         HoloHoningOutcomeStack selected = this.tetraInsight$selectedHoning.get(index);
         if (tetraInsight$sameSelection(selected, candidate)) {
            return index;
         }
      }

      return -1;
   }

   @Inject(
      method = {"onImprovementHover"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void tetraInsight$previewOnCombinedOutcome(OutcomePreview hovered, CallbackInfo ci) {
      UpgradeSchematic schematic = ImprovementPreviewContext.find(hovered);
      if (schematic == null) {
         schematic = this.tetraInsight$findPreviewSchematic(hovered);
      }

      if (schematic != null) {
         OutcomeStack hoverSelection = new OutcomeStack(schematic, hovered);
         List<OutcomeStack> previewSelections = new ArrayList<>(this.selectedOutcomes);
         previewSelections.addAll(this.tetraInsight$selectedHoning);
         previewSelections.removeIf(selected -> tetraInsight$sameSelectionFamily(selected, hoverSelection));
         previewSelections.add(hoverSelection);
         OutcomePreview resolved = this.tetraInsight$composeOutcome(previewSelections);
         if (resolved != null) {
            this.stats.update(this.currentOutcome.itemStack, resolved.itemStack, null, null, Minecraft.getInstance().player);
            ((HoloStatsComparisonAccess)this.stats)
               .tetraInsight$setComparisonMode(
                  this.tetraInsight$hasSelections() ? ImprovementComparisonMode.SELECTED_TO_PREVIEW : ImprovementComparisonMode.BASE_TO_PREVIEW
               );
            this.hoveredImprovement = hovered;
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"onImprovementBlur"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void tetraInsight$restoreSelectedComparison(OutcomePreview hovered, CallbackInfo ci) {
      if (this.hoveredImprovement != null && tetraInsight$matchesSelection(hovered, this.hoveredImprovement)) {
         this.tetraInsight$showSelectedComparison();
         this.hoveredImprovement = null;
         ci.cancel();
      }
   }

   @Unique
   private UpgradeSchematic tetraInsight$findPreviewSchematic(OutcomePreview preview) {
      for (UpgradeSchematic schematic : this.tetraInsight$displaySchematics) {
         for (OutcomePreview candidate : schematic.getPreviews(this.variantOutcome.itemStack, this.slot)) {
            if (tetraInsight$matchesSelection(candidate, preview)) {
               return schematic;
            }
         }
      }

      return null;
   }

   @Unique
   private void tetraInsight$showSelectedComparison() {
      boolean hasSelections = this.tetraInsight$hasSelections();
      ItemStack base = this.variantOutcome != null ? this.variantOutcome.itemStack : this.currentOutcome.itemStack;
      this.stats.update(base, this.currentOutcome.itemStack, null, null, Minecraft.getInstance().player);
      ((HoloStatsComparisonAccess)this.stats)
         .tetraInsight$setComparisonMode(hasSelections ? ImprovementComparisonMode.BASE_TO_SELECTED : ImprovementComparisonMode.NONE);
   }

   @Unique
   private boolean tetraInsight$hasSelections() {
      return !this.selectedOutcomes.isEmpty() || !this.tetraInsight$selectedHoning.isEmpty();
   }

   @Unique
   private static boolean tetraInsight$sameSelection(OutcomeStack left, OutcomeStack right) {
      OutcomeStackAccessor leftAccess = (OutcomeStackAccessor)left;
      OutcomeStackAccessor rightAccess = (OutcomeStackAccessor)right;
      return leftAccess.tetraInsight$getSchematic().getKey().equals(rightAccess.tetraInsight$getSchematic().getKey())
         && tetraInsight$matchesSelection(leftAccess.tetraInsight$getPreview(), rightAccess.tetraInsight$getPreview());
   }

   @Unique
   private static boolean tetraInsight$sameSelectionFamily(OutcomeStack left, OutcomeStack right) {
      OutcomeStackAccessor leftAccess = (OutcomeStackAccessor)left;
      OutcomeStackAccessor rightAccess = (OutcomeStackAccessor)right;
      if (left instanceof HoloHoningOutcomeStack leftChain
         && right instanceof HoloHoningOutcomeStack rightChain
         && !leftChain.chainKey().isBlank()
         && leftChain.chainKey().equals(rightChain.chainKey())) {
         return true;
      }

      if (left instanceof HoloHoningOutcomeStack leftChain && leftChain.chainKey().equals(rightAccess.tetraInsight$getPreview().variantKey)) {
         return true;
      }

      if (right instanceof HoloHoningOutcomeStack rightChain && rightChain.chainKey().equals(leftAccess.tetraInsight$getPreview().variantKey)) {
         return true;
      }

      return leftAccess.tetraInsight$getSchematic().getKey().equals(rightAccess.tetraInsight$getSchematic().getKey())
         && Objects.equals(leftAccess.tetraInsight$getPreview().variantKey, rightAccess.tetraInsight$getPreview().variantKey);
   }

   @Unique
   private static boolean tetraInsight$matchesSelection(OutcomePreview candidate, OutcomePreview requested) {
      if (Objects.equals(candidate.variantKey, requested.variantKey) && candidate.level == requested.level) {
         ItemStack[] candidateMaterials = candidate.materials != null ? candidate.materials : new ItemStack[0];
         ItemStack[] requestedMaterials = requested.materials != null ? requested.materials : new ItemStack[0];
         if (candidateMaterials.length != requestedMaterials.length) {
            return false;
         } else {
            for (int index = 0; index < candidateMaterials.length; index++) {
               if (!ItemStack.isSameItemSameComponents(candidateMaterials[index], requestedMaterials[index])
                  || candidateMaterials[index].getCount() != requestedMaterials[index].getCount()) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   @Redirect(
      method = {"updateVariant"},
      at = @At(
         value = "INVOKE",
         target = "Lse/mickelus/tetra/module/SchematicRegistry;getPreviewSchematics(Lse/mickelus/tetra/module/schematic/CraftingContext;Z)[Lse/mickelus/tetra/module/schematic/UpgradeSchematic;"
      ),
      remap = false
   )
   private UpgradeSchematic[] tetraInsight$buildUnifiedImprovementList(CraftingContext candidateContext, boolean remote) {
      long started = System.nanoTime();
      UpgradeSchematic[] previewed = SchematicRegistry.getPreviewSchematics(candidateContext, remote);
      this.tetraInsight$displayStack = candidateContext.targetStack.copy();
      this.tetraInsight$displaySlot = candidateContext.slot;
      Map<UpgradeSchematic, Boolean> moduleOwnershipBySchematic = new IdentityHashMap<>();
      Map<String, UpgradeSchematic> ordinary = new LinkedHashMap<>();
      Arrays.stream(previewed)
         .filter(schematic -> schematic.getType() == SchematicType.improvement)
         .filter(schematic -> !schematic.isHoning())
         .filter(HoloVariantDetailGuiMixin::tetraInsight$hasResolvableMaterials)
         .filter(schematic -> moduleOwnershipBySchematic.computeIfAbsent(schematic, value -> tetraInsight$matchesModuleOwnership(value, candidateContext)))
         .forEach(schematic -> ordinary.putIfAbsent(schematic.getKey(), schematic));
      ItemStack actualTarget = this.tetraInsight$honingTarget.isEmpty() ? candidateContext.targetStack : this.tetraInsight$honingTarget;
      CraftingContext actualContext = new CraftingContext(
         candidateContext.world,
         candidateContext.pos,
         candidateContext.blockState,
         candidateContext.player,
         actualTarget,
         candidateContext.slot,
         candidateContext.unlocks
      );
      Map<String, UpgradeSchematic> honingFamily = new LinkedHashMap<>();
      Set<String> honingImprovementKeys = new LinkedHashSet<>();
      Map<UpgradeSchematic, OutcomePreview[]> previewsBySchematic = new IdentityHashMap<>();
      List<UpgradeSchematic> relevantCandidates = new ArrayList<>();
      Collection<UpgradeSchematic> allSchematics = SchematicRegistry.getAllSchematics();

      for (UpgradeSchematic schematic : allSchematics) {
         if (schematic.isRelevant(candidateContext.targetStack) && schematic.isApplicableForSlot(candidateContext.slot, candidateContext.targetStack)) {
            OutcomePreview[] previews = schematic.getPreviews(candidateContext.targetStack, candidateContext.slot);
            previewsBySchematic.put(schematic, previews);
            if (tetraInsight$hasResolvableMaterials(schematic) && tetraInsight$isAcceptedByCandidate(previews, candidateContext)) {
               relevantCandidates.add(schematic);
            }
         }
      }

      for (UpgradeSchematic schematicx : relevantCandidates) {
         if (!schematicx.isHoning()
            && schematicx.getType() == SchematicType.improvement
            && moduleOwnershipBySchematic.computeIfAbsent(schematicx, value -> tetraInsight$matchesModuleOwnership(value, candidateContext))
            && schematicx.canPreview(candidateContext, true)) {
            ordinary.putIfAbsent(schematicx.getKey(), schematicx);
         }
      }

      Set<String> ordinaryImprovementKeys = new HashSet<>();
      ordinary.values().forEach(schematicxx -> tetraInsight$collectImprovementKeys(previewsBySchematic.get(schematicxx), ordinaryImprovementKeys));

      boolean addedLinkedImprovement;
      do {
         addedLinkedImprovement = false;

         for (UpgradeSchematic schematicxx : relevantCandidates) {
            if (!schematicxx.isHoning()
               && schematicxx.getType() == SchematicType.improvement
               && !ordinary.containsKey(schematicxx.getKey())
               && moduleOwnershipBySchematic.computeIfAbsent(schematicxx, value -> tetraInsight$matchesModuleOwnership(value, candidateContext))) {
               Set<String> dependencies = new HashSet<>();
               tetraInsight$collectStructuralRequirements(tetraInsight$getRequirement(schematicxx), candidateContext, false, dependencies, new boolean[2]);
               if (!dependencies.stream().noneMatch(ordinaryImprovementKeys::contains)) {
                  ordinary.put(schematicxx.getKey(), schematicxx);
                  tetraInsight$collectImprovementKeys(previewsBySchematic.get(schematicxx), ordinaryImprovementKeys);
                  addedLinkedImprovement = true;
               }
            }
         }
      } while (addedLinkedImprovement);

      for (UpgradeSchematic schematicxxx : tetraInsight$selectHoningCandidates(relevantCandidates, previewsBySchematic, actualContext)) {
         honingFamily.putIfAbsent(schematicxxx.getKey(), schematicxxx);
         tetraInsight$collectImprovementKeys(previewsBySchematic.get(schematicxxx), honingImprovementKeys);
      }

      for (UpgradeSchematic schematicxxx : relevantCandidates) {
         if (!schematicxxx.isHoning()
            && schematicxxx.getType() == SchematicType.improvement
            && moduleOwnershipBySchematic.computeIfAbsent(schematicxxx, value -> tetraInsight$matchesModuleOwnership(value, candidateContext))
            && tetraInsight$hasAnyImprovementKey(previewsBySchematic.get(schematicxxx), honingImprovementKeys)) {
            ordinary.putIfAbsent(schematicxxx.getKey(), schematicxxx);
         }
      }

      List<UpgradeSchematic> display = new ArrayList<>();
      ordinary.values()
         .forEach(
            schematicxxxx -> {
               OutcomePreview[] previews = previewsBySchematic.computeIfAbsent(
                  schematicxxxx, value -> value.getPreviews(candidateContext.targetStack, candidateContext.slot)
               );
               display.add(
                  HoloDisplaySchematic.wrap(
                     schematicxxxx, schematicxxxx.matchesRequirements(candidateContext), candidateContext.targetStack, candidateContext.slot, previews
                  )
               );
            }
         );
      honingFamily.values()
         .forEach(
            schematicxxxx -> {
               OutcomePreview[] previews = previewsBySchematic.computeIfAbsent(
                  schematicxxxx, value -> value.getPreviews(candidateContext.targetStack, candidateContext.slot)
               );
               display.add(
                  HoloDisplaySchematic.wrap(
                     schematicxxxx, schematicxxxx.matchesRequirements(actualContext), candidateContext.targetStack, candidateContext.slot, previews
                  )
               );
            }
         );
      this.tetraInsight$displaySchematics = display.toArray(UpgradeSchematic[]::new);
      long elapsedMillis = (System.nanoTime() - started) / 1000000L;
      if (elapsedMillis >= 10L) {
         TetraInsight.LOGGER
            .info(
               "Built Tetra improvement snapshot for slot {} in {} ms: registry={}, relevant={}, previews={}, ordinary={}, honing={}, total={}",
               new Object[]{
                  candidateContext.slot,
                  elapsedMillis,
                  allSchematics.size(),
                  relevantCandidates.size(),
                  previewsBySchematic.size(),
                  ordinary.size(),
                  honingFamily.size(),
                  this.tetraInsight$displaySchematics.length
               }
            );
      }

      return this.tetraInsight$displaySchematics;
   }

   @Redirect(
      method = {"updateVariant"},
      at = @At(
         value = "INVOKE",
         target = "Lse/mickelus/tetra/items/modular/impl/holo/gui/craft/schematic/HoloImprovementButton;updateCount(I)V"
      ),
      remap = false
   )
   private void tetraInsight$rememberImprovementCount(HoloImprovementButton button, int count) {
      this.tetraInsight$improvementCount = this.tetraInsight$countDisplayGroups(this.tetraInsight$displaySchematics);
      button.updateCount(this.tetraInsight$improvementCount);
   }

   @Unique
   private int tetraInsight$countDisplayGroups(UpgradeSchematic[] schematics) {
      Set<String> honingKeys = new HashSet<>();
      Map<UpgradeSchematic, String> keysBySchematic = new IdentityHashMap<>();

      for (UpgradeSchematic schematic : schematics) {
         OutcomePreview[] previews = schematic.getPreviews(this.tetraInsight$displayStack, this.tetraInsight$displaySlot);
         if (previews.length == 1 && previews[0].variantKey != null && previews[0].level > 0) {
            keysBySchematic.put(schematic, previews[0].variantKey);
            if (schematic.isHoning()) {
               honingKeys.add(previews[0].variantKey);
            }
         }
      }

      int count = 0;
      Set<String> countedKeys = new HashSet<>();

      for (UpgradeSchematic schematicx : schematics) {
         String key = keysBySchematic.get(schematicx);
         if (key == null || !honingKeys.contains(key)) {
            count++;
         } else if (countedKeys.add(key)) {
            count++;
         }
      }

      return count;
   }

   @Unique
   private static boolean tetraInsight$isAcceptedByCandidate(OutcomePreview[] previews, CraftingContext context) {
      if (context.targetMajorModule == null) {
         return false;
      } else {
         for (OutcomePreview preview : previews) {
            if (preview.variantKey != null && context.targetMajorModule.acceptsImprovementLevel(preview.variantKey, preview.level)) {
               return true;
            }
         }

         return false;
      }
   }

   @Unique
   private static boolean tetraInsight$hasResolvableMaterials(UpgradeSchematic schematic) {
      return schematic.getNumMaterialSlots() > 0 && schematic instanceof ConfigSchematic
         ? TetraDataProbe.findSchematic(schematic.getKey())
            .map(snapshot -> snapshot.candidateCount() > 0)
            .orElseGet(() -> TetraDataProbe.findFixedConsumableSchematic(schematic.getKey()).isPresent())
         : true;
   }

   @Unique
   private static List<UpgradeSchematic> tetraInsight$selectHoningCandidates(
      List<UpgradeSchematic> relevantCandidates, Map<UpgradeSchematic, OutcomePreview[]> previewsBySchematic, CraftingContext context
   ) {
      List<UpgradeSchematic> honing = relevantCandidates.stream().filter(UpgradeSchematic::isHoning).toList();
      Set<String> ordinaryImprovementOutputs = new HashSet<>();
      relevantCandidates.stream()
         .filter(schematicx -> !schematicx.isHoning())
         .filter(schematicx -> schematicx.getType() == SchematicType.improvement)
         .forEach(schematicx -> tetraInsight$collectImprovementKeys(previewsBySchematic.get(schematicx), ordinaryImprovementOutputs));
      Map<UpgradeSchematic, Set<String>> outputsBySchematic = new IdentityHashMap<>();
      Map<UpgradeSchematic, Set<String>> dependenciesBySchematic = new IdentityHashMap<>();
      Map<UpgradeSchematic, boolean[]> moduleStateBySchematic = new IdentityHashMap<>();
      Set<UpgradeSchematic> selected = Collections.newSetFromMap(new IdentityHashMap<>());
      Set<String> selectedOutputs = new HashSet<>();

      for (UpgradeSchematic schematic : honing) {
         Set<String> outputs = new HashSet<>();
         tetraInsight$collectImprovementKeys(previewsBySchematic.get(schematic), outputs);
         outputsBySchematic.put(schematic, outputs);
         Set<String> dependencies = new HashSet<>();
         boolean[] moduleState = new boolean[2];
         tetraInsight$collectStructuralRequirements(tetraInsight$getRequirement(schematic), context, false, dependencies, moduleState);
         dependenciesBySchematic.put(schematic, dependencies);
         moduleStateBySchematic.put(schematic, moduleState);
         boolean moduleMismatch = moduleState[0] && !moduleState[1];
         boolean followsOrdinaryImprovement = dependencies.stream().anyMatch(ordinaryImprovementOutputs::contains);
         boolean structuralRoot = dependencies.isEmpty()
            || moduleState[0] && moduleState[1]
            || followsOrdinaryImprovement
            || schematic.matchesRequirements(context);
         if (!moduleMismatch && structuralRoot) {
            selected.add(schematic);
            selectedOutputs.addAll(outputs);
         }
      }

      boolean changed;
      do {
         changed = false;

         for (UpgradeSchematic schematicx : honing) {
            if (!selected.contains(schematicx)) {
               boolean[] moduleState = moduleStateBySchematic.get(schematicx);
               if (!moduleState[0] || moduleState[1]) {
                  boolean linkedByDependency = dependenciesBySchematic.get(schematicx).stream().anyMatch(selectedOutputs::contains);
                  boolean linkedByOutput = outputsBySchematic.get(schematicx).stream().anyMatch(selectedOutputs::contains);
                  if (linkedByDependency || linkedByOutput) {
                     selected.add(schematicx);
                     selectedOutputs.addAll(outputsBySchematic.get(schematicx));
                     changed = true;
                  }
               }
            }
         }
      } while (changed);

      return honing.stream().filter(selected::contains).toList();
   }

   @Unique
   private static CraftingRequirement tetraInsight$getRequirement(UpgradeSchematic schematic) {
      return schematic instanceof ConfigSchematic ? ((ConfigSchematicAccessor)schematic).tetraInsight$getDefinition().requirement : null;
   }

   @Unique
   private static boolean tetraInsight$matchesModuleOwnership(UpgradeSchematic schematic, CraftingContext context) {
      boolean[] moduleState = new boolean[2];
      tetraInsight$collectStructuralRequirements(tetraInsight$getRequirement(schematic), context, false, new HashSet<>(), moduleState);
      return !moduleState[0] || moduleState[1];
   }

   @Unique
   private static void tetraInsight$collectStructuralRequirements(
      CraftingRequirement requirement, CraftingContext context, boolean negated, Set<String> dependencies, boolean[] moduleState
   ) {
      if (requirement != null) {
         if (requirement instanceof NotRequirement) {
            tetraInsight$collectStructuralRequirements(
               ((NotRequirementAccessor)requirement).tetraInsight$getRequirement(), context, !negated, dependencies, moduleState
            );
         } else if (requirement instanceof AndRequirement) {
            for (CraftingRequirement child : ((AndRequirementAccessor)requirement).tetraInsight$getRequirements()) {
               tetraInsight$collectStructuralRequirements(child, context, negated, dependencies, moduleState);
            }
         } else if (!(requirement instanceof OrRequirement)) {
            if (!negated) {
               if (requirement instanceof ModuleRequirement) {
                  moduleState[0] = true;
                  moduleState[1] |= requirement.test(context);
               } else if (requirement instanceof HasImprovementRequirement) {
                  String improvement = ((HasImprovementRequirementAccessor)requirement).tetraInsight$getImprovement();
                  if (improvement != null && !improvement.isBlank()) {
                     dependencies.add(improvement);
                  }
               }
            }
         } else {
            for (CraftingRequirement child : ((OrRequirementAccessor)requirement).tetraInsight$getRequirements()) {
               tetraInsight$collectStructuralRequirements(child, context, negated, dependencies, moduleState);
            }
         }
      }
   }

   @Unique
   private static void tetraInsight$collectImprovementKeys(OutcomePreview[] previews, Set<String> output) {
      for (OutcomePreview preview : previews) {
         if (preview.variantKey != null && !preview.variantKey.isBlank()) {
            output.add(preview.variantKey);
         }
      }
   }

   @Unique
   private static boolean tetraInsight$hasAnyImprovementKey(OutcomePreview[] previews, Set<String> keys) {
      for (OutcomePreview preview : previews) {
         if (preview.variantKey != null && keys.contains(preview.variantKey)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void tetraInsight$setHoningTarget(ItemStack targetStack) {
      this.tetraInsight$honingTarget = targetStack == null ? ItemStack.EMPTY : targetStack.copy();
   }

   @Override
   public int tetraInsight$improvementCount() {
      return this.tetraInsight$improvementCount;
   }
}
