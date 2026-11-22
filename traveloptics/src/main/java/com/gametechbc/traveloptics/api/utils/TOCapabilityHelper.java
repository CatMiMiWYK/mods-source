package com.gametechbc.traveloptics.api.utils;

import com.gametechbc.traveloptics.api.capability.ClientStoryProgressionData;
import com.gametechbc.traveloptics.api.capability.PlayerStoryProgressionData;
import com.gametechbc.traveloptics.api.capability.PlayerStoryProgressionProvider;
import com.gametechbc.traveloptics.effects.flames_reborn.FlamesRebornHandler;
import com.gametechbc.traveloptics.effects.reversal.ReversalComboManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class TOCapabilityHelper {
   public static int getEchoPullPityCount(ServerPlayer player) {
      return PlayerStoryProgressionProvider.of(player).map(PlayerStoryProgressionData::getEchoPullPityCount).orElse(0);
   }

   public static void setEchoPullPityCount(ServerPlayer player, int count) {
      PlayerStoryProgressionProvider.of(player).ifPresent(data -> {
         data.setEchoPullPityCount(count);
         data.syncToPlayer(player);
      });
   }

   public static void resetEchoPullPityCount(ServerPlayer player) {
      PlayerStoryProgressionProvider.of(player).ifPresent(data -> {
         data.setEchoPullPityCount(0);
         data.syncToPlayer(player);
      });
   }

   public static int getEchoBonusSpellPityCount(ServerPlayer player) {
      return PlayerStoryProgressionProvider.of(player).map(PlayerStoryProgressionData::getEchoBonusSpellPityCount).orElse(0);
   }

   public static void resetEchoBonusSpellPityCount(ServerPlayer player) {
      PlayerStoryProgressionProvider.of(player).ifPresent(data -> {
         data.setEchoBonusSpellPityCount(0);
         data.syncToPlayer(player);
      });
   }

   public static boolean hasEchoLostFiftyFifty(ServerPlayer player) {
      return PlayerStoryProgressionProvider.of(player).map(PlayerStoryProgressionData::hasEchoLostFiftyFifty).orElse(false);
   }

   public static void setEchoLostFiftyFifty(ServerPlayer player, boolean lost) {
      PlayerStoryProgressionProvider.of(player).ifPresent(data -> {
         data.setEchoLostFiftyFifty(lost);
         data.syncToPlayer(player);
      });
   }

   public static void setEchoBonusSpellPityCount(ServerPlayer player, int count) {
      PlayerStoryProgressionProvider.of(player).ifPresent(data -> {
         data.setEchoBonusSpellPityCount(count);
         data.syncToPlayer(player);
      });
   }

   public static int addReversalComboStack(ServerPlayer player) {
      return PlayerStoryProgressionProvider.of(player).map(data -> {
         int stacks = data.addReversalComboStack();
         data.syncToPlayer(player);
         return stacks;
      }).orElse(0);
   }

   public static void clearReversalComboStacks(ServerPlayer player) {
      PlayerStoryProgressionProvider.of(player).ifPresent(data -> {
         data.clearReversalComboStacks();
         data.syncToPlayer(player);
      });
   }

   public static int getReversalComboStacks(ServerPlayer player) {
      return PlayerStoryProgressionProvider.of(player).map(PlayerStoryProgressionData::getReversalComboStacks).orElse(0);
   }

   public static float getReversalComboMultiplier(ServerPlayer player) {
      return ReversalComboManager.getComboMultiplier(getReversalComboStacks(player));
   }

   public static boolean isOnCooldown(Player player, String key) {
      return PlayerStoryProgressionProvider.of(player).map(data -> data.isOnCooldown(key)).orElse(false);
   }

   public static int getCooldown(Player player, String key) {
      return PlayerStoryProgressionProvider.of(player).map(data -> data.getCooldown(key)).orElse(0);
   }

   public static void setCooldown(Player player, String key, int ticks) {
      PlayerStoryProgressionProvider.of(player).ifPresent(data -> {
         data.setCooldown(key, ticks);
         if (player instanceof ServerPlayer serverPlayer) {
            data.syncToPlayer(serverPlayer);
         }
      });
   }

   public static void clearCooldown(Player player, String key) {
      PlayerStoryProgressionProvider.of(player).ifPresent(data -> {
         data.clearCooldown(key);
         if (player instanceof ServerPlayer serverPlayer) {
            data.syncToPlayer(serverPlayer);
         }
      });
   }

   public static void grantFallImmunity(ServerPlayer player) {
      PlayerStoryProgressionProvider.of(player).ifPresent(PlayerStoryProgressionData::grantFallImmunity);
   }

   public static boolean consumeFallImmunity(ServerPlayer player) {
      return PlayerStoryProgressionProvider.of(player).map(PlayerStoryProgressionData::consumeFallImmunity).orElse(false);
   }

   public static void recordFlamesRebornAnchor(ServerPlayer player) {
      PlayerStoryProgressionProvider.of(player).ifPresent(data -> {
         data.setFlamesRebornAnchor(new FlamesRebornHandler.RecordedPosition(player.position(), player.level().dimension(), player.getHealth()));
         data.syncToPlayer(player);
      });
   }

   public static FlamesRebornHandler.RecordedPosition getFlamesRebornAnchor(Player player) {
      return (FlamesRebornHandler.RecordedPosition)PlayerStoryProgressionProvider.of(player)
         .map(PlayerStoryProgressionData::getFlamesRebornAnchor)
         .orElse(null);
   }

   public static void clearFlamesRebornAnchor(ServerPlayer player) {
      PlayerStoryProgressionProvider.of(player).ifPresent(data -> {
         data.setFlamesRebornAnchor(null);
         data.syncToPlayer(player);
      });
   }

   public static void addLingeringStrain(ServerPlayer player, float damage) {
      PlayerStoryProgressionProvider.of(player).ifPresent(data -> {
         data.addLingeringStrain(damage);
         data.syncToPlayer(player);
      });
   }

   public static float getLingeringStrainDamage(Player player) {
      return PlayerStoryProgressionProvider.of(player).map(PlayerStoryProgressionData::getLingeringStrainDamage).orElse(0.0F);
   }

   public static boolean hasLingeringStrain(Player player) {
      return PlayerStoryProgressionProvider.of(player).map(PlayerStoryProgressionData::hasLingeringStrain).orElse(false);
   }

   public static void clearLingeringStrain(ServerPlayer player) {
      PlayerStoryProgressionProvider.of(player).ifPresent(data -> {
         data.clearLingeringStrain();
         data.syncToPlayer(player);
      });
   }

   public static float takeLingeringStrainInstalment(ServerPlayer player) {
      return PlayerStoryProgressionProvider.of(player).map(data -> {
         float instalment = data.takeLingeringStrainInstalment();
         if (instalment > 0.0F) {
            data.syncToPlayer(player);
         }

         return instalment;
      }).orElse(0.0F);
   }

   @OnlyIn(Dist.CLIENT)
   public static int getEchoPullPityCountClient() {
      return ClientStoryProgressionData.getEchoPullPityCount();
   }

   @OnlyIn(Dist.CLIENT)
   public static int getEchoBonusSpellPityCountClient() {
      return ClientStoryProgressionData.getEchoBonusSpellPityCount();
   }

   @OnlyIn(Dist.CLIENT)
   public static boolean hasEchoLostFiftyFiftyClient() {
      return ClientStoryProgressionData.hasEchoLostFiftyFifty();
   }

   @OnlyIn(Dist.CLIENT)
   public static int getReversalComboStacksClient() {
      return ClientStoryProgressionData.getReversalComboStacks();
   }

   @OnlyIn(Dist.CLIENT)
   public static float getReversalComboMultiplierClient() {
      return ReversalComboManager.getComboMultiplier(ClientStoryProgressionData.getReversalComboStacks());
   }

   @OnlyIn(Dist.CLIENT)
   public static int getCooldownClient(String key) {
      return ClientStoryProgressionData.getCooldown(key);
   }

   @OnlyIn(Dist.CLIENT)
   public static boolean isOnCooldownClient(String key) {
      return ClientStoryProgressionData.isOnCooldown(key);
   }

   @OnlyIn(Dist.CLIENT)
   public static boolean hasFallImmunityClient() {
      return ClientStoryProgressionData.hasFallImmunity();
   }

   @OnlyIn(Dist.CLIENT)
   public static FlamesRebornHandler.RecordedPosition getFlamesRebornAnchorClient() {
      return ClientStoryProgressionData.getFlamesRebornAnchor();
   }

   @OnlyIn(Dist.CLIENT)
   public static boolean hasFlamesRebornAnchorClient() {
      return ClientStoryProgressionData.hasFlamesRebornAnchor();
   }

   @OnlyIn(Dist.CLIENT)
   public static float getLingeringStrainDamageClient() {
      return ClientStoryProgressionData.getLingeringStrainDamage();
   }

   @OnlyIn(Dist.CLIENT)
   public static int getLingeringStrainInstalmentsClient() {
      return ClientStoryProgressionData.getLingeringStrainInstalments();
   }

   @OnlyIn(Dist.CLIENT)
   public static boolean hasLingeringStrainClient() {
      return ClientStoryProgressionData.hasLingeringStrain();
   }
}
