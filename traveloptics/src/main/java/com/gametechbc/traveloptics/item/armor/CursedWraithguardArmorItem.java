package com.gametechbc.traveloptics.item.armor;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.data_manager.CooldownManager;
import com.gametechbc.traveloptics.data_manager.PhantomRageManager;
import com.gametechbc.traveloptics.entity.armor.cursed_wraithguard_armor.CursedWraithguardArmorModel;
import com.gametechbc.traveloptics.entity.armor.cursed_wraithguard_armor.CursedWraithguardArmorRenderer;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.item.TravelopticsArmorMaterials;
import com.gametechbc.traveloptics.item.UnbreakableImbueableArmor;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class CursedWraithguardArmorItem extends UnbreakableImbueableArmor {
   private static final int COOLDOWN_TICKS = 500;

   public CursedWraithguardArmorItem(Type slot, Properties settings) {
      super(TravelopticsArmorMaterials.CURSED_WRAITHGUARD, slot, settings);
   }

   @Override
   protected Set<Type> getImbuableArmorTypes() {
      return Set.of(Type.CHESTPLATE);
   }

   @Override
   protected Map<Type, Integer> getMaxSpellSlots() {
      return Map.of(Type.CHESTPLATE, 1);
   }

   public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, world, entity, slot, selected);
      if (entity instanceof Player player) {
         ItemStack chestplate = player.getItemBySlot(Type.CHESTPLATE.getSlot());
         if (stack == chestplate && this.isWearingFullSet(player)) {
            if (!world.isClientSide) {
               if (CooldownManager.isCooldownActive(chestplate)) {
                  CooldownManager.tickCooldown(chestplate);
                  return;
               }

               if (player.hurtTime > 0) {
                  int currentPoints = PhantomRageManager.getPhantomRage(chestplate);
                  if (currentPoints < 350) {
                     int rageAmount = world.random.nextFloat() < 0.6F ? 3 : 1;
                     PhantomRageManager.addPhantomRage(chestplate, player, rageAmount);
                  }

                  if (PhantomRageManager.getPhantomRage(chestplate) >= 350) {
                     PhantomRageManager.setPhantomRage(chestplate, 0);
                     this.applyRageEffect(player);
                     CooldownManager.setCooldown(chestplate, 500, 500);
                  }
               }
            }
         }
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, world, tooltip, flag);
      tooltip.add(Component.translatable("item.traveloptics.cursed_wraithguard_armor.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.cursed_wraithguard_armor.tooltip1"));
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.cursed_wraithguard_armor.tooltip2"));
      tooltip.add(Component.literal(""));
      if (stack.getItem() instanceof CursedWraithguardArmorItem chestplate && chestplate.getType() == Type.CHESTPLATE) {
         int currentPhantomRage = PhantomRageManager.getPhantomRage(stack);
         tooltip.add(Component.translatable("item.tooltip.traveloptics.phantom_rage", new Object[]{currentPhantomRage, 350}).withStyle(ChatFormatting.YELLOW));
      }

      tooltip.add(Component.literal(""));
   }

   private void applyRageEffect(Player player) {
      int amplifier = (double)(player.getHealth() / player.getMaxHealth()) <= 0.5 ? 3 : 1;
      player.addEffect(new MobEffectInstance(TravelopticsEffects.PHANTOM_RAGE, 300, amplifier, false, false, false));
   }

   private boolean isWearingFullSet(Player player) {
      return player.getItemBySlot(Type.HELMET.getSlot()).getItem() instanceof CursedWraithguardArmorItem
         && player.getItemBySlot(Type.CHESTPLATE.getSlot()).getItem() instanceof CursedWraithguardArmorItem
         && player.getItemBySlot(Type.LEGGINGS.getSlot()).getItem() instanceof CursedWraithguardArmorItem
         && player.getItemBySlot(Type.BOOTS.getSlot()).getItem() instanceof CursedWraithguardArmorItem;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public GeoArmorRenderer<?> supplyRenderer() {
      return new CursedWraithguardArmorRenderer(new CursedWraithguardArmorModel());
   }
}
