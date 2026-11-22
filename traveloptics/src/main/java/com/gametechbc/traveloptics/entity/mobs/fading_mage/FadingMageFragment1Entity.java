package com.gametechbc.traveloptics.entity.mobs.fading_mage;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

import java.util.Optional;

import com.gametechbc.traveloptics.TravelopticsMod;
import com.gametechbc.traveloptics.api.utils.AdvancedTrades;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.google.common.collect.Sets;
import io.redspace.ironsspellbooks.player.AdditionalWanderingTrades.SimpleTrade;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

public class FadingMageFragment1Entity extends AbstractFadingMageEntity {
   private static final List<Component> LORE_DIALOGUE = List.of(
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_1"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_2"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_3"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_4"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_5"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_6"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_7"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_8"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_9"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_10"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_11"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_12"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_13"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_14"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_15"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_16"),
      Component.translatable("entity.traveloptics.fading_mage.f1.dialogue_17")
   );
   private static final List<ItemListing> fillerOffers = List.of(
      new AdvancedTrades.FlexibleTrade(
         10, new ItemStack((ItemLike)TravelopticsItems.VOID_MANUSCRIPT.get()), 6, 8, new ItemStack((ItemLike)ItemRegistry.INK_EPIC.get()), 1, 1, 0.1F
      ),
      new AdvancedTrades.FlexibleTrade(
         5, new ItemStack((ItemLike)TravelopticsItems.VOID_MANUSCRIPT.get()), 12, 15, new ItemStack((ItemLike)ItemRegistry.INK_LEGENDARY.get()), 1, 1, 0.15F
      ),
      new AdvancedTrades.FlexibleTrade(
         6,
         new ItemStack((ItemLike)TravelopticsItems.VOID_MANUSCRIPT.get()),
         6,
         12,
         new ItemStack((ItemLike)TravelopticsItems.OBSIDIAN_BOOKSHELF.get()),
         1,
         1,
         0.07F
      ),
      new AdvancedTrades.DualItemTrade(
         5,
         new ItemStack((ItemLike)TravelopticsItems.VOID_MANUSCRIPT.get()),
         58,
         64,
         new ItemStack((ItemLike)ItemRegistry.UPGRADE_ORB.get()),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.ELDRITCH_UPGRADE_ORB.get()),
         1,
         1,
         0.2F
      ),
      new AdvancedTrades.FlexibleTrade(
         2,
         new ItemStack((ItemLike)TravelopticsItems.VOID_MANUSCRIPT.get()),
         35,
         42,
         new ItemStack((ItemLike)TravelopticsItems.ELDRITCH_ECHO.get()),
         1,
         1,
         0.15F
      ),
      new AdvancedTrades.FlexibleTrade(
         6,
         new ItemStack((ItemLike)TravelopticsItems.VOID_MANUSCRIPT.get()),
         32,
         48,
         new ItemStack((ItemLike)TravelopticsItems.POCKET_BLACK_HOLE_BELT.get()),
         1,
         1,
         0.1F
      )
   );
   private static final List<ItemListing> equipmentOffers = List.of(
      new AdvancedTrades.DualItemTrade(
         99,
         new ItemStack(Items.PAINTING),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.VOID_MANUSCRIPT.get()),
         15,
         20,
         new ItemStack((ItemLike)TravelopticsItems.PAINTING_ELDRITCH_MAGE.get()),
         1,
         1,
         0.2F
      )
   );

   public FadingMageFragment1Entity(EntityType<FadingMageFragment1Entity> type, Level level) {
      super((EntityType<AbstractFadingMageEntity>)(EntityType<?>)type, level);
   }

   @Override
   protected List<Component> getLoreDialogue() {
      return LORE_DIALOGUE;
   }

   public MerchantOffers getOffers() {
      if (this.offers == null) {
         this.offers = new MerchantOffers();
         this.offers.addAll(this.createRandomOffers(3, 5));
         int journalTrade = this.random.nextInt(3);
         switch (journalTrade) {
            case 0:
               this.offers.add(new FadingMageFragment1Entity.JournalOneToUpgradeOrb().getOffer(this, this.random));
               break;
            case 1:
               this.offers.add(new FadingMageFragment1Entity.JournalTwoToUpgradeOrb().getOffer(this, this.random));
               break;
            case 2:
               this.offers.add(new FadingMageFragment1Entity.JournalThreeToUpgradeOrb().getOffer(this, this.random));
         }

         this.offers.addAll(this.createGuaranteedOffers(equipmentOffers));
         this.offers.removeIf(Objects::isNull);
         this.numberOfRestocksToday++;
      }

      return this.offers;
   }

   private Collection<MerchantOffer> createRandomOffers(int min, int max) {
      Set<Integer> set = Sets.newHashSet();
      int fillerTrades = this.random.nextIntBetweenInclusive(min, max);

      for (int i = 0; i < 10 && set.size() < fillerTrades; i++) {
         set.add(this.random.nextInt(fillerOffers.size()));
      }

      Collection<MerchantOffer> offers = new ArrayList<>();

      for (Integer integer : set) {
         offers.add(fillerOffers.get(integer).getOffer(this, this.random));
      }

      return offers;
   }

   static class JournalOneToUpgradeOrb extends SimpleTrade {
      private JournalOneToUpgradeOrb() {
         super((trader, random) -> {
            if (!trader.level().isClientSide) {
               LootTable loottable = trader.level().getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, TravelopticsMod.id("magic_items/nightwarden_journal_one")));
               LootParams context = new Builder((ServerLevel)trader.level()).create(LootContextParamSets.EMPTY);
               ObjectArrayList<ItemStack> items = loottable.getRandomItems(context);
               if (!items.isEmpty()) {
                  ItemStack journal = (ItemStack)items.get(0);
                  ItemStack middleItem = new ItemStack((ItemLike)ItemRegistry.UPGRADE_ORB.get());
                  ItemStack output = new ItemStack((ItemLike)TravelopticsItems.ELDRITCH_UPGRADE_ORB.get());
                  return new MerchantOffer(new ItemCost(journal.getItem(), journal.getCount()), Optional.of(new ItemCost(middleItem.getItem(), middleItem.getCount())), output, 1, 5, 0.5F);
               }
            }

            return new MerchantOffer(new ItemCost(Items.AIR, 1), new ItemStack(Items.AIR), 0, 0, 0.0F);
         });
      }
   }

   static class JournalThreeToUpgradeOrb extends SimpleTrade {
      private JournalThreeToUpgradeOrb() {
         super((trader, random) -> {
            if (!trader.level().isClientSide) {
               LootTable loottable = trader.level().getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, TravelopticsMod.id("magic_items/nightwarden_journal_three")));
               LootParams context = new Builder((ServerLevel)trader.level()).create(LootContextParamSets.EMPTY);
               ObjectArrayList<ItemStack> items = loottable.getRandomItems(context);
               if (!items.isEmpty()) {
                  ItemStack journal = (ItemStack)items.get(0);
                  ItemStack middleItem = new ItemStack((ItemLike)ItemRegistry.UPGRADE_ORB.get());
                  ItemStack output = new ItemStack((ItemLike)TravelopticsItems.ELDRITCH_UPGRADE_ORB.get());
                  return new MerchantOffer(new ItemCost(journal.getItem(), journal.getCount()), Optional.of(new ItemCost(middleItem.getItem(), middleItem.getCount())), output, 1, 5, 0.5F);
               }
            }

            return new MerchantOffer(new ItemCost(Items.AIR, 1), new ItemStack(Items.AIR), 0, 0, 0.0F);
         });
      }
   }

   static class JournalTwoToUpgradeOrb extends SimpleTrade {
      private JournalTwoToUpgradeOrb() {
         super((trader, random) -> {
            if (!trader.level().isClientSide) {
               LootTable loottable = trader.level().getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, TravelopticsMod.id("magic_items/nightwarden_journal_two")));
               LootParams context = new Builder((ServerLevel)trader.level()).create(LootContextParamSets.EMPTY);
               ObjectArrayList<ItemStack> items = loottable.getRandomItems(context);
               if (!items.isEmpty()) {
                  ItemStack journal = (ItemStack)items.get(0);
                  ItemStack middleItem = new ItemStack((ItemLike)ItemRegistry.UPGRADE_ORB.get());
                  ItemStack output = new ItemStack((ItemLike)TravelopticsItems.ELDRITCH_UPGRADE_ORB.get());
                  return new MerchantOffer(new ItemCost(journal.getItem(), journal.getCount()), Optional.of(new ItemCost(middleItem.getItem(), middleItem.getCount())), output, 1, 5, 0.5F);
               }
            }

            return new MerchantOffer(new ItemCost(Items.AIR, 1), new ItemStack(Items.AIR), 0, 0, 0.0F);
         });
      }
   }
}
