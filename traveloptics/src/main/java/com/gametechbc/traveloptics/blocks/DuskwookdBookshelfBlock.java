package com.gametechbc.traveloptics.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class DuskwookdBookshelfBlock extends Block {
   public DuskwookdBookshelfBlock() {
      super(Properties.ofFullCopy(Blocks.BOOKSHELF));
   }

   public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
      return 15;
   }

   public float getEnchantPowerBonus(BlockState state, LevelReader world, BlockPos pos) {
      return 1.4F;
   }
}
