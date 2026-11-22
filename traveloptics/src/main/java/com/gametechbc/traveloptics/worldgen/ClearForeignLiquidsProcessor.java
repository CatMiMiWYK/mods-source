package com.gametechbc.traveloptics.worldgen;

import com.gametechbc.traveloptics.init.TravelopticsStructureProcessors;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ClearForeignLiquidsProcessor extends StructureProcessor {
   public static final MapCodec<ClearForeignLiquidsProcessor> CODEC = MapCodec.unit(ClearForeignLiquidsProcessor::new);

   @Nullable
   public StructureBlockInfo processBlock(
      @NotNull LevelReader levelReader,
      @NotNull BlockPos jigsawPiecePos,
      @NotNull BlockPos jigsawPieceBottomCenterPos,
      @NotNull StructureBlockInfo relativeInfo,
      @NotNull StructureBlockInfo info,
      @NotNull StructurePlaceSettings structurePlacementData
   ) {
      BlockState templateState = info.state();
      if (templateState.isAir()) {
         return new StructureBlockInfo(info.pos(), Blocks.AIR.defaultBlockState(), info.nbt());
      } else {
         BlockState outputState = templateState;
         if (templateState.hasProperty(BlockStateProperties.WATERLOGGED)) {
            boolean templateHasIntentionalFluid = !templateState.getFluidState().isEmpty();
            outputState = (BlockState)templateState.setValue(BlockStateProperties.WATERLOGGED, templateHasIntentionalFluid);
         }

         return outputState != templateState ? new StructureBlockInfo(info.pos(), outputState, info.nbt()) : info;
      }
   }

   protected StructureProcessorType<?> getType() {
      return TravelopticsStructureProcessors.CLEAR_FOREIGN_LIQUIDS.get();
   }
}
