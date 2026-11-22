package com.gametechbc.traveloptics.item.debug;

import net.minecraft.world.item.Item.TooltipContext;

import net.minecraft.resources.ResourceLocation;

import com.gametechbc.traveloptics.util.TOItemData;

import com.gametechbc.traveloptics.data_manager.SpiritPointsManager;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import io.redspace.ironsspellbooks.api.item.weapons.MagicSwordItem;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public class BlazegripScimitarItem extends MagicSwordItem {
   private static final String SWING_COUNTER_TAG = "SwingCounter";

   public BlazegripScimitarItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(
         new Tier() {
            public int getUses() {
               return 2000;
            }

            public float getSpeed() {
               return -2.8F;
            }

            public float getAttackDamageBonus() {
               return 2.0F;
            }

            public int getLevel() {
               return 1;
            }

            public int getEnchantmentValue() {
               return 20;
            }

            public Ingredient getRepairIngredient() {
               return Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)TravelopticsItems.PYRO_SPELLWEAVE_INGOT.get())});
            }

            public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
               return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
            }
         },
         ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_LEGENDARY),
         imbuedSpells
      );
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (attacker instanceof Player player) {
         int swingCounter = this.getSwingCounter(stack);

         SpiritPointsManager.addSpiritPoints(stack, player, switch (swingCounter) {
            case 1 -> 10;
            case 2 -> 15;
            case 3 -> 20;
            default -> 10;
         });
         this.setSwingCounter(stack, swingCounter == 3 ? 1 : swingCounter + 1);
      }

      return super.hurtEnemy(stack, target, attacker);
   }

   private int getSwingCounter(ItemStack stack) {
      return (!TOItemData.get(stack).isEmpty()) && TOItemData.get(stack).contains("SwingCounter") ? TOItemData.get(stack).getInt("SwingCounter") : 1;
   }

   private void setSwingCounter(ItemStack stack, int counter) {
      TOItemData.update(stack, tag -> tag.putInt("SwingCounter", counter));
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal("☠ Spirit Points: " + SpiritPointsManager.getSpiritPoints(stack)));
      super.appendHoverText(stack, world, tooltip, flag);
   }
}
