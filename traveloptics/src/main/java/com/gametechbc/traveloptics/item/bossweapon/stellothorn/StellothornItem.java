package com.gametechbc.traveloptics.item.bossweapon.stellothorn;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.item.IChanneledMovementItem;
import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.stellothorn.StellothornRenderer;
import com.gametechbc.traveloptics.entity.projectiles.stellothorn_projectile.StellothornProjectileEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.UniqueItem;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class StellothornItem extends UnbreakableGeoMagicSword implements UniqueItem, IChanneledMovementItem {
   private static ItemDisplayContext transformType;

   public StellothornItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(new StellothornItem.StellothornTier(), ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_VOID), imbuedSpells);
   }

   @Override
   public float getChanneledMoveSpeed(ItemStack stack, LivingEntity user) {
      return 1.0F;
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      return super.hurtEnemy(stack, target, attacker);
   }

   public UseAnim getUseAnimation(ItemStack p_77661_1_) {
      return UseAnim.BOW;
   }

   public int getUseDuration(ItemStack p_77626_1_) {
      return 72000;
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
      ItemStack itemstack = player.getItemInHand(interactionHand);
      if (itemstack.isDamageableItem() && itemstack.getDamageValue() >= itemstack.getMaxDamage() - 1) {
         return InteractionResultHolder.pass(itemstack);
      } else {
         player.startUsingItem(interactionHand);
         return InteractionResultHolder.consume(itemstack);
      }
   }

   public void releaseUsing(ItemStack itemStack, Level level, LivingEntity livingEntity, int i1) {
      if (livingEntity instanceof Player player) {
         int i = this.getUseDuration(itemStack) - i1;
         float f = this.getPowerForTime(i);
         if ((double)f > 0.1) {
            itemStack.hurtAndBreak(1, livingEntity, EquipmentSlot.MAINHAND);
            this.spawnStellothornProjectile(level, player, itemStack, f);
            if (!player.getAbilities().instabuild) {
               itemStack.shrink(1);
            }

            player.awardStat(Stats.ITEM_USED.get(this));
         }
      }
   }

   protected void spawnStellothornProjectile(Level level, Player player, ItemStack stack, float chargePower) {
      if (!level.isClientSide) {
         StellothornProjectileEntity spearEntity = new StellothornProjectileEntity(level, player, stack);
         spearEntity.setOriginalSlot(player.getInventory().selected);
         spearEntity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, chargePower * 1.8F, 1.0F);
         if (player.getAbilities().instabuild) {
            spearEntity.pickup = Pickup.CREATIVE_ONLY;
         }

         spearEntity.setTridentDamage(21.0F * ((Double)WeaponConfig.stellothornDamageMultiplier.get()).floatValue());
         level.addFreshEntity(spearEntity);
      }

      level.playSound(null, player, (SoundEvent)TravelopticsSounds.NIGHTWARDEN_SWING_HEAVY.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
   }

   public float getPowerForTime(int i) {
      float f = (float)i / 20.0F;
      f = (f * f + f * 2.0F) / 3.0F;
      if (f > 1.0F) {
         f = 1.0F;
      }

      return f;
   }

   public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
      return true;
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.stellothorn.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.stellothorn.tooltip1"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.stellothorn.evo_one.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.stellothorn.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.stellothorn.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_zero.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
      super.appendHoverText(stack, world, tooltip, flag);
   }

   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new StellothornRenderer();
   }

   private static class StellothornTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return (Integer)WeaponConfig.stellothornDurability.get();
      }

      public float getSpeed() {
         return (float)(-3.0 * (Double)WeaponConfig.stellothornAttackSpeedMultiplier.get());
      }

      public float getAttackDamageBonus() {
         return (float)(21.0 * (Double)WeaponConfig.stellothornDamageMultiplier.get());
      }

      public int getLevel() {
         return 1;
      }

      public int getEnchantmentValue() {
         return 20;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)TravelopticsItems.ABYSSAL_SPELLWEAVE_INGOT.get())});
      }

      public AttributeContainer[] getAdditionalAttributes() {
         return new AttributeContainer[]{
            new AttributeContainer(
               AttributeRegistry.ENDER_SPELL_POWER, 0.15 * (Double)WeaponConfig.stellothornEnderSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.ELDRITCH_SPELL_POWER, 0.05 * (Double)WeaponConfig.stellothornEldritchSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.CAST_TIME_REDUCTION, 0.1 * (Double)WeaponConfig.stellothornCastTimeReductionMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            )
         };
      }
   }
}
