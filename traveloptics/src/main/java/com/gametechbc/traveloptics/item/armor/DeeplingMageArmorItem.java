package com.gametechbc.traveloptics.item.armor;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.item.AbstractImbuableArmorItem;
import com.gametechbc.traveloptics.entity.armor.deepling_mage_armor.DeeplingMageArmorModel;
import com.gametechbc.traveloptics.entity.armor.deepling_mage_armor.DeeplingMageArmorRenderer;
import com.gametechbc.traveloptics.item.TravelopticsArmorMaterials;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class DeeplingMageArmorItem extends AbstractImbuableArmorItem {
   public DeeplingMageArmorItem(Type slot, Properties settings) {
      super(TravelopticsArmorMaterials.DEEPLING_MAGE, slot, settings);
   }

   @Override
   protected Set<Type> getImbuableArmorTypes() {
      return Set.of(Type.CHESTPLATE);
   }

   @Override
   protected Map<Type, Integer> getMaxSpellSlots() {
      return Map.of(Type.CHESTPLATE, 1);
   }

   @Override
   public void onArmorTick(ItemStack stack, Level world, Player player) {
      super.onArmorTick(stack, world, player);
      if (!world.isClientSide && this.isWearingFullSet(player) && player.isUnderWater()) {
         this.grantWaterBreathing(player);
      }
   }

   private void grantWaterBreathing(Player player) {
      if (!player.hasEffect(MobEffects.WATER_BREATHING)) {
         player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 200, 0, false, false, true));
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, world, tooltip, flag);
      tooltip.add(Component.translatable("item.traveloptics.deepling_mage_armor.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.deepling_mage_armor.tooltip1"));
      tooltip.add(Component.literal(""));
   }

   private boolean isWearingFullSet(Player player) {
      return player.getItemBySlot(Type.HELMET.getSlot()).getItem() instanceof DeeplingMageArmorItem
         && player.getItemBySlot(Type.CHESTPLATE.getSlot()).getItem() instanceof DeeplingMageArmorItem
         && player.getItemBySlot(Type.LEGGINGS.getSlot()).getItem() instanceof DeeplingMageArmorItem
         && player.getItemBySlot(Type.BOOTS.getSlot()).getItem() instanceof DeeplingMageArmorItem;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public GeoArmorRenderer<?> supplyRenderer() {
      return new DeeplingMageArmorRenderer(new DeeplingMageArmorModel());
   }
}
