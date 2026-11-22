package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class RipeningHalo {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.ripeningHaloEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.ripening_halo.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.ripening_halo.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void tick(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LivingEntity)) {
         return;
      }
      LivingEntity player = (LivingEntity)event.getEntity();
      Level world = player.level();
      int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.ripeningHaloEffect);
      if (effectLevel > 0 && world.getGameTime() % (long)Math.max(2, 20 - effectLevel) == 0L) {
         Random random = new Random();
         float rx = random.nextFloat() * 5.0F - 3.0F;
         float rz = random.nextFloat() * 5.0F - 3.0F;
         float ry = random.nextFloat() * 2.0F - 2.0F;
         float ry0 = random.nextFloat() * 2.0F;
         if (world instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY(), player.getZ(), 1, 0.5, 1.0, 0.5, 0.1);
         } else {
            world.addParticle(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY(), player.getZ(), 0.5, 1.0, 0.5);
         }

         if (!world.isClientSide) {
            BlockPos posBelow = player.blockPosition().below();
            BlockState blockStateBelow = world.getBlockState(posBelow);
            Block below = blockStateBelow.getBlock();
            if (below == Blocks.GRASS_BLOCK) {
               BlockPos pos = new BlockPos(
                  (int)((float)player.blockPosition().getX() + rx),
                  (int)((float)player.blockPosition().getY() + ry),
                  (int)((float)player.blockPosition().getZ() + rz)
               );
               BlockState blockstate = world.getBlockState(pos);
               if (blockstate.getBlock() instanceof BonemealableBlock igrowable
                  && igrowable.isValidBonemealTarget(world, pos, blockstate)
                  && world instanceof ServerLevel serverWorld
                  && igrowable.isBonemealSuccess(world, world.random, pos, blockstate)) {
                  igrowable.performBonemeal(serverWorld, world.random, pos, blockstate);
               }
            } else {
               BlockPos pos = new BlockPos(
                  (int)((float)player.blockPosition().getX() + rx),
                  (int)((float)player.blockPosition().getY() + ry0),
                  (int)((float)player.blockPosition().getZ() + rz)
               );
               BlockState blockstate = world.getBlockState(pos);
               if (blockstate.getBlock() instanceof BonemealableBlock igrowable
                  && igrowable.isValidBonemealTarget(world, pos, blockstate)
                  && world instanceof ServerLevel serverWorld
                  && igrowable.isBonemealSuccess(world, world.random, pos, blockstate)) {
                  igrowable.performBonemeal(serverWorld, world.random, pos, blockstate);
               }
            }
         }
      }
   }
}
