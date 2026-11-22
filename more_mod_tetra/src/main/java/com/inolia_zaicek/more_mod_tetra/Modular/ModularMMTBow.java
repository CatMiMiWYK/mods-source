package com.inolia_zaicek.more_mod_tetra.Modular;
import net.neoforged.neoforge.common.NeoForge;
import com.inolia_zaicek.more_mod_tetra.Util.MMTItemTagHelper;
import net.minecraft.core.Holder;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;
import se.mickelus.mutil.network.PacketHandler;
import se.mickelus.mutil.util.CastOptional;
import se.mickelus.tetra.TetraMod;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.effect.FocusEffect;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.event.ModularLooseProjectilesEvent;
import se.mickelus.tetra.event.ModularProjectileSpawnEvent;
import se.mickelus.tetra.gui.GuiModuleOffsets;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.bow.ModularBowItem;
import se.mickelus.tetra.items.modular.impl.bow.ProjectileMotionPacket;
import se.mickelus.tetra.module.ItemModule;
import se.mickelus.tetra.module.ItemUpgradeRegistry;
import se.mickelus.tetra.module.SchematicRegistry;
import se.mickelus.tetra.module.data.EffectData;
import se.mickelus.tetra.module.data.ItemProperties;
import se.mickelus.tetra.module.model.IModuleModel;
import se.mickelus.tetra.module.data.SynergyData;
import se.mickelus.tetra.module.data.ToolData;
import se.mickelus.tetra.module.schematic.RepairSchematic;
import se.mickelus.tetra.properties.AttributeHelper;
import se.mickelus.tetra.properties.TetraAttributes;

public class ModularMMTBow extends BowItem implements IModularItem {
   private final Cache<String, Multimap<Attribute, AttributeModifier>> attributeCache = CacheBuilder.newBuilder()
      .maximumSize(1000L)
      .expireAfterWrite(5L, TimeUnit.MINUTES)
      .build();
   private final Cache<String, ToolData> toolCache = CacheBuilder.newBuilder().maximumSize(1000L).expireAfterWrite(5L, TimeUnit.MINUTES).build();
   private final Cache<String, EffectData> effectCache = CacheBuilder.newBuilder().maximumSize(1000L).expireAfterWrite(5L, TimeUnit.MINUTES).build();
   private final Cache<String, ItemProperties> propertyCache = CacheBuilder.newBuilder().maximumSize(1000L).expireAfterWrite(5L, TimeUnit.MINUTES).build();
   protected SynergyData[] synergies = new SynergyData[0];
   public static final String identifier = "modular_mmt_bow";
   protected int baseDurability;

   public ModularMMTBow() {
      super(new Properties().stacksTo(1));
      DataManager.instance.moduleData.onReload(this::clearCaches);
      SchematicRegistry.instance.registerSchematic(new RepairSchematic(this, "modular_mmt_bow"));
   }

   public void commonInit(PacketHandler packetHandler) {
      DataManager.instance.synergyData.onReload(() -> this.synergies = DataManager.instance.synergyData.getOrdered("modular_mmt_bow/"));
   }

   public int getHoneBase(ItemStack itemStack) {
      return 450;
   }

   public int getHoneIntegrityMultiplier(ItemStack itemStack) {
      return 200;
   }

   public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack itemStack) {
      if (this.isBroken(itemStack)) {
         return AttributeHelper.emptyMap;
      } else if (slot == EquipmentSlot.MAINHAND) {
         return this.getAttributeModifiersCached(itemStack);
      } else {
         return slot == EquipmentSlot.OFFHAND
            ? this.getAttributeModifiersCached(itemStack)
               .entries()
               .stream()
               .filter(entry -> !((Attribute)entry.getKey()).equals(Attributes.ATTACK_DAMAGE) && !((Attribute)entry.getKey()).equals(Attributes.ATTACK_DAMAGE))
               .collect(Multimaps.toMultimap(Entry::getKey, Entry::getValue, ArrayListMultimap::create))
            : AttributeHelper.emptyMap;
      }
   }

   public void appendHoverText(@NotNull ItemStack stack, Item.TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
      super.appendHoverText(stack, context, tooltip, flag);
      tooltip.addAll(this.getTooltip(stack, context.level(), flag));
   }

   public Item getItem() {
      return this;
   }

   public void clearCaches() {
      this.attributeCache.invalidateAll();
      this.toolCache.invalidateAll();
      this.effectCache.invalidateAll();
      this.propertyCache.invalidateAll();
   }

   public String[] getMajorModuleKeys(ItemStack itemStack) {
      return new String[]{"modular_mmt_bow/stave", "modular_mmt_bow/string"};
   }

   public GuiModuleOffsets getMajorGuiOffsets(ItemStack itemStack) {
      return new GuiModuleOffsets(new int[]{5, -1, 5, 18});
   }

   public String[] getMinorModuleKeys(ItemStack itemStack) {
      return new String[]{"modular_mmt_bow/riser"};
   }

   public GuiModuleOffsets getMinorGuiOffsets(ItemStack itemStack) {
      return new GuiModuleOffsets(new int[]{-13, -2, -22, 12, -13, 26});
   }

   public String[] getRequiredModules(ItemStack itemStack) {
      return new String[]{"modular_mmt_bow/string", "modular_mmt_bow/stave"};
   }

   public boolean canGainHoneProgress(ItemStack itemStack) {
      return true;
   }

   public Cache<String, Multimap<Attribute, AttributeModifier>> getAttributeModifierCache() {
      return this.attributeCache;
   }

   public Cache<String, EffectData> getEffectDataCache() {
      return this.effectCache;
   }

   public Cache<String, ItemProperties> getPropertyCache() {
      return this.propertyCache;
   }

   public SynergyData[] getAllSynergyData(ItemStack itemStack) {
      return this.synergies;
   }

   public Collection<ItemModule> getAllModules(ItemStack stack) {
      CompoundTag stackTag = MMTItemTagHelper.getTag(stack);
      return stackTag != null
         ? Stream.concat(Arrays.stream(this.getMajorModuleKeys(stack)), Arrays.stream(this.getMinorModuleKeys(stack)))
            .map(stackTag::getString)
            .<ItemModule>map(ItemUpgradeRegistry.instance::getModule)
            .filter(Objects::nonNull)
            .collect(Collectors.toList())
         : Collections.emptyList();
   }

   @NotNull
   public Component getName(@NotNull ItemStack stack) {
      return Component.literal(this.getItemName(stack));
   }

   public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
      ItemStack bowStack = player.getItemInHand(hand);
      boolean hasAmmo = !player.getProjectile(this.getItem().getDefaultInstance()).isEmpty();
      if (this.isBroken(bowStack)) {
         return InteractionResultHolder.pass(bowStack);
      } else {
         InteractionResultHolder<ItemStack> ret = EventHooks.onArrowNock(bowStack, world, player, hand, hasAmmo);
         if (ret != null) {
            return ret;
         } else if (!hasAmmo && !player.getAbilities().instabuild && EnchantmentHelper.getTagEnchantmentLevel(
                  player.level().registryAccess().holderOrThrow(Enchantments.INFINITY), bowStack
               )
               <= 0) {
            return InteractionResultHolder.fail(bowStack);
         } else {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(bowStack);
         }
      }
   }

   public void releaseUsing(ItemStack itemStack, Level world, LivingEntity entity, int timeLeft) {
      if (this.getEffectLevel(itemStack, ItemEffect.overbowed) > 0 && timeLeft <= 0) {
         entity.stopUsingItem();
         CastOptional.cast(entity, Player.class).ifPresent(player -> player.getCooldowns().addCooldown(this, 10));
      } else {
         this.fireArrow(itemStack, world, entity, timeLeft);
      }
   }

   public ItemStack finishUsingItem(ItemStack itemStack, Level world, LivingEntity entity) {
      if (this.getEffectLevel(itemStack, ItemEffect.overbowed) > 0) {
         entity.stopUsingItem();
         CastOptional.cast(entity, Player.class).ifPresent(player -> player.getCooldowns().addCooldown(this, 10));
      }

      return super.finishUsingItem(itemStack, world, entity);
   }

   public void onUseTick(Level level, LivingEntity entity, ItemStack itemStack, int count) {
      if (this.getEffectLevel(itemStack, ItemEffect.releaseLatch) > 0 && this.getProgress(itemStack, entity) >= 1.0F) {
         entity.releaseUsingItem();
      }
   }

   protected void fireArrow(ItemStack itemStack, Level world, LivingEntity entity, int timeLeft) {
      if (itemStack.getItem() instanceof IModularItem ModularItem) {
         if (entity instanceof Player player) {
            ModularItem.tickProgression(player, itemStack, 3);
         } else {
            ModularItem.tickProgression(null, itemStack, 3);
         }
      }

      if (entity instanceof Player player) {
         ItemStack ammoStack = player.getProjectile(player.getUseItem());
         boolean playerInfinite = this.isInfinite(player, itemStack, ammoStack);
         int drawProgress = Math.round(this.getProgress(itemStack, entity) * 20.0F);
         drawProgress = EventHooks.onArrowLoose(itemStack, world, player, drawProgress, !ammoStack.isEmpty() || playerInfinite);
         if (drawProgress < 0) {
            return;
         }

         if (!ammoStack.isEmpty() || playerInfinite) {
            if (ammoStack.isEmpty()) {
               ammoStack = new ItemStack(Items.ARROW);
            }

            double strength = this.getAttributeValue(itemStack, (Attribute)TetraAttributes.drawStrength.get());
            float velocityBonus = (float)this.getEffectLevel(itemStack, ItemEffect.velocity) / 100.0F;
            int suspendLevel = this.getEffectLevel(itemStack, ItemEffect.suspend);
            ArrowItem ammoItem = (ArrowItem)CastOptional.cast(ammoStack.getItem(), ArrowItem.class).orElse((ArrowItem)Items.ARROW);
            boolean infiniteAmmo = player.getAbilities().instabuild || ammoItem.isInfinite(ammoStack, itemStack, player);
            ModularLooseProjectilesEvent looseProjectilesEvent = new ModularLooseProjectilesEvent(
               itemStack,
               ammoStack,
               player,
               world,
               drawProgress,
               this.getAttributeValue(itemStack, (Attribute)TetraAttributes.drawStrength.get()),
               suspendLevel > 0,
               ModularBowItem.getArrowVelocity(drawProgress, strength, (float)this.getEffectLevel(itemStack, ItemEffect.velocity) / 100.0F, suspendLevel > 0),
               (double)this.getEffectEfficiency(itemStack, ItemEffect.multishot),
               Math.max(0.0F, 100.0F - this.getEffectEfficiency(itemStack, ItemEffect.spread) - FocusEffect.getSpreadReduction(player, itemStack)),
               player.getAbilities().instabuild || ammoItem.isInfinite(ammoStack, itemStack, player),
               Mth.clamp(this.getEffectLevel(itemStack, ItemEffect.multishot), 1, infiniteAmmo ? 64 : ammoStack.getCount()),
               (double)player.getXRot(),
               (double)player.getYRot()
            );
            NeoForge.EVENT_BUS.post(looseProjectilesEvent);
            ammoStack = looseProjectilesEvent.getAmmoStack();
            ImmutableList<Function<AbstractArrow, AbstractArrow>> projectileRemappers = looseProjectilesEvent.getProjectileRemappers();
            strength = looseProjectilesEvent.getStrength();
            boolean hasSuspend = looseProjectilesEvent.isHasSuspend();
            float projectileVelocity = looseProjectilesEvent.getProjectileVelocity();
            double multishotSpread = looseProjectilesEvent.getMultishotSpread();
            float accuracy = looseProjectilesEvent.getAccuracy();
            infiniteAmmo = looseProjectilesEvent.isInfiniteAmmo();
            int count = looseProjectilesEvent.getCount();
            double basePitch = looseProjectilesEvent.getBasePitch();
            double baseYaw = looseProjectilesEvent.getBaseYaw();
            if (projectileVelocity > 0.1F) {
               if (!world.isClientSide) {
                  Holder<Enchantment> powerEnchantment = world.registryAccess().holderOrThrow(Enchantments.POWER);
                  Holder<Enchantment> punchEnchantment = world.registryAccess().holderOrThrow(Enchantments.PUNCH);
                  Holder<Enchantment> flameEnchantment = world.registryAccess().holderOrThrow(Enchantments.FLAME);
                  Holder<Enchantment> piercingEnchantment = world.registryAccess().holderOrThrow(Enchantments.PIERCING);
                  int powerLevel = EnchantmentHelper.getTagEnchantmentLevel(powerEnchantment, itemStack);
                  int punchLevel = EnchantmentHelper.getTagEnchantmentLevel(punchEnchantment, itemStack);
                  int flameLevel = EnchantmentHelper.getTagEnchantmentLevel(flameEnchantment, itemStack);
                  int piercingLevel = this.getEffectLevel(itemStack, ItemEffect.piercing)
                     + EnchantmentHelper.getTagEnchantmentLevel(piercingEnchantment, itemStack);

                  for (int i = 0; i < count; i++) {
                     double yaw = baseYaw - multishotSpread * (double)(count - 1) / 2.0 + multishotSpread * (double)i;
                     fireProjectile(
                        itemStack,
                        world,
                        (ArrowItem)ammoStack.getItem(),
                        ammoStack,
                        projectileRemappers,
                        player,
                        (float)basePitch,
                        (float)yaw,
                        projectileVelocity,
                        accuracy,
                        drawProgress,
                        strength,
                        powerLevel,
                        punchLevel,
                        flameLevel,
                        piercingLevel,
                        hasSuspend,
                        infiniteAmmo
                     );
                  }

                  this.applyDamage(1, itemStack, player);
                  this.applyNegativeUsageEffects(entity, itemStack, 1.0);
                  if (drawProgress > 15) {
                     this.applyPositiveUsageEffects(entity, itemStack, 1.0);
                  }
               }

               float pitchBase = projectileVelocity;
               if (velocityBonus > 0.0F) {
                  pitchBase = projectileVelocity - projectileVelocity * velocityBonus;
               } else if (hasSuspend) {
                  pitchBase = projectileVelocity / 2.0F;
               }

               world.playSound(
                  (Player)null,
                  player.getX(),
                  player.getY(),
                  player.getZ(),
                  SoundEvents.ARROW_SHOOT,
                  SoundSource.PLAYERS,
                  0.8F + projectileVelocity * 0.2F,
                  1.9F + world.random.nextFloat() * 0.2F - pitchBase * 0.8F
               );
               if (!infiniteAmmo && !player.getAbilities().instabuild) {
                  ammoStack.shrink(count);
                  if (ammoStack.isEmpty()) {
                     player.getInventory().removeItem(ammoStack);
                  }
               }

               FocusEffect.onFireArrow(player, itemStack);
               player.awardStat(Stats.ITEM_USED.get(this));
            }
         }
      }
   }

   public static void fireProjectile(
      ItemStack itemStack,
      Level world,
      ArrowItem ammoItem,
      ItemStack ammoStack,
      ImmutableList<Function<AbstractArrow, AbstractArrow>> projectileRemappers,
      Player player,
      float basePitch,
      float yaw,
      float projectileVelocity,
      float accuracy,
      int drawProgress,
      double strength,
      int powerLevel,
      int punchLevel,
      int flameLevel,
      int piercingLevel,
      boolean hasSuspend,
      boolean infiniteAmmo
   ) {
      AbstractArrow projectile = ammoItem.createArrow(world, ammoStack, player, itemStack);
      UnmodifiableIterator var20 = projectileRemappers.iterator();

      while (var20.hasNext()) {
         Function<AbstractArrow, AbstractArrow> remapper = (Function<AbstractArrow, AbstractArrow>)var20.next();
         projectile = remapper.apply(projectile);
      }

      projectile.shootFromRotation(player, basePitch, yaw, 0.0F, projectileVelocity * 3.0F, accuracy);
      if (drawProgress >= 20) {
         projectile.setCritArrow(true);
      }

      projectile.setBaseDamage(projectile.getBaseDamage() - 2.0 + strength / 3.0);
      if (powerLevel > 0) {
         projectile.setBaseDamage(projectile.getBaseDamage() + (double)powerLevel * 0.5 + 0.5);
      }

      if (projectileVelocity > 1.0F) {
         projectile.setBaseDamage(projectile.getBaseDamage() / (double)projectileVelocity);
      }

      if (flameLevel > 0) {
         projectile.igniteForSeconds(5.0F);
      }


      if (hasSuspend && drawProgress >= 20) {
         projectile.setNoGravity(true);
      }

      if (infiniteAmmo || player.getAbilities().instabuild && (ammoStack.getItem() == Items.SPECTRAL_ARROW || ammoStack.getItem() == Items.TIPPED_ARROW)) {
         projectile.pickup = Pickup.CREATIVE_ONLY;
      }

      if (hasSuspend && drawProgress >= 20) {
         Vec3 projDir = projectile.getDeltaMovement().normalize();
         Vec3 projPos = projectile.position();

         for (int j = 0; j < 4; j++) {
            Vec3 pos = projPos.add(projDir.scale((double)(2 + j * 2)));
            ((ServerLevel)world).sendParticles(ParticleTypes.END_ROD, pos.x(), pos.y(), pos.z(), 1, 0.0, 0.0, 0.0, 0.01);
         }
      }

      world.addFreshEntity(projectile);
      ModularProjectileSpawnEvent event = new ModularProjectileSpawnEvent(itemStack, ammoStack, player, projectile, world, drawProgress);
      NeoForge.EVENT_BUS.post(event);

   }

   private static int getQuickChargeLevel(ItemStack stack) {
      for (java.util.Map.Entry<Holder<Enchantment>, Integer> entry : stack.getEnchantments().entrySet()) {
         if (entry.getKey().unwrapKey().map(key -> key.equals(Enchantments.QUICK_CHARGE)).orElse(false)) {
            return entry.getValue();
         }
      }
      return 0;
   }

   private boolean isInfinite(Player player, ItemStack bowStack, ItemStack ammoStack) {
      return player.getAbilities().instabuild
         || ammoStack.isEmpty()
            && EnchantmentHelper.getItemEnchantmentLevel(
                  player.level().registryAccess().holderOrThrow(Enchantments.INFINITY), bowStack
               )
               > 0
         || CastOptional.cast(ammoStack.getItem(), ArrowItem.class).map(item -> item.isInfinite(ammoStack, bowStack, player)).orElse(false);
   }

   public int getDrawDuration(ItemStack itemStack) {
      return Math.max(
         (int)(
            20.0
               * (
                  this.getAttributeValue(itemStack, (Attribute)TetraAttributes.drawSpeed.get())
                     - (double)getQuickChargeLevel(itemStack) * 0.2
               )
         ),
         1
      );
   }

   public float getProgress(ItemStack itemStack, @Nullable LivingEntity entity) {
      return Optional.ofNullable(entity)
         .filter(e -> e.getUseItemRemainingTicks() > 0)
         .filter(e -> itemStack.equals(e.getUseItem()))
         .map(e -> (float)(this.getUseDuration(itemStack) - e.getUseItemRemainingTicks()) * 1.0F / (float)this.getDrawDuration(itemStack))
         .orElse(0.0F);
   }

   public float getOverbowProgress(ItemStack itemStack, @Nullable LivingEntity entity) {
      int overbowedLevel = this.getEffectLevel(itemStack, ItemEffect.overbowed);
      return overbowedLevel > 0
         ? Optional.ofNullable(entity)
            .filter(e -> itemStack.equals(e.getUseItem()))
            .<Integer>map(LivingEntity::getUseItemRemainingTicks)
            .map(useCount -> 1.0F - (float)useCount.intValue() / ((float)overbowedLevel * 2.0F))
            .map(progress -> Mth.clamp(progress, 0.0F, 1.0F))
            .orElse(0.0F)
         : 0.0F;
   }

   public int getUseDuration(ItemStack itemStack) {
      int overbowedLevel = this.getEffectLevel(itemStack, ItemEffect.overbowed);
      return overbowedLevel > 0 ? overbowedLevel * 2 + this.getDrawDuration(itemStack) : 37000;
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.BOW;
   }

   public boolean canBeDepleted() {
      return true;
   }

   private String getDrawVariant(ItemStack itemStack, @Nullable LivingEntity entity) {
      float progress = this.getProgress(itemStack, entity);
      if (progress == 0.0F) {
         return "item";
      } else if ((double)progress < 0.65) {
         return "draw_0";
      } else {
         return (double)progress < 0.9 ? "draw_1" : "draw_2";
      }
   }

   public String getModelCacheKey(ItemStack itemStack, LivingEntity entity) {
      String var10000 = IModularItem.super.getModelCacheKey(itemStack, entity);
      return var10000 + ":" + this.getDrawVariant(itemStack, entity);
   }

   @OnlyIn(Dist.CLIENT)
   public ImmutableList<IModuleModel> getModels(ItemStack itemStack, @Nullable LivingEntity entity) {
      String drawVariant = this.getDrawVariant(itemStack, entity);
      return this.getAllModules(itemStack)
         .stream()
         .sorted(Comparator.comparing(m -> m.getRenderLayer()))
         .flatMap(module -> Arrays.stream(module.getModels(itemStack)))
         .filter(Objects::nonNull)
         .filter(model -> model.getType().getPath().equals(drawVariant) || model.getType().getPath().equals("static"))
         .sorted(Comparator.comparing(IModuleModel::getRenderLayer))
         .collect(Collectors.collectingAndThen(Collectors.toList(), ImmutableList::copyOf));
   }

   public int getMaxDamage(ItemStack itemStack) {
      return Optional.of(this.getPropertiesCached(itemStack))
         .map(properties -> (float)(properties.durability + this.baseDurability) * properties.durabilityMultiplier)
         .map(Math::round)
         .orElse(0);
   }

   public void setDamage(ItemStack itemStack, int damage) {
      super.setDamage(itemStack, Math.min(itemStack.getMaxDamage() - 1, damage));
   }
}
