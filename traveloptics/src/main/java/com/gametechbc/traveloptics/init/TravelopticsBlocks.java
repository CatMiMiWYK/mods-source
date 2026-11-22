package com.gametechbc.traveloptics.init;


import net.minecraft.core.registries.BuiltInRegistries;
import com.gametechbc.traveloptics.blocks.DuskwookdBookshelfBlock;
import com.gametechbc.traveloptics.blocks.FlickerRedstoneLampBlock;
import com.gametechbc.traveloptics.blocks.FlickerRedstoneLampBlockEntity;
import com.gametechbc.traveloptics.blocks.ObsidianBookshelfBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TravelopticsBlocks {
   public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, "traveloptics");
   public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, "traveloptics");
   public static final DeferredHolder<Block, Block> DUSKWOOD_BOOKSHELF = BLOCKS.register("duskwood_bookshelf", DuskwookdBookshelfBlock::new);
   public static final DeferredHolder<Block, Block> OBSIDIAN_BOOKSHELF = BLOCKS.register("obsidian_bookshelf", ObsidianBookshelfBlock::new);
   public static final DeferredHolder<Block, Block> RUNED_PURPUR_BLOCK = BLOCKS.register("runed_purpur_block", () -> new Block(Properties.ofFullCopy(Blocks.PURPUR_BLOCK)));
   public static final DeferredHolder<Block, Block> FLICKER_REDSTONE_LAMP = BLOCKS.register("flicker_redstone_lamp", () -> new FlickerRedstoneLampBlock(Properties.ofFullCopy(Blocks.REDSTONE_LAMP)));
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlickerRedstoneLampBlockEntity>> FLICKER_REDSTONE_LAMP_BLOCK_ENTITY = BLOCK_ENTITIES.register(
      "flicker_redstone_lamp", () -> Builder.<FlickerRedstoneLampBlockEntity>of(FlickerRedstoneLampBlockEntity::new, new Block[]{(Block)FLICKER_REDSTONE_LAMP.get()}).build(null)
   );

   public static void register(IEventBus eventBus) {
      BLOCKS.register(eventBus);
      BLOCK_ENTITIES.register(eventBus);
   }
}
