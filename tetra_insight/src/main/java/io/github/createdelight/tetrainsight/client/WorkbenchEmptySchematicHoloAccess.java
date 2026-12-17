package io.github.createdelight.tetrainsight.client;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import se.mickelus.tetra.blocks.workbench.WorkbenchTile;
import se.mickelus.tetra.items.modular.IModularItem;

public interface WorkbenchEmptySchematicHoloAccess {
   void tetraInsight$setHoloSlotContext(Player var1, WorkbenchTile var2, @Nullable IModularItem var3, ItemStack var4, @Nullable String var5);
}
