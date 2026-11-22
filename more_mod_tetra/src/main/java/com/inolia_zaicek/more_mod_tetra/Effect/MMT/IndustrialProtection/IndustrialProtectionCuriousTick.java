package com.inolia_zaicek.more_mod_tetra.Effect.MMT.IndustrialProtection;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.items.modular.IModularItem;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class IndustrialProtectionCuriousTick {
   @SubscribeEvent
   public static void tick(PlayerTickEvent.Post event) {
      Player player = event.getEntity();
      CuriosApi.getCuriosInventory(player).ifPresent(inv -> inv.findCurios(itemStack -> itemStack.getItem() instanceof IModularItem).forEach(slotResult -> {
            slotResult.stack();
            ItemStack itemStack = slotResult.stack();
            IModularItem item = (IModularItem)itemStack.getItem();
            int level = item.getEffectLevel(itemStack, EffectGuiStats.industrialProtectionEffect);
            if (level > 0 && player.level().getGameTime() % 10L == 0L && !player.hasEffect(MMTEffectsRegister.UnIndustrialProtection)) {
               player.addEffect(new MobEffectInstance(MMTEffectsRegister.IndustrialProtection, 100, level - 1));
            }
         }));
   }
}
