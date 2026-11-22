package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.BreakSpeed;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class WorkWorkWorkCuirous {
   @SubscribeEvent
   public static void event(BreakSpeed event) {
      if (ModList.get().isLoaded("curios")) {
         Entity entity = event.getEntity();
         if (entity instanceof Player player) {
            int level = MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(player, EffectGuiStats.workWorkWorkEffect);
            if (level > 0) {
               event.setNewSpeed(event.getOriginalSpeed() * (1.0F + (float)level / 100.0F));
            }
         }
      }
   }
}
