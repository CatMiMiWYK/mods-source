package com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.entity.item.scourge_of_the_sands.evo_one.ScourgeOfTheSandsLevelOneRenderer;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ScourgeOfTheSandsLevelOneItem extends ScourgeOfTheSandsItem {
   public ScourgeOfTheSandsLevelOneItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected double getDesertSteleRange() {
      return 18.0;
   }

   @Override
   protected int getDesertSteleTargetLimit() {
      return 10;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      ABILITY.appendHoverText(stack, world, tooltip, flag, 1);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new ScourgeOfTheSandsLevelOneRenderer();
   }
}
