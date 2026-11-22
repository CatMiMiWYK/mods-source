package com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.data_manager.WeaponFormManager;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedSandstormEntity;
import com.gametechbc.traveloptics.entity.item.scourge_of_the_sands.evo_two.ScourgeOfTheSandsLevelTwoRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ScourgeOfTheSandsLevelTwoItem extends ScourgeOfTheSandsLevelOneItem {
   private static final int FORM_SANDSTORM = 0;
   private static final int FORM_BASE = 1;

   public ScourgeOfTheSandsLevelTwoItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (player.isCrouching()) {
         WeaponFormManager.cycleForm(stack, 2);
         int newForm = WeaponFormManager.getForm(stack);
         if (newForm == 0) {
            player.displayClientMessage(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip.manifestation0").withStyle(ChatFormatting.LIGHT_PURPLE), true);
         } else {
            player.displayClientMessage(Component.translatable("item.traveloptics.scourge_of_the_sands.tooltip.manifestation1").withStyle(ChatFormatting.LIGHT_PURPLE), true);
         }

         if (!world.isClientSide()) {
            world.playSound(
               null,
               player.getX(),
               player.getY(),
               player.getZ(),
               (SoundEvent)TravelopticsSounds.MANIFESTATION_CHANGE.get(),
               SoundSource.PLAYERS,
               1.0F,
               1.0F
            );
         }

         return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
      } else {
         player.startUsingItem(hand);
         return new InteractionResultHolder(InteractionResult.SUCCESS, stack);
      }
   }

   @Override
   public void releaseUsing(ItemStack stack, Level world, LivingEntity entity, int timeLeft) {
      if (entity instanceof Player player) {
         int chargeDuration = this.getUseDuration(stack) - timeLeft;
         float power = getPowerForTime(chargeDuration);
         if (power >= 1.0F) {
            int currentForm = WeaponFormManager.getForm(stack);
            player.playSound((SoundEvent)ModSounds.REMNANT_STOMP.get(), 1.0F, 1.0F);
            if (currentForm == 1) {
               this.spawnDesertStele(player, world);
               player.getCooldowns().addCooldown(this, 100);
            } else {
               this.spawnSandstormEntities(player, world);
               player.getCooldowns().addCooldown(this, 260);
            }

            this.applyCrossLevelCooldown(player);
         }
      }
   }

   protected void spawnSandstormEntities(Player player, Level world) {
      if (!world.isClientSide()) {
         for (int i = 0; i < 2; i++) {
            float angle = (float)i * (float) Math.PI;
            double sx = player.getX() + (double)(Mth.cos(angle) * 6.0F);
            double sy = player.getY();
            double sz = player.getZ() + (double)(Mth.sin(angle) * 6.0F);
            ExtendedSandstormEntity sandstorm = new ExtendedSandstormEntity(world, sx, sy, sz, 200, angle, player);
            sandstorm.setCustomDamage(this.getSandstormDamage(player));
            world.addFreshEntity(sandstorm);
         }
      }
   }

   protected float getSandstormDamage(LivingEntity caster) {
      return 7.0F;
   }

   protected void applyCrossLevelCooldown(Player player) {
      List<Item> itemsToCooldown = List.of((Item)TravelopticsItems.SCOURGE_OF_THE_SANDS_LEVEL_THREE.get());

      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         ItemStack invStack = player.getInventory().getItem(i);
         if (!invStack.isEmpty() && itemsToCooldown.contains(invStack.getItem())) {
            player.getCooldowns().addCooldown(invStack.getItem(), 200);
         }
      }
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      ABILITY.appendHoverText(stack, world, tooltip, flag, 2);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new ScourgeOfTheSandsLevelTwoRenderer();
   }
}
