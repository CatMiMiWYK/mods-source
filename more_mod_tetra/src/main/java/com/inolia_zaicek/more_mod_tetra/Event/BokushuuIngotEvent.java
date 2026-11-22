package com.inolia_zaicek.more_mod_tetra.Event;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Register.MoreModTetraItemRegister;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class BokushuuIngotEvent {
   @SubscribeEvent
   public static void event(EntityInteractSpecific event) {
      Player player = event.getEntity();
      Entity target = event.getTarget();
      if (target instanceof EndCrystal) {
         ItemStack mainHandStack = player.getItemInHand(InteractionHand.MAIN_HAND);
         ItemStack offHandStack = player.getItemInHand(InteractionHand.OFF_HAND);
         if (offHandStack.is(Items.PRISMARINE_CRYSTALS)
            && offHandStack.getCount() >= 16
            && mainHandStack.is(Items.NETHERITE_INGOT)
            && mainHandStack.getCount() >= 1) {
            offHandStack.shrink(16);
            mainHandStack.shrink(1);
            Level level = player.level();
            ItemEntity itementity = new ItemEntity(
               level, player.getX(), player.getY(), player.getZ(), ((Item)MoreModTetraItemRegister.BokushuuIngot.get()).getDefaultInstance()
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
            event.setCanceled(true);
         }
      }
   }
}
