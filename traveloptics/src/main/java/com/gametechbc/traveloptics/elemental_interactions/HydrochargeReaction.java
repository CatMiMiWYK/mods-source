package com.gametechbc.traveloptics.elemental_interactions;

import com.gametechbc.spelllib.init.GSLAttributeRegistry;
import com.gametechbc.traveloptics.api.utils.TOCapabilityHelper;
import com.gametechbc.traveloptics.api.utils.TOCurioUtils;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.item.armor.RiptideSovereignArmorItem;
import com.gametechbc.traveloptics.particle.reaction_text.ReactionTextParticleOptions;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.entity.spells.ChainLightning;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class HydrochargeReaction {
   private static final String HYDROCHARGE_COOLDOWN_KEY = "elemental_interaction_hydrocharge";
   private static final int WET_CHAIN_LIGHTNING_COOLDOWN_TICKS = 30;

   public static void triggerWetChainLightning(Level world, LivingEntity caster, LivingEntity victim) {
      if (!(world instanceof ServerLevel serverLevel) || !(caster instanceof ServerPlayer casterPlayer)) {
         return;
      }

      if (!TOCapabilityHelper.isOnCooldown(casterPlayer, "elemental_interaction_hydrocharge")) {
         ChainLightning chainLightning = new ChainLightning(world, caster, victim);
         chainLightning.setDamage(calculateWetChainLightningDamage(caster, victim));
         chainLightning.range = 8.0F;
         chainLightning.maxConnections = getHydrochargeMaxConnections(caster);
         world.addFreshEntity(chainLightning);
         serverLevel.sendParticles(
            new ReactionTextParticleOptions(
               "elemental_interaction.traveloptics.hydrocharge", 11265535, 1766393, Mth.nextFloat(serverLevel.random, 1.0F, 1.4F), 35, 4.5F, 7
            ),
            victim.getX(),
            victim.getY() + (double)victim.getBbHeight() + 0.55,
            victim.getZ(),
            0,
            0.0,
            1.0,
            0.0,
            0.035
         );
         consumeWetEffectAmplifier(victim);
         TOCapabilityHelper.setCooldown(casterPlayer, "elemental_interaction_hydrocharge", 30);
      }
   }

   private static float calculateWetChainLightningDamage(LivingEntity caster, LivingEntity victim) {
      float baseDamage = 2.79F;
      MobEffectInstance wetEffect = victim.getEffect(TravelopticsEffects.WET);
      int wetAmplifier = wetEffect != null ? wetEffect.getAmplifier() : 0;
      float wetBonusDamage = (float)wetAmplifier * 0.85F;
      double lightningSpellPower = caster.getAttributeValue(AttributeRegistry.LIGHTNING_SPELL_POWER);
      float chainLightningTotalDamage = (baseDamage + wetBonusDamage) * (float)lightningSpellPower;
      chainLightningTotalDamage = applyHydrochargeDamageBonus(caster, chainLightningTotalDamage);
      double elementalPermeability = caster.getAttributeValue(GSLAttributeRegistry.ELEMENTAL_PERMEABILITY);
      return chainLightningTotalDamage * (float)elementalPermeability;
   }

   private static void consumeWetEffectAmplifier(LivingEntity entity) {
      MobEffectInstance wetEffect = entity.getEffect(TravelopticsEffects.WET);
      if (wetEffect != null) {
         int currentAmplifier = wetEffect.getAmplifier();
         int currentDuration = wetEffect.getDuration();
         if (currentAmplifier <= 0) {
            entity.removeEffect(TravelopticsEffects.WET);
         } else {
            entity.removeEffect(TravelopticsEffects.WET);
            MobEffectInstance downgradedWet = new MobEffectInstance(
               TravelopticsEffects.WET, currentDuration, currentAmplifier - 1, false, false, true
            );
            entity.addEffect(downgradedWet);
         }
      }
   }

   private static boolean isHoldingStormEmpressStaff(LivingEntity entity) {
      if (!(entity instanceof Player player)) {
         return false;
      } else {
         ItemStack mainHand = player.getMainHandItem();
         ItemStack offHand = player.getOffhandItem();
         return mainHand.is((Item)TravelopticsItems.STAFF_OF_THE_STORM_EMPRESS.get())
            || offHand.is((Item)TravelopticsItems.STAFF_OF_THE_STORM_EMPRESS.get());
      }
   }

   public static boolean hasHydrochargeEnabled(LivingEntity caster) {
      return !(caster instanceof Player player)
         ? TOCurioUtils.getWearingCurio(caster, (Item)TravelopticsItems.HYDROCHARGE_BRACELET.get())
         : RiptideSovereignArmorItem.isWearingFullSet(player) || TOCurioUtils.getWearingCurio(caster, (Item)TravelopticsItems.HYDROCHARGE_BRACELET.get());
   }

   public static int getHydrochargeMaxConnections(LivingEntity caster) {
      return isHoldingStormEmpressStaff(caster) ? 5 : 3;
   }

   public static float applyHydrochargeDamageBonus(LivingEntity caster, float baseDamage) {
      if (caster instanceof Player player
         && RiptideSovereignArmorItem.isWearingFullSet(player)
         && TOCurioUtils.getWearingCurio(caster, (Item)TravelopticsItems.HYDROCHARGE_BRACELET.get())) {
         return baseDamage * 1.15F;
      }

      return baseDamage;
   }
}
