package io.github.createdelight.tetrainsight.mixin.tetra;

import io.github.createdelight.tetrainsight.client.HoloCraftMaterialNavigationAccess;
import io.github.createdelight.tetrainsight.client.HoloCraftSlotNavigationAccess;
import io.github.createdelight.tetrainsight.client.HoloCraftWorkingStackAccess;
import io.github.createdelight.tetrainsight.client.HoloHoningTargetAccess;
import io.github.createdelight.tetrainsight.client.HoloMaterialDossierLifecycleAccess;
import io.github.createdelight.tetrainsight.client.HoloMaterialDossierModalAccess;
import io.github.createdelight.tetrainsight.client.HoloMaterialSelectionAccess;
import io.github.createdelight.tetrainsight.client.HoloSchematicVariantNavigationAccess;
import io.github.createdelight.tetrainsight.client.HoloSpecialMaterialDossierAccess;
import io.github.createdelight.tetrainsight.client.HoloUsageNavigationAccess;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.dynamic.DynamicModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloCraftRootGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HolosphereCraftState;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HolosphereEntryData;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HolosphereEntryStore;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HolosphereCraftState.ItemState;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.material.HoloMaterialListGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloSchematicGui;
import se.mickelus.tetra.module.schematic.OutcomePreview;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;

@Mixin(
   value = {HoloCraftRootGui.class},
   remap = false
)
public abstract class HoloCraftRootGuiMixin
   implements HoloCraftSlotNavigationAccess,
   HoloCraftMaterialNavigationAccess,
   HoloMaterialDossierModalAccess,
   HoloMaterialDossierLifecycleAccess,
   HoloUsageNavigationAccess,
   HoloCraftWorkingStackAccess {
   @Shadow
   @Final
   private HoloSchematicGui schematicView;
   @Shadow
   @Final
   private HoloMaterialListGui materialsView;
   @Shadow
   @Final
   private HolosphereCraftState state;
   @Unique
   private boolean tetraInsight$useWorkingStackOverride;

   @Inject(
      method = {"openFromWorkbench"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$restoreSlotNavigation(IModularItem item, ItemStack itemStack, String slot, UpgradeSchematic schematic, CallbackInfo ci) {
      if (slot != null && schematic == null) {
         this.tetraInsight$openFromWorkbenchState(item, itemStack, slot, null);
      }
   }

   @Inject(
      method = {"openFromWorkbench"},
      at = {@At("HEAD")},
      remap = false
   )
   private void tetraInsight$forwardHoningTarget(IModularItem item, ItemStack itemStack, String slot, UpgradeSchematic schematic, CallbackInfo ci) {
      this.tetraInsight$applyWorkingStack(item, itemStack);
      ((HoloHoningTargetAccess)this.schematicView).tetraInsight$setHoningTarget(itemStack);
   }

   @Inject(
      method = {"onItemSelect"},
      at = {@At("HEAD")},
      remap = false
   )
   private void tetraInsight$resetWorkingStackOnItemSelection(String key, CallbackInfo ci) {
      if (key != null) {
         this.tetraInsight$resetWorkingStack(key);
      }
   }

   @Override
   public void tetraInsight$openSlot(IModularItem item, ItemStack itemStack, String slot) {
      ((HoloCraftRootGui)(Object)this).openFromWorkbench(item, itemStack, slot, null);
   }

   @Override
   public void tetraInsight$openMaterial(String materialKey) {
      this.state.onMaterialsSelect();
      ((HoloMaterialSelectionAccess)this.materialsView).tetraInsight$selectMaterial(materialKey);
   }

   @Override
   public void tetraInsight$openSpecialMaterial(ItemStack stack) {
      this.state.onMaterialsSelect();
      ((HoloSpecialMaterialDossierAccess)this.materialsView).tetraInsight$openSpecialMaterial(stack);
   }

   @Override
   public void tetraInsight$setMaterialDossierModal(boolean open) {
      ((HoloMaterialDossierModalAccess)this.materialsView).tetraInsight$setMaterialDossierModal(open);
   }

   @Override
   public boolean tetraInsight$isMaterialDossierModal() {
      return ((HoloMaterialDossierModalAccess)this.materialsView).tetraInsight$isMaterialDossierModal();
   }

   @Override
   public void tetraInsight$resetMaterialDossier() {
      ((HoloMaterialDossierLifecycleAccess)this.materialsView).tetraInsight$resetMaterialDossier();
   }

   @Override
   public void tetraInsight$resetWorkingStacks() {
      this.state.getItemState().keySet().forEach(this::tetraInsight$resetWorkingStack);
   }

   @Override
   public void tetraInsight$navigateSchematic(IModularItem item, ItemStack itemStack, String slot, UpgradeSchematic schematic) {
      this.tetraInsight$openWithWorkingStack(item, itemStack, slot, schematic);
   }

   @Override
   public void tetraInsight$navigateImprovement(
      IModularItem item, ItemStack itemStack, String slot, UpgradeSchematic parentSchematic, OutcomePreview parentPreview
   ) {
      this.tetraInsight$openWithWorkingStack(item, itemStack, slot, parentSchematic);
      ((HoloSchematicVariantNavigationAccess)this.schematicView).tetraInsight$openVariantImprovements(parentPreview);
   }

   @Unique
   private void tetraInsight$openWithWorkingStack(IModularItem item, ItemStack itemStack, String slot, UpgradeSchematic schematic) {
      boolean previousOverride = this.tetraInsight$useWorkingStackOverride;
      this.tetraInsight$useWorkingStackOverride = true;

      try {
         ((HoloCraftRootGui)(Object)this).openFromWorkbench(item, itemStack, slot, schematic);
      } finally {
         this.tetraInsight$useWorkingStackOverride = previousOverride;
      }
   }

   @Unique
   private void tetraInsight$applyWorkingStack(IModularItem item, ItemStack itemStack) {
      String key = tetraInsight$findHolosphereKey(item, itemStack);
      if (key != null) {
         if (this.tetraInsight$useWorkingStackOverride) {
            ItemState itemState = (ItemState)this.state.getItemState().get(key);
            if (itemState != null) {
               itemState.setWorkingStack(tetraInsight$copyForPreview(itemStack));
            }
         } else {
            this.tetraInsight$resetWorkingStack(key);
         }
      }
   }

   private void tetraInsight$openFromWorkbenchState(IModularItem item, ItemStack itemStack, String slot, UpgradeSchematic schematic) {
      String key = tetraInsight$findHolosphereKey(item, itemStack);
      if (key != null && this.state.getItemState().get(key) != null) {
         this.tetraInsight$applyWorkingStack(item, itemStack);
         this.state.openFromWorkbench(key, itemStack, slot, schematic);
      } else {
         this.state.onItemSelect(null);
      }
   }

   @Unique
   private void tetraInsight$resetWorkingStack(String key) {
      ItemState itemState = (ItemState)this.state.getItemState().get(key);
      if (itemState != null) {
         ItemStack defaultStack = itemState.itemData().getDefaultStack();
         itemState.setWorkingStack(defaultStack == null ? ItemStack.EMPTY : tetraInsight$copyForPreview(defaultStack));
      }
   }

   @Unique
   private static ItemStack tetraInsight$copyForPreview(ItemStack source) {
      ItemStack preview = source.copy();
      CompoundTag tag = preview.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
      if (tag != null) {
         tag.remove("id");
         preview.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
      }

      return preview;
   }

   @Unique
   private static String tetraInsight$findHolosphereKey(IModularItem item, ItemStack itemStack) {
      return HolosphereEntryStore.instance
         .getEntries()
         .entrySet()
         .stream()
         .filter(entry -> ((HolosphereEntryData)entry.getValue()).item.equals(item))
         .filter(
            entry -> ((HolosphereEntryData)entry.getValue()).archetype == null
                  || ((HolosphereEntryData)entry.getValue()).archetype.equals(DynamicModularItem.getArchetypeKey(itemStack))
         )
         .map(Entry::getKey)
         .findFirst()
         .orElse(null);
   }
}
