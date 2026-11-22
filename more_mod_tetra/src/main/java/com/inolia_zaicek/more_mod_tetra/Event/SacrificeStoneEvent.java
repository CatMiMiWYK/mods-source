package com.inolia_zaicek.more_mod_tetra.Event;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Register.MoreModTetraItemRegister;
import java.util.Random;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class SacrificeStoneEvent {
   @SubscribeEvent
   public static void event(BabyEntitySpawnEvent event) {
      if (event.getChild() != null) {
         Random random = new Random();
         if (random.nextInt(100) <= 2) {
            LivingEntity livingEntity = event.getParentA();
            Level level = livingEntity.level();
            ItemEntity itementity = new ItemEntity(
               level, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), ((Item)MoreModTetraItemRegister.SacrificeStone.get()).getDefaultInstance()
            );
            itementity.setDeltaMovement(
               itementity.getDeltaMovement()
                  .add(
                     (double)((level.random.nextFloat() - level.random.nextFloat()) * 0.1F),
                     (double)(level.random.nextFloat() * 0.05F),
                     (double)((level.random.nextFloat() - level.random.nextFloat()) * 0.1F)
                  )
            );
            level.addFreshEntity(itementity);
         }
      }
   }
}
