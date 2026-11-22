package com.gametechbc.traveloptics.item.items;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.entity.projectiles.end_eruption_bomb.EruptionBombProjectileEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.phys.Vec3;

public class EndEruptionBombItem extends Item {
   public EndEruptionBombItem() {
      super(new Properties().stacksTo(64).fireResistant().rarity(TravelopticsItems.RARITY_VOID));
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      player.startUsingItem(hand);
      if (!level.isClientSide) {
         Vec3 origin = player.getEyePosition();
         Vec3 direction = player.getLookAngle();
         EruptionBombProjectileEntity bomb = new EruptionBombProjectileEntity(level, player);
         bomb.setPos(origin.add(direction.scale(0.5)).subtract(0.0, (double)(bomb.getBbHeight() / 2.0F), 0.0));
         bomb.shoot(direction.x, direction.y, direction.z, 1.1F, 0.0F);
         double enderPower = player.getAttributeValue(AttributeRegistry.ENDER_SPELL_POWER);
         float scaledDamage = (float)(10.0 * enderPower);
         bomb.setDamage(scaledDamage);
         level.addFreshEntity(bomb);
         level.gameEvent(GameEvent.PROJECTILE_SHOOT, bomb.position(), Context.of(player));
         level.playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundEvents.SHULKER_SHOOT,
            SoundSource.PLAYERS,
            0.6F,
            0.4F / (player.getRandom().nextFloat() * 0.4F + 0.8F)
         );
         if (!player.getAbilities().instabuild) {
            stack.shrink(1);
         }

         player.getCooldowns().addCooldown(this, 60);
         player.awardStat(Stats.ITEM_USED.get(this));
         player.swing(hand, true);
         return InteractionResultHolder.success(stack);
      } else {
         return InteractionResultHolder.consume(stack);
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.traveloptics.end_eruption_bomb.tooltip").withStyle(ChatFormatting.GOLD));
      tooltip.add(Component.translatable("item.traveloptics.end_eruption_bomb.tooltip1").withStyle(ChatFormatting.GRAY));
   }
}
