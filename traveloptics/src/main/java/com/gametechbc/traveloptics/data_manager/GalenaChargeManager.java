package com.gametechbc.traveloptics.data_manager;

import com.gametechbc.traveloptics.util.TOItemData;

import com.github.L_Ender.cataclysm.client.particle.Options.LightningParticleOptions;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class GalenaChargeManager {
   public static final int MAX_GALENA_CHARGE = 50;
   private static final String AZURE_CHARGE_TAG = "AzureCharge";
   private static final String SCARLET_CHARGE_TAG = "ScarletCharge";
   public static final int AZURE_COLOR_R = 0;
   public static final int AZURE_COLOR_G = 191;
   public static final int AZURE_COLOR_B = 255;
   public static final int SCARLET_COLOR_R = 255;
   public static final int SCARLET_COLOR_G = 36;
   public static final int SCARLET_COLOR_B = 0;

   public static int getAzureCharge(ItemStack stack) {
      return (!TOItemData.get(stack).isEmpty()) && TOItemData.get(stack).contains("AzureCharge") ? TOItemData.get(stack).getInt("AzureCharge") : 0;
   }

   public static void setAzureCharge(ItemStack stack, int charge) {
      int cappedCharge = Math.min(charge, 50);
      TOItemData.update(stack, tag -> tag.putInt("AzureCharge", cappedCharge));
   }

   public static void addAzureCharge(ItemStack stack, LivingEntity entity, int amount) {
      int currentCharge = getAzureCharge(stack);
      int newCharge = Math.min(currentCharge + amount, 50);
      setAzureCharge(stack, newCharge);
      spawnAzureParticles(entity);
   }

   public static int getScarletCharge(ItemStack stack) {
      return (!TOItemData.get(stack).isEmpty()) && TOItemData.get(stack).contains("ScarletCharge") ? TOItemData.get(stack).getInt("ScarletCharge") : 0;
   }

   public static void setScarletCharge(ItemStack stack, int charge) {
      int cappedCharge = Math.min(charge, 50);
      TOItemData.update(stack, tag -> tag.putInt("ScarletCharge", cappedCharge));
   }

   public static void addScarletCharge(ItemStack stack, LivingEntity entity, int amount) {
      int currentCharge = getScarletCharge(stack);
      int newCharge = Math.min(currentCharge + amount, 50);
      setScarletCharge(stack, newCharge);
      spawnScarletParticles(entity);
   }

   public static int getTotalCharge(ItemStack stack) {
      return getAzureCharge(stack) + getScarletCharge(stack);
   }

   public static boolean hasAnyCharge(ItemStack stack) {
      return getAzureCharge(stack) > 0 || getScarletCharge(stack) > 0;
   }

   public static boolean isMaxCharged(ItemStack stack) {
      return getAzureCharge(stack) >= 50 || getScarletCharge(stack) >= 50;
   }

   public static void clearAllCharges(ItemStack stack) {
      setAzureCharge(stack, 0);
      setScarletCharge(stack, 0);
   }

   public static boolean consumeAzureCharge(ItemStack stack, int amount) {
      int currentCharge = getAzureCharge(stack);
      if (currentCharge >= amount) {
         setAzureCharge(stack, currentCharge - amount);
         return true;
      } else {
         return false;
      }
   }

   public static boolean consumeScarletCharge(ItemStack stack, int amount) {
      int currentCharge = getScarletCharge(stack);
      if (currentCharge >= amount) {
         setScarletCharge(stack, currentCharge - amount);
         return true;
      } else {
         return false;
      }
   }

   public static void transferAzureToScarlet(ItemStack stack, int amount) {
      int azureCharge = getAzureCharge(stack);
      int transferAmount = Math.min(amount, azureCharge);
      if (transferAmount > 0) {
         setAzureCharge(stack, azureCharge - transferAmount);
         addScarletCharge(stack, null, transferAmount);
      }
   }

   public static void transferScarletToAzure(ItemStack stack, int amount) {
      int scarletCharge = getScarletCharge(stack);
      int transferAmount = Math.min(amount, scarletCharge);
      if (transferAmount > 0) {
         setScarletCharge(stack, scarletCharge - transferAmount);
         addAzureCharge(stack, null, transferAmount);
      }
   }

   public static void addAzureCharge(ItemStack stack, int amount) {
      int currentCharge = getAzureCharge(stack);
      int newCharge = Math.min(currentCharge + amount, 50);
      setAzureCharge(stack, newCharge);
   }

   public static void addScarletCharge(ItemStack stack, int amount) {
      int currentCharge = getScarletCharge(stack);
      int newCharge = Math.min(currentCharge + amount, 50);
      setScarletCharge(stack, newCharge);
   }

   private static void spawnAzureParticles(LivingEntity entity) {
      if (!entity.level().isClientSide) {
         for (int i = 0; i < 5; i++) {
            double offsetX = (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth();
            double offsetY = entity.getRandom().nextDouble() * (double)entity.getBbHeight();
            double offsetZ = (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth();
            MagicManager.spawnParticles(
               entity.level(),
               new LightningParticleOptions(0, 191, 255),
               entity.getX() + offsetX,
               entity.getY() + offsetY,
               entity.getZ() + offsetZ,
               1,
               0.0,
               0.0,
               0.0,
               0.3,
               false
            );
         }
      }
   }

   private static void spawnScarletParticles(LivingEntity entity) {
      if (!entity.level().isClientSide) {
         for (int i = 0; i < 5; i++) {
            double offsetX = (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth();
            double offsetY = entity.getRandom().nextDouble() * (double)entity.getBbHeight();
            double offsetZ = (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth();
            MagicManager.spawnParticles(
               entity.level(),
               new LightningParticleOptions(255, 36, 0),
               entity.getX() + offsetX,
               entity.getY() + offsetY,
               entity.getZ() + offsetZ,
               1,
               0.0,
               0.0,
               0.0,
               0.3,
               false
            );
         }
      }
   }
}
