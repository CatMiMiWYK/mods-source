package com.gametechbc.traveloptics.item.bossweapon.abyssaltidecaller;

import net.minecraft.core.Holder;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.abyssal_tidecaller.base.AbyssalTidecallerRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import com.github.L_Ender.cataclysm.init.ModEffect;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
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

public class AbyssalTidecallerItem extends UnbreakableGeoMagicSword {
   private static ItemDisplayContext transformType;
   protected static final AbyssalTidecallerAbility ABILITY = new AbyssalTidecallerAbility();

   public AbyssalTidecallerItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(new AbyssalTidecallerItem.AbyssalTidecallerTier(), ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_ABYSSAL), imbuedSpells);
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (target != null && attacker.getRandom().nextFloat() < this.getProcChance()) {
         Holder<MobEffect> effect = this.getEffectToApply(stack);
         if (effect != null) {
            this.applyEffect(stack, target, attacker, effect);
         }
      }

      return super.hurtEnemy(stack, target, attacker);
   }

   protected float getProcChance() {
      return 0.4F;
   }

   protected int getMaxStacks() {
      return 2;
   }

   protected Holder<MobEffect> getEffectToApply(ItemStack stack) {
      return ModEffect.EFFECTABYSSAL_CURSE;
   }

   protected void applyEffect(ItemStack stack, LivingEntity target, LivingEntity attacker, Holder<MobEffect> effect) {
      MobEffectInstance currentEffect = target.getEffect(effect);
      int currentAmplifier = currentEffect != null ? currentEffect.getAmplifier() : -1;
      if (currentAmplifier >= 0) {
         int newAmplifier = Math.min(currentAmplifier + 1, this.getMaxStacks());
         target.addEffect(new MobEffectInstance(effect, 100, newAmplifier));
      } else {
         target.addEffect(new MobEffectInstance(effect, 100, 0));
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      ABILITY.appendHoverText(stack, world, tooltip, flag, 0);
      super.appendHoverText(stack, world, tooltip, flag);
   }

   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new AbyssalTidecallerRenderer();
   }

   private static class AbyssalTidecallerTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return (Integer)WeaponConfig.abyssalTidecallerDurability.get();
      }

      public float getSpeed() {
         return (float)(-3.0 * (Double)WeaponConfig.abyssalTidecallerAttackSpeedMultiplier.get());
      }

      public float getAttackDamageBonus() {
         return (float)(21.0 * (Double)WeaponConfig.abyssalTidecallerDamageMultiplier.get());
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
               AttributeRegistry.ELDRITCH_SPELL_POWER, 0.1 * (Double)WeaponConfig.abyssalTidecallerEldritchSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.ENDER_SPELL_POWER, 0.1 * (Double)WeaponConfig.abyssalTidecallerEnderSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.CAST_TIME_REDUCTION, 0.1 * (Double)WeaponConfig.abyssalTidecallerCastTimeReductionMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            )
         };
      }
   }
}
