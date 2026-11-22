package com.inolia_zaicek.more_mod_tetra.Util;
import net.minecraft.core.Holder;

import com.google.common.collect.Lists;
import java.lang.invoke.MethodHandle;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

public class MMTUtil {
   private static final MethodHandle handle_LivingEntity_getDeathSound = null;

   public static List<Mob> mobList(double range, LivingEntity entity) {
      double x = entity.getX();
      double y = entity.getY();
      double z = entity.getZ();
      return entity.getCommandSenderWorld().getEntitiesOfClass(Mob.class, new AABB(x + range, y + range, z + range, x - range, y - range, z - range));
   }

   public static boolean no2SameCurio(LivingEntity living, Item item) {
      return no2SameCurio(living, (Predicate<ItemStack>)(stack -> stack.getItem() == item));
   }

   public static boolean no2SameCurio(LivingEntity living, Predicate<ItemStack> predicate) {
      Map<Item, Integer> itemCountMap = new HashMap<>();
      AtomicBoolean isWithinLimit = new AtomicBoolean(true);
      CuriosApi.getCuriosInventory(living).ifPresent(handler -> {
         for (ICurioStacksHandler curioStacksHandler : handler.getCurios().values()) {
            IDynamicStackHandler stackHandler = curioStacksHandler.getStacks();

            for (int i = 0; i < stackHandler.getSlots(); i++) {
               ItemStack stack = stackHandler.getStackInSlot(i);
               if (!stack.isEmpty() && predicate.test(stack)) {
                  itemCountMap.put(stack.getItem(), itemCountMap.getOrDefault(stack.getItem(), 0) + 1);
                  if (itemCountMap.get(stack.getItem()) >= 2) {
                     isWithinLimit.set(false);
                     return;
                  }
               }
            }

            if (!isWithinLimit.get()) {
               break;
            }
         }
      });
      return isWithinLimit.get();
   }

   public static boolean noSameCurio(LivingEntity living, Item item) {
      return noSameCurio(living, (Predicate<ItemStack>)(itemStack -> itemStack.getItem() == item));
   }

   public static boolean noSameCurio(LivingEntity living, Predicate<ItemStack> predicate) {
      AtomicBoolean isEmpty = new AtomicBoolean(true);
      CuriosApi.getCuriosInventory(living).ifPresent(handler -> {
         for (ICurioStacksHandler curioStacksHandler : handler.getCurios().values()) {
            IDynamicStackHandler stackHandler = curioStacksHandler.getStacks();

            for (int i = 0; i < stackHandler.getSlots(); i++) {
               ItemStack stack = stackHandler.getStackInSlot(i);
               if (!stack.isEmpty() && predicate.test(stack)) {
                  isEmpty.set(false);
                  return;
               }
            }
         }
      });
      return isEmpty.get();
   }

   public static List<Player> PlayerList(double range, LivingEntity entity) {
      double x = entity.getX();
      double y = entity.getY();
      double z = entity.getZ();
      return entity.getCommandSenderWorld().getEntitiesOfClass(Player.class, new AABB(x + range, y + range, z + range, x - range, y - range, z - range));
   }

   public static int getEnchantmentsCount(ItemStack stack) {
      Map<Holder<Enchantment>, Integer> enchantments = stack.getEnchantments().entrySet().stream()
         .collect(java.util.stream.Collectors.toMap(java.util.Map.Entry::getKey, java.util.Map.Entry::getValue));
      int count = 0;

      for (Integer level : enchantments.values()) {
         if (level > 0) {
            count++;
         }
      }

      return count;
   }

   @Nullable
   public static SoundEvent getDeathSound(LivingEntity living) {
      SoundEvent sound = null;
      if (handle_LivingEntity_getDeathSound != null) {
         try {
            sound = (SoundEvent)handle_LivingEntity_getDeathSound.invokeExact((LivingEntity)living);
         } catch (Throwable var3) {
         }
      }

      return sound;
   }

   public static int getTotalEnchantmentsAmount(Player player) {
      int totalCount = 0;

      for (ItemStack stack : getFullEquipment(player)) {
         if (stack != null) {
            totalCount += getEnchantmentsCount(stack);
         }
      }

      return totalCount;
   }

   public static List<ItemStack> getFullEquipment(Player player) {
      List<ItemStack> equipmentStacks = Lists.newArrayList();
      equipmentStacks.add(player.getMainHandItem());
      equipmentStacks.add(player.getOffhandItem());
      equipmentStacks.addAll(player.getInventory().armor);
      if (CuriosApi.getCuriosInventory(player).isPresent()) {
         ICuriosItemHandler handler = CuriosApi.getCuriosInventory(player).orElse(null);
         Map<String, ICurioStacksHandler> curios = handler.getCurios();

         for (Entry<String, ICurioStacksHandler> entry : curios.entrySet()) {
            ICurioStacksHandler stacksHandler = entry.getValue();
            IDynamicStackHandler stackHandler = stacksHandler.getStacks();

            for (int i = 0; i < stackHandler.getSlots(); i++) {
               ItemStack stack = stackHandler.getStackInSlot(i);
               equipmentStacks.add(stack);
            }
         }
      }

      return equipmentStacks;
   }

   public static boolean canAttack(LivingEntity attacked, LivingEntity attacker) {
      boolean can = true;
      if (can && !(attacked instanceof Enemy) && !attacker.isCrouching()) {
         can = false;
      }

      if (can && attacker == attacked) {
         can = false;
      }

      if (EntityType.getKey(attacked.getType()).toString().equals("dummmmmmy:target_dummy")) {
         can = true;
      }

      if (attacked instanceof Mob mob && mob.getTarget() == attacker) {
         can = true;
      }

      if (can) {
         if (attacked instanceof OwnableEntity ownableEntity && ownableEntity.getOwnerUUID() != null && ownableEntity.getOwner() == attacker) {
            can = false;
         }

         if (attacked instanceof OwnableEntity ownableEntity && ownableEntity.getOwner() instanceof Player) {
            can = false;
         }

      }

      return can;
   }
}
