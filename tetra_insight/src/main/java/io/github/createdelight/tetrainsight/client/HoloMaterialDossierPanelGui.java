package io.github.createdelight.tetrainsight.client;

import io.github.createdelight.tetrainsight.integration.tetra.MaterialInsightIndex;
import io.github.createdelight.tetrainsight.integration.tetra.MaterialUsageHierarchyResolver;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialImprovementUsageSnapshot;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialItemUsageSnapshot;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialModuleUsageSnapshot;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialProfileSnapshot;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialStatPreviewSnapshot;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialUsageNavigationSnapshot;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialUsageTreeSnapshot;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import se.mickelus.mutil.gui.GuiAttachment;
import se.mickelus.mutil.gui.GuiClickable;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiItem;
import se.mickelus.mutil.gui.GuiRect;
import se.mickelus.mutil.gui.GuiStringOutline;
import se.mickelus.mutil.gui.GuiItem.CountMode;
import se.mickelus.mutil.gui.animation.Applier;
import se.mickelus.mutil.gui.animation.KeyframeAnimation;
import se.mickelus.mutil.gui.animation.Applier.Opacity;
import se.mickelus.mutil.gui.animation.Applier.TranslateX;
import se.mickelus.mutil.gui.animation.Applier.TranslateY;
import se.mickelus.tetra.gui.ZOffsetGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.HoloGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloSchematicListItemGui;
import se.mickelus.tetra.module.SchematicRegistry;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;

public final class HoloMaterialDossierPanelGui extends ZOffsetGui {
   private static final int HEADER_HEIGHT = 19;
   private static final int CONTENT_MARGIN = 7;
   private static final int ROW_HEIGHT = 16;
   private static final int SCROLL_STEP = 2;
   private static final int STATS_RESERVED_HEIGHT = 64;
   private static final int OPEN_DELAY = 120;
   private static final int OPEN_DURATION = 80;
   private static final int CLOSE_DURATION = 60;
   private static final int PAGE_EXIT_DURATION = 45;
   private static final int PAGE_ENTER_DURATION = 65;
   private static final int TREE_INDENT = 18;
   private static final int ITEM_FOLD_X = 18;
   private static final int ITEM_LABEL_X = 36;
   private static final int SLOT_FOLD_X = 36;
   private static final int SLOT_LABEL_X = 54;
   private static final int MODULE_FOLD_X = 54;
   private static final int MODULE_LINK_X = 68;
   private static final int IMPROVEMENT_LINK_X = 86;
   private static final int COLOR_PRIMARY = 16777215;
   private static final int COLOR_SECONDARY = 11184810;
   private static final int COLOR_MUTED = 7829367;
   private static final int COLOR_DIVIDER = 4473924;
   private final int panelWidth;
   private final int panelHeight;
   private final int panelX;
   private final int panelY;
   private final int contentWidth;
   private final int contentHeight;
   private final int usageListHeight;
   private final int visibleUsageRows;
   private final GuiStringOutline title;
   private final HoloSortPageControls definitionControls;
   private final HoloMaterialDossierPanelGui.TextButton collapseAllButton;
   private final HoloMaterialDossierPanelGui.TextButton expandAllButton;
   private final HoloMaterialDossierPanelGui.TabButton materialTab;
   private final HoloMaterialDossierPanelGui.TabButton usageTab;
   private final GuiElement pageContent;
   private final HoloMaterialDossierPanelGui.ComponentLinesGui materialContent;
   private final GuiElement usageContent;
   private final GuiRect statsDivider;
   private final GuiStringOutline statsTitle;
   private final GuiStringOutline statsHint;
   private final HoloStatsGui statsGui;
   private final GuiRect scrollTrack;
   private final GuiRect scrollThumb;
   private final Consumer<Boolean> onVisibilityChanged;
   private final Set<String> collapsedItems = new HashSet<>();
   private final Set<String> collapsedSlots = new HashSet<>();
   private final Set<String> collapsedModules = new HashSet<>();
   private MaterialProfileSnapshot profile;
   private ItemStack specialStack = ItemStack.EMPTY;
   private boolean specialOnly;
   private MaterialUsageTreeSnapshot usageTree;
   private MaterialUsageTreeSnapshot specialUsageTree;
   private List<FormattedCharSequence> materialLines = List.of();
   private List<HoloMaterialDossierPanelGui.UsageRow> usageRows = List.of();
   private boolean usageResolved;
   private boolean statsAvailable;
   private boolean closing;
   private boolean pageTransitioning;
   private HoloMaterialDossierPanelGui.Page pageType = HoloMaterialDossierPanelGui.Page.MATERIAL;
   private int usageScroll;
   private KeyframeAnimation panelAnimation;
   private KeyframeAnimation pageAnimation;

   public HoloMaterialDossierPanelGui(int x, int y, int width, int height, Consumer<Boolean> onVisibilityChanged) {
      super(x, y, 240.0);
      this.panelX = x;
      this.panelY = y;
      this.panelWidth = width;
      this.panelHeight = height;
      this.contentWidth = width - 14 - 4;
      this.contentHeight = height - 19 - 7;
      this.usageListHeight = Math.max(16, this.contentHeight - 64);
      this.visibleUsageRows = Math.max(1, this.usageListHeight / 16);
      this.onVisibilityChanged = onVisibilityChanged;
      this.setWidth(width);
      this.setHeight(height);
      GuiRect backdrop = new GuiRect(0, 0, width, height, 0);
      backdrop.setOpacity(0.97F);
      this.addChild(backdrop);
      this.addCornerStrokes();
      this.title = new GuiStringOutline(6, 4, "");
      this.addChild(this.title);
      this.definitionControls = new HoloSortPageControls(() -> this.moveDefinition(-1), () -> this.moveDefinition(1));
      this.definitionControls.setX(Math.min(width - 170, Math.max(92, width / 2 - 58)));
      this.definitionControls.setY(3);
      this.addChild(this.definitionControls);
      this.collapseAllButton = new HoloMaterialDossierPanelGui.TextButton(
         width - 148, 3, "[-]", () -> this.setAllBranchesCollapsed(true), Component.translatable("tetra_insight.material.dossier.collapse_all")
      );
      this.expandAllButton = new HoloMaterialDossierPanelGui.TextButton(
         width - 128, 3, "[+]", () -> this.setAllBranchesCollapsed(false), Component.translatable("tetra_insight.material.dossier.expand_all")
      );
      this.collapseAllButton.setVisible(false);
      this.expandAllButton.setVisible(false);
      this.addChild(this.collapseAllButton);
      this.addChild(this.expandAllButton);
      this.materialTab = new HoloMaterialDossierPanelGui.TabButton(
         width - 108, 3, "tetra_insight.material.dossier.tab.material", () -> this.setPageType(HoloMaterialDossierPanelGui.Page.MATERIAL)
      );
      this.usageTab = new HoloMaterialDossierPanelGui.TabButton(
         width - 60, 3, "tetra_insight.material.dossier.tab.usage", () -> this.setPageType(HoloMaterialDossierPanelGui.Page.USAGE)
      );
      this.addChild(this.materialTab);
      this.addChild(this.usageTab);
      this.addChild(new HoloMaterialDossierPanelGui.TextButton(width - 12, 3, "x", this::close));
      this.pageContent = new GuiElement(0, 0, width, height);
      this.addChild(this.pageContent);
      this.materialContent = new HoloMaterialDossierPanelGui.ComponentLinesGui(7, 19, this.contentWidth, this.contentHeight);
      this.pageContent.addChild(this.materialContent);
      this.usageContent = new GuiElement(7, 19, this.contentWidth, this.usageListHeight);
      this.pageContent.addChild(this.usageContent);
      int statsY = 19 + this.usageListHeight;
      this.statsDivider = new GuiRect(7, statsY, this.contentWidth, 1, 4473924);
      this.statsDivider.setVisible(false);
      this.pageContent.addChild(this.statsDivider);
      this.statsTitle = new GuiStringOutline(7, statsY + 3, "");
      this.statsTitle.setColor(11184810);
      this.statsTitle.setVisible(false);
      this.pageContent.addChild(this.statsTitle);
      this.statsHint = new GuiStringOutline(7, statsY + 18, Component.translatable("tetra_insight.material.dossier.stats_hint").getString());
      this.statsHint.setColor(7829367);
      this.statsHint.setVisible(false);
      this.pageContent.addChild(this.statsHint);
      this.statsGui = new HoloStatsGui(0, statsY + 13);
      ((HoloStatsLayoutAccess)this.statsGui).tetraInsight$setGridLayout(4, 84);
      this.statsGui.setVisible(false);
      this.pageContent.addChild(this.statsGui);
      this.scrollTrack = new GuiRect(width - 4, 19, 1, this.usageListHeight, 3355443);
      this.scrollThumb = new GuiRect(width - 5, 19, 3, 12, 11184810);
      this.pageContent.addChild(this.scrollTrack);
      this.pageContent.addChild(this.scrollThumb);
      this.setVisible(false);
   }

   public void update(MaterialProfileSnapshot profile) {
      boolean changed = this.specialOnly || this.profile == null || profile == null || !this.profile.materialKey().equals(profile.materialKey());
      this.specialOnly = false;
      this.specialStack = ItemStack.EMPTY;
      this.profile = profile;
      if (profile == null) {
         this.closeImmediately();
      } else {
         this.definitionControls.setVisible(true);
         this.materialTab.setVisible(true);
         Font font = Minecraft.getInstance().font;
         int titleWidth = Math.max(54, this.definitionControls.getX() - 10);
         this.title.setString(font.plainSubstrByWidth(MaterialInsightText.materialName(profile).getString(), titleWidth));
         MaterialDossierSession.DefinitionPage definitionPage = MaterialDossierSession.pageFor(profile.materialKey());
         this.definitionControls.update(58, definitionPage.index() + 1, definitionPage.total());
         if (changed) {
            this.usageResolved = false;
            this.usageTree = null;
            this.specialUsageTree = null;
            this.usageRows = List.of();
            this.usageScroll = 0;
            this.collapsedItems.clear();
            this.collapsedSlots.clear();
            this.collapsedModules.clear();
         }

         this.rebuildContent();
         if (MaterialDossierSession.consumeAutoOpen(profile.materialKey())) {
            this.pageType = HoloMaterialDossierPanelGui.Page.MATERIAL;
            this.usageScroll = 0;
            this.open();
         }
      }
   }

   public void updateSpecial(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         boolean changed = !this.specialOnly || !sameSpecialStack(this.specialStack, stack);
         this.profile = null;
         this.specialOnly = true;
         this.specialStack = stack.copy();
         this.pageType = HoloMaterialDossierPanelGui.Page.USAGE;
         this.definitionControls.setVisible(false);
         this.materialTab.setVisible(false);
         this.usageTab.setVisible(true);
         Font font = Minecraft.getInstance().font;
         int titleWidth = Math.max(54, this.usageTab.getX() - 10);
         this.title.setString(font.plainSubstrByWidth(stack.getHoverName().getString(), titleWidth));
         if (changed) {
            this.usageResolved = false;
            this.usageTree = null;
            this.specialUsageTree = null;
            this.usageRows = List.of();
            this.usageScroll = 0;
            this.collapsedItems.clear();
            this.collapsedSlots.clear();
            this.collapsedModules.clear();
         }

         this.rebuildContent();
      } else {
         this.reset();
      }
   }

   public void open() {
      if ((this.profile != null || this.specialOnly) && !this.isVisible()) {
         this.closing = false;
         this.setVisible(true);
         this.rebuildContent();
         this.onVisibilityChanged.accept(true);
         this.animateOpen();
      }
   }

   public void toggle() {
      if (!this.closing && !this.isAnimating()) {
         if (this.isVisible()) {
            this.close();
         } else {
            this.open();
         }
      }
   }

   public void close() {
      if (this.isVisible() && !this.closing) {
         this.closing = true;
         this.stopPageAnimation();
         this.resetPanelTransform();
         this.panelAnimation = new KeyframeAnimation(60, this)
            .applyTo(new Applier[]{new Opacity(1.0F, 0.0F), new TranslateY((float)this.panelY, (float)this.panelY + 2.0F)})
            .onStop(completed -> {
               this.closing = false;
               if (completed) {
                  this.finishClose();
               } else {
                  this.resetPanelTransform();
               }
            });
         this.panelAnimation.start();
      }
   }

   public void closeImmediately() {
      boolean wasVisible = this.isVisible();
      this.stopPanelAnimation();
      this.stopPageAnimation();
      this.closing = false;
      this.setVisible(false);
      this.resetPanelTransform();
      this.resetPageContentTransform();
      MaterialDossierSession.cancelAutoOpen();
      if (wasVisible) {
         this.onVisibilityChanged.accept(false);
      }
   }

   public void reset() {
      this.closeImmediately();
      this.profile = null;
      this.specialStack = ItemStack.EMPTY;
      this.specialOnly = false;
      this.usageTree = null;
      this.specialUsageTree = null;
      this.materialLines = List.of();
      this.usageRows = List.of();
      this.usageResolved = false;
      this.pageType = HoloMaterialDossierPanelGui.Page.MATERIAL;
      this.usageScroll = 0;
      this.collapsedItems.clear();
      this.collapsedSlots.clear();
      this.collapsedModules.clear();
      this.clearStats();
   }

   public boolean onMouseClick(int mouseX, int mouseY, int button) {
      if (!this.isVisible()) {
         return false;
      } else if (this.isAnimating()) {
         return true;
      } else {
         super.onMouseClick(mouseX, mouseY, button);
         return true;
      }
   }

   public boolean onMouseScroll(double mouseX, double mouseY, double amount) {
      if (!this.isVisible()) {
         return false;
      } else if (this.isAnimating()) {
         return true;
      } else {
         if (this.pageType == HoloMaterialDossierPanelGui.Page.USAGE && amount != 0.0) {
            if (this.statsGui.isVisible() && this.statsGui.hasFocus() && this.statsGui.onMouseScroll(mouseX, mouseY, amount)) {
               return true;
            }

            this.scrollUsage(amount < 0.0 ? 2 : -2);
         }

         return true;
      }
   }

   private void moveDefinition(int offset) {
      MaterialDossierSession.move(offset)
         .ifPresent(
            next -> this.animateContentSwap(
                  Integer.signum(offset), () -> ((HoloMaterialNavigationAccess)HoloGui.getInstance()).tetraInsight$navigateMaterial(next.materialKey())
               )
         );
   }

   private void setPageType(HoloMaterialDossierPanelGui.Page pageType) {
      if (this.pageType != pageType && !this.pageTransitioning) {
         int direction = Integer.compare(pageType.ordinal(), this.pageType.ordinal());
         this.animateContentSwap(direction, () -> {
            this.pageType = pageType;
            this.rebuildContent();
         });
      }
   }

   private void rebuildContent() {
      if (!this.specialOnly && this.profile == null) {
         this.materialLines = List.of();
         this.usageTree = null;
         this.specialUsageTree = null;
         this.usageRows = List.of();
         this.refreshContent();
      } else {
         if (this.specialOnly) {
            this.pageType = HoloMaterialDossierPanelGui.Page.USAGE;
         }

         if (this.pageType == HoloMaterialDossierPanelGui.Page.MATERIAL) {
            this.materialLines = this.wrap(materialLines(this.profile));
         } else if (!this.usageResolved) {
            this.usageTree = this.specialOnly ? new MaterialUsageTreeSnapshot(List.of()) : MaterialUsageHierarchyResolver.resolve(this.profile);
            this.specialUsageTree = MaterialUsageHierarchyResolver.resolveSpecial(this.specialOnly ? this.specialStack : MaterialDossierSession.sourceStack());
            this.usageResolved = true;
            this.collapseAllBranchesByDefault();
            this.rebuildUsageRows();
         }

         this.materialTab.setActive(this.pageType == HoloMaterialDossierPanelGui.Page.MATERIAL);
         this.usageTab.setActive(this.pageType == HoloMaterialDossierPanelGui.Page.USAGE);
         this.refreshContent();
      }
   }

   private static List<Component> materialLines(MaterialProfileSnapshot profile) {
      List<Component> result = new ArrayList<>();
      result.add(
         Component.translatable(
               "tetra_insight.material.dossier.category",
               new Object[]{MaterialInsightText.categoryName(profile), MaterialInsightIndex.usageCount(profile.materialKey())}
            )
            .withStyle(ChatFormatting.WHITE)
      );
      result.add(MaterialInsightText.tendency(profile));
      result.add(
         Component.translatable(
               "tetra_insight.material.tooltip.axes",
               new Object[]{
                  MaterialInsightText.number(profile.primary()),
                  MaterialInsightText.number(profile.secondary()),
                  MaterialInsightText.number(profile.tertiary())
               }
            )
            .withStyle(ChatFormatting.GRAY)
      );
      result.add(
         Component.translatable(
               "tetra_insight.material.tooltip.capacity",
               new Object[]{
                  MaterialInsightText.number(profile.durability()),
                  MaterialInsightText.number(profile.integrityGain()),
                  MaterialInsightText.number(profile.integrityCost()),
                  profile.magicCapacity()
               }
            )
            .withStyle(ChatFormatting.GRAY)
      );
      result.add(
         Component.translatable("tetra_insight.material.dossier.tools", new Object[]{profile.toolLevel(), MaterialInsightText.number(profile.toolEfficiency())})
            .withStyle(ChatFormatting.GRAY)
      );
      result.add(
         Component.translatable(
               "tetra_insight.material.tooltip.intrinsic",
               new Object[]{profile.attributeCount(), profile.effectCount(), profile.aspectCount(), profile.featureCount(), profile.improvementCount()}
            )
            .withStyle(ChatFormatting.DARK_GRAY)
      );
      if (profile.hiddenInGlobalMaterialBrowser()) {
         result.add(
            Component.translatable("tetra_insight.material.dossier.hidden").withStyle(new ChatFormatting[]{ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC})
         );
      }

      return List.copyOf(result);
   }

   private void rebuildUsageRows() {
      boolean hasRegular = this.usageTree != null && !this.usageTree.items().isEmpty();
      boolean hasSpecial = this.specialUsageTree != null && !this.specialUsageTree.items().isEmpty();
      if (!hasRegular && !hasSpecial) {
         this.clearStats();
         this.usageRows = List.of(HoloMaterialDossierPanelGui.UsageRow.message(Component.translatable("tetra_insight.material.dossier.no_usages").getString()));
         this.usageScroll = 0;
         this.refreshVisibleUsageRows();
      } else {
         List<HoloMaterialDossierPanelGui.UsageRow> rows = new ArrayList<>();
         if (hasSpecial && hasRegular) {
            rows.add(HoloMaterialDossierPanelGui.UsageRow.section(Component.translatable("tetra_insight.material.dossier.section.regular").getString(), false));
         }

         if (hasRegular) {
            this.appendUsageTreeRows(rows, this.usageTree, "regular|");
         }

         if (hasSpecial) {
            rows.add(HoloMaterialDossierPanelGui.UsageRow.section(Component.translatable("tetra_insight.material.dossier.section.special").getString(), true));
            this.appendUsageTreeRows(rows, this.specialUsageTree, "special|");
         }

         this.usageRows = List.copyOf(rows);
         rows.stream().filter(row -> row.statPreview() != null).findFirst().ifPresentOrElse(this::showStats, this::clearStats);
         this.usageScroll = Math.min(this.usageScroll, this.maxUsageScroll());
         this.refreshVisibleUsageRows();
      }
   }

   private void appendUsageTreeRows(List<HoloMaterialDossierPanelGui.UsageRow> rows, MaterialUsageTreeSnapshot tree, String keyPrefix) {
      for (MaterialItemUsageSnapshot item : tree.items()) {
         String itemKey = keyPrefix + item.itemId();
         boolean itemCollapsed = this.collapsedItems.contains(itemKey);
         rows.add(HoloMaterialDossierPanelGui.UsageRow.item(item, itemKey, itemCollapsed));
         if (!itemCollapsed) {
            Map<String, List<MaterialModuleUsageSnapshot>> slots = new LinkedHashMap<>();

            for (MaterialModuleUsageSnapshot module : item.modules()) {
               slots.computeIfAbsent(module.navigation().slot(), ignored -> new ArrayList<>()).add(module);
            }

            for (Entry<String, List<MaterialModuleUsageSnapshot>> entry : slots.entrySet()) {
               List<MaterialModuleUsageSnapshot> modules = entry.getValue();
               String slotKey = itemKey + "|" + entry.getKey();
               boolean slotCollapsed = this.collapsedSlots.contains(slotKey);
               rows.add(HoloMaterialDossierPanelGui.UsageRow.slot(modules.get(0).slotName(), slotKey, slotCollapsed));
               if (!slotCollapsed) {
                  for (MaterialModuleUsageSnapshot module : modules) {
                     String moduleKey = slotKey + "|" + module.navigation().schematicKey();
                     boolean hasImprovements = !module.improvements().isEmpty();
                     boolean moduleCollapsed = hasImprovements && this.collapsedModules.contains(moduleKey);
                     rows.add(HoloMaterialDossierPanelGui.UsageRow.module(module, moduleKey, moduleCollapsed, hasImprovements));
                     if (!moduleCollapsed) {
                        for (MaterialImprovementUsageSnapshot improvement : module.improvements()) {
                           rows.add(HoloMaterialDossierPanelGui.UsageRow.improvement(improvement));
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private List<FormattedCharSequence> wrap(List<Component> components) {
      Font font = Minecraft.getInstance().font;
      List<FormattedCharSequence> result = new ArrayList<>();

      for (Component component : components) {
         if (component.getString().isEmpty()) {
            result.add(FormattedCharSequence.EMPTY);
         } else {
            result.addAll(font.split(component, this.contentWidth));
         }
      }

      if (result.isEmpty()) {
         result.add(FormattedCharSequence.EMPTY);
      }

      return List.copyOf(result);
   }

   private void scrollUsage(int offset) {
      int next = Math.max(0, Math.min(this.maxUsageScroll(), this.usageScroll + offset));
      if (next != this.usageScroll) {
         this.usageScroll = next;
         this.refreshVisibleUsageRows();
      }
   }

   private int maxUsageScroll() {
      return Math.max(0, this.usageRows.size() - this.visibleUsageRows);
   }

   private void toggleBranch(HoloMaterialDossierPanelGui.UsageRow row) {
      Set<String> target = switch (row.type()) {
         case ITEM -> this.collapsedItems;
         case SLOT -> this.collapsedSlots;
         case MODULE -> this.collapsedModules;
         default -> null;
      };
      if (target != null && row.hasChildren()) {
         if (!target.add(row.collapseKey())) {
            target.remove(row.collapseKey());
         }

         this.rebuildUsageRows();
      }
   }

   private void setAllBranchesCollapsed(boolean collapsed) {
      this.collapsedItems.clear();
      this.collapsedSlots.clear();
      this.collapsedModules.clear();
      if (collapsed) {
         this.collectCollapsedBranches(this.usageTree, "regular|");
         this.collectCollapsedBranches(this.specialUsageTree, "special|");
      }

      this.usageScroll = 0;
      this.rebuildUsageRows();
   }

   private void collapseAllBranchesByDefault() {
      this.collapsedItems.clear();
      this.collapsedSlots.clear();
      this.collapsedModules.clear();
      this.collectCollapsedBranches(this.usageTree, "regular|");
      this.collectCollapsedBranches(this.specialUsageTree, "special|");
      this.usageScroll = 0;
   }

   private void collectCollapsedBranches(MaterialUsageTreeSnapshot tree, String keyPrefix) {
      if (tree != null) {
         for (MaterialItemUsageSnapshot item : tree.items()) {
            String itemKey = keyPrefix + item.itemId();
            this.collapsedItems.add(itemKey);

            for (MaterialModuleUsageSnapshot module : item.modules()) {
               String slotKey = itemKey + "|" + module.navigation().slot();
               this.collapsedSlots.add(slotKey);
               if (!module.improvements().isEmpty()) {
                  this.collapsedModules.add(slotKey + "|" + module.navigation().schematicKey());
               }
            }
         }
      }
   }

   private void refreshContent() {
      boolean usagePage = this.pageType == HoloMaterialDossierPanelGui.Page.USAGE;
      this.definitionControls.setVisible(!this.specialOnly);
      this.materialTab.setVisible(!this.specialOnly);
      this.usageTab.setVisible(true);
      this.collapseAllButton.setVisible(usagePage);
      this.expandAllButton.setVisible(usagePage);
      this.materialContent.setVisible(this.pageType == HoloMaterialDossierPanelGui.Page.MATERIAL);
      this.usageContent.setVisible(usagePage);
      this.refreshStatsState();
      if (this.pageType == HoloMaterialDossierPanelGui.Page.MATERIAL) {
         this.materialContent.update(this.materialLines);
      } else {
         this.refreshVisibleUsageRows();
      }

      this.updateScrollBar();
   }

   private void refreshVisibleUsageRows() {
      if (this.usageContent != null) {
         this.usageContent.clearChildren();
         int to = Math.min(this.usageRows.size(), this.usageScroll + this.visibleUsageRows);

         for (int index = this.usageScroll; index < to; index++) {
            this.usageContent.addChild(this.createUsageRow(this.usageRows.get(index), (index - this.usageScroll) * 16));
         }

         this.updateScrollBar();
      }
   }

   private void updateScrollBar() {
      if (this.scrollTrack != null && this.scrollThumb != null) {
         boolean visible = this.pageType == HoloMaterialDossierPanelGui.Page.USAGE && this.usageRows.size() > this.visibleUsageRows;
         this.scrollTrack.setVisible(visible);
         this.scrollThumb.setVisible(visible);
         if (visible) {
            int thumbHeight = Math.max(10, this.usageListHeight * this.visibleUsageRows / this.usageRows.size());
            int travel = this.usageListHeight - thumbHeight;
            int thumbY = 19 + (this.maxUsageScroll() == 0 ? 0 : travel * this.usageScroll / this.maxUsageScroll());
            this.scrollThumb.setY(thumbY);
            this.scrollThumb.setHeight(thumbHeight);
         }
      }
   }

   private static boolean sameSpecialStack(ItemStack left, ItemStack right) {
      return left != null && right != null && !left.isEmpty() && !right.isEmpty() && ItemStack.isSameItemSameComponents(left, right);
   }

   private GuiElement createUsageRow(HoloMaterialDossierPanelGui.UsageRow row, int y) {
      return (GuiElement)(switch (row.type()) {
         case ITEM -> new HoloMaterialDossierPanelGui.UsageItemRowGui(0, y, this.contentWidth, row, () -> this.toggleBranch(row));
         case SLOT -> new HoloMaterialDossierPanelGui.UsageSlotRowGui(0, y, this.contentWidth, row, () -> this.toggleBranch(row));
         case MODULE -> new HoloMaterialDossierPanelGui.UsageModuleRowGui(0, y, this.contentWidth, row, () -> this.toggleBranch(row), this::showStats);
         case IMPROVEMENT -> new HoloMaterialDossierPanelGui.UsageLinkRowGui(
         86, y + 1, this.contentWidth - 86, row, "tetra_insight.material.dossier.node.improvement", this::showStats
      );
         case SECTION, SPECIAL_SECTION -> new HoloMaterialDossierPanelGui.UsageSectionRowGui(0, y, this.contentWidth, row);
         case MESSAGE -> new HoloMaterialDossierPanelGui.UsageMessageRowGui(0, y, this.contentWidth, row.name());
      });
   }

   private void addCornerStrokes() {
      this.addChild(new GuiRect(1, 1, 6, 1, 16777215));
      this.addChild((GuiRect)new GuiRect(-1, 1, 6, 1, 16777215).setAttachment(GuiAttachment.topRight));
      this.addChild((GuiRect)new GuiRect(-1, -1, 6, 1, 16777215).setAttachment(GuiAttachment.bottomRight));
      this.addChild((GuiRect)new GuiRect(1, -1, 6, 1, 16777215).setAttachment(GuiAttachment.bottomLeft));
   }

   private void showStats(HoloMaterialDossierPanelGui.UsageRow row) {
      MaterialStatPreviewSnapshot preview = row.statPreview();
      if (preview != null && Minecraft.getInstance().player != null) {
         this.statsTitle.setString(Component.translatable("tetra_insight.material.dossier.stats", new Object[]{row.name()}).getString());
         this.statsAvailable = true;
         this.statsGui.update(preview.currentStack(), preview.previewStack(), null, null, Minecraft.getInstance().player);
         ((HoloStatsComparisonAccess)this.statsGui).tetraInsight$setComparisonMode(ImprovementComparisonMode.NONE);
         this.refreshStatsState();
      }
   }

   private void clearStats() {
      if (this.statsTitle != null) {
         this.statsAvailable = false;
         this.statsTitle.setString(Component.translatable("tetra_insight.material.dossier.stats_idle").getString());
      }

      if (this.statsGui != null) {
         this.statsGui.setVisible(false);
      }

      this.refreshStatsState();
   }

   private void animateOpen() {
      this.stopPanelAnimation();
      this.resetPanelTransform();
      this.panelAnimation = new KeyframeAnimation(80, this)
         .applyTo(new Applier[]{new Opacity(0.0F, 1.0F), new TranslateY((float)this.panelY + 2.0F, (float)this.panelY)})
         .withDelay(120)
         .onStop(completed -> {
            if (completed) {
               this.resetPanelTransform();
            }
         });
      this.panelAnimation.start();
   }

   private void animateContentSwap(int direction, Runnable swap) {
      if (!this.pageTransitioning) {
         this.pageTransitioning = true;
         this.resetPageContentTransform();
         int exitOffset = direction == 0 ? 0 : -direction * 2;
         this.pageAnimation = new KeyframeAnimation(45, this.pageContent)
            .applyTo(new Applier[]{new Opacity(1.0F, 0.0F), new TranslateX(0.0F, (float)exitOffset)})
            .onStop(
               completed -> {
                  if (!completed) {
                     this.pageTransitioning = false;
                     this.resetPageContentTransform();
                  } else {
                     swap.run();
                     int enterOffset = direction == 0 ? 0 : direction * 2;
                     this.pageAnimation = new KeyframeAnimation(65, this.pageContent)
                        .applyTo(new Applier[]{new Opacity(0.0F, 1.0F), new TranslateX((float)enterOffset, 0.0F)})
                        .onStop(entered -> {
                           this.pageTransitioning = false;
                           this.resetPageContentTransform();
                        });
                     this.pageAnimation.start();
                  }
               }
            );
         this.pageAnimation.start();
      }
   }

   private void finishClose() {
      this.setVisible(false);
      this.resetPanelTransform();
      MaterialDossierSession.cancelAutoOpen();
      this.onVisibilityChanged.accept(false);
   }

   private boolean isAnimating() {
      return this.panelAnimation != null && this.panelAnimation.isActive() || this.pageTransitioning;
   }

   private void stopPanelAnimation() {
      if (this.panelAnimation != null && this.panelAnimation.isActive()) {
         this.panelAnimation.stop();
      }

      this.panelAnimation = null;
   }

   private void stopPageAnimation() {
      if (this.pageAnimation != null && this.pageAnimation.isActive()) {
         this.pageAnimation.stop();
      }

      this.pageAnimation = null;
      this.pageTransitioning = false;
      this.resetPageContentTransform();
   }

   private void resetPanelTransform() {
      this.setX(this.panelX);
      this.setY(this.panelY);
      this.setOpacity(1.0F);
   }

   private void resetPageContentTransform() {
      this.pageContent.setX(0);
      this.pageContent.setOpacity(1.0F);
   }

   private void refreshStatsState() {
      if (this.statsTitle != null && this.statsHint != null && this.statsDivider != null && this.statsGui != null) {
         boolean usagePage = this.pageType == HoloMaterialDossierPanelGui.Page.USAGE;
         boolean showArea = usagePage && (this.statsAvailable || this.hasStatCandidates());
         if (!this.statsAvailable) {
            this.statsTitle.setString(Component.translatable("tetra_insight.material.dossier.stats_idle").getString());
         }

         this.statsDivider.setVisible(showArea);
         this.statsTitle.setVisible(showArea);
         this.statsHint.setVisible(showArea && !this.statsAvailable);
         this.statsGui.setVisible(usagePage && this.statsAvailable);
      }
   }

   private boolean hasStatCandidates() {
      return hasStatCandidates(this.usageTree) || hasStatCandidates(this.specialUsageTree);
   }

   private static boolean hasStatCandidates(MaterialUsageTreeSnapshot tree) {
      if (tree == null) {
         return false;
      } else {
         for (MaterialItemUsageSnapshot item : tree.items()) {
            for (MaterialModuleUsageSnapshot module : item.modules()) {
               if (module.statPreview() != null) {
                  return true;
               }

               for (MaterialImprovementUsageSnapshot improvement : module.improvements()) {
                  if (improvement.statPreview() != null) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   private static final class ComponentLinesGui extends GuiElement {
      private List<FormattedCharSequence> lines = List.of();

      private ComponentLinesGui(int x, int y, int width, int height) {
         super(x, y, width, height);
      }

      private void update(List<FormattedCharSequence> lines) {
         this.lines = List.copyOf(lines);
      }

      protected void drawChildren(GuiGraphics graphics, int x, int y, int mouseX, int mouseY, int guiLeft, int guiTop, float partialTicks) {
         Font font = Minecraft.getInstance().font;

         for (int index = 0; index < this.lines.size(); index++) {
            graphics.drawString(font, this.lines.get(index), x, y + index * 9, 16777215, true);
         }

         super.drawChildren(graphics, x, y, mouseX, mouseY, guiLeft, guiTop, partialTicks);
      }
   }

   private static enum Page {
      MATERIAL,
      USAGE;
   }

   private static final class TabButton extends HoloMaterialDossierPanelGui.TextButton {
      private boolean active;

      private TabButton(int x, int y, String translationKey, Runnable onClick) {
         super(x, y, Component.translatable(translationKey).getString(), onClick);
      }

      private void setActive(boolean active) {
         this.active = active;
         super.label.setColor(active ? 16777215 : 11184810);
      }

      @Override
      protected void onBlur() {
         super.label.setColor(this.active ? 16777215 : 11184810);
      }
   }

   private static class TextButton extends GuiClickable {
      private final GuiStringOutline label;
      private final Component tooltip;

      private TextButton(int x, int y, String text, Runnable onClick) {
         this(x, y, text, onClick, null);
      }

      private TextButton(int x, int y, String text, Runnable onClick, Component tooltip) {
         super(x, y, Math.max(9, Minecraft.getInstance().font.width(text) + 2), 9, onClick);
         this.tooltip = tooltip;
         this.label = new GuiStringOutline(1, 0, text);
         this.label.setColor(11184810);
         this.addChild(this.label);
      }

      public List<Component> getTooltipLines() {
         return this.hasFocus() && this.tooltip != null ? List.of(this.tooltip) : null;
      }

      protected void onFocus() {
         this.label.setColor(16777215);
      }

      protected void onBlur() {
         this.label.setColor(11184810);
      }
   }

   private static final class UsageItemRowGui extends GuiClickable {
      private final GuiStringOutline fold;
      private final GuiStringOutline label;

      private UsageItemRowGui(int x, int y, int width, HoloMaterialDossierPanelGui.UsageRow row, Runnable onToggle) {
         super(x, y, width, 16, onToggle);
         this.addChild(new GuiItem(0, 0).setItem(row.itemStack()).setTooltip(true).setCountVisibility(CountMode.never));
         this.fold = new GuiStringOutline(18, 4, row.collapsed() ? "[+]" : "[-]");
         this.label = new GuiStringOutline(36, 4, Minecraft.getInstance().font.plainSubstrByWidth(row.name(), width - 36 - 2));
         this.fold.setColor(11184810);
         this.label.setColor(16777215);
         this.addChild(this.fold);
         this.addChild(this.label);
      }

      protected void onFocus() {
         this.fold.setColor(16777215);
         this.label.setColor(16777215);
      }

      protected void onBlur() {
         this.fold.setColor(11184810);
         this.label.setColor(16777215);
      }
   }

   private static final class UsageLinkRowGui extends HoloSchematicListItemGui {
      private final HoloMaterialDossierPanelGui.UsageRow row;
      private final String typeKey;
      private final Consumer<HoloMaterialDossierPanelGui.UsageRow> onStatsFocus;

      private UsageLinkRowGui(
         int x, int y, int width, HoloMaterialDossierPanelGui.UsageRow row, String typeKey, Consumer<HoloMaterialDossierPanelGui.UsageRow> onStatsFocus
      ) {
         super(x, y, width, schematic(row), () -> MaterialUsageNavigator.open(row.navigation()));
         this.row = row;
         this.typeKey = typeKey;
         this.onStatsFocus = onStatsFocus;
      }

      protected void onFocus() {
         super.onFocus();
         if (this.row.statPreview() != null) {
            this.onStatsFocus.accept(this.row);
         }
      }

      protected void onBlur() {
         super.onBlur();
      }

      public List<Component> getTooltipLines() {
         return !this.hasFocus()
            ? null
            : List.of(
               Component.literal(this.row.name()),
               Component.translatable(this.typeKey).withStyle(ChatFormatting.GRAY),
               Component.translatable("tetra_insight.material.dossier.jump").withStyle(ChatFormatting.DARK_GRAY)
            );
      }

      private static UpgradeSchematic schematic(HoloMaterialDossierPanelGui.UsageRow row) {
         UpgradeSchematic schematic = SchematicRegistry.getSchematic(row.navigation().schematicKey());
         if (schematic == null) {
            throw new IllegalStateException("Missing Tetra schematic for material usage: " + row.navigation().schematicKey());
         } else {
            return schematic;
         }
      }
   }

   private static final class UsageMessageRowGui extends GuiElement {
      private UsageMessageRowGui(int x, int y, int width, String message) {
         super(x, y, width, 16);
         GuiStringOutline label = new GuiStringOutline(0, 4, message);
         label.setColor(7829367);
         this.addChild(label);
      }
   }

   private static final class UsageModuleRowGui extends GuiElement {
      private UsageModuleRowGui(
         int x, int y, int width, HoloMaterialDossierPanelGui.UsageRow row, Runnable onToggle, Consumer<HoloMaterialDossierPanelGui.UsageRow> onStatsFocus
      ) {
         super(x, y, width, 16);
         if (row.hasChildren()) {
            this.addChild(new HoloMaterialDossierPanelGui.TextButton(54, 4, row.collapsed() ? "+" : "-", onToggle));
         } else {
            GuiStringOutline branchEnd = new GuiStringOutline(57, 4, "·");
            branchEnd.setColor(7829367);
            this.addChild(branchEnd);
         }

         this.addChild(new HoloMaterialDossierPanelGui.UsageLinkRowGui(68, 1, width - 68, row, "tetra_insight.material.dossier.node.module", onStatsFocus));
      }
   }

   private static record UsageRow(
      HoloMaterialDossierPanelGui.UsageRowType type,
      String name,
      ItemStack itemStack,
      MaterialUsageNavigationSnapshot navigation,
      MaterialStatPreviewSnapshot statPreview,
      String collapseKey,
      boolean collapsed,
      boolean hasChildren
   ) {
      private static HoloMaterialDossierPanelGui.UsageRow item(MaterialItemUsageSnapshot item, String collapseKey, boolean collapsed) {
         return new HoloMaterialDossierPanelGui.UsageRow(
            HoloMaterialDossierPanelGui.UsageRowType.ITEM, item.name(), item.itemStack(), null, null, collapseKey, collapsed, true
         );
      }

      private static HoloMaterialDossierPanelGui.UsageRow module(MaterialModuleUsageSnapshot module, String collapseKey, boolean collapsed, boolean hasChildren) {
         return new HoloMaterialDossierPanelGui.UsageRow(
            HoloMaterialDossierPanelGui.UsageRowType.MODULE,
            module.name(),
            ItemStack.EMPTY,
            module.navigation(),
            module.statPreview(),
            collapseKey,
            collapsed,
            hasChildren
         );
      }

      private static HoloMaterialDossierPanelGui.UsageRow slot(String slotName, String collapseKey, boolean collapsed) {
         return new HoloMaterialDossierPanelGui.UsageRow(
            HoloMaterialDossierPanelGui.UsageRowType.SLOT, slotName.strip(), ItemStack.EMPTY, null, null, collapseKey, collapsed, true
         );
      }

      private static HoloMaterialDossierPanelGui.UsageRow improvement(MaterialImprovementUsageSnapshot improvement) {
         return new HoloMaterialDossierPanelGui.UsageRow(
            HoloMaterialDossierPanelGui.UsageRowType.IMPROVEMENT,
            improvement.name(),
            ItemStack.EMPTY,
            improvement.navigation(),
            improvement.statPreview(),
            "",
            false,
            false
         );
      }

      private static HoloMaterialDossierPanelGui.UsageRow message(String message) {
         return new HoloMaterialDossierPanelGui.UsageRow(
            HoloMaterialDossierPanelGui.UsageRowType.MESSAGE, message, ItemStack.EMPTY, null, null, "", false, false
         );
      }

      private static HoloMaterialDossierPanelGui.UsageRow section(String name, boolean special) {
         return new HoloMaterialDossierPanelGui.UsageRow(
            special ? HoloMaterialDossierPanelGui.UsageRowType.SPECIAL_SECTION : HoloMaterialDossierPanelGui.UsageRowType.SECTION,
            name,
            ItemStack.EMPTY,
            null,
            null,
            "",
            false,
            false
         );
      }
   }

   private static enum UsageRowType {
      ITEM,
      SLOT,
      MODULE,
      IMPROVEMENT,
      SECTION,
      SPECIAL_SECTION,
      MESSAGE;
   }

   private static final class UsageSectionRowGui extends GuiElement {
      private UsageSectionRowGui(int x, int y, int width, HoloMaterialDossierPanelGui.UsageRow row) {
         super(x, y, width, 16);
         GuiStringOutline label = new GuiStringOutline(0, 4, Minecraft.getInstance().font.plainSubstrByWidth(row.name(), width - 2));
         label.setColor(row.type() == HoloMaterialDossierPanelGui.UsageRowType.SPECIAL_SECTION ? 16777215 : 11184810);
         this.addChild(label);
         this.addChild(new GuiRect(0, 14, width, 1, row.type() == HoloMaterialDossierPanelGui.UsageRowType.SPECIAL_SECTION ? 4473924 : 3355443));
      }
   }

   private static final class UsageSlotRowGui extends GuiClickable {
      private final GuiStringOutline fold;
      private final GuiStringOutline label;

      private UsageSlotRowGui(int x, int y, int width, HoloMaterialDossierPanelGui.UsageRow row, Runnable onToggle) {
         super(x, y, width, 16, onToggle);
         this.fold = new GuiStringOutline(36, 4, row.collapsed() ? "[+]" : "[-]");
         this.label = new GuiStringOutline(54, 4, Minecraft.getInstance().font.plainSubstrByWidth(row.name(), width - 54 - 2));
         this.fold.setColor(7829367);
         this.label.setColor(11184810);
         this.addChild(this.fold);
         this.addChild(this.label);
      }

      protected void onFocus() {
         this.fold.setColor(16777215);
         this.label.setColor(16777215);
      }

      protected void onBlur() {
         this.fold.setColor(7829367);
         this.label.setColor(11184810);
      }
   }
}
