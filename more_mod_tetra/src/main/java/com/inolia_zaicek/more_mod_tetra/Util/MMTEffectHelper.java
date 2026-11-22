package com.inolia_zaicek.more_mod_tetra.Util;

import java.util.ArrayList;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.IModularItem;

public class MMTEffectHelper {
   public static MMTEffectHelper INSTANCE;

   public static MMTEffectHelper getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new MMTEffectHelper();
      }

      return INSTANCE;
   }

   public int getMainHandEffectLevel(LivingEntity livingEntity, ItemEffect effect) {
      if (livingEntity != null) {
         ItemStack mainHandItem = livingEntity.getMainHandItem();
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float level = (float)item.getEffectLevel(mainHandItem, effect);
            return level > 0.0F ? (int)level : 0;
         }
      }

      return 0;
   }

   public float getMainHandEffectEfficiency(LivingEntity livingEntity, ItemEffect effect) {
      if (livingEntity != null) {
         ItemStack mainHandItem = livingEntity.getMainHandItem();
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float efficiency = item.getEffectEfficiency(mainHandItem, effect);
            return efficiency > 0.0F ? efficiency : 0.0F;
         }
      }

      return 0.0F;
   }

   public int getOffHandEffectLevel(LivingEntity livingEntity, ItemEffect effect) {
      if (livingEntity != null) {
         ItemStack offhandItem = livingEntity.getOffhandItem();
         if (offhandItem.getItem() instanceof IModularItem item) {
            float level = (float)item.getEffectLevel(offhandItem, effect);
            return level > 0.0F ? (int)level : 0;
         }
      }

      return 0;
   }

   public float getOffHandEffectEfficiency(LivingEntity livingEntity, ItemEffect effect) {
      if (livingEntity != null) {
         ItemStack offhandItem = livingEntity.getOffhandItem();
         if (offhandItem.getItem() instanceof IModularItem item) {
            float efficiency = item.getEffectEfficiency(offhandItem, effect);
            return efficiency > 0.0F ? efficiency : 0.0F;
         }
      }

      return 0.0F;
   }

   public int getMainOffHandSumEffectLevel(LivingEntity livingEntity, ItemEffect effect) {
      int effectLevel = 0;
      if (livingEntity != null) {
         ItemStack mainHandItem = livingEntity.getMainHandItem();
         ItemStack offhandItem = livingEntity.getOffhandItem();
         if (mainHandItem.getItem() instanceof IModularItem item) {
            effectLevel += item.getEffectLevel(mainHandItem, effect);
         }

         if (offhandItem.getItem() instanceof IModularItem item) {
            effectLevel += item.getEffectLevel(offhandItem, effect);
         }
      }

      return effectLevel;
   }

   public float getMainOffHandSumEffectEfficiency(LivingEntity livingEntity, ItemEffect effect) {
      float EffectEfficiency = 0.0F;
      if (livingEntity != null) {
         ItemStack mainHandItem = livingEntity.getMainHandItem();
         ItemStack offhandItem = livingEntity.getOffhandItem();
         if (mainHandItem.getItem() instanceof IModularItem item) {
            EffectEfficiency += item.getEffectEfficiency(mainHandItem, effect);
         }

         if (offhandItem.getItem() instanceof IModularItem item) {
            EffectEfficiency += item.getEffectEfficiency(offhandItem, effect);
         }
      }

      return EffectEfficiency;
   }

   public int getMainOffHandMaxEffectLevel(LivingEntity livingEntity, ItemEffect effect) {
      int maxEffectLevel = 0;
      if (livingEntity != null) {
         ItemStack mainHandItem = livingEntity.getMainHandItem();
         ItemStack offhandItem = livingEntity.getOffhandItem();
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainLevel = (float)item.getEffectLevel(mainHandItem, effect);
            if (mainLevel > 0.0F) {
               maxEffectLevel = Math.max(maxEffectLevel, (int)mainLevel);
            }
         }

         if (offhandItem.getItem() instanceof IModularItem itemx) {
            float offLevel = (float)itemx.getEffectLevel(offhandItem, effect);
            if (offLevel > 0.0F) {
               maxEffectLevel = Math.max(maxEffectLevel, (int)offLevel);
            }
         }
      }

      return maxEffectLevel;
   }

   public float getMainOffHandMaxEffectEfficiency(LivingEntity livingEntity, ItemEffect effect) {
      float maxEffectEfficiency = 0.0F;
      if (livingEntity != null) {
         ItemStack mainHandItem = livingEntity.getMainHandItem();
         ItemStack offhandItem = livingEntity.getOffhandItem();
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainLevel = item.getEffectEfficiency(mainHandItem, effect);
            if (mainLevel > 0.0F) {
               maxEffectEfficiency = Math.max(maxEffectEfficiency, mainLevel);
            }
         }

         if (offhandItem.getItem() instanceof IModularItem itemx) {
            float offLevel = itemx.getEffectEfficiency(offhandItem, effect);
            if (offLevel > 0.0F) {
               maxEffectEfficiency = Math.max(maxEffectEfficiency, offLevel);
            }
         }
      }

      return maxEffectEfficiency;
   }

   public int getHeadArmorEffectLevel(LivingEntity livingEntity, ItemEffect effect) {
      if (livingEntity != null) {
         ItemStack headArmorItem = livingEntity.getItemBySlot(EquipmentSlot.HEAD);
         if (headArmorItem.getItem() instanceof IModularItem item) {
            float level = (float)item.getEffectLevel(headArmorItem, effect);
            return level > 0.0F ? (int)level : 0;
         }
      }

      return 0;
   }

   public float getHeadArmorEffectEfficiency(LivingEntity livingEntity, ItemEffect effect) {
      if (livingEntity != null) {
         ItemStack headArmorItem = livingEntity.getItemBySlot(EquipmentSlot.HEAD);
         if (headArmorItem.getItem() instanceof IModularItem item) {
            float level = item.getEffectEfficiency(headArmorItem, effect);
            return level > 0.0F ? level : 0.0F;
         }
      }

      return 0.0F;
   }

   public int getChestArmorEffectLevel(LivingEntity livingEntity, ItemEffect effect) {
      if (livingEntity != null) {
         ItemStack chestArmorItem = livingEntity.getItemBySlot(EquipmentSlot.CHEST);
         if (chestArmorItem.getItem() instanceof IModularItem item) {
            float level = (float)item.getEffectLevel(chestArmorItem, effect);
            return level > 0.0F ? (int)level : 0;
         }
      }

      return 0;
   }

   public float getChestArmorEffectEfficiency(LivingEntity livingEntity, ItemEffect effect) {
      if (livingEntity != null) {
         ItemStack chestArmorItem = livingEntity.getItemBySlot(EquipmentSlot.CHEST);
         if (chestArmorItem.getItem() instanceof IModularItem item) {
            float level = item.getEffectEfficiency(chestArmorItem, effect);
            return level > 0.0F ? level : 0.0F;
         }
      }

      return 0.0F;
   }

   public int getLegsArmorEffectLevel(LivingEntity livingEntity, ItemEffect effect) {
      if (livingEntity != null) {
         ItemStack legsArmorItem = livingEntity.getItemBySlot(EquipmentSlot.LEGS);
         if (legsArmorItem.getItem() instanceof IModularItem item) {
            float level = (float)item.getEffectLevel(legsArmorItem, effect);
            return level > 0.0F ? (int)level : 0;
         }
      }

      return 0;
   }

   public float getLegsArmorEffectEfficiency(LivingEntity livingEntity, ItemEffect effect) {
      if (livingEntity != null) {
         ItemStack legsArmorItem = livingEntity.getItemBySlot(EquipmentSlot.LEGS);
         if (legsArmorItem.getItem() instanceof IModularItem item) {
            float level = item.getEffectEfficiency(legsArmorItem, effect);
            return level > 0.0F ? level : 0.0F;
         }
      }

      return 0.0F;
   }

   public int getFeetArmorEffectLevel(LivingEntity livingEntity, ItemEffect effect) {
      if (livingEntity != null) {
         ItemStack bootsArmorItem = livingEntity.getItemBySlot(EquipmentSlot.FEET);
         if (bootsArmorItem.getItem() instanceof IModularItem item) {
            float level = (float)item.getEffectLevel(bootsArmorItem, effect);
            return level > 0.0F ? (int)level : 0;
         }
      }

      return 0;
   }

   public float getFeetArmorEffectEfficiency(LivingEntity livingEntity, ItemEffect effect) {
      if (livingEntity != null) {
         ItemStack bootsArmorItem = livingEntity.getItemBySlot(EquipmentSlot.FEET);
         if (bootsArmorItem.getItem() instanceof IModularItem item) {
            float level = item.getEffectEfficiency(bootsArmorItem, effect);
            return level > 0.0F ? level : 0.0F;
         }
      }

      return 0.0F;
   }

   public int getAllArmorSumEffectLevel(LivingEntity livingEntity, ItemEffect effect) {
      return this.getHeadArmorEffectLevel(livingEntity, effect)
         + this.getChestArmorEffectLevel(livingEntity, effect)
         + this.getLegsArmorEffectLevel(livingEntity, effect)
         + this.getFeetArmorEffectLevel(livingEntity, effect);
   }

   public float getAllArmorSumEffectEfficiency(LivingEntity livingEntity, ItemEffect effect) {
      return this.getHeadArmorEffectEfficiency(livingEntity, effect)
         + this.getChestArmorEffectEfficiency(livingEntity, effect)
         + this.getLegsArmorEffectEfficiency(livingEntity, effect)
         + this.getFeetArmorEffectEfficiency(livingEntity, effect);
   }

   public int getAllArmorMaxEffectLevel(LivingEntity livingEntity, ItemEffect effect) {
      int headLevel = this.getHeadArmorEffectLevel(livingEntity, effect);
      int chestLevel = this.getChestArmorEffectLevel(livingEntity, effect);
      int legsLevel = this.getLegsArmorEffectLevel(livingEntity, effect);
      int bootsLevel = this.getFeetArmorEffectLevel(livingEntity, effect);
      return Math.max(Math.max(headLevel, chestLevel), Math.max(legsLevel, bootsLevel));
   }

   public float getAllArmorMaxEffectEfficiency(LivingEntity livingEntity, ItemEffect effect) {
      float headLevel = this.getHeadArmorEffectEfficiency(livingEntity, effect);
      float chestLevel = this.getChestArmorEffectEfficiency(livingEntity, effect);
      float legsLevel = this.getLegsArmorEffectEfficiency(livingEntity, effect);
      float bootsLevel = this.getFeetArmorEffectEfficiency(livingEntity, effect);
      return Math.max(Math.max(headLevel, chestLevel), Math.max(legsLevel, bootsLevel));
   }

   public int getAllEffectLevel(LivingEntity livingEntity, ItemEffect effect) {
      return this.getHeadArmorEffectLevel(livingEntity, effect)
         + this.getChestArmorEffectLevel(livingEntity, effect)
         + this.getLegsArmorEffectLevel(livingEntity, effect)
         + this.getFeetArmorEffectLevel(livingEntity, effect)
         + this.getMainOffHandMaxEffectLevel(livingEntity, effect);
   }

   public float getAllEffectEfficiency(LivingEntity livingEntity, ItemEffect effect) {
      return this.getHeadArmorEffectEfficiency(livingEntity, effect)
         + this.getChestArmorEffectEfficiency(livingEntity, effect)
         + this.getLegsArmorEffectEfficiency(livingEntity, effect)
         + this.getFeetArmorEffectEfficiency(livingEntity, effect)
         + this.getMainOffHandMaxEffectEfficiency(livingEntity, effect);
   }

   public static void trackPastPositions(ArrayList<MMTEffectHelper.PastPosition> pastPositions, Vec3 currentPosition, float distanceThreshold) {
      for (MMTEffectHelper.PastPosition pastPosition : pastPositions) {
         pastPosition.time++;
      }

      if (!pastPositions.isEmpty()) {
         MMTEffectHelper.PastPosition latest = pastPositions.get(pastPositions.size() - 1);
         float distance = (float)latest.position.distanceTo(currentPosition);
         if (distance > distanceThreshold) {
            pastPositions.add(new MMTEffectHelper.PastPosition(currentPosition, 0));
         }
      } else {
         pastPositions.add(new MMTEffectHelper.PastPosition(currentPosition, 0));
      }
   }

   public static void amplifyEffect(MobEffectInstance instance, LivingEntity target, int addedAmplifier, int cap) {
      int amplifier = Math.max(Math.min(cap, instance.getAmplifier() + addedAmplifier), instance.getAmplifier());
      syncEffect(instance, target, instance.getDuration(), amplifier);
   }

   public static void amplifyEffect(MobEffectInstance instance, LivingEntity target, int addedAmplifier) {
      syncEffect(instance, target, instance.getDuration(), instance.getAmplifier() + addedAmplifier);
   }

   public static void extendEffect(MobEffectInstance instance, LivingEntity target, int addedDuration, int cap) {
      int duration = Math.max(Math.min(cap, instance.getDuration() + addedDuration), instance.getDuration());
      syncEffect(instance, target, duration, instance.getAmplifier());
   }

   public static void extendEffect(MobEffectInstance instance, LivingEntity target, int addedDuration) {
      syncEffect(instance, target, instance.getDuration() + addedDuration, instance.getAmplifier());
   }

   public static void shortenEffect(MobEffectInstance instance, LivingEntity target, int removedDuration) {
      syncEffect(instance, target, instance.getDuration() - removedDuration, instance.getAmplifier());
   }

   public static void syncEffect(MobEffectInstance instance, LivingEntity target) {
      syncEffect(instance, target, instance.getDuration(), instance.getAmplifier());
   }

   private static void syncEffect(MobEffectInstance instance, LivingEntity target, int duration, int amplifier) {
      target.addEffect(
         new MobEffectInstance(
            instance.getEffect(), duration, amplifier, instance.isAmbient(), instance.isVisible(), instance.showIcon()
         )
      );
   }

   public static class PastPosition {
      public Vec3 position;
      public int time;

      public PastPosition(Vec3 position, int time) {
         this.position = position;
         this.time = time;
      }
   }
}
