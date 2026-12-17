package net.yiran.jeitetra.util.helper;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.data.GlyphData;
import se.mickelus.tetra.module.data.ImprovementData;

public class ImprovementDataHelper {
   public static Map<ImprovementData, GlyphData> GlyphCache = new Object2ObjectOpenHashMap();

   public static void ClearCache() {
      GlyphCache.clear();
   }

   public static GlyphData getGlyphData(ImprovementData improvementData) {
      if (!GlyphCache.containsKey(improvementData)) {
         DataManager.instance
            .schematicData
            .getData()
            .values()
            .stream()
            .filter(
               schematicDefinition -> Arrays.stream(schematicDefinition.outcomes)
                     .map(outcomeDefinition -> outcomeDefinition.improvements)
                     .anyMatch(
                        stringIntegerMap -> stringIntegerMap.containsKey(improvementData.key)
                              ? stringIntegerMap.get(improvementData.key) == improvementData.level
                              : false
                     )
            )
            .findFirst()
            .ifPresentOrElse(schematicDefinition -> GlyphCache.put(improvementData, schematicDefinition.glyph), () -> GlyphCache.put(improvementData, null));
      }

      return GlyphCache.get(improvementData);
   }

   /**
    * tetra 7.0.0 的强化名称解析新增了 ItemStack 参数（用于客户端 override 解析）。
    * JEI 侧没有具体物品，使用空栈调用，override 解析失败时回退到语言键。
    */
   public static String getImprovementName(ImprovementData improvementData) {
      try {
         return IModularItem.getImprovementName(improvementData.key, improvementData.level, ItemStack.EMPTY);
      } catch (Throwable ignored) {
         return improvementData.key;
      }
   }
}
