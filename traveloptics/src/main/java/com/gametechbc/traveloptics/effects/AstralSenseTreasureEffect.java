package com.gametechbc.traveloptics.effects;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class AstralSenseTreasureEffect extends MobEffect {
   private static final int TNT_RADIUS = 8;
   private static final int LOOT_RADIUS = 12;
   private static final int TRAP_RADIUS = 8;

   public AstralSenseTreasureEffect() {
      super(MobEffectCategory.BENEFICIAL, 16766720);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      if (entity instanceof Player player) {
         Level level = player.level();
         this.detectPrimedTNT(player, level, 8);
         this.detectLootChest(player, level, 12);
         this.detectTraps(player, level, 8);
         this.isValuableBlockNearby(player, level, 12);
      }
      return true;
   }

   private void detectLootChest(Player player, Level level, int radius) {
      BlockPos playerPos = player.blockPosition();
      BlockPos nearestChest = null;
      double nearestDistanceSqr = Double.MAX_VALUE;

      for (BlockPos pos : BlockPos.betweenClosed(playerPos.offset(-radius, -radius, -radius), playerPos.offset(radius, radius, radius))) {
         BlockState state = level.getBlockState(pos);
         Block distanceSqr = state.getBlock();
         if (distanceSqr instanceof ChestBlock) {
            ChestBlock chest = (ChestBlock)distanceSqr;
            BlockEntity var16 = level.getBlockEntity(pos);
            if (var16 instanceof ChestBlockEntity) {
               ChestBlockEntity chestEntity = (ChestBlockEntity)var16;
               if (!chestEntity.isEmpty()) {
                  double distanceSqrx = pos.distSqr(playerPos);
                  if (distanceSqrx < nearestDistanceSqr) {
                     nearestDistanceSqr = distanceSqrx;
                     nearestChest = pos;
                  }
               }
            }
         }
      }

      if (nearestChest != null) {
         int distance = (int)Math.sqrt(nearestDistanceSqr);
         this.sendMessage(
            player, Component.translatable("spell.traveloptics.message.astral_sense.loot_chest", new Object[]{distance}).withStyle(ChatFormatting.LIGHT_PURPLE)
         );
      }
   }

   private void detectTraps(Player player, Level level, int radius) {
      this.getNearbyBlocks(player.blockPosition(), radius)
         .<BlockState>map(level::getBlockState)
         .filter(state -> state.is(Blocks.TRIPWIRE) && (Boolean)state.getValue(TripWireBlock.ATTACHED))
         .anyMatch(state -> this.sendMessage(player, Component.translatable("spell.traveloptics.message.astral_sense.trap").withStyle(ChatFormatting.RED)));
   }

   private void detectPrimedTNT(Player player, Level level, int radius) {
      if (!level.getEntitiesOfClass(PrimedTnt.class, player.getBoundingBox().inflate((double)radius)).isEmpty()) {
         this.sendMessage(player, Component.translatable("spell.traveloptics.message.astral_sense.tnt").withStyle(ChatFormatting.RED));
      }
   }

   private Stream<BlockPos> getNearbyBlocks(BlockPos center, int radius) {
      return BlockPos.betweenClosedStream(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius));
   }

   private void isValuableBlockNearby(Player player, Level level, int radius) {
      BlockPos playerPos = player.blockPosition();
      BlockPos nearestBlock = null;
      double nearestDistanceSqr = Double.MAX_VALUE;

      for (BlockPos pos : BlockPos.betweenClosed(playerPos.offset(-radius, -radius, -radius), playerPos.offset(radius, radius, radius))) {
         if (level.getBlockState(pos).is(TravelopticsTags.EXTREMELY_VALUABLES)) {
            double distanceSqr = pos.distSqr(playerPos);
            if (distanceSqr < nearestDistanceSqr) {
               nearestDistanceSqr = distanceSqr;
               nearestBlock = pos;
            }
         }
      }

      if (nearestBlock != null) {
         int distance = (int)Math.sqrt(nearestDistanceSqr);
         this.sendMessage(
            player,
            Component.translatable("spell.traveloptics.message.astral_sense.valuable_block", new Object[]{distance}).withStyle(ChatFormatting.LIGHT_PURPLE)
         );
      }
   }

   private boolean sendMessage(Player player, Component message) {
      player.displayClientMessage(message, true);
      return true;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return duration % 5 == 0;
   }

}
