package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan;
import net.neoforged.neoforge.common.NeoForge;
import com.inolia_zaicek.more_mod_tetra.Util.MMTItemTagHelper;
import net.minecraft.core.registries.BuiltInRegistries;

import com.inolia_zaicek.more_mod_tetra.MoreModTetra;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class TheCenturyGate {
   private static final ResourceLocation X = ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "global_traveller_x");
   private static final ResourceLocation Y = ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "global_traveller_y");
   private static final ResourceLocation Z = ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "global_traveller_z");
   private static final ResourceLocation WORLD = ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "global_traveller_dimension");
   public static ResourceLocation theCenturyGateNbt = MoreModTetra.getResource("global_traveler");

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.theCenturyGateEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.the_century_gate.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.the_century_gate.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void use(RightClickBlock event) {
      LivingEntity entity = event.getEntity();
      if (entity instanceof Player player) {
         ItemStack mainHandItem = player.getMainHandItem();
         ItemStack offhandItem = player.getOffhandItem();
         if (mainHandItem.getItem() instanceof IModularItem item
            && !mainHandItem.is((Item)BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tetra", "holo")))
            && !offhandItem.is((Item)BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tetra", "holo")))) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.theCenturyGateEffect);
            int currentDamage = mainHandItem.getMaxDamage() - mainHandItem.getDamageValue();
            if (mainEffectLevel > 0.0F && currentDamage > 0 && player.isShiftKeyDown() && !player.getCooldowns().isOnCooldown((Item)item)) {
               Level level = event.getLevel();
               BlockPos pos = event.getPos();
               BlockState state = level.getBlockState(pos);
               Block block = state.getBlock();
               BlockEntity blockEntity = level.getBlockEntity(pos);
               if (blockEntity != null && level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null) != null) {
                  CompoundTag persistentData = MMTItemTagHelper.getOrCreateTag(mainHandItem);
                  if (MMTItemTagHelper.getOrCreateTag(mainHandItem).getInt(String.valueOf(X)) == pos.getX()
                     && persistentData.getInt(String.valueOf(Y)) == pos.getY()
                     && persistentData.getInt(String.valueOf(Z)) == pos.getZ()
                     && persistentData.getString(String.valueOf(WORLD)).equals(level.dimension().location().getPath())) {
                     persistentData.remove(String.valueOf(X));
                     persistentData.remove(String.valueOf(Y));
                     persistentData.remove(String.valueOf(Z));
                     persistentData.remove(String.valueOf(WORLD));
                     player.sendSystemMessage(Component.literal("与容器解绑").withStyle(ChatFormatting.RED));
                  } else {
                     persistentData.putInt(String.valueOf(X), pos.getX());
                     persistentData.putInt(String.valueOf(Y), pos.getY());
                     persistentData.putInt(String.valueOf(Z), pos.getZ());
                     persistentData.putString(String.valueOf(WORLD), level.dimension().location().getPath());
                     player.sendSystemMessage(Component.literal("绑定容器").withStyle(ChatFormatting.YELLOW));
                  }
               }

               player.getCooldowns().addCooldown((Item)item, 20);
               event.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent
   public static void drop(LivingDropsEvent event) {
      if (event.getEntity() != null && event.getSource().getEntity() instanceof LivingEntity attacker) {
         Entity mob = event.getEntity();
         Collection<ItemEntity> itemEntities = event.getDrops();
         List<ItemStack> generatedLoot = new ArrayList<>();

         for (ItemEntity itemEntity : itemEntities) {
            generatedLoot.add(itemEntity.getItem());
         }

         ItemStack mainHandItem = attacker.getMainHandItem();
         ItemStack offhandItem = attacker.getOffhandItem();
         if (mainHandItem.getItem() instanceof IModularItem item
            && !mainHandItem.is((Item)BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tetra", "holo")))
            && !offhandItem.is((Item)BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tetra", "holo")))) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.theCenturyGateEffect);
            int currentDamage = mainHandItem.getMaxDamage() - mainHandItem.getDamageValue();
            if (mainEffectLevel > 0.0F && currentDamage > 0) {
               String persistentNBT = MMTItemTagHelper.getOrCreateTag(mainHandItem).getString(String.valueOf(theCenturyGateNbt));
               CompoundTag persistentData = MMTItemTagHelper.getOrCreateTag(mainHandItem);
               BlockPos pos = new BlockPos(
                  persistentData.getInt(String.valueOf(X)), persistentData.getInt(String.valueOf(Y)), persistentData.getInt(String.valueOf(Z))
               );
               ResourceLocation dimensionLocation = ResourceLocation.parse(persistentData.getString(String.valueOf(WORLD)));
               ServerLevel level = mob.level().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, dimensionLocation));
               if (level != null) {
                  BlockEntity block = level.getBlockEntity(pos);
                  if (block != null) {
                     IItemHandler inventory = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
                     if (inventory != null) {
                        Iterator<ItemStack> iterator = generatedLoot.iterator();
                        List<ItemStack> leftover = new ArrayList<>();

                        while (iterator.hasNext()) {
                           ItemStack stack = iterator.next();
                           ItemStack remainder = ItemHandlerHelper.insertItemStacked(inventory, stack, false);
                           if (!remainder.isEmpty()) {
                              leftover.add(remainder);
                           }
                        }

                        generatedLoot.clear();
                        generatedLoot.addAll(leftover);
                        event.getDrops().clear();
                     }
                  }
               }
            }
         }
      }
   }
}
