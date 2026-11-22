package com.gametechbc.traveloptics.entity.mobs.fading_mage;

import com.gametechbc.traveloptics.api.utils.AdvancedTrades;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import java.util.List;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public class FadingMageFragment2Entity extends AbstractFadingMageEntity {
   private static final List<Component> LORE_DIALOGUE = List.of(
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_1"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_2"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_3"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_4"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_5"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_6"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_7"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_8"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_9"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_10"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_11"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_13"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_14"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_15"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_16"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_17"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_18"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_19"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_20"),
      Component.translatable("entity.traveloptics.fading_mage.f2.dialogue_21")
   );
   private static final List<ItemListing> inkOffers = List.of(
      new AdvancedTrades.FlexibleTrade(
         10, new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_AQUA_GEL.get()), 3, 4, new ItemStack((ItemLike)ItemRegistry.INK_EPIC.get()), 1, 1, 0.1F
      ),
      new AdvancedTrades.FlexibleTrade(
         10, new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_FIRE_GEL.get()), 3, 4, new ItemStack((ItemLike)ItemRegistry.INK_EPIC.get()), 1, 1, 0.1F
      ),
      new AdvancedTrades.FlexibleTrade(
         10, new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_NATURE_GEL.get()), 3, 4, new ItemStack((ItemLike)ItemRegistry.INK_EPIC.get()), 1, 1, 0.1F
      ),
      new AdvancedTrades.FlexibleTrade(
         10, new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_AQUA_GEL.get()), 7, 8, new ItemStack((ItemLike)ItemRegistry.INK_LEGENDARY.get()), 1, 1, 0.15F
      ),
      new AdvancedTrades.FlexibleTrade(
         10, new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_FIRE_GEL.get()), 7, 8, new ItemStack((ItemLike)ItemRegistry.INK_LEGENDARY.get()), 1, 1, 0.15F
      ),
      new AdvancedTrades.FlexibleTrade(
         10,
         new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_NATURE_GEL.get()),
         7,
         8,
         new ItemStack((ItemLike)ItemRegistry.INK_LEGENDARY.get()),
         1,
         1,
         0.15F
      )
   );
   private static final List<ItemListing> orbOffers = List.of(
      new AdvancedTrades.DualItemTrade(
         4,
         new ItemStack((ItemLike)TravelopticsItems.SAELUNES_DIARY_1.get()),
         1,
         1,
         new ItemStack((ItemLike)ItemRegistry.UPGRADE_ORB.get()),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.ELDRITCH_UPGRADE_ORB.get()),
         1,
         1,
         0.2F
      ),
      new AdvancedTrades.DualItemTrade(
         4,
         new ItemStack((ItemLike)TravelopticsItems.SAELUNES_DIARY_2.get()),
         1,
         1,
         new ItemStack((ItemLike)ItemRegistry.UPGRADE_ORB.get()),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.ELDRITCH_UPGRADE_ORB.get()),
         1,
         1,
         0.2F
      ),
      new AdvancedTrades.DualItemTrade(
         4,
         new ItemStack((ItemLike)TravelopticsItems.SAELUNES_DIARY_3.get()),
         1,
         1,
         new ItemStack((ItemLike)ItemRegistry.UPGRADE_ORB.get()),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.ELDRITCH_UPGRADE_ORB.get()),
         1,
         1,
         0.2F
      ),
      new AdvancedTrades.DualItemTrade(
         4,
         new ItemStack((ItemLike)TravelopticsItems.SAELUNES_DIARY_4.get()),
         1,
         1,
         new ItemStack((ItemLike)ItemRegistry.UPGRADE_ORB.get()),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.ELDRITCH_UPGRADE_ORB.get()),
         1,
         1,
         0.2F
      ),
      new AdvancedTrades.DualItemTrade(
         4,
         new ItemStack((ItemLike)TravelopticsItems.SAELUNES_DIARY_5.get()),
         1,
         1,
         new ItemStack((ItemLike)ItemRegistry.UPGRADE_ORB.get()),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.ELDRITCH_UPGRADE_ORB.get()),
         1,
         1,
         0.2F
      ),
      new AdvancedTrades.DualItemTrade(
         4,
         new ItemStack((ItemLike)TravelopticsItems.SAELUNES_DIARY_6.get()),
         1,
         1,
         new ItemStack((ItemLike)ItemRegistry.UPGRADE_ORB.get()),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.ELDRITCH_UPGRADE_ORB.get()),
         1,
         1,
         0.2F
      )
   );
   private static final List<ItemListing> guaranteeResourceOffers = List.of(
      new AdvancedTrades.FlexibleTrade(
         99,
         new ItemStack((ItemLike)TravelopticsItems.SCALE_OF_RUINED_REVERIE.get()),
         1,
         1,
         new ItemStack((ItemLike)ItemRegistry.ARCANE_ESSENCE.get()),
         5,
         12,
         0.1F
      ),
      new AdvancedTrades.FlexibleTrade(
         99,
         new ItemStack((ItemLike)TravelopticsItems.DORSAL_OF_RUINED_REVERIE.get()),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.RESONANT_SCRAP.get()),
         2,
         5,
         0.1F
      )
   );
   private static final List<ItemListing> spellOffers = List.of(
      new AdvancedTrades.SpecificScrollTrade(
         99,
         new ItemStack((ItemLike)TravelopticsItems.SCALE_OF_RUINED_REVERIE.get()),
         4,
         4,
         new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_NATURE_GEL.get()),
         8,
         10,
         TravelopticsSpells.CATALYTIC_BLAST_NATURE,
         2,
         0.15F
      ),
      new AdvancedTrades.SpecificScrollTrade(
         99,
         new ItemStack((ItemLike)TravelopticsItems.DORSAL_OF_RUINED_REVERIE.get()),
         4,
         4,
         new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_NATURE_GEL.get()),
         8,
         10,
         TravelopticsSpells.CATALYTIC_BLAST_NATURE,
         2,
         0.15F
      ),
      new AdvancedTrades.SpecificScrollTrade(
         99,
         new ItemStack((ItemLike)TravelopticsItems.SCALE_OF_RUINED_REVERIE.get()),
         4,
         4,
         new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_FIRE_GEL.get()),
         8,
         10,
         TravelopticsSpells.CATALYTIC_BLAST_FIRE,
         2,
         0.15F
      ),
      new AdvancedTrades.SpecificScrollTrade(
         99,
         new ItemStack((ItemLike)TravelopticsItems.DORSAL_OF_RUINED_REVERIE.get()),
         4,
         4,
         new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_FIRE_GEL.get()),
         8,
         10,
         TravelopticsSpells.CATALYTIC_BLAST_FIRE,
         2,
         0.15F
      ),
      new AdvancedTrades.SpecificScrollTrade(
         99,
         new ItemStack((ItemLike)TravelopticsItems.SCALE_OF_RUINED_REVERIE.get()),
         4,
         4,
         new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_AQUA_GEL.get()),
         8,
         10,
         TravelopticsSpells.CATALYTIC_BLAST_AQUA,
         2,
         0.15F
      ),
      new AdvancedTrades.SpecificScrollTrade(
         99,
         new ItemStack((ItemLike)TravelopticsItems.DORSAL_OF_RUINED_REVERIE.get()),
         4,
         4,
         new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_AQUA_GEL.get()),
         8,
         10,
         TravelopticsSpells.CATALYTIC_BLAST_AQUA,
         2,
         0.15F
      )
   );
   private static final List<ItemListing> equipmentOffers = List.of(
      new AdvancedTrades.DualItemTrade(
         99,
         new ItemStack((ItemLike)TravelopticsItems.WRONG_DIRECTION_4.get()),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.WANING_TRILUNE_ACCORD.get()),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.NECKLACE_OF_TRILUNE_ACCORD.get()),
         1,
         1,
         0.2F
      ),
      new AdvancedTrades.DualItemTrade(
         99,
         new ItemStack((ItemLike)TravelopticsItems.DORSAL_OF_RUINED_REVERIE.get()),
         6,
         6,
         new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_WEAPON_PARTS.get()),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.RECKONING_OF_THE_ETERNAL_HUNGER.get()),
         1,
         1,
         0.2F
      ),
      new AdvancedTrades.DualItemTrade(
         99,
         new ItemStack((ItemLike)TravelopticsItems.SCALE_OF_RUINED_REVERIE.get()),
         6,
         6,
         new ItemStack((ItemLike)TravelopticsItems.CATALYTIC_WEAPON_PARTS.get()),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.LAMENT_OF_THE_MOON.get()),
         1,
         1,
         0.2F
      ),
      new AdvancedTrades.DualItemTrade(
         99,
         new ItemStack(Items.PAINTING),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.VOID_MANUSCRIPT.get()),
         20,
         25,
         new ItemStack((ItemLike)TravelopticsItems.PAINTING_MOONLESS_NIGHT.get()),
         1,
         1,
         0.2F
      )
   );

   public FadingMageFragment2Entity(EntityType<FadingMageFragment2Entity> type, Level level) {
      super((EntityType<AbstractFadingMageEntity>)(EntityType<?>)type, level);
   }

   @Override
   protected List<Component> getLoreDialogue() {
      return LORE_DIALOGUE;
   }

   public MerchantOffers getOffers() {
      if (this.offers == null) {
         this.offers = new MerchantOffers();
         this.offers.addAll(this.pickRandomOffers(inkOffers, 2, 3));
         this.offers.addAll(this.pickRandomOffers(orbOffers, 2, 3));
         this.offers.addAll(this.createGuaranteedOffers(guaranteeResourceOffers));
         this.offers.addAll(this.createGuaranteedOffers(spellOffers));
         this.offers.addAll(this.createGuaranteedOffers(equipmentOffers));
         this.offers.removeIf(Objects::isNull);
         this.numberOfRestocksToday++;
      }

      return this.offers;
   }
}
