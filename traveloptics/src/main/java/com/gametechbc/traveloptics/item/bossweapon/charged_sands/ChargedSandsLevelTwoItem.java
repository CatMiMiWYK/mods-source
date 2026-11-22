package com.gametechbc.traveloptics.item.bossweapon.charged_sands;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.entity.item.charged_sands.ChargedSandsItemRenderer;
import com.gametechbc.traveloptics.entity.projectiles.lightning_sandstorm_projectile.LightningSandstormAoeProjectileEntity;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ChargedSandsLevelTwoItem extends ChargedSandsLevelOneItem {
   private static ItemDisplayContext transformType;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public ChargedSandsLevelTwoItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected void spawnProjectiles(Level world, LivingEntity owner, float dirX, float dirY, float dirZ) {
      LivingEntity homingTarget = this.getPlayerLookTarget(world, owner);
      float baseYaw = owner.getYRot();
      float pitch = owner.getXRot();

      for (int j = -1; j <= 1; j++) {
         float yaw = baseYaw + (float)(j * 15);
         float directionX = -Mth.sin(yaw * (float) (Math.PI / 180.0)) * Mth.cos(pitch * (float) (Math.PI / 180.0));
         float directionY = -Mth.sin(pitch * (float) (Math.PI / 180.0));
         float directionZ = Mth.cos(yaw * (float) (Math.PI / 180.0)) * Mth.cos(pitch * (float) (Math.PI / 180.0));
         double theta = (double)yaw * (Math.PI / 180.0);
         double vecX = Math.cos(++theta);
         double vecZ = Math.sin(theta);
         double x = owner.getX() + vecX;
         double z = owner.getZ() + vecZ;
         LightningSandstormAoeProjectileEntity projectile = new LightningSandstormAoeProjectileEntity(
            world, owner, (double)directionX, (double)directionY, (double)directionZ, this.getProjectileDamage(owner)
         );
         projectile.setPos(x, owner.getEyeY() - 0.5, z);
         projectile.setMaxLife(this.getProjectileLifetime());
         projectile.setAoeRadius(8.0F);
         if (homingTarget != null && !homingTarget.isAlliedTo(owner)) {
            projectile.setHomingEnabled(true);
            projectile.setHomingTarget(homingTarget);
            projectile.setHomingDelay(15);
         } else {
            projectile.setHomingEnabled(false);
         }

         world.addFreshEntity(projectile);
      }
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.traveloptics.charged_sands.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.charged_sands.tooltip3"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip").withStyle(ChatFormatting.YELLOW));
         tooltip.add(Component.translatable("item.traveloptics.charged_sands.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.charged_sands.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.charged_sands.evo_three.inactive.tooltip"));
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
      return new ChargedSandsItemRenderer();
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
