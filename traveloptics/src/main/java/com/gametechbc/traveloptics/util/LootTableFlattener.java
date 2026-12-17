package com.gametechbc.traveloptics.util;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.slf4j.Logger;

public final class LootTableFlattener {
   public static final int MAX_ENTRIES = 256;
   private static final int MAX_DEPTH = 8;
   private static final int SAMPLE_ROLLS = 48;
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Map<ResourceLocation, List<ItemStack>> CACHE = new HashMap<>();

   private LootTableFlattener() {
   }

   public static void clearCache() {
      CACHE.clear();
   }

   public static List<ItemStack> flatten(ServerPlayer player, ResourceLocation tableId) {
      if (player != null && tableId != null) {
         List<ItemStack> cached = CACHE.get(tableId);
         if (cached != null) {
            return cached;
         } else {
            MinecraftServer server = player.server;
            Set<Item> collected = new LinkedHashSet<>();
            collectTable(server, tableId, collected, new HashSet<>(), 0);
            sampleModifiedLoot(player, tableId, collected);
            List<ItemStack> stacks = new ArrayList<>(collected.size());

            for (Item item : collected) {
               stacks.add(new ItemStack(item));
            }

            List<ItemStack> result = List.copyOf(stacks);
            CACHE.put(tableId, result);
            return result;
         }
      } else {
         return List.of();
      }
   }

   private static void collectTable(MinecraftServer server, ResourceLocation tableId, Set<Item> out, Set<ResourceLocation> visited, int depth) {
      if (depth <= 8 && visited.add(tableId) && out.size() < 256) {
         LootTable table = server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, tableId));
         if (table == LootTable.EMPTY) {
            LOGGER.warn("No loot table found for '{}'. Ids are namespace plus the path under loot_tables, without the file extension.", tableId);
         } else {
            JsonElement serialized;
            try {
               serialized = LootTable.DIRECT_CODEC
                  .encodeStart(
                     net.minecraft.resources.RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE, server.registryAccess()), table
                  )
                  .getOrThrow();
            } catch (Exception var13) {
               LOGGER.warn("Could not read loot table '{}'", tableId, var13);
               return;
            }

            if (serialized.isJsonObject()) {
               JsonArray pools = GsonHelper.getAsJsonArray(serialized.getAsJsonObject(), "pools", null);
               if (pools != null) {
                  for (JsonElement poolElement : pools) {
                     if (poolElement.isJsonObject()) {
                        JsonArray entries = GsonHelper.getAsJsonArray(poolElement.getAsJsonObject(), "entries", null);
                        if (entries != null) {
                           for (JsonElement entry : entries) {
                              collectEntry(server, entry, out, visited, depth);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void collectEntry(MinecraftServer server, JsonElement element, Set<Item> out, Set<ResourceLocation> visited, int depth) {
      if (element.isJsonObject() && out.size() < 256) {
         JsonObject entry = element.getAsJsonObject();
         JsonArray children = GsonHelper.getAsJsonArray(entry, "children", null);
         if (children == null) {
            String type = GsonHelper.getAsString(entry, "type", "");
            String name = GsonHelper.getAsString(entry, "name", "");
            if (type.endsWith("loot_table")) {
               // 1.21 serializes nested loot-table entries with "value" instead of "name".
               String value = GsonHelper.getAsString(entry, "value", name);
               ResourceLocation tableId = ResourceLocation.tryParse(value);
               if (tableId != null) {
                  collectTable(server, tableId, out, visited, depth + 1);
               }
            } else {
               ResourceLocation id = ResourceLocation.tryParse(name);
               if (id != null) {
                  if (type.endsWith("item")) {
                     addItem(out, id);
                  } else if (type.endsWith("tag")) {
                     addTag(out, id);
                  }
               }
            }
         } else {
            for (JsonElement child : children) {
               collectEntry(server, child, out, visited, depth);
            }
         }
      }
   }

   private static void sampleModifiedLoot(ServerPlayer player, ResourceLocation tableId, Set<Item> out) {
      LootTable table = player.server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, tableId));
      if (table != LootTable.EMPTY) {
         LootParams params = buildSampleParams(player, table.getParamSet());
         if (params != null) {
            for (int roll = 0; roll < 48 && out.size() < 256; roll++) {
               try {
                  ObjectListIterator e = table.getRandomItems(params).iterator();

                  while (e.hasNext()) {
                     ItemStack stack = (ItemStack)e.next();
                     if (!stack.isEmpty()) {
                        out.add(stack.getItem());
                     }
                  }
               } catch (Exception var8) {
                  LOGGER.debug("Sampling roll failed for loot table '{}'", tableId, var8);
                  return;
               }
            }
         }
      }
   }

   private static LootParams buildSampleParams(ServerPlayer player, LootContextParamSet paramSet) {
      ServerLevel level = player.serverLevel();
      Builder builder = new Builder(level);
      Set<LootContextParam<?>> allowed = paramSet.getAllowed();
      offer(builder, allowed, LootContextParams.ORIGIN, player.position());
      offer(builder, allowed, LootContextParams.THIS_ENTITY, player);
      offer(builder, allowed, LootContextParams.ATTACKING_ENTITY, player);
      offer(builder, allowed, LootContextParams.DIRECT_ATTACKING_ENTITY, player);
      offer(builder, allowed, LootContextParams.LAST_DAMAGE_PLAYER, player);
      offer(builder, allowed, LootContextParams.DAMAGE_SOURCE, level.damageSources().generic());
      offer(builder, allowed, LootContextParams.TOOL, player.getMainHandItem());
      offer(builder, allowed, LootContextParams.BLOCK_STATE, Blocks.STONE.defaultBlockState());
      offer(builder, allowed, LootContextParams.EXPLOSION_RADIUS, 0.0F);

      try {
         return builder.create(paramSet);
      } catch (Exception var6) {
         LOGGER.debug("Could not build a sampling context for this parameter set", var6);
         return null;
      }
   }

   private static <T> void offer(Builder builder, Set<LootContextParam<?>> allowed, LootContextParam<T> param, T value) {
      if (allowed.contains(param)) {
         builder.withParameter(param, value);
      }
   }

   private static void addItem(Set<Item> out, ResourceLocation id) {
      Item item = (Item)BuiltInRegistries.ITEM.get(id);
      if (item != null && item != Items.AIR) {
         out.add(item);
      }
   }

   private static void addTag(Set<Item> out, ResourceLocation id) {
      TagKey<Item> tag = TagKey.create(Registries.ITEM, id);
      BuiltInRegistries.ITEM.getTag(tag).ifPresent(holders -> {
         for (Holder<Item> holder : holders) {
            if (out.size() >= 256) {
               return;
            }

            out.add((Item)holder.value());
         }
      });
   }
}
