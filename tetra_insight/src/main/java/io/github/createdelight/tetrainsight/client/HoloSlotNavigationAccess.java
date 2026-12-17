package io.github.createdelight.tetrainsight.client;

import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.items.modular.IModularItem;

public interface HoloSlotNavigationAccess {
   void tetraInsight$openSlot(IModularItem var1, ItemStack var2, String var3, Runnable var4);
}
