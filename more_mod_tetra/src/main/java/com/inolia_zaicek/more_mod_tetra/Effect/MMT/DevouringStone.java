package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.core.registries.BuiltInRegistries;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Register.MoreModTetraItemRegister;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.neoforged.bus.api.SubscribeEvent;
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
public class DevouringStone {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.devouringStoneEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.devouring_stone.name",
         0.0,
         2.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.devouring_stone.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void use(RightClickItem event) {
      LivingEntity player = event.getEntity();
      if (player instanceof Player) {
         ItemStack mainHandItem = player.getMainHandItem();
         ItemStack offhandItem = player.getOffhandItem();
         if (mainHandItem.getItem() instanceof IModularItem item
            && !mainHandItem.is((Item)BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tetra", "holo")))
            && !offhandItem.is((Item)BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tetra", "holo")))) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.devouringStoneEffect);
            int currentDamage = mainHandItem.getDamageValue();
            int maxDamage = mainHandItem.getMaxDamage();
            if (mainEffectLevel > 0.0F
               && currentDamage > 0
               && (offhandItem.is(MoreModTetraItemRegister.stoneTag) || offhandItem.is(MoreModTetraItemRegister.stoneTag2))) {
               int offhandCount = offhandItem.getCount();
               if (offhandCount > 0) {
                  if (player.isShiftKeyDown()) {
                     if ((float)currentDamage > (float)offhandCount * mainEffectLevel) {
                        offhandItem.shrink(offhandCount);
                        int newDamage = (int)((float)currentDamage - mainEffectLevel * (float)offhandCount);
                        mainHandItem.setDamageValue(Math.max(0, newDamage));
                     } else {
                        int countNumber = (int)Math.ceil((double)((float)currentDamage / mainEffectLevel));
                        offhandItem.shrink(countNumber);
                        int newDamage = (int)((float)currentDamage - mainEffectLevel * (float)countNumber);
                        mainHandItem.setDamageValue(Math.max(0, newDamage));
                     }
                  } else {
                     offhandItem.shrink(1);
                     int newDamage = (int)((float)currentDamage - mainEffectLevel);
                     mainHandItem.setDamageValue(Math.max(0, newDamage));
                  }

                  if (!player.level().isClientSide) {
                     player.level()
                        .playSound(
                           null,
                           player.getX(),
                           player.getY(),
                           player.getZ(),
                           SoundEvents.GENERIC_EAT,
                           SoundSource.PLAYERS,
                           1.0F,
                           1.0F + (player.level().random.nextFloat() - player.level().random.nextFloat()) * 0.2F
                        );
                  }
               }
            }
         }
      }
   }
}
