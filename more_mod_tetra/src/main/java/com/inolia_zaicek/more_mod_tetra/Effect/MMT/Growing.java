package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.core.registries.BuiltInRegistries;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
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
public class Growing {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.growingEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.growing.name",
         0.0,
         2.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.growing.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void use(RightClickBlock event) {
      LivingEntity player = event.getEntity();
      if (player instanceof Player) {
         ItemStack mainHandItem = player.getMainHandItem();
         ItemStack offhandItem = player.getOffhandItem();
         if (mainHandItem.getItem() instanceof IModularItem item
            && !mainHandItem.is((Item)BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tetra", "holo")))
            && !offhandItem.is((Item)BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tetra", "holo")))) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.growingEffect);
            if (mainEffectLevel > 0.0F) {
               Level level = event.getLevel();
               BlockPos pos = event.getPos();
               BlockState state = level.getBlockState(pos);
               Block block = state.getBlock();
               int currentDamage = mainHandItem.getDamageValue();
               int newDamage = currentDamage + 9;
               if (block instanceof CropBlock crop && mainHandItem.getMaxDamage() - mainHandItem.getDamageValue() > 10) {
                  int cropAge = crop.getAge(state);
                  int cropMaxAge = crop.getMaxAge();
                  if (cropAge < cropMaxAge) {
                     int newAge = (int)Math.min((float)cropAge + mainEffectLevel, (float)cropMaxAge);
                     level.setBlock(pos, crop.getStateForAge(newAge), 3);
                     level.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                     mainHandItem.setDamageValue(Math.max(1, newDamage));
                  }
               }
            }
         }
      }
   }
}
