package com.gametechbc.traveloptics.api.item.weapons;

import net.minecraft.world.item.Item.TooltipContext;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public interface IWeaponAbility {
   InteractionResultHolder<ItemStack> use(Level var1, Player var2, InteractionHand var3, ItemStack var4, int var5);

   boolean hurtEnemy(ItemStack var1, LivingEntity var2, LivingEntity var3, int var4);

   void appendHoverText(ItemStack var1, TooltipContext var2, List<Component> var3, TooltipFlag var4, int var5);

   void releaseUsing(ItemStack var1, Level var2, LivingEntity var3, int var4, int var5);

   void onUseTick(Level var1, LivingEntity var2, ItemStack var3, int var4, int var5);
}
