package com.gametechbc.traveloptics.blocks;

import com.gametechbc.traveloptics.init.TravelopticsBlocks;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class FlickerRedstoneLampBlock extends BaseEntityBlock {
   public static final BooleanProperty LIT = RedstoneTorchBlock.LIT;
   public static final BooleanProperty FLICKERING = BooleanProperty.create("flickering");

   public FlickerRedstoneLampBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(LIT, Boolean.FALSE)).setValue(FLICKERING, Boolean.FALSE));
   }

   protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
      return simpleCodec(FlickerRedstoneLampBlock::new);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      boolean powered = context.getLevel().hasNeighborSignal(context.getClickedPos());
      return (BlockState)((BlockState)this.defaultBlockState().setValue(LIT, powered)).setValue(FLICKERING, powered);
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
      if (!level.isClientSide) {
         if (level.getBlockEntity(pos) instanceof FlickerRedstoneLampBlockEntity lampBlockEntity) {
            lampBlockEntity.onRedstoneUpdated(level.hasNeighborSignal(pos));
         }
      }
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new FlickerRedstoneLampBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide
         ? null
         : createTickerHelper(type, (BlockEntityType)TravelopticsBlocks.FLICKER_REDSTONE_LAMP_BLOCK_ENTITY.get(), FlickerRedstoneLampBlockEntity::serverTick);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{LIT, FLICKERING});
   }
}
