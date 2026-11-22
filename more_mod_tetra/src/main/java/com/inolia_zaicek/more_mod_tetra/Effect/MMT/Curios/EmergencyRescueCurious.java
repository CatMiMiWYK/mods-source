package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.items.modular.IModularItem;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class EmergencyRescueCurious {
   @SubscribeEvent
   public static void tick(PlayerTickEvent.Post event) {
      if (ModList.get().isLoaded("curios")) {
         Player player = event.getEntity();
         if (player.isInLava() || player.getRemainingFireTicks() > 0) {
            CuriosApi.getCuriosInventory(player)
               .ifPresent(inv -> inv.findCurios(itemStack -> itemStack.getItem() instanceof IModularItem).forEach(slotResult -> {
                     slotResult.stack();
                     ItemStack itemStack = slotResult.stack();
                     IModularItem item = (IModularItem)itemStack.getItem();
                     int level = item.getEffectLevel(itemStack, EffectGuiStats.emergencyRescueEffect);
                     if (level > 0) {
                        if (player.getCooldowns().isOnCooldown(item.getItem())) {
                           return;
                        }

                        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * level, 0, true, true, true));
                        player.getCooldowns().addCooldown(item.getItem(), 300);
                     }
                  }));
         }
      }
   }
}
