package com.gametechbc.traveloptics.item.bossweapon.abyssaltidecaller;

import net.minecraft.core.Holder;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.data_manager.WeaponFormManager;
import com.gametechbc.traveloptics.entity.item.abyssal_tidecaller.evo_three.AbyssalTidecallerLevelThreeRenderer;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.github.L_Ender.cataclysm.init.ModEffect;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class AbyssalTidecallerLevelThreeItem extends AbyssalTidecallerLevelTwoItem {
   private static final int FORM_ABYSSAL_FEAR = 0;
   private static final int FORM_ABYSSAL_CURSE = 1;

   public AbyssalTidecallerLevelThreeItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (player.isCrouching()) {
         WeaponFormManager.cycleForm(stack, 2);
         int newForm = WeaponFormManager.getForm(stack);
         if (newForm == 1) {
            player.displayClientMessage(Component.literal("§dManifestation: Abyssal Curse"), true);
         } else {
            player.displayClientMessage(Component.literal("§dManifestation: Abyssal Fear"), true);
         }

         if (!level.isClientSide()) {
            level.playSound(
               null,
               player.getX(),
               player.getY(),
               player.getZ(),
               (SoundEvent)TravelopticsSounds.MANIFESTATION_CHANGE.get(),
               SoundSource.PLAYERS,
               1.0F,
               1.0F
            );
            player.inventoryMenu.broadcastChanges();
         }

         player.getCooldowns().addCooldown(this, 300);
         return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
      } else {
         return InteractionResultHolder.pass(stack);
      }
   }

   @Override
   protected Holder<MobEffect> getEffectToApply(ItemStack stack) {
      int currentForm = WeaponFormManager.getForm(stack);
      return currentForm == 1 ? ModEffect.EFFECTABYSSAL_CURSE : ModEffect.EFFECTABYSSAL_FEAR;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      ABILITY.appendHoverText(stack, world, tooltip, flag, 3);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new AbyssalTidecallerLevelThreeRenderer();
   }
}
