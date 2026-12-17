package io.github.createdelight.tetrainsight.client;

import net.minecraft.world.item.ItemStack;

public interface HoloMaterialNavigationAccess {
   void tetraInsight$openMaterial(String var1, Runnable var2);

   void tetraInsight$openSpecialMaterial(ItemStack var1, Runnable var2);

   void tetraInsight$navigateMaterial(String var1);
}
