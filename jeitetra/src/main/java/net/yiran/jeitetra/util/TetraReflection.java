package net.yiran.jeitetra.util;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import se.mickelus.tetra.data.predicate.SimpleItemPredicate;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.module.ItemModuleMajor;
import se.mickelus.tetra.module.data.ImprovementData;

/**
 * tetra 7.0.0 将 JEI 展示需要的几个成员收为 private/protected（ItemEffect.effectMap、
 * ItemModuleMajor.improvements、SimpleItemPredicate.items/tag）。ModDevGradle 的 AT 只作用于
 * Minecraft/NeoForge 构件，不会转换外部 mod 的编译类路径，因此这里用反射只读访问这些字段。
 */
public final class TetraReflection {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Field PREDICATE_ITEMS = find(SimpleItemPredicate.class, "items");
   private static final Field PREDICATE_TAG = find(SimpleItemPredicate.class, "tag");
   private static final Field EFFECT_MAP = find(ItemEffect.class, "effectMap");
   private static final Field IMPROVEMENTS = find(ItemModuleMajor.class, "improvements");

   private static Field find(Class<?> owner, String name) {
      try {
         Field field = owner.getDeclaredField(name);
         field.setAccessible(true);
         return field;
      } catch (Throwable exception) {
         LOGGER.warn("JEI Tetra: cannot access {}.{}", owner.getName(), name);
         return null;
      }
   }

   @SuppressWarnings("unchecked")
   public static Set<Item> getPredicateItems(SimpleItemPredicate predicate) {
      try {
         Object value = PREDICATE_ITEMS == null ? null : PREDICATE_ITEMS.get(predicate);
         return value == null ? Set.of() : (Set<Item>)value;
      } catch (IllegalAccessException exception) {
         return Set.of();
      }
   }

   @SuppressWarnings("unchecked")
   public static TagKey<Item> getPredicateTag(SimpleItemPredicate predicate) {
      try {
         return PREDICATE_TAG == null ? null : (TagKey<Item>)PREDICATE_TAG.get(predicate);
      } catch (IllegalAccessException exception) {
         return null;
      }
   }

   @SuppressWarnings("unchecked")
   public static Collection<ItemEffect> getAllEffects() {
      try {
         Object value = EFFECT_MAP == null ? null : EFFECT_MAP.get(null);
         return value == null ? List.of() : ((Map<String, ItemEffect>)value).values();
      } catch (IllegalAccessException exception) {
         return List.of();
      }
   }

   public static ImprovementData[] getImprovements(ItemModuleMajor module) {
      try {
         Object value = IMPROVEMENTS == null ? null : IMPROVEMENTS.get(module);
         return value == null ? new ImprovementData[0] : (ImprovementData[])value;
      } catch (IllegalAccessException exception) {
         return new ImprovementData[0];
      }
   }

   public static List<ItemStack> getItemsFromPredicate(SimpleItemPredicate predicate) {
      Set<Item> items = getPredicateItems(predicate);
      if (!items.isEmpty()) {
         return items.stream().<ItemStack>map(ItemStack::new).toList();
      }

      TagKey<Item> tag = getPredicateTag(predicate);
      if (tag == null) {
         return null;
      }

      return java.util.stream.StreamSupport.stream(net.minecraft.core.registries.BuiltInRegistries.ITEM.getTagOrEmpty(tag).spliterator(), false)
         .map(holder -> new ItemStack(holder.value()))
         .toList();
   }
}
