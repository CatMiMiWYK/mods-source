package com.gametechbc.traveloptics.api.utils;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

public class AdvancedTrades {
   public static class DualItemTrade implements ItemListing {
      private final ItemStack currency;
      private final ItemStack middleItem;
      private final ItemStack output;
      private final int minCurrency;
      private final int maxCurrency;
      private final int minMiddle;
      private final int maxMiddle;
      private final int minOutput;
      private final int maxOutput;
      private final int tradeUses;
      private final float priceMultiplier;

      public DualItemTrade(
         int tradeUses,
         ItemStack currency,
         int minCurrency,
         int maxCurrency,
         ItemStack middleItem,
         int minMiddle,
         int maxMiddle,
         ItemStack output,
         int minOutput,
         int maxOutput,
         float priceMultiplier
      ) {
         this.currency = currency;
         this.middleItem = middleItem;
         this.output = output;
         this.minCurrency = minCurrency;
         this.maxCurrency = maxCurrency;
         this.minMiddle = minMiddle;
         this.maxMiddle = maxMiddle;
         this.minOutput = minOutput;
         this.maxOutput = maxOutput;
         this.tradeUses = tradeUses;
         this.priceMultiplier = priceMultiplier;
      }

      public MerchantOffer getOffer(Entity trader, RandomSource random) {
         int currencyAmount = random.nextIntBetweenInclusive(this.minCurrency, this.maxCurrency);
         int middleAmount = random.nextIntBetweenInclusive(this.minMiddle, this.maxMiddle);
         int outputAmount = random.nextIntBetweenInclusive(this.minOutput, this.maxOutput);
         return new MerchantOffer(
            new ItemCost(this.currency.getItem(), currencyAmount),
            Optional.of(new ItemCost(this.middleItem.getItem(), middleAmount)),
            new ItemStack(this.output.getItem(), outputAmount),
            this.tradeUses,
            0,
            this.priceMultiplier
         );
      }
   }

   public static class FlexibleTrade implements ItemListing {
      private final ItemStack currency;
      private final ItemStack output;
      private final int minCurrency;
      private final int maxCurrency;
      private final int minOutput;
      private final int maxOutput;
      private final int tradeUses;
      private final float priceMultiplier;

      public FlexibleTrade(
         int tradeUses, ItemStack currency, int minCurrency, int maxCurrency, ItemStack output, int minOutput, int maxOutput, float priceMultiplier
      ) {
         this.currency = currency;
         this.output = output;
         this.minCurrency = minCurrency;
         this.maxCurrency = maxCurrency;
         this.minOutput = minOutput;
         this.maxOutput = maxOutput;
         this.tradeUses = tradeUses;
         this.priceMultiplier = priceMultiplier;
      }

      public MerchantOffer getOffer(Entity trader, RandomSource random) {
         int currencyAmount = random.nextIntBetweenInclusive(this.minCurrency, this.maxCurrency);
         int outputAmount = random.nextIntBetweenInclusive(this.minOutput, this.maxOutput);
         return new MerchantOffer(
            new ItemCost(this.currency.getItem(), currencyAmount),
            new ItemStack(this.output.getItem(), outputAmount),
            this.tradeUses,
            0,
            this.priceMultiplier
         );
      }
   }

   public static class LootCurrencyTrade implements ItemListing {
      private final ResourceLocation lootTable;
      private final ItemStack output;
      private final int minOutput;
      private final int maxOutput;
      private final int tradeUses;
      private final float priceMultiplier;

      public LootCurrencyTrade(ResourceLocation lootTable, ItemStack output, int minOutput, int maxOutput, int tradeUses, float priceMultiplier) {
         this.lootTable = lootTable;
         this.output = output;
         this.minOutput = minOutput;
         this.maxOutput = maxOutput;
         this.tradeUses = tradeUses;
         this.priceMultiplier = priceMultiplier;
      }

      public MerchantOffer getOffer(Entity trader, RandomSource random) {
         if (trader.level() instanceof ServerLevel serverLevel) {
            LootTable var9 = serverLevel.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, this.lootTable));
            LootParams context = new Builder(serverLevel).create(LootContextParamSets.EMPTY);
            ObjectArrayList<ItemStack> items = var9.getRandomItems(context);
            if (!items.isEmpty()) {
               ItemStack currency = (ItemStack)items.get(0);
               int outputAmount = random.nextIntBetweenInclusive(this.minOutput, this.maxOutput);
               return new MerchantOffer(new ItemCost(currency.getItem(), currency.getCount()), new ItemStack(this.output.getItem(), outputAmount), this.tradeUses, 0, this.priceMultiplier);
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   public static class LootOutputTrade implements ItemListing {
      private final ItemStack currency;
      private final ResourceLocation lootTable;
      private final int minCurrency;
      private final int maxCurrency;
      private final int tradeUses;
      private final float priceMultiplier;

      public LootOutputTrade(ItemStack currency, int minCurrency, int maxCurrency, ResourceLocation lootTable, int tradeUses, float priceMultiplier) {
         this.currency = currency;
         this.minCurrency = minCurrency;
         this.maxCurrency = maxCurrency;
         this.lootTable = lootTable;
         this.tradeUses = tradeUses;
         this.priceMultiplier = priceMultiplier;
      }

      public MerchantOffer getOffer(Entity trader, RandomSource random) {
         if (trader.level() instanceof ServerLevel serverLevel) {
            LootTable var9 = serverLevel.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, this.lootTable));
            LootParams context = new Builder(serverLevel).create(LootContextParamSets.EMPTY);
            ObjectArrayList<ItemStack> items = var9.getRandomItems(context);
            if (!items.isEmpty()) {
               int currencyAmount = random.nextIntBetweenInclusive(this.minCurrency, this.maxCurrency);
               ItemStack output = (ItemStack)items.get(0);
               return new MerchantOffer(new ItemCost(this.currency.getItem(), currencyAmount), output, this.tradeUses, 0, this.priceMultiplier);
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   public static class SpecificScrollTrade implements ItemListing {
      private final ItemStack currency;
      private final ItemStack secondCurrency;
      private final int minCurrency;
      private final int maxCurrency;
      private final int minMiddle;
      private final int maxMiddle;
      private final Supplier<AbstractSpell> spell;
      private final int spellLevel;
      private final int tradeUses;
      private final float priceMultiplier;

      public SpecificScrollTrade(
         int tradeUses,
         ItemStack currency,
         int minCurrency,
         int maxCurrency,
         ItemStack secondCurrency,
         int minMiddle,
         int maxMiddle,
         Supplier<AbstractSpell> spell,
         int spellLevel,
         float priceMultiplier
      ) {
         this.currency = currency;
         this.minCurrency = minCurrency;
         this.maxCurrency = maxCurrency;
         this.secondCurrency = secondCurrency;
         this.minMiddle = minMiddle;
         this.maxMiddle = maxMiddle;
         this.spell = spell;
         this.spellLevel = spellLevel;
         this.tradeUses = tradeUses;
         this.priceMultiplier = priceMultiplier;
      }

      public MerchantOffer getOffer(Entity trader, RandomSource random) {
         int currencyAmount = random.nextIntBetweenInclusive(this.minCurrency, this.maxCurrency);
         int secondAmount = random.nextIntBetweenInclusive(this.minMiddle, this.maxMiddle);
         ItemStack scroll = new ItemStack((ItemLike)ItemRegistry.SCROLL.get());
         ISpellContainer.createScrollContainer(this.spell.get(), this.spellLevel, scroll);
         return new MerchantOffer(
            new ItemCost(this.currency.getItem(), currencyAmount),
            Optional.of(new ItemCost(this.secondCurrency.getItem(), secondAmount)),
            scroll,
            this.tradeUses,
            0,
            this.priceMultiplier
         );
      }
   }
}
