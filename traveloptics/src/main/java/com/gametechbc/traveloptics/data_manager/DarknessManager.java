package com.gametechbc.traveloptics.data_manager;

import com.gametechbc.traveloptics.util.TOItemData;

import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.api.particle.SphereParticleManager;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class DarknessManager {
   public static final int MAX_DARKNESS_POINTS = 300;

   public static int getDarkness(ItemStack stack) {
      return (!TOItemData.get(stack).isEmpty()) && TOItemData.get(stack).contains("Darkness") ? TOItemData.get(stack).getInt("Darkness") : 0;
   }

   public static void setDarkness(ItemStack stack, int points) {
      int cappedPoints = Math.min(points, 300);
      TOItemData.update(stack, tag -> tag.putInt("Darkness", cappedPoints));
   }

   public static void addDarkness(ItemStack stack, Player player, int amount) {
      int currentPoints = getDarkness(stack);
      int newPoints = Math.min(currentPoints + amount, 300);
      setDarkness(stack, newPoints);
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
            player.level().playSound(null, player.blockPosition(), (SoundEvent)ACSoundRegistry.FORSAKEN_GRAB.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         }
      }
   }

   private static void spawnParticlesOnThreshold(Player player, int oldPoints, int newPoints) {
      if (newPoints >= 300 && oldPoints < 300) {
         SphereParticleManager.spawnParticles(player.level(), player, 25, ParticleTypes.SMOKE, ParticleDirection.OUTWARD, 4.0);
      }
   }
}
