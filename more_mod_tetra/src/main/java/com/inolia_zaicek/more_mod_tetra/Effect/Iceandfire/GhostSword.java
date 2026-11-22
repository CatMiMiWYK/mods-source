package com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Network.Packet.GhostSwordPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickEmpty;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class GhostSword {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.ghostSwordEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.ghost_sword.name",
         0.0,
         5.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.ghost_sword.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(LeftClickEmpty event) {
      if (ModList.get().isLoaded("iceandfire")) {
         Player playerEntity = event.getEntity();
         ItemStack mainHandItem = playerEntity.getMainHandItem();
         int nEffectLevel = 0;
         int ubwEffectLevel = 1;
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.ghostSwordEffect);
            if (mainEffectLevel > 0.0F) {
               nEffectLevel += (int)mainEffectLevel;
            }
         }

         if (mainHandItem.getItem() instanceof IModularItem itemx) {
            float mainEffectLevel = (float)itemx.getEffectLevel(mainHandItem, EffectGuiStats.unlimitedPhantasmalBladeWorksEffect);
            if (mainEffectLevel > 0.0F) {
               ubwEffectLevel += (int)mainEffectLevel;
            }
         }

         if (nEffectLevel > 0) {
            if (playerEntity.getCooldowns().isOnCooldown(mainHandItem.getItem())) {
               return;
            }

            PacketDistributor.sendToServer(new GhostSwordPacket(nEffectLevel, ubwEffectLevel));
         }
      }
   }
}
