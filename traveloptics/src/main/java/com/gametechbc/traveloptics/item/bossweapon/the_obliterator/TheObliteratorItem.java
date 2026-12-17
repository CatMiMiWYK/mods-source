package com.gametechbc.traveloptics.item.bossweapon.the_obliterator;

import net.minecraft.world.item.Item.TooltipContext;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.the_obliterator.base.TheObliteratorRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.Abyss_Blast_Portal_Entity;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.init.ModEffect;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class TheObliteratorItem extends UnbreakableGeoMagicSword {
   private static ItemDisplayContext transformType;

   public TheObliteratorItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(new TheObliteratorItem.TheObliteratorTier(), ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_ABYSSAL), imbuedSpells);
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (target != null && attacker.getRandom().nextFloat() < 0.45F) {
         Holder<MobEffect> abyssalCurseEffect = ModEffect.EFFECTABYSSAL_CURSE;
         if (abyssalCurseEffect != null) {
            target.addEffect(new MobEffectInstance(abyssalCurseEffect, 100, 1));
         }
      }

      return super.hurtEnemy(stack, target, attacker);
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.SPEAR;
   }

   public int getUseDuration(ItemStack stack) {
      return 72000;
   }

   public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
      if (entity instanceof Player player) {
         int chargeTime = this.getUseDuration(stack) - timeLeft;
         if (chargeTime >= 40) {
            this.handleBlastPortalSpawns(level, player);
            if (!level.isClientSide) {
               player.getCooldowns().addCooldown(this, 240);
            }
         }
      }
   }

   public void onUseTick(Level level, LivingEntity caster, ItemStack stack, int count) {
      int chargeTime = this.getUseDuration(stack) - count;
      if (chargeTime == 14) {
         this.spawnChargeParticles(level, caster, 2.0F);
      }

      if (chargeTime == 28) {
         this.spawnChargeParticles(level, caster, 3.5F);
      }

      if (chargeTime == 40) {
         this.spawnChargeParticles(level, caster, 5.0F);
         caster.playSound((SoundEvent)ModSounds.LEVIATHAN_STUN_ROAR.get(), 0.9F, 1.0F);
      }
   }

   protected void handleBlastPortalSpawns(Level level, LivingEntity caster) {
      ScreenShake_Entity.ScreenShake(level, caster.position(), 30.0F, 0.1F, 0, 30);
      level.playSound(
         null, caster.getX(), caster.getY(), caster.getZ(), (SoundEvent)SoundRegistry.EARTHQUAKE_IMPACT.get(), SoundSource.BLOCKS, 1.2F, 1.0F
      );
      level.playSound(
         null,
         caster.getX(),
         caster.getY(),
         caster.getZ(),
         (SoundEvent)TravelopticsSounds.REFINED_ABYSS_BLAST_PORTAL.get(),
         SoundSource.BLOCKS,
         1.5F,
         1.0F
      );
      this.spawnAbyssBlastPortals(level, caster);
   }

   protected void spawnAbyssBlastPortals(Level level, LivingEntity caster) {
      Vec3 lookVec = caster.getLookAngle();
      Vec3 portalPos = caster.position().add(lookVec.scale(2.5));
      if (!level.isClientSide) {
         Abyss_Blast_Portal_Entity portal = new Abyss_Blast_Portal_Entity(
            level, portalPos.x, caster.getY(), portalPos.z, caster.getYRot(), 0, this.getPortalDamage(caster), 0.0F, caster
         );
         level.addFreshEntity(portal);
      }
   }

   protected float getPortalDamage(LivingEntity caster) {
      return (float)(15.0 * (Double)WeaponConfig.theObliteratorOblivionRayDamageMultiplier.get());
   }

   protected void spawnChargeParticles(Level level, LivingEntity caster, float radius) {
      if (level.isClientSide) {
         for (int j = 0; j < 70; j++) {
            float angle = (float)(Math.random() * 2.0 * Math.PI);
            double distance = Math.sqrt(Math.random()) * (double)radius;
            double extraX = caster.getX() + distance * (double)Mth.cos(angle);
            double extraY = caster.getY() + 0.3F;
            double extraZ = caster.getZ() + distance * (double)Mth.sin(angle);
            level.addParticle(TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE, extraX, extraY, extraZ, 0.0, level.random.nextGaussian() * 0.04, 0.0);
         }
      }
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack itemstack = player.getItemInHand(hand);
      ItemStack otherHand = hand == InteractionHand.MAIN_HAND ? player.getItemInHand(InteractionHand.OFF_HAND) : player.getItemInHand(InteractionHand.MAIN_HAND);
      if (this.canActivateAbility(player, otherHand)) {
         player.startUsingItem(hand);
         return InteractionResultHolder.consume(itemstack);
      } else {
         return InteractionResultHolder.fail(itemstack);
      }
   }

   protected boolean canActivateAbility(Player player, ItemStack otherHand) {
      return otherHand.is((Item)TravelopticsItems.THE_OBLITERATOR.get());
   }

   public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
      return true;
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.the_obliterator.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.the_obliterator.tooltip0"));
      tooltip.add(Component.translatable("item.traveloptics.the_obliterator.tooltip1"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.the_obliterator.evo_one.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.the_obliterator.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.the_obliterator.evo_three.inactive.tooltip"));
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
      return new TheObliteratorRenderer();
   }

   private static class TheObliteratorTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return (Integer)WeaponConfig.theObliteratorDurability.get();
      }

      public float getSpeed() {
         return (float)(-2.4 * (Double)WeaponConfig.theObliteratorAttackSpeedMultiplier.get());
      }

      public float getAttackDamageBonus() {
         return (float)(14.0 * (Double)WeaponConfig.theObliteratorDamageMultiplier.get());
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
               AttributeRegistry.ENDER_SPELL_POWER, 0.1 * (Double)WeaponConfig.theObliteratorEnderSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.ELDRITCH_SPELL_POWER, 0.1 * (Double)WeaponConfig.theObliteratorEldritchSpellPowerMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            ),
            new AttributeContainer(
               AttributeRegistry.COOLDOWN_REDUCTION, 0.05 * (Double)WeaponConfig.theObliteratorCooldownReductionMultiplier.get(), Operation.ADD_MULTIPLIED_BASE
            )
         };
      }
   }
}
