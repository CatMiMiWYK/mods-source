package com.gametechbc.traveloptics.item.curios;

import com.gametechbc.spelllib.utils.GSLCurioUtils;
import com.gametechbc.traveloptics.api.item.curio.AttributeDescriptiveCurio;
import com.gametechbc.traveloptics.data_manager.ElementalFuelManager;
import com.gametechbc.traveloptics.data_manager.WeaponFormManager;
import com.gametechbc.traveloptics.init.TravelopticsAttributes;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.item.bossweapon.lament_of_the_moon.LamentOfTheMoonItem;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.compat.Curios;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;

public class NecklaceOfTriluneAccord extends AttributeDescriptiveCurio {
   private static final int SPELL_POWER_DURATION_TICKS = 80;
   private static final int ACCORD_DURATION_TICKS = 140;
   private static final int SPELL_POWER_AMPLIFIER = 3;
   private static final int ACCORD_AMPLIFIER = 13;
   private static final int SPELL_POWER_PERCENT = 20;
   private static final int CRIT_CHANCE_PERCENT = 35;
   private static final int CRIT_DAMAGE_PERCENT = 70;
   private static final int SILVERFLOW_ACCORD_DURATION_TICKS = 70;

   public NecklaceOfTriluneAccord() {
      super(
         new Properties().stacksTo(1).rarity(TravelopticsItems.RARITY_SAELUNE),
         Curios.NECKLACE_SLOT,
         new AttributeContainer(AttributeRegistry.FIRE_SPELL_POWER, 0.05, Operation.ADD_MULTIPLIED_BASE),
         new AttributeContainer(AttributeRegistry.NATURE_SPELL_POWER, 0.05, Operation.ADD_MULTIPLIED_BASE),
         new AttributeContainer(TravelopticsAttributes.AQUA_SPELL_POWER, 0.05, Operation.ADD_MULTIPLIED_BASE)
      );
   }

   @Override
   public List<Component> getDescriptionLines(ItemStack stack) {
      return List.of(
         Component.translatable("item.traveloptics.necklace_of_trilune_accord.desc").withStyle(ChatFormatting.GREEN),
         Component.translatable("item.traveloptics.necklace_of_trilune_accord.desc1", new Object[]{20, 20, 20, 4, 35, 70, 7}).withStyle(ChatFormatting.BLUE),
         Component.translatable("item.traveloptics.necklace_of_trilune_accord.desc2", new Object[]{3.5}).withStyle(ChatFormatting.BLUE)
      );
   }

   public static void onSpellDamageDealt(LivingEntity caster, DamageSource source) {
      if (!caster.level().isClientSide && GSLCurioUtils.getWearingCurio(caster, (Item)TravelopticsItems.NECKLACE_OF_TRILUNE_ACCORD.get())) {
         if (source.is(TravelopticsDamageTypes.LAMENT_OF_THE_MOON) && isWieldingChargedLament(caster)) {
            caster.addEffect(new MobEffectInstance(TravelopticsEffects.TRILUNE_ACCORD, 70, 13, false, false, true));
         } else {
            net.minecraft.core.Holder<MobEffect> granted = getEmpoweredElement(source);
            if (granted != null) {
               caster.addEffect(new MobEffectInstance(granted, 80, 3, false, false, true));
               if (caster.hasEffect(TravelopticsEffects.NATURE_SPELL_POWER)
                  && caster.hasEffect(TravelopticsEffects.FIRE_SPELL_POWER)
                  && caster.hasEffect(TravelopticsEffects.AQUA_SPELL_POWER)) {
                  caster.addEffect(new MobEffectInstance(TravelopticsEffects.TRILUNE_ACCORD, 140, 13, false, false, true));
               }
            }
         }
      }
   }

   private static boolean isWieldingChargedLament(LivingEntity caster) {
      ItemStack mainHand = caster.getItemInHand(InteractionHand.MAIN_HAND);
      if (!(mainHand.getItem() instanceof LamentOfTheMoonItem)) {
         return false;
      } else {
         int form = WeaponFormManager.getManifestation(mainHand);

         return switch (form) {
            case 0 -> ElementalFuelManager.getAqua(mainHand) > 0;
            case 1 -> ElementalFuelManager.getNature(mainHand) > 0;
            case 2 -> ElementalFuelManager.getFire(mainHand) > 0;
            default -> false;
         };
      }
   }

   private static net.minecraft.core.Holder<MobEffect> getEmpoweredElement(DamageSource source) {
      if (source.is(ISSDamageTypes.NATURE_MAGIC)) {
         return TravelopticsEffects.FIRE_SPELL_POWER;
      } else if (source.is(ISSDamageTypes.FIRE_MAGIC)) {
         return TravelopticsEffects.AQUA_SPELL_POWER;
      } else {
         return source.is(TravelopticsDamageTypes.AQUA_MAGIC) ? TravelopticsEffects.NATURE_SPELL_POWER : null;
      }
   }
}
