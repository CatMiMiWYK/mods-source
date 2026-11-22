package com.gametechbc.traveloptics.blocks;

import com.gametechbc.traveloptics.init.TravelopticsBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class FlickerRedstoneLampBlockEntity extends BlockEntity {
   private int ticksUntilNextUpdate = 1;
   private boolean initialized = false;

   public FlickerRedstoneLampBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)TravelopticsBlocks.FLICKER_REDSTONE_LAMP_BLOCK_ENTITY.get(), pos, state);
   }

   public void onRedstoneUpdated(boolean powered) {
      if (this.level != null && !this.level.isClientSide) {
         BlockState state = this.getBlockState();
         if (!powered) {
            if ((Boolean)state.getValue(FlickerRedstoneLampBlock.LIT) || (Boolean)state.getValue(FlickerRedstoneLampBlock.FLICKERING)) {
               this.level
                  .setBlockAndUpdate(
                     this.worldPosition,
                     (BlockState)((BlockState)state.setValue(FlickerRedstoneLampBlock.LIT, false)).setValue(FlickerRedstoneLampBlock.FLICKERING, false)
                  );
            }

            this.ticksUntilNextUpdate = 1;
            this.setChanged();
         } else {
            if (!(Boolean)state.getValue(FlickerRedstoneLampBlock.FLICKERING) || (Boolean)state.getValue(FlickerRedstoneLampBlock.LIT)) {
               this.level
                  .setBlockAndUpdate(
                     this.worldPosition,
                     (BlockState)((BlockState)state.setValue(FlickerRedstoneLampBlock.LIT, false)).setValue(FlickerRedstoneLampBlock.FLICKERING, true)
                  );
            }

            this.ticksUntilNextUpdate = 2 + this.level.random.nextInt(6);
            this.setChanged();
         }
      }
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, FlickerRedstoneLampBlockEntity blockEntity) {
      if (!level.isClientSide) {
         boolean powered = level.hasNeighborSignal(pos);
         if (!blockEntity.initialized) {
            blockEntity.initialized = true;
            blockEntity.ticksUntilNextUpdate = 3 + level.random.nextInt(8);
            blockEntity.setChanged();
         }

         if (powered) {
            if (blockEntity.ticksUntilNextUpdate > 0) {
               blockEntity.ticksUntilNextUpdate--;
            } else {
               FlickerRedstoneLampBlockEntity.FlickerResult result = blockEntity.computeFlickerResult(
                  level.random, (Boolean)state.getValue(FlickerRedstoneLampBlock.LIT)
               );
               level.setBlockAndUpdate(
                  pos, (BlockState)((BlockState)state.setValue(FlickerRedstoneLampBlock.LIT, result.lit())).setValue(FlickerRedstoneLampBlock.FLICKERING, true)
               );
               blockEntity.ticksUntilNextUpdate = result.nextDelay();
               blockEntity.setChanged();
            }
         } else {
            if ((Boolean)state.getValue(FlickerRedstoneLampBlock.LIT) || (Boolean)state.getValue(FlickerRedstoneLampBlock.FLICKERING)) {
               level.setBlockAndUpdate(
                  pos, (BlockState)((BlockState)state.setValue(FlickerRedstoneLampBlock.LIT, false)).setValue(FlickerRedstoneLampBlock.FLICKERING, false)
               );
            }

            blockEntity.ticksUntilNextUpdate = 1;
         }
      }
   }

   private FlickerRedstoneLampBlockEntity.FlickerResult computeFlickerResult(RandomSource random, boolean currentLit) {
      int roll = random.nextInt(100);
      if (currentLit) {
         if (roll < 70) {
            return new FlickerRedstoneLampBlockEntity.FlickerResult(false, 1 + random.nextInt(2));
         } else {
            return roll < 90
               ? new FlickerRedstoneLampBlockEntity.FlickerResult(false, 2 + random.nextInt(4))
               : new FlickerRedstoneLampBlockEntity.FlickerResult(true, 1);
         }
      } else if (roll < 55) {
         return new FlickerRedstoneLampBlockEntity.FlickerResult(false, 3 + random.nextInt(8));
      } else if (roll < 78) {
         return new FlickerRedstoneLampBlockEntity.FlickerResult(false, 2 + random.nextInt(4));
      } else if (roll < 90) {
         return new FlickerRedstoneLampBlockEntity.FlickerResult(true, 1);
      } else {
         return roll < 97
            ? new FlickerRedstoneLampBlockEntity.FlickerResult(true, 2)
            : new FlickerRedstoneLampBlockEntity.FlickerResult(true, 3 + random.nextInt(2));
      }
   }

   protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("TicksUntilNextUpdate", this.ticksUntilNextUpdate);
      tag.putBoolean("Initialized", this.initialized);
   }

   protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      this.ticksUntilNextUpdate = tag.getInt("TicksUntilNextUpdate");
      this.initialized = tag.getBoolean("Initialized");
   }

   private static record FlickerResult(boolean lit, int nextDelay) {
   }
}
