/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.SoundType
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.StateDefinition$Builder
 *  net.minecraft.world.level.block.state.properties.BlockStateProperties
 *  net.minecraft.world.level.block.state.properties.BooleanProperty
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.level.material.Fluid
 *  net.minecraft.world.level.material.Fluids
 *  net.minecraft.world.level.material.MapColor
 *  net.minecraft.world.level.material.PushReaction
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.registries.RegistryObject
 */
package se.mickelus.tetrawear.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.RegistryObject;

public class DecayingWebBlock
extends Block {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.f_61362_;
    public static RegistryObject<Block> instance;

    public DecayingWebBlock() {
        super(BlockBehaviour.Properties.m_284310_().m_284180_(MapColor.f_283930_).m_60918_(SoundType.f_56760_).m_280606_().m_60910_().m_60978_(4.0f).m_60955_().m_222994_().m_278166_(PushReaction.DESTROY));
        this.m_49959_((BlockState)((BlockState)this.f_49792_.m_61090_()).m_61124_((Property)WATERLOGGED, (Comparable)Boolean.valueOf(false)));
    }

    protected void m_7926_(StateDefinition.Builder<Block, BlockState> builder) {
        builder.m_61104_(new Property[]{WATERLOGGED});
    }

    public void m_213897_(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.m_46796_(2001, pos, Block.m_49956_((BlockState)state));
        level.m_7471_(pos, false);
    }

    public void m_7892_(BlockState pState, Level pLevel, BlockPos pPos, Entity pEntity) {
        pEntity.m_7601_(pState, new Vec3(0.25, (double)0.05f, 0.25));
    }

    public static void place(ServerLevel level, BlockPos pos, int duration) {
        BlockState currentBlockState = level.m_8055_(pos);
        if (currentBlockState.m_247087_()) {
            BlockState blockState = ((Block)instance.get()).m_49966_();
            if (currentBlockState.m_60819_().m_192917_((Fluid)Fluids.f_76193_)) {
                blockState = (BlockState)blockState.m_61124_((Property)WATERLOGGED, (Comparable)Boolean.valueOf(true));
            }
            level.m_7731_(pos, blockState, 3);
            level.m_186460_(pos, (Block)instance.get(), duration);
            level.m_8767_((ParticleOptions)new BlockParticleOption(ParticleTypes.f_123794_, ((Block)instance.get()).m_49966_()), (double)((float)pos.m_123341_() + 0.5f), (double)((float)pos.m_123342_() + 0.5f), (double)((float)pos.m_123343_() + 0.5f), 20, 0.5, 0.5, 0.5, 0.05);
            level.m_8767_((ParticleOptions)ParticleTypes.f_123808_, (double)((float)pos.m_123341_() + 0.5f), (double)((float)pos.m_123342_() + 0.5f), (double)((float)pos.m_123343_() + 0.5f), 10, 0.5, 0.5, 0.5, 0.05);
        }
    }
}

