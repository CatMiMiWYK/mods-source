package com.gametechbc.traveloptics.item.bossweapon.stellothorn;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.stellothorn.StellothornRenderer;
import com.gametechbc.traveloptics.entity.projectiles.stellothorn_projectile.StellothornProjectileEntity;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.UniqueItem;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class StellothornLevelTwoItem extends StellothornItem implements UniqueItem {
   private static ItemDisplayContext transformType;

   public StellothornLevelTwoItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected void spawnStellothornProjectile(Level level, Player player, ItemStack stack, float chargePower) {
      if (!level.isClientSide) {
         StellothornProjectileEntity spearEntity = new StellothornProjectileEntity(level, player, stack);
         spearEntity.setOriginalSlot(player.getInventory().selected);
         spearEntity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, chargePower * 1.8F, 1.0F);
         if (player.getAbilities().instabuild) {
            spearEntity.pickup = Pickup.CREATIVE_ONLY;
         }

         spearEntity.setTriggerAoEOnReturn(true);
         spearEntity.setHealOnReturnEnabled(true);
         spearEntity.setTridentDamage(21.0F * ((Double)WeaponConfig.stellothornDamageMultiplier.get()).floatValue());
         level.addFreshEntity(spearEntity);
      }

      level.playSound(null, player, (SoundEvent)TravelopticsSounds.NIGHTWARDEN_SWING_HEAVY.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.stellothorn.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.stellothorn.tooltip1"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.stellothorn.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.stellothorn.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.stellothorn.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_two.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
   }

   @Override
   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new StellothornRenderer();
   }
}
