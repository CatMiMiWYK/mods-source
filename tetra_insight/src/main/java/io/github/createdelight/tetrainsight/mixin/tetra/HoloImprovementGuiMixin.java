package io.github.createdelight.tetrainsight.mixin.tetra;

import io.github.createdelight.tetrainsight.TetraInsight;
import io.github.createdelight.tetrainsight.client.HoloConsumableImprovementVariantGui;
import io.github.createdelight.tetrainsight.client.HoloFixedConsumableSummaryGui;
import io.github.createdelight.tetrainsight.client.HoloHoningOutcomeStack;
import io.github.createdelight.tetrainsight.client.HoloImprovementChainLevelGui;
import io.github.createdelight.tetrainsight.client.HoloImprovementGuiExtension;
import io.github.createdelight.tetrainsight.client.HoloImprovementRequirementSummaryGui;
import io.github.createdelight.tetrainsight.client.HoloMaterialImprovementVariantGui;
import io.github.createdelight.tetrainsight.client.ImprovementChainEntry;
import io.github.createdelight.tetrainsight.client.ImprovementPreviewContext;
import io.github.createdelight.tetrainsight.integration.tetra.MaterialGlyphTintResolver;
import io.github.createdelight.tetrainsight.integration.tetra.TetraDataProbe;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiString;
import se.mickelus.mutil.gui.GuiTexture;
import se.mickelus.mutil.gui.impl.GuiHorizontalLayoutGroup;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloImprovementGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloImprovementVariantGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.OutcomeStack;
import se.mickelus.tetra.module.schematic.ConfigSchematic;
import se.mickelus.tetra.module.schematic.OutcomePreview;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;

@Mixin(
   value = {HoloImprovementGui.class},
   remap = false
)
public abstract class HoloImprovementGuiMixin implements HoloImprovementGuiExtension {
   @Unique
   private static final String tetraInsight$BOOK_ENCHANT = "book_enchant";
   @Unique
   private static final int tetraInsight$GROUP_GAP = 8;
   @Unique
   private static final int tetraInsight$LEVEL_GAP = 2;
   @Unique
   private static final int tetraInsight$NATIVE_VARIANT_WIDTH = 19;
   @Unique
   private static final int tetraInsight$MATERIAL_VARIANT_GAP = 2;
   @Unique
   private HoloFixedConsumableSummaryGui tetraInsight$fixedMaterial;
   @Unique
   private HoloImprovementRequirementSummaryGui tetraInsight$requirements;
   @Unique
   private ItemStack tetraInsight$itemStack = ItemStack.EMPTY;
   @Unique
   private String tetraInsight$chainKey;
   @Unique
   private List<ImprovementChainEntry> tetraInsight$chainEntries = List.of();
   @Shadow
   @Final
   private GuiHorizontalLayoutGroup header;
   @Shadow
   @Final
   private GuiTexture backdrop;
   @Shadow
   @Final
   private GuiString label;
   @Shadow
   @Final
   private GuiElement variants;
   @Shadow
   @Final
   private Consumer<OutcomeStack> onVariantSelect;
   @Shadow
   @Final
   private UpgradeSchematic schematic;
   @Shadow
   @Final
   private String slot;
   @Shadow
   @Final
   private Consumer<OutcomePreview> onVariantHover;
   @Shadow
   @Final
   private Consumer<OutcomePreview> onVariantBlur;
   @Shadow
   private boolean isActive;
   @Shadow
   private OutcomePreview preview;

   @Shadow
   protected abstract void updateTint(boolean var1);

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$addFixedMaterialSummary(
      int x,
      int y,
      UpgradeSchematic schematic,
      ItemStack itemStack,
      String slot,
      Consumer<OutcomePreview> onVariantHover,
      Consumer<OutcomePreview> onVariantBlur,
      Consumer<OutcomeStack> onVariantSelect,
      CallbackInfo ci
   ) {
      this.tetraInsight$itemStack = itemStack.copy();
      TetraDataProbe.findFixedConsumableSchematic(schematic.getKey())
         .ifPresent(
            snapshot -> {
               this.tetraInsight$fixedMaterial = new HoloFixedConsumableSummaryGui(0, -2, snapshot.outcomes());
               this.header.addChild(this.tetraInsight$fixedMaterial);
               this.tetraInsight$updateFixedMaterialSummary();
               if (schematic.getKey().startsWith("toolbelt/") || schematic.getKey().equals("bow/riser/adjustable_strength")) {
                  TetraInsight.LOGGER
                     .debug(
                        "Attached fixed-consumable summary: schematic={} outcomes={} width={}",
                        new Object[]{schematic.getKey(), snapshot.outcomes().size(), this.tetraInsight$fixedMaterial.getWidth()}
                     );
               }
            }
         );
      this.tetraInsight$requirements = new HoloImprovementRequirementSummaryGui(0, -2, schematic, itemStack, slot, schematic.getPreviews(itemStack, slot));
      this.header.addChild(this.tetraInsight$requirements);
      this.tetraInsight$updateFixedMaterialSummary();
   }

   @Inject(
      method = {"updateSelection"},
      at = {@At("HEAD")},
      remap = false
   )
   private void tetraInsight$rememberCurrentItemStack(ItemStack itemStack, List<OutcomeStack> selectedOutcomes, CallbackInfo ci) {
      this.tetraInsight$itemStack = itemStack.copy();
   }

   @Redirect(
      method = {"updateVariants"},
      at = @At(
         value = "NEW",
         target = "se/mickelus/tetra/items/modular/impl/holo/gui/craft/schematic/HoloImprovementVariantGui"
      ),
      remap = false
   )
   private HoloImprovementVariantGui tetraInsight$useModuleVariantPresentation(
      int x,
      int y,
      String name,
      int labelStart,
      OutcomePreview preview,
      boolean nextInSeries,
      Consumer<OutcomePreview> onHover,
      Consumer<OutcomePreview> onBlur,
      Consumer<OutcomePreview> onSelect
   ) {
      if (TetraDataProbe.findSchematic(this.schematic.getKey()).isPresent()) {
         return new HoloMaterialImprovementVariantGui(
            x, y, name, labelStart, this.schematic.getKey(), this.slot, preview, nextInSeries, onHover, onBlur, onSelect
         );
      } else if (preview.materials != null && preview.materials.length > 0) {
         return new HoloConsumableImprovementVariantGui(x, y, name, labelStart, preview, nextInSeries, onHover, onBlur, onSelect);
      } else {
         HoloImprovementVariantGui variant = new HoloImprovementVariantGui(x, y, name, labelStart, preview, nextInSeries, onHover, onBlur, onSelect);
         variant.setX(x);
         variant.setWidth(19);
         return variant;
      }
   }

   @ModifyVariable(
      method = {"updateVariants"},
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0,
      remap = false
   )
   private OutcomePreview[] tetraInsight$removeUnresolvedMaterialVariants(OutcomePreview[] previews) {
      if (this.schematic instanceof ConfigSchematic && MaterialGlyphTintResolver.requiresUsableMaterial(this.schematic)) {
         OutcomePreview[] resolved = Arrays.stream(previews)
            .filter(preview -> MaterialGlyphTintResolver.shouldDisplay(this.schematic, preview))
            .toArray(OutcomePreview[]::new);
         if (resolved.length != previews.length) {
            TetraInsight.LOGGER
               .debug("Skipped {} unresolved material improvement variants for schematic {}", previews.length - resolved.length, this.schematic.getKey());
         }

         return resolved;
      } else {
         return previews;
      }
   }

   @Inject(
      method = {"updateVariants"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void tetraInsight$groupEnchantments(OutcomePreview[] previews, List<OutcomeStack> selectedOutcomes, CallbackInfo ci) {
      ImprovementPreviewContext.register(this.schematic, previews);
      if (!this.tetraInsight$chainEntries.isEmpty()) {
         this.tetraInsight$renderImprovementChain(selectedOutcomes);
         ci.cancel();
      } else if ("book_enchant".equals(this.schematic.getKey()) && previews.length > 1) {
         this.variants.clearChildren();
         this.preview = null;
         this.isActive = selectedOutcomes.stream().anyMatch(outcomex -> outcomex.schematicEquals(this.schematic));
         Map<String, List<OutcomePreview>> groups = new LinkedHashMap<>();

         for (OutcomePreview outcome : previews) {
            groups.computeIfAbsent(outcome.variantKey, ignored -> new ArrayList<>()).add(outcome);
         }

         int cursor = 0;

         for (List<OutcomePreview> group : groups.values()) {
            OutcomePreview first = group.get(0);
            String enchantmentName = tetraInsight$getEnchantmentName(first);
            GuiString groupLabel = new GuiString(cursor, 2, enchantmentName);
            this.variants.addChild(groupLabel);
            cursor += Minecraft.getInstance().font.width(enchantmentName) + 4;

            for (int index = 0; index < group.size(); index++) {
               OutcomePreview outcome = group.get(index);
               HoloImprovementVariantGui levelButton = new HoloImprovementVariantGui(
                  cursor,
                  0,
                  tetraInsight$formatLevel(outcome.level),
                  0,
                  outcome,
                  index + 1 < group.size(),
                  this.onVariantHover,
                  this.onVariantBlur,
                  selectedx -> this.onVariantSelect.accept(new OutcomeStack(this.schematic, selectedx))
               );
               levelButton.setX(cursor);
               levelButton.setWidth(19);
               if (this.isActive) {
                  boolean selected = selectedOutcomes.stream().anyMatch(stack -> stack.schematicEquals(this.schematic) && stack.previewEquals(outcome));
                  levelButton.setMuted(!selected);
               }

               this.variants.addChild(levelButton);
               cursor += tetraInsight$getLayoutWidth(levelButton) + 2;
            }

            cursor += 8;
         }

         this.backdrop.setColor(16777215);
         this.label.setColor(16777215);
         this.variants.setVisible(true);
         this.header.setY(0);
         this.tetraInsight$updateWidth(Math.max(0, cursor - 8));
         this.updateTint(false);
         ci.cancel();
      }
   }

   @Inject(
      method = {"updateVariants"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$refreshFixedMaterialSummary(OutcomePreview[] previews, List<OutcomeStack> selectedOutcomes, CallbackInfo ci) {
      this.tetraInsight$compactMaterialVariants();
      if (this.tetraInsight$fixedMaterial != null) {
         this.tetraInsight$updateFixedMaterialSummary();
      }

      if (this.tetraInsight$requirements != null) {
         this.tetraInsight$requirements.update(this.tetraInsight$itemStack, previews);
         this.header.forceLayout();
         this.tetraInsight$updateFixedMaterialSummary();
      }
   }

   @Unique
   private void tetraInsight$compactMaterialVariants() {
      List<GuiElement> children = this.variants.getChildren();
      if (!children.isEmpty() && !children.stream().anyMatch(childx -> !(childx instanceof HoloMaterialImprovementVariantGui))) {
         int cursor = 0;

         for (GuiElement child : children) {
            child.setX(cursor);
            cursor += child.getWidth() + 2;
         }

         this.variants.setWidth(Math.max(0, cursor - 2));
      }
   }

   @Unique
   private void tetraInsight$updateFixedMaterialSummary() {
      this.tetraInsight$updateWidth(this.variants.getWidth());
   }

   @Unique
   private void tetraInsight$updateWidth(int variantContentWidth) {
      this.header.forceLayout();
      GuiElement self = (GuiElement)(Object)this;
      int headerContentExtent = this.header.getChildren().stream().mapToInt(child -> child.getX() + child.getWidth()).max().orElse(0);
      int headerExtent = this.header.getX() + headerContentExtent;
      if (variantContentWidth > this.variants.getWidth()) {
         this.variants.setWidth(variantContentWidth);
      }

      int variantsExtent = this.variants.isVisible() ? this.variants.getX() + this.variants.getWidth() : 0;
      self.setWidth(Math.max(headerExtent, variantsExtent));
   }

   @Unique
   @Override
   public void tetraInsight$refreshLayoutWidth() {
      int variantContentExtent = this.variants.getChildren().stream().mapToInt(child -> child.getX() + tetraInsight$getLayoutWidth(child)).max().orElse(0);
      this.variants.setWidth(variantContentExtent);
      this.tetraInsight$updateWidth(variantContentExtent);
   }

   @Unique
   private static int tetraInsight$getLayoutWidth(GuiElement child) {
      return child instanceof HoloImprovementVariantGui && !(child instanceof HoloMaterialImprovementVariantGui)
         ? Math.max(19, child.getWidth())
         : child.getWidth();
   }

   @Unique
   @Override
   public void tetraInsight$setImprovementChain(String improvementKey, List<ImprovementChainEntry> entries, ItemStack itemStack) {
      this.tetraInsight$chainKey = improvementKey;
      this.tetraInsight$chainEntries = entries.stream().filter(entry -> MaterialGlyphTintResolver.shouldDisplay(entry.schematic(), entry.preview())).toList();
      this.tetraInsight$chainEntries.forEach(entry -> ImprovementPreviewContext.register(entry.schematic(), new OutcomePreview[]{entry.preview()}));
   }

   @Unique
   private void tetraInsight$renderImprovementChain(List<OutcomeStack> selectedOutcomes) {
      this.variants.clearChildren();
      this.preview = null;
      this.isActive = selectedOutcomes.stream()
         .anyMatch(selectedx -> this.tetraInsight$chainEntries.stream().anyMatch(entryx -> selectedx.schematicEquals(entryx.schematic())));
      this.label.setString(this.tetraInsight$getChainName());
      this.header.forceLayout();
      int cursor = 0;

      for (int index = 0; index < this.tetraInsight$chainEntries.size(); index++) {
         ImprovementChainEntry entry = this.tetraInsight$chainEntries.get(index);
         boolean selected = selectedOutcomes.stream().anyMatch(stack -> stack.schematicEquals(entry.schematic()) && stack.previewEquals(entry.preview()));
         int tint = entry.schematic().getRarity().tint;
         boolean nextInSeries = index + 1 < this.tetraInsight$chainEntries.size();
         Consumer<OutcomePreview> onSelect = outcome -> this.onVariantSelect
               .accept(new HoloHoningOutcomeStack(entry.schematic(), outcome, this.tetraInsight$chainKey));
         HoloImprovementVariantGui variant;
         if (TetraDataProbe.findSchematic(entry.schematic().getKey()).isPresent()) {
            HoloMaterialImprovementVariantGui materialVariant = new HoloMaterialImprovementVariantGui(
               cursor,
               0,
               tetraInsight$formatLevel(entry.preview().level),
               0,
               entry.schematic().getKey(),
               this.slot,
               entry.preview(),
               nextInSeries,
               this.onVariantHover,
               this.onVariantBlur,
               onSelect
            );
            materialVariant.tetraInsight$setSelectionState(this.isActive, selected, entry.available());
            materialVariant.tetraInsight$setTooltipTitle(entry.schematic().getName(), tint);
            variant = materialVariant;
         } else if (entry.preview().materials != null && entry.preview().materials.length > 0) {
            HoloConsumableImprovementVariantGui consumableVariant = new HoloConsumableImprovementVariantGui(
               cursor, 0, tetraInsight$formatLevel(entry.preview().level), 0, entry.preview(), nextInSeries, this.onVariantHover, this.onVariantBlur, onSelect
            );
            consumableVariant.tetraInsight$setSelectionState(this.isActive, selected, entry.available());
            consumableVariant.tetraInsight$setTooltipTitle(entry.schematic().getName(), tint);
            variant = consumableVariant;
         } else {
            HoloImprovementChainLevelGui levelVariant = new HoloImprovementChainLevelGui(
               cursor,
               0,
               tetraInsight$formatLevel(entry.preview().level),
               entry.preview(),
               nextInSeries,
               this.onVariantHover,
               this.onVariantBlur,
               onSelect,
               tint,
               entry.available(),
               tetraInsight$buildChainTooltip(entry, tint)
            );
            levelVariant.tetraInsight$setSelectionState(this.isActive, selected);
            variant = levelVariant;
         }

         this.variants.addChild(variant);
         cursor += tetraInsight$getLayoutWidth(variant) + 2;
      }

      this.backdrop.setColor(16777215);
      this.label.setColor(16777215);
      this.variants.setVisible(true);
      this.header.setY(0);
      this.tetraInsight$updateWidth(Math.max(0, cursor - 2));
      this.updateTint(false);
   }

   @Unique
   private static List<Component> tetraInsight$buildChainTooltip(ImprovementChainEntry entry, int tint) {
      List<Component> tooltip = new ArrayList<>();
      tooltip.add(Component.literal(entry.schematic().getName()).withStyle(style -> style.withColor(tint)));
      if (!entry.available()) {
         tooltip.add(Component.translatable("tetra_insight.holo.improvement.locked").withStyle(ChatFormatting.GRAY));
         List<Component> requirements = entry.schematic().getRequirementDescription();
         if (requirements != null) {
            requirements.forEach(requirement -> tooltip.add(requirement.copy().withStyle(ChatFormatting.GRAY)));
         }
      }

      return tooltip;
   }

   @Unique
   private String tetraInsight$getChainName() {
      String translationKey = "tetra.improvement." + this.tetraInsight$chainKey + ".name";
      if (Language.getInstance().has(translationKey)) {
         return IModularItem.getImprovementName(this.tetraInsight$chainKey, 0, this.tetraInsight$itemStack);
      } else {
         return this.tetraInsight$chainEntries.isEmpty() ? this.tetraInsight$chainKey : this.tetraInsight$chainEntries.get(0).schematic().getName();
      }
   }

   @Unique
   private static String tetraInsight$getEnchantmentName(OutcomePreview preview) {
      ResourceLocation id = ResourceLocation.tryParse(preview.variantKey);
      Enchantment enchantment = id == null || Minecraft.getInstance().level == null
         ? null
         : Minecraft.getInstance().level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).get(id);
      if (enchantment != null) {
         return enchantment.description().getString();
      } else {
         String level = tetraInsight$formatLevel(preview.level);
         String suffix = " " + level;
         return preview.variantName.endsWith(suffix) ? preview.variantName.substring(0, preview.variantName.length() - suffix.length()) : preview.variantName;
      }
   }

   @Unique
   private static String tetraInsight$formatLevel(int level) {
      return level >= 1 && level <= 10 ? Component.translatable("enchantment.level." + level).getString() : Integer.toString(level);
   }
}
