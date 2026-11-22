package com.gametechbc.traveloptics.elemental_interactions;

import com.gametechbc.spelllib.init.GSLAttributeRegistry;
import com.gametechbc.traveloptics.api.utils.TOCapabilityHelper;
import com.gametechbc.traveloptics.api.utils.TOCurioUtils;
import com.gametechbc.traveloptics.entity.projectiles.BlizzardAoe;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.item.armor.RiptideSovereignArmorItem;
import com.gametechbc.traveloptics.particle.reaction_text.ReactionTextParticleOptions;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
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

public class CryostormReaction {
   private static final String CRYOSTORM_COOLDOWN_KEY = "elemental_interaction_cryostorm";
   private static final int WET_BLIZZARD_DURATION_TICKS = 100;
   private static final int WET_BLIZZARD_REAPPLY_TICKS = 10;
   private static final int WET_BLIZZARD_COOLDOWN_TICKS = 120;
   private static final int HYDROCHARGE_COOLDOWN_REFERENCE_TICKS = 30;

   public static void triggerWetBlizzard(Level world, LivingEntity caster, LivingEntity victim) {
      if (!(world instanceof ServerLevel serverLevel) || !(caster instanceof ServerPlayer casterPlayer)) {
         return;
      }

      if (!TOCapabilityHelper.isOnCooldown(casterPlayer, "elemental_interaction_cryostorm")) {
         BlizzardAoe blizzard = new BlizzardAoe(world);
         blizzard.setPos(victim.getX(), victim.getY(), victim.getZ());
         blizzard.setOwner(caster);
         blizzard.setRadius(getBlizzardRadius(caster));
         blizzard.setDamage(calculateWetBlizzardDamage(caster, victim));
         blizzard.setDuration(100);
         blizzard.setSlownessAmplifier(2);
         world.addFreshEntity(blizzard);
         serverLevel.sendParticles(
            new ReactionTextParticleOptions(
               "elemental_interaction.traveloptics.cryostorm", 10479871, 16777215, Mth.nextFloat(serverLevel.random, 1.0F, 1.4F), 35, 4.5F, 7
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
         removeWetEffect(victim);
         TOCapabilityHelper.setCooldown(casterPlayer, "elemental_interaction_cryostorm", 120);
      }
   }

   private static float calculateWetBlizzardDamage(LivingEntity caster, LivingEntity victim) {
      MobEffectInstance wetEffect = victim.getEffect(TravelopticsEffects.WET);
      int wetStacks = wetEffect != null ? wetEffect.getAmplifier() + 1 : 0;
      float scaledDamage = (2.79F + (float)wetStacks * 0.85F) * (float)caster.getAttributeValue(AttributeRegistry.ICE_SPELL_POWER);
      float burst = applyCryostormDamageBonus(caster, scaledDamage) * (float)caster.getAttributeValue(GSLAttributeRegistry.ELEMENTAL_PERMEABILITY);
      float cooldownRatio = 4.0F;
      int applications = 10;
      return burst * cooldownRatio / (float)applications;
   }

   private static void removeWetEffect(LivingEntity entity) {
      if (entity.hasEffect(TravelopticsEffects.WET)) {
         entity.removeEffect(TravelopticsEffects.WET);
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

   public static boolean hasCryostormEnabled(LivingEntity caster) {
      return !(caster instanceof Player player)
         ? TOCurioUtils.getWearingCurio(caster, (Item)TravelopticsItems.CRYOSTORM_BRACELET.get())
         : RiptideSovereignArmorItem.isWearingFullSet(player) || TOCurioUtils.getWearingCurio(caster, (Item)TravelopticsItems.CRYOSTORM_BRACELET.get());
   }

   public static float applyCryostormDamageBonus(LivingEntity caster, float baseDamage) {
      return isHoldingStormEmpressStaff(caster) ? baseDamage * 1.15F : baseDamage;
   }

   public static float getBlizzardRadius(LivingEntity caster) {
      return isHoldingStormEmpressStaff(caster) ? 8.0F : 6.0F;
   }
}
