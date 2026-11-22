package com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Concept;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Optional;
import java.util.Random;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class CriAndClone {
   @SubscribeEvent
   public static void cri(CriticalHitEvent event) {
      Entity attacked = event.getTarget();
      LivingEntity attacker = event.getEntity();
      Random random = new Random();
      ItemStack weapon = attacker.getMainHandItem();
      double criChance = 0.0;
      float criDamage = event.getDamageMultiplier();
      criChance += (double)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.concept_of_blade_Effect);
      float bladeDamage = MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.concept_of_blade_Effect);
      if (!event.isVanillaCritical() && criChance > 0.0 && (double)random.nextInt(100) <= criChance) {
         event.setDamageMultiplier(criDamage + bladeDamage / 100.0F);
         event.setCriticalHit(true);
      }

      int swordDamage = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.concept_of_sword_Effect);
      if (swordDamage > 0) {
         event.setDamageMultiplier(criDamage + (float)(swordDamage / 100));
      }
   }

   @SubscribeEvent
   public static void onPlayerClone(Clone event) {
      if (!event.getEntity().level().isClientSide) {
         Player original = event.getOriginal();
         Player newPlayer = event.getEntity();
         Optional.of(newPlayer)
            .<AttributeMap>map(LivingEntity::getAttributes)
            .filter(manager -> manager.hasAttribute(Attributes.MAX_HEALTH))
            .map(manager -> manager.getInstance(Attributes.MAX_HEALTH))
            .ifPresent(instance -> instance.removeModifier(HurtAndDamage.substanceUuid));
         Optional.of(newPlayer)
            .<AttributeMap>map(LivingEntity::getAttributes)
            .filter(manager -> manager.hasAttribute(Attributes.ARMOR))
            .map(manager -> manager.getInstance(Attributes.ARMOR))
            .ifPresent(instance -> instance.removeModifier(HurtAndDamage.infiniteUuid));
         Optional.of(newPlayer)
            .<AttributeMap>map(LivingEntity::getAttributes)
            .filter(manager -> manager.hasAttribute(Attributes.ARMOR_TOUGHNESS))
            .map(manager -> manager.getInstance(Attributes.ARMOR_TOUGHNESS))
            .ifPresent(instance -> instance.removeModifier(HurtAndDamage.infiniteUuid));
         Optional.of(newPlayer)
            .<AttributeMap>map(LivingEntity::getAttributes)
            .filter(manager -> manager.hasAttribute(Attributes.MOVEMENT_SPEED))
            .map(manager -> manager.getInstance(Attributes.MOVEMENT_SPEED))
            .ifPresent(instance -> instance.removeModifier(HurtAndDamage.infiniteUuid));
         Optional.of(newPlayer)
            .<AttributeMap>map(LivingEntity::getAttributes)
            .filter(manager -> manager.hasAttribute(Attributes.ATTACK_SPEED))
            .map(manager -> manager.getInstance(Attributes.ATTACK_SPEED))
            .ifPresent(instance -> instance.removeModifier(HurtAndDamage.infiniteUuid));
         Optional.of(newPlayer)
            .<AttributeMap>map(LivingEntity::getAttributes)
            .filter(manager -> manager.hasAttribute(Attributes.ATTACK_DAMAGE))
            .map(manager -> manager.getInstance(Attributes.ATTACK_DAMAGE))
            .ifPresent(instance -> instance.removeModifier(HurtAndDamage.infiniteUuid));
      }
   }
}
