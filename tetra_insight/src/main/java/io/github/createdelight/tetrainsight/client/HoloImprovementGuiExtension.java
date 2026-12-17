package io.github.createdelight.tetrainsight.client;

import java.util.List;
import net.minecraft.world.item.ItemStack;

public interface HoloImprovementGuiExtension {
   void tetraInsight$refreshLayoutWidth();

   void tetraInsight$setImprovementChain(String var1, List<ImprovementChainEntry> var2, ItemStack var3);
}
