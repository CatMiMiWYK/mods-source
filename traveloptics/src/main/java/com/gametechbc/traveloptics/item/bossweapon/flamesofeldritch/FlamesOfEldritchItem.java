package com.gametechbc.traveloptics.item.bossweapon.flamesofeldritch;

import net.minecraft.world.item.Item.TooltipContext;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.flames_of_eldritch.base.FlamesOfEldritchRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import com.github.L_Ender.cataclysm.init.ModEffect;
import com.github.L_Ender.cataclysm.init.ModItems;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class FlamesOfEldritchItem extends UnbreakableGeoMagicSword {
   private static ItemDisplayContext transformType;

   public FlamesOfEldritchItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(new FlamesOfEldritchItem.FlamesOfEldritchTier(), ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_IGNIS), imbuedSpells);
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (attacker.getRandom().nextFloat() < this.getProcChance()) {
         Holder<MobEffect> blazingBrandEffect = ModEffect.EFFECTBLAZING_BRAND;
         this.applyBlazingBrand(stack, target, attacker, blazingBrandEffect);
      }

      return super.hurtEnemy(stack, target, attacker);
   }

   protected float getProcChance() {
      return 0.4F;
   }

   protected int getEffectDuration() {
      return 60;
   }

   protected int getMaxStacks() {
      return 1;
   }

   protected void applyBlazingBrand(ItemStack stack, LivingEntity target, LivingEntity attacker, Holder<MobEffect> effect) {
      MobEffectInstance currentEffect = target.getEffect(effect);
      int currentAmplifier = currentEffect != null ? currentEffect.getAmplifier() : -1;
      if (currentAmplifier >= 0) {
         target.addEffect(new MobEffectInstance(effect, this.getEffectDuration(), 0));
      } else {
         target.addEffect(new MobEffectInstance(effect, this.getEffectDuration(), 0));
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_zero").withStyle(ChatFormatting.YELLOW));
      tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.tooltip1"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.evo_one.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.flames_of_eldritch.evo_three.inactive.tooltip"));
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
      return new FlamesOfEldritchRenderer();
   }

   private static class FlamesOfEldritchTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return (Integer)WeaponConfig.flamesOfEldritchDurability.get();
      }

      public float getSpeed() {
         return (float)(-2.6 * (Double)WeaponConfig.flamesOfEldritchAttackSpeedMultiplier.get());
      }

      public float getAttackDamageBonus() {
         return (float)(14.0 * (Double)WeaponConfig.flamesOfEldritchDamageMultiplier.get());
      }

      public int getLevel() {
         return 1;
      }

      public int getEnchantmentValue() {
         return 20;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)ModItems.IGNITIUM_INGOT.get())});
      }

      public AttributeContainer[] getAdditionalAttributes() {
         return new AttributeContainer[]{
            new AttributeContainer(
               AttributeRegistry.ELDRITCH_SPELL_POWER, 0.05 * (Double)WeaponConfig.flamesOfEldritchEldritchSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.FIRE_SPELL_POWER, 0.15 * (Double)WeaponConfig.flamesOfEldritchFireSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.COOLDOWN_REDUCTION, 0.05 * (Double)WeaponConfig.flamesOfEldritchCooldownReductionMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            )
         };
      }
   }
}
