package com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.entity.item.scourge_of_the_sands.evo_three.ScourgeOfTheSandsLevelThreeRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ScourgeOfTheSandsLevelThreeItem extends ScourgeOfTheSandsLevelTwoItem {
   public ScourgeOfTheSandsLevelThreeItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected float getDesertSteleDamage(LivingEntity caster) {
      double holySpellPower = caster.getAttributeValue(AttributeRegistry.HOLY_SPELL_POWER);
      return (float)(20.0 * (1.0 + 0.5 * Math.sqrt(holySpellPower)));
   }

   @Override
   protected float getSandstormDamage(LivingEntity caster) {
      double spellPowerMultiplier = caster.getAttributeValue(AttributeRegistry.HOLY_SPELL_POWER);
      return 7.0F * (float)(0.7 + 0.7 * Math.sqrt(spellPowerMultiplier));
   }

   @Override
   protected void applyCrossLevelCooldown(Player player) {
      List<Item> itemsToCooldown = List.of((Item)TravelopticsItems.SCOURGE_OF_THE_SANDS_LEVEL_TWO.get());

      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         ItemStack invStack = player.getInventory().getItem(i);
         if (!invStack.isEmpty() && itemsToCooldown.contains(invStack.getItem())) {
            player.getCooldowns().addCooldown(invStack.getItem(), 200);
         }
      }
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      ABILITY.appendHoverText(stack, world, tooltip, flag, 3);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new ScourgeOfTheSandsLevelThreeRenderer();
   }
}
