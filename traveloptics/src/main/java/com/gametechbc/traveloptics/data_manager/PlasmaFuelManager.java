package com.gametechbc.traveloptics.data_manager;

import com.gametechbc.traveloptics.util.TOItemData;

import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.api.particle.SphereParticleManager;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.github.L_Ender.cataclysm.client.particle.Options.LightningParticleOptions;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class PlasmaFuelManager {
   public static final int MAX_PLASMA_POINTS = 300;

   public static int getPlasmaFuel(ItemStack stack) {
      return (!TOItemData.get(stack).isEmpty()) && TOItemData.get(stack).contains("PlasmaFuel") ? TOItemData.get(stack).getInt("PlasmaFuel") : 0;
   }

   public static void setPlasmaFuel(ItemStack stack, int points) {
      int cappedPoints = Math.min(points, 300);
      TOItemData.update(stack, tag -> tag.putInt("PlasmaFuel", cappedPoints));
   }

   public static void addPlasmaFuel(ItemStack stack, Player player, int amount) {
      int currentPoints = getPlasmaFuel(stack);
      int newPoints = Math.min(currentPoints + amount, 300);
      setPlasmaFuel(stack, newPoints);
      playSoundOnThreshold(player, currentPoints, newPoints);
      spawnParticlesOnThreshold(player, currentPoints, newPoints);
   }

   public static void displayActionBar(Player player, int points) {
      if (player instanceof ServerPlayer) {
         int percentage = (int)((double)points / 300.0 * 100.0);
         Component message = points >= 300
            ? Component.literal("⚡ Plasma Fuel: " + percentage + "%").withStyle(style -> style.withColor(15219515)).withStyle(ChatFormatting.BOLD)
            : Component.literal("⚡ Plasma Fuel: " + percentage + "%").withStyle(style -> style.withColor(16476957));
         player.displayClientMessage(message, true);
      }
   }

   private static void playSoundOnThreshold(Player player, int oldPoints, int newPoints) {
      if (!player.level().isClientSide()) {
         if (newPoints >= 300 && oldPoints < 300) {
            player.level().playSound(null, player.blockPosition(), (SoundEvent)TravelopticsSounds.JETPACK_FUEL_FULL.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         }
      }
   }

   private static void spawnParticlesOnThreshold(Player player, int oldPoints, int newPoints) {
      if (newPoints >= 300 && oldPoints < 300) {
         SphereParticleManager.spawnParticles(player.level(), player, 25, new LightningParticleOptions(255, 26, 0), ParticleDirection.OUTWARD, 4.0);
      }
   }
}
