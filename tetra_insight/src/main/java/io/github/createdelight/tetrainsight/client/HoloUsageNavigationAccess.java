package io.github.createdelight.tetrainsight.client;

import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.schematic.OutcomePreview;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;

public interface HoloUsageNavigationAccess {
   void tetraInsight$navigateSchematic(IModularItem var1, ItemStack var2, String var3, UpgradeSchematic var4);

   void tetraInsight$navigateImprovement(IModularItem var1, ItemStack var2, String var3, UpgradeSchematic var4, OutcomePreview var5);
}
