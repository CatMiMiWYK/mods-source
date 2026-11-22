package com.inolia_zaicek.more_mod_tetra.Util;
import net.minecraft.resources.ResourceLocation;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.IModularItem;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.common.CuriosHelper;

public class MMTCuriosHelper {
   public static MMTCuriosHelper INSTANCE;
   public static CuriosHelper curiosHelper = new CuriosHelper();
   private static final Map<LivingEntity, MMTCuriosHelper.CachedData> cacheMap = Collections.synchronizedMap(new WeakHashMap<>());
   private static final long CACHE_EXPIRE_MS = 500L;

   public static MMTCuriosHelper getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new MMTCuriosHelper();
      }

      return INSTANCE;
   }

   public static void refreshCache(LivingEntity entity) {
      if (entity != null) {
         List<ItemStack> items = _getAllModularItemsInCuriosDirect(entity);
         Map<ItemEffect, Integer> levels = collectEffectLevels(items);
         Set<ItemEffect> effects = new HashSet<>(levels.keySet());
         cacheMap.put(entity, new MMTCuriosHelper.CachedData(items, effects, levels, System.currentTimeMillis()));
      }
   }

   public List<ItemStack> getAllModularItemsInCurios(LivingEntity entity) {
      if (entity == null) {
         return Collections.emptyList();
      } else {
         long now = System.currentTimeMillis();
         MMTCuriosHelper.CachedData cached = cacheMap.get(entity);
         if (cached != null && now - cached.timestamp < 500L) {
            return cached.modularItems;
         } else {
            List<ItemStack> items = _getAllModularItemsInCuriosDirect(entity);
            Map<ItemEffect, Integer> levels = collectEffectLevels(items);
            Set<ItemEffect> effects = new HashSet<>(levels.keySet());
            cacheMap.put(entity, new MMTCuriosHelper.CachedData(items, effects, levels, now));
            return items;
         }
      }
   }

   private static List<ItemStack> _getAllModularItemsInCuriosDirect(LivingEntity entity) {
      return entity == null
         ? Collections.emptyList()
         : curiosHelper.findCurios(entity, stack -> !stack.isEmpty() && stack.getItem() instanceof IModularItem)
            .stream()
            .<ItemStack>map(SlotResult::stack)
            .filter(stack -> !stack.isEmpty() && stack.getItem() instanceof IModularItem)
            .collect(Collectors.toList());
   }

   private static Map<ItemEffect, Integer> collectEffectLevels(List<ItemStack> items) {
      Map<ItemEffect, Integer> effectLevels = new HashMap<>();

      for (ItemStack stack : items) {
         if (stack != null && !stack.isEmpty() && stack.getItem() instanceof IModularItem) {
            for (ItemEffect effect : ((IModularItem)stack.getItem()).getEffects(stack)) {
               effectLevels.merge(effect, ((IModularItem)stack.getItem()).getEffectLevel(stack, effect), Integer::sum);
            }
         }
      }

      return effectLevels;
   }

   public Set<ItemEffect> getCuriosEffects(LivingEntity entity) {
      if (entity == null) {
         return Collections.emptySet();
      } else {
         long now = System.currentTimeMillis();
         MMTCuriosHelper.CachedData cached = cacheMap.get(entity);
         if (cached != null && now - cached.timestamp < 500L) {
            return cached.effects;
         } else {
            List<ItemStack> items = _getAllModularItemsInCuriosDirect(entity);
            Map<ItemEffect, Integer> levels = collectEffectLevels(items);
            Set<ItemEffect> effects = new HashSet<>(levels.keySet());
            cacheMap.put(entity, new MMTCuriosHelper.CachedData(items, effects, levels, now));
            return effects;
         }
      }
   }

   public int getCuriosEffectLevel(LivingEntity entity, ItemEffect effect) {
      if (entity != null && effect != null) {
         long now = System.currentTimeMillis();
         MMTCuriosHelper.CachedData cached = cacheMap.get(entity);
         if (cached != null && now - cached.timestamp < 500L) {
            return cached.effectLevels.getOrDefault(effect, 0);
         } else {
            List<ItemStack> items = _getAllModularItemsInCuriosDirect(entity);
            Map<ItemEffect, Integer> levels = collectEffectLevels(items);
            Set<ItemEffect> effects = new HashSet<>(levels.keySet());
            cacheMap.put(entity, new MMTCuriosHelper.CachedData(items, effects, levels, now));
            return levels.getOrDefault(effect, 0);
         }
      } else {
         return 0;
      }
   }

   public boolean hasCuriosEffectLevel(LivingEntity entity, ItemEffect effect) {
      return this.getCuriosEffectLevel(entity, effect) > 0;
   }

   public int getCuriosEffectLevelFast(LivingEntity entity, ItemEffect effect) {
      return this.getCuriosEffectLevel(entity, effect);
   }

   public boolean hasCuriosEffectFast(LivingEntity entity, ItemEffect effect) {
      return this.getCuriosEffectLevel(entity, effect) > 0;
   }

   public int getCuriosEffectMaxLevel(LivingEntity entity, ItemEffect effect) {
      return this.getAllModularItemsInCurios(entity)
         .stream()
         .filter(stack -> stack.getItem() instanceof IModularItem)
         .mapToInt(stack -> ((IModularItem)stack.getItem()).getEffectLevel(stack, effect))
         .reduce(0, Math::max);
   }

   public float getCuriosEffectEfficiency(LivingEntity entity, ItemEffect effect) {
      return (float)this.getAllModularItemsInCurios(entity)
         .stream()
         .filter(stack -> stack.getItem() instanceof IModularItem)
         .mapToDouble(stack -> (double)((IModularItem)stack.getItem()).getEffectEfficiency(stack, effect))
         .sum();
   }

   public float getCuriosEffectMaxEfficiency(LivingEntity entity, ItemEffect effect) {
      return (float)this.getAllModularItemsInCurios(entity)
         .stream()
         .filter(stack -> stack.getItem() instanceof IModularItem)
         .mapToDouble(stack -> (double)((IModularItem)stack.getItem()).getEffectEfficiency(stack, effect))
         .max()
         .orElse(0.0);
   }
   public static Multimap<Attribute, AttributeModifier> Curios$fixIdentifiers(SlotContext slotContext, Multimap<Attribute, AttributeModifier> modifiers) {
      return (Multimap<Attribute, AttributeModifier>)Optional.ofNullable(modifiers)
         .map(Multimap::entries)
         .map(Collection::stream)
         .map(
            entries -> entries.collect(
                  Multimaps.toMultimap(
                     Entry::getKey,
                     entry -> {
                        String keyStr = ((AttributeModifier)entry.getValue()).id()
                           + slotContext.identifier()
                           + slotContext.index()
                           + ((AttributeModifier)entry.getValue()).operation().name();
                        ResourceLocation uuid = ResourceLocation.fromNamespaceAndPath(
                           "more_mod_tetra", UUID.nameUUIDFromBytes(keyStr.getBytes()).toString()
                        );
                        return new AttributeModifier(
                           uuid, ((AttributeModifier)entry.getValue()).amount(), ((AttributeModifier)entry.getValue()).operation()
                        );
                     },
                     ArrayListMultimap::create
                  )
               )
         )
         .orElse(null);
   }

   public static int getEffectLevelFromStack(ItemStack stack, ItemEffect effect) {
      if (stack != null && !stack.isEmpty() && effect != null) {
         return stack.getItem() instanceof IModularItem modularItem ? modularItem.getEffectLevel(stack, effect) : 0;
      } else {
         return 0;
      }
   }

   public static float getEffectEfficiencyFromStack(ItemStack stack, ItemEffect effect) {
      if (stack != null && !stack.isEmpty() && effect != null) {
         return stack.getItem() instanceof IModularItem modularItem ? (float)((int)modularItem.getEffectEfficiency(stack, effect)) : 0.0F;
      } else {
         return 0.0F;
      }
   }

   public static Set<ItemEffect> getEffectsFromStack(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         return (Set<ItemEffect>)(stack.getItem() instanceof IModularItem modularItem ? new HashSet<>(modularItem.getEffects(stack)) : Collections.emptySet());
      } else {
         return Collections.emptySet();
      }
   }

   private static class CachedData {
      List<ItemStack> modularItems;
      Set<ItemEffect> effects;
      Map<ItemEffect, Integer> effectLevels;
      long timestamp;

      CachedData(List<ItemStack> items, Set<ItemEffect> effects, Map<ItemEffect, Integer> levels, long time) {
         this.modularItems = items;
         this.effects = effects;
         this.effectLevels = levels;
         this.timestamp = time;
      }
   }
}
