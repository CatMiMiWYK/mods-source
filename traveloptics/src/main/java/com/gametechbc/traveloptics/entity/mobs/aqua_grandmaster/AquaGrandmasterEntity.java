package com.gametechbc.traveloptics.entity.mobs.aqua_grandmaster;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

import com.gametechbc.traveloptics.TravelopticsMod;
import com.gametechbc.traveloptics.api.utils.AdvancedTrades;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.github.L_Ender.cataclysm.init.ModSounds;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import com.google.common.collect.Sets;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.NeutralWizard;
import io.redspace.ironsspellbooks.entity.mobs.goals.FocusOnTradingPlayerGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.PatrolNearLocationGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.SpellBarrageGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardAttackGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardRecoverGoal;
import io.redspace.ironsspellbooks.entity.mobs.wizards.IMerchantWizard;
import io.redspace.ironsspellbooks.item.InkItem;
import io.redspace.ironsspellbooks.loot.SpellFilter;
import io.redspace.ironsspellbooks.player.AdditionalWanderingTrades.InkBuyTrade;
import io.redspace.ironsspellbooks.player.AdditionalWanderingTrades.InkSellTrade;
import io.redspace.ironsspellbooks.player.AdditionalWanderingTrades.RandomScrollTrade;
import io.redspace.ironsspellbooks.player.AdditionalWanderingTrades.SimpleBuy;
import io.redspace.ironsspellbooks.player.AdditionalWanderingTrades.SimpleSell;
import io.redspace.ironsspellbooks.player.AdditionalWanderingTrades.SimpleTrade;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.AABB;

public class AquaGrandmasterEntity extends NeutralWizard implements IMerchantWizard {
   private int interactCooldown = 0;
   @Nullable
   private Player tradingPlayer;
   @Nullable
   protected MerchantOffers offers;
   private long lastRestockGameTime;
   private int numberOfRestocksToday;
   private long lastRestockCheckDayTime;
   private static final List<ItemListing> fillerOffers = List.of(
      new SimpleBuy(16, new ItemCost(Items.BRAIN_CORAL, 1), 2, 2),
      new SimpleBuy(16, new ItemCost(Items.BUBBLE_CORAL, 1), 2, 2),
      new SimpleBuy(16, new ItemCost(Items.FIRE_CORAL, 1), 2, 2),
      new SimpleBuy(16, new ItemCost(Items.HORN_CORAL, 1), 2, 2),
      new SimpleBuy(16, new ItemCost(Items.TUBE_CORAL, 1), 2, 2),
      new SimpleSell(8, new ItemStack(Items.BRAIN_CORAL, 4), 10, 14),
      new SimpleSell(8, new ItemStack(Items.BUBBLE_CORAL, 4), 10, 14),
      new SimpleSell(8, new ItemStack(Items.FIRE_CORAL, 4), 10, 14),
      new SimpleSell(8, new ItemStack(Items.HORN_CORAL, 4), 10, 14),
      new SimpleSell(8, new ItemStack(Items.TUBE_CORAL, 4), 10, 14),
      new AdvancedTrades.FlexibleTrade(8, new ItemStack(Items.EMERALD), 10, 12, new ItemStack((ItemLike)ACItemRegistry.INK_BOMB.get()), 2, 3, 0.05F),
      new AdvancedTrades.FlexibleTrade(
         2, new ItemStack((ItemLike)ACItemRegistry.PEARL.get()), 4, 8, new ItemStack((ItemLike)ModItems.CORAL_CHUNK.get()), 1, 1, 0.05F
      ),
      new AdvancedTrades.DualItemTrade(
         5,
         new ItemStack((ItemLike)ACItemRegistry.TOXIC_PASTE.get()),
         3,
         4,
         new ItemStack(Items.GLASS_BOTTLE),
         1,
         1,
         new ItemStack((ItemLike)TravelopticsItems.BOTTLED_RAINCLOUD.get()),
         1,
         1,
         0.05F
      ),
      new AdvancedTrades.LootOutputTrade(new ItemStack(Items.HEART_OF_THE_SEA), 1, 1, TravelopticsMod.id("cave_items/abyssal_chasm_map"), 1, 0.5F),
      new AdvancedTrades.FlexibleTrade(8, new ItemStack(Items.MUSIC_DISC_5), 1, 1, new ItemStack((ItemLike)TravelopticsItems.MUSIC_DISC_169.get()), 1, 1, 0.05F)
   );

   public AquaGrandmasterEntity(EntityType<AquaGrandmasterEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.xpReward = 50;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FocusOnTradingPlayerGoal(this));
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new SpellBarrageGoal(this, (AbstractSpell)SpellRegistry.BALL_LIGHTNING_SPELL.get(), 6, 7, 100, 240, 1));
      this.goalSelector.addGoal(2, new SpellBarrageGoal(this, (AbstractSpell)TravelopticsSpells.AQUA_MISSILES_SPELL.get(), 3, 4, 200, 240, 1));
      this.goalSelector
         .addGoal(
            3,
            new WizardAttackGoal(this, 1.25, 50, 75)
               .setSpells(
                  List.of(
                     (AbstractSpell)TravelopticsSpells.HYDROSHOT_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.HYDROSHOT_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.FLOOD_SLASH_SPELL.get(),
                     (AbstractSpell)TravelopticsSpells.BUBBLE_SPRAY_SPELL.get()
                  ),
                  List.of((AbstractSpell)TravelopticsSpells.TIDAL_GRASP_SPELL.get()),
                  List.of((AbstractSpell)SpellRegistry.ASCENSION_SPELL.get()),
                  List.of((AbstractSpell)TravelopticsSpells.RAINFALL_SPELL.get())
               )
               .setSingleUseSpell((AbstractSpell)TravelopticsSpells.TSUNAMI_SPELL.get(), 120, 400, 3, 4)
               .setDrinksPotions()
         );
      this.goalSelector.addGoal(4, new PatrolNearLocationGoal(this, 30.0F, 0.75));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(10, new WizardRecoverGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, 10, true, false, (target) -> target instanceof Player));
      this.targetSelector.addGoal(5, new ResetUniversalAngerTargetGoal(this, false));
   }

   public static Builder prepareAttributes() {
      return LivingEntity.createLivingAttributes()
         .add(Attributes.ATTACK_DAMAGE, 3.0)
         .add(Attributes.ATTACK_KNOCKBACK, 0.0)
         .add(Attributes.MAX_HEALTH, 120.0)
         .add(Attributes.FOLLOW_RANGE, 64.0)
         .add(Attributes.MOVEMENT_SPEED, 0.25);
   }

   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor pLevel, DifficultyInstance pDifficulty, MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData) {
      RandomSource randomsource = Utils.random;
      this.populateDefaultEquipmentSlots(randomsource, pDifficulty);
      return super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData);
   }

   public void tick() {
      super.tick();
      if (this.interactCooldown > 0) {
         this.interactCooldown--;
      }
   }

   protected void populateDefaultEquipmentSlots(RandomSource pRandom, DifficultyInstance pDifficulty) {
      this.setItemSlot(EquipmentSlot.CHEST, new ItemStack((ItemLike)TravelopticsItems.DEEPLING_MAGE_ARMOR_ROBE.get()));
      this.setItemSlot(EquipmentSlot.LEGS, new ItemStack((ItemLike)TravelopticsItems.DEEPLING_MAGE_ARMOR_LEGGINGS.get()));
      this.setItemSlot(EquipmentSlot.FEET, new ItemStack((ItemLike)TravelopticsItems.DEEPLING_MAGE_ARMOR_BOOTS.get()));
      this.setDropChance(EquipmentSlot.CHEST, 0.0F);
      this.setDropChance(EquipmentSlot.LEGS, 0.0F);
      this.setDropChance(EquipmentSlot.FEET, 0.0F);
   }

   public static boolean checkGrandmasterSpawnRules(
      EntityType<? extends Mob> entityType, LevelAccessor world, MobSpawnType spawnReason, BlockPos pos, RandomSource random
   ) {
      if (spawnReason == MobSpawnType.SPAWNER) {
         return true;
      } else {
         BlockPos blockBelow = pos.below();
         BlockState stateBelow = world.getBlockState(blockBelow);
         boolean canSeeSky = world.canSeeSky(pos);
         if (!canSeeSky) {
            return false;
         } else {
            if (world instanceof ServerLevel serverLevel) {
               AABB searchBox = new AABB(pos).inflate(64.0);
               List<AquaGrandmasterEntity> nearbyGrandmasters = serverLevel.getEntitiesOfClass(AquaGrandmasterEntity.class, searchBox);
               if (nearbyGrandmasters.size() >= 2) {
                  return false;
               }
            }

            return stateBelow.isValidSpawn(world, blockBelow, entityType);
         }
      }
   }

   public boolean canFreeze() {
      return true;
   }

   public boolean fireImmune() {
      return true;
   }

   @Nullable
   protected SoundEvent getHurtSound(DamageSource p_21239_) {
      return (SoundEvent)ModSounds.DEEPLING_HURT.get();
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return (SoundEvent)ACSoundRegistry.DEEP_ONE_MAGE_DEATH.get();
   }

   public Optional<SoundEvent> getAngerSound() {
      return Optional.of((SoundEvent)SoundRegistry.TRADER_NO.get());
   }

   public boolean hurt(DamageSource source, float damage) {
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return super.hurt(source, damage);
      } else {
         if ((double)(this.getHealth() / this.getMaxHealth()) < 0.5) {
            damage = Math.min(this.DamageCap(), damage);
         }

         return super.hurt(source, damage);
      }
   }

   public float DamageCap() {
      return 10.0F;
   }

   public boolean isAlliedTo(Entity entityIn) {
      if (entityIn == this) {
         return true;
      } else if (super.isAlliedTo(entityIn)) {
         return true;
      } else {
         return !entityIn.getType().is(TravelopticsTags.TEAM_AQUA_GRANDMASTER) ? false : this.getTeam() == null && entityIn.getTeam() == null;
      }
   }

   public boolean guardsBlocks() {
      return false;
   }

   protected InteractionResult mobInteract(Player pPlayer, InteractionHand pHand) {
      if (this.interactCooldown > 0) {
         return InteractionResult.PASS;
      } else {
         this.interactCooldown = 20;
         boolean preventTrade = this.getOffers().isEmpty() || this.getTarget() != null || this.isAngryAt(pPlayer);
         if (pHand == InteractionHand.MAIN_HAND && preventTrade && !this.level().isClientSide) {
         }

         long time = this.level().getDayTime() % 24000L;
         boolean isNight = time >= 13000L && time <= 23000L;
         if (!preventTrade && !this.level().isClientSide && !this.getOffers().isEmpty()) {
            if (isNight) {
               if (this.shouldRestock()) {
                  this.restock();
               }

               if (!this.isTrading()) {
                  this.startTrading(pPlayer);
                  return InteractionResult.sidedSuccess(this.level().isClientSide);
               }
            } else if (pPlayer instanceof ServerPlayer serverPlayer) {
               String[] dayMessages = new String[]{
                  "entity.traveloptics.aqua_grandmaster.trade_morning1",
                  "entity.traveloptics.aqua_grandmaster.trade_morning2",
                  "entity.traveloptics.aqua_grandmaster.trade_morning3",
                  "entity.traveloptics.aqua_grandmaster.trade_morning4",
                  "entity.traveloptics.aqua_grandmaster.trade_morning5"
               };
               String messageKey = dayMessages[(int)(Math.random() * (double)dayMessages.length)];
               TravelopticsMessages.sendDialogue(
                  serverPlayer, "traveloptics:aqua_grandmaster", Component.translatable(messageKey).withStyle(ChatFormatting.RED), 80
               );
            }
         }

         return super.mobInteract(pPlayer, pHand);
      }
   }

   private void startTrading(Player pPlayer) {
      this.setTradingPlayer(pPlayer);
      this.lookControl.setLookAt(pPlayer);
      this.openTradingScreen(pPlayer, this.getDisplayName(), 0);
   }

   public int getRestocksToday() {
      return this.numberOfRestocksToday;
   }

   public void setRestocksToday(int restocks) {
      this.numberOfRestocksToday = restocks;
   }

   public long getLastRestockGameTime() {
      return this.lastRestockGameTime;
   }

   public void setLastRestockGameTime(long time) {
      this.lastRestockGameTime = time;
   }

   public long getLastRestockCheckDayTime() {
      return this.lastRestockCheckDayTime;
   }

   public void setLastRestockCheckDayTime(long time) {
      this.lastRestockCheckDayTime = time;
   }

   public void setTradingPlayer(@org.jetbrains.annotations.Nullable Player pTradingPlayer) {
      this.tradingPlayer = pTradingPlayer;
   }

   public Player getTradingPlayer() {
      return this.tradingPlayer;
   }

   public MerchantOffers getOffers() {
      if (this.offers == null) {
         this.offers = new MerchantOffers();
         this.offers.addAll(this.createRandomOffers(3, 5));
         if (this.random.nextFloat() < 0.25F) {
            this.offers.add(new InkBuyTrade((InkItem)ItemRegistry.INK_UNCOMMON.get()).getOffer(this, this.random));
         }

         if (this.random.nextFloat() < 0.25F) {
            this.offers.add(new InkBuyTrade((InkItem)ItemRegistry.INK_RARE.get()).getOffer(this, this.random));
         }

         if (this.random.nextFloat() < 0.25F) {
            this.offers.add(new InkSellTrade((InkItem)ItemRegistry.INK_EPIC.get()).getOffer(this, this.random));
         }

         this.offers.add(new RandomScrollTrade(new SpellFilter((SchoolType)TravelopticsSchools.AQUA.get()), 0.0F, 0.25F).getOffer(this, this.random));
         if (this.random.nextFloat() < 0.8F) {
            this.offers.add(new RandomScrollTrade(new SpellFilter((SchoolType)TravelopticsSchools.AQUA.get()), 0.3F, 0.7F).getOffer(this, this.random));
         }

         if (this.random.nextFloat() < 0.8F) {
            this.offers.add(new RandomScrollTrade(new SpellFilter((SchoolType)TravelopticsSchools.AQUA.get()), 0.8F, 1.0F).getOffer(this, this.random));
         }

         this.offers.add(new AquaGrandmasterEntity.WateryWhispersTrade().getOffer(this, this.random));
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

   public void overrideOffers(MerchantOffers pOffers) {
   }

   protected boolean isImmobile() {
      return super.isImmobile() || this.isTrading();
   }

   public void notifyTrade(MerchantOffer pOffer) {
      pOffer.increaseUses();
      this.ambientSoundTime = -this.getAmbientSoundInterval();
      if (this.tradingPlayer != null && !this.level().isClientSide && this.tradingPlayer instanceof ServerPlayer serverPlayer) {
         String[] messages = new String[]{
            "entity.traveloptics.aqua_grandmaster.trade.successful_1",
            "entity.traveloptics.aqua_grandmaster.trade.successful_2",
            "entity.traveloptics.aqua_grandmaster.trade.successful_3",
            "entity.traveloptics.aqua_grandmaster.trade.successful_4",
            "entity.traveloptics.aqua_grandmaster.trade.successful_5",
            "entity.traveloptics.aqua_grandmaster.trade.successful_6"
         };
         String messageKey = messages[(int)(Math.random() * (double)messages.length)];
         TravelopticsMessages.sendDialogue(serverPlayer, "traveloptics:aqua_grandmaster", Component.translatable(messageKey), 140);
      }
   }

   public void notifyTradeUpdated(ItemStack pStack) {
      if (!this.level().isClientSide && this.ambientSoundTime > -this.getAmbientSoundInterval() + 20) {
         this.ambientSoundTime = -this.getAmbientSoundInterval();
         this.playSound(this.getTradeUpdatedSound(!pStack.isEmpty()), this.getSoundVolume(), this.getVoicePitch());
      }
   }

   protected SoundEvent getTradeUpdatedSound(boolean pIsYesSound) {
      return pIsYesSound ? (SoundEvent)ACSoundRegistry.DEEP_ONE_MAGE_ADMIRE.get() : (SoundEvent)ACSoundRegistry.DEEP_ONE_MAGE_HOSTILE.get();
   }

   public SoundEvent getNotifyTradeSound() {
      return (SoundEvent)ACSoundRegistry.DEEP_ONE_MAGE_ADMIRE.get();
   }

   public void addAdditionalSaveData(CompoundTag pCompound) {
      super.addAdditionalSaveData(pCompound);
      this.serializeMerchant(pCompound, this.offers, this.lastRestockGameTime, this.numberOfRestocksToday);
   }

   public void readAdditionalSaveData(CompoundTag pCompound) {
      super.readAdditionalSaveData(pCompound);
      this.deserializeMerchant(pCompound, c -> this.offers = c);
   }

   static class WateryWhispersTrade extends SimpleTrade {
      private WateryWhispersTrade() {
         super(
            (trader, random) -> {
               if (!trader.level().isClientSide) {
                  LootTable loottable = trader.level().getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, TravelopticsMod.id("magic_items/the_sunken_fate")));
                  LootParams context = new net.minecraft.world.level.storage.loot.LootParams.Builder((ServerLevel)trader.level())
                     .create(LootContextParamSets.EMPTY);
                  ObjectArrayList<ItemStack> items = loottable.getRandomItems(context);
                  if (!items.isEmpty()) {
                     ItemStack cost = (ItemStack)items.get(0);
                     ItemStack forSale = new ItemStack((ItemLike)TravelopticsItems.GUIDE_TO_WATERY_WHISPERS.get());
                     return new MerchantOffer(new ItemCost(cost.getItem(), cost.getCount()), forSale, 1, 5, 0.5F);
                  }
               }

               return new MerchantOffer(new ItemCost(Items.AIR, 1), new ItemStack(Items.AIR), 0, 0, 0.0F);
            }
         );
      }
   }
}
