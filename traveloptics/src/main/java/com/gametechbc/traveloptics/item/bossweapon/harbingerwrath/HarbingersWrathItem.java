package com.gametechbc.traveloptics.item.bossweapon.harbingerwrath;

import net.minecraft.world.item.Item.TooltipContext;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.github.L_Ender.cataclysm.init.ModEffect;
import io.redspace.ironsspellbooks.api.item.weapons.ExtendedSwordItem;
import io.redspace.ironsspellbooks.api.item.weapons.MagicSwordItem;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public class HarbingersWrathItem extends MagicSwordItem {
   private static final HarbingersWrathItem.HarbingersWrathTier TIER = new HarbingersWrathItem.HarbingersWrathTier();

   public HarbingersWrathItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(TIER, ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_MECHANIZED), imbuedSpells);
   }

   @Override
   public ItemAttributeModifiers getDefaultAttributeModifiers() {
      return ExtendedSwordItem.createAttributes(TIER);
   }

   public boolean canBeDepleted() {
      return (Boolean)WeaponConfig.weaponsShouldBeBreakable.get();
   }

   public boolean isDamageable(ItemStack stack) {
      return (Boolean)WeaponConfig.weaponsShouldBeBreakable.get();
   }

   public boolean isEnchantable(ItemStack stack) {
      return true;
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (attacker.getRandom().nextFloat() < this.getProcChance()) {
         Holder<MobEffect> stunEffect = ModEffect.EFFECTSTUN;
         this.applyStunEffect(stack, target, attacker, stunEffect);
      }

      return super.hurtEnemy(stack, target, attacker);
   }

   protected float getProcChance() {
      return 0.15F;
   }

   protected int getStunDuration() {
      return 40;
   }

   protected void applyStunEffect(ItemStack stack, LivingEntity target, LivingEntity attacker, Holder<MobEffect> stunEffect) {
      MobEffectInstance currentEffect = target.getEffect(stunEffect);
      if (currentEffect == null) {
         target.addEffect(new MobEffectInstance(stunEffect, this.getStunDuration(), 0));
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal("§ePassive Ability: Mini EM-Pulse"));
      tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_zero").withStyle(ChatFormatting.YELLOW));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal("§fSuccessful hits on enemies has §b15% §fchance to stun them with a mini EM-Pulse, for §b2 sec."));
         tooltip.add(Component.literal("§fAdditional procs refresh the duration."));
         tooltip.add(Component.literal(""));
         tooltip.add(Component.literal("§eEvolution Benefits:"));
         tooltip.add(Component.literal("§7☆ [Evo 1] Increases effect duration §3+1.5 sec."));
         tooltip.add(Component.literal("§7☆ [Evo 2] Increases proc chance §3+10%."));
         tooltip.add(Component.literal("§7☆ [Evo 3] EM-Pulse is now AoE, But its proc chance & duration is reduced §4-5% §7| §4-0.5 sec."));
      } else {
         tooltip.add(Component.literal("§7☆☆☆"));
         tooltip.add(Component.literal("§8[Hold Shift for more info]"));
      }

      super.appendHoverText(stack, world, tooltip, flag);
   }

   private static class HarbingersWrathTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return (Integer)WeaponConfig.harbingersWrathDurability.get();
      }

      public float getSpeed() {
         return (float)(-2.8 * (Double)WeaponConfig.harbingersWrathAttackSpeedMultiplier.get());
      }

      public float getAttackDamageBonus() {
         return (float)(19.0 * (Double)WeaponConfig.harbingersWrathDamageMultiplier.get());
      }

      public int getLevel() {
         return 1;
      }

      public int getEnchantmentValue() {
         return 20;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)TravelopticsItems.LIGHTNING_SPELLWEAVE_INGOT.get())});
      }

      public AttributeContainer[] getAdditionalAttributes() {
         return new AttributeContainer[]{
            new AttributeContainer(
               AttributeRegistry.LIGHTNING_SPELL_POWER, 0.2 * (Double)WeaponConfig.harbingersWrathLightningSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.COOLDOWN_REDUCTION, 0.05 * (Double)WeaponConfig.harbingersWrathCooldownReductionMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            )
         };
      }
   }
}
