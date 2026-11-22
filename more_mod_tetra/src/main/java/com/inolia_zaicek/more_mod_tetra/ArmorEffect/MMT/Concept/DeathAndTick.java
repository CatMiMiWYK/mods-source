package com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Concept;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Damage.MMTTickZero;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class DeathAndTick {
   public static final String concept_of_guard_number = "more_mod_tetra:concept_of_guard";
   public static final String concept_of_death = "more_mod_tetra:concept_of_death";
   public static final String concept_of_life_time = "more_mod_tetra:concept_of_life";
   public static final String concept_of_element_time = "more_mod_tetra:concept_of_element";
   public static final String pure_time = "more_mod_tetra:pure";
   public static final String bokuka_and_bokushuu_time = "more_mod_tetra:bokuka_and_bokushuu";
   public static final String erase_time = "more_mod_tetra:erase";
   public static final String fake_kinetic_number_nbt = "more_mod_tetra:fake_kinetic_number";
   public static final String fake_kinetic_time_nbt = "more_mod_tetra:fake_kinetic_time";
   public static final String damage_adaptation_number_nbt = "more_mod_tetra:damage_adaptation_number";
   public static final String damage_adaptation_time_nbt = "more_mod_tetra:damage_adaptation_time";
   public static final String gathering_power = "more_mod_tetra:gathering_power";
   public static final String gathering_power_number = "more_mod_tetra:gathering_power_number";
   public static final String tempHpTime1 = "more_mod_tetra:temp_hp_time";
   public static final String attack_proficiency = "more_mod_tetra:attack_proficiency";
   public static final String attack_proficiency_number = "more_mod_tetra:attack_proficiency_number";

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void LivingDeathVampire(LivingDeathEvent event) {
      if (event.getEntity() != null) {
         LivingEntity livingEntity = (LivingEntity)event.getEntity();
         int guardLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.concept_of_guard_Effect);
         float guardEfficiency = MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(livingEntity, EffectGuiStats.concept_of_guard_Effect);
         CompoundTag data = livingEntity.getPersistentData();
         float hp = data.getFloat("more_mod_tetra:concept_of_guard");
         float mhp = livingEntity.getMaxHealth();
         float damage = mhp * Math.max(0.01F, (float)(1 - guardLevel / 100));
         float lifeEfficiency = MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(livingEntity, EffectGuiStats.concept_of_guard_Effect);
         if (guardLevel > 0 && guardEfficiency > 0.0F && damage < hp) {
            livingEntity.setHealth(hp - damage);
            livingEntity.deathTime = -2;
            livingEntity.isAlive();
            livingEntity.invulnerableTime = 20;
            event.setCanceled(true);
         } else if (lifeEfficiency > 0.0F) {
            livingEntity.setHealth(mhp * Math.min(1.0F, lifeEfficiency / 100.0F));
            livingEntity.deathTime = -2;
            livingEntity.isAlive();
            livingEntity.invulnerableTime = 20;
            event.setCanceled(true);
            data.putInt("more_mod_tetra:concept_of_guard", 2400);
         } else if (MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.bokushuuSDesireEffect) > 0
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.pure_Effect) > 0) {
            livingEntity.setHealth(mhp * 0.4F);
            livingEntity.deathTime = -2;
            livingEntity.isAlive();
            livingEntity.invulnerableTime = 20;
            event.setCanceled(true);
            data.putInt("more_mod_tetra:concept_of_guard", 1200);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 3));
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 4));
         }
      }
   }

   @SubscribeEvent
   public static void tick(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LivingEntity)) {
         return;
      }
      if (event.getEntity().isAlive()) {
         LivingEntity livingEntity = (LivingEntity)event.getEntity();
         CompoundTag data = livingEntity.getPersistentData();
         if (data.getInt("more_mod_tetra:attack_proficiency") > 0) {
            data.putInt("more_mod_tetra:attack_proficiency", data.getInt("more_mod_tetra:attack_proficiency") - 1);
         } else if (data.getInt("more_mod_tetra:attack_proficiency") == 1) {
            data.putInt("more_mod_tetra:attack_proficiency_number", 0);
         }

         data.putFloat("more_mod_tetra:concept_of_guard", livingEntity.getHealth());
         if (data.getInt("more_mod_tetra:damage_adaptation_time") > 0) {
            data.putInt("more_mod_tetra:damage_adaptation_time", data.getInt("more_mod_tetra:damage_adaptation_time") - 1);
         } else {
            data.putInt("more_mod_tetra:damage_adaptation_number", 0);
         }

         if (data.getInt("more_mod_tetra:temp_hp_time") > 0) {
            data.putInt("more_mod_tetra:temp_hp_time", data.getInt("more_mod_tetra:temp_hp_time") - 1);
         } else if (data.getInt("more_mod_tetra:temp_hp_time") == 1) {
            Optional.of((LivingEntity)event.getEntity())
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.MAX_HEALTH))
               .map(manager -> manager.getInstance(Attributes.MAX_HEALTH))
               .ifPresent(instance -> instance.removeModifier(HurtAndDamage.eraseUuid));
         }

         if (data.getInt("more_mod_tetra:concept_of_death") > 0) {
            data.putInt("more_mod_tetra:concept_of_death", data.getInt("more_mod_tetra:concept_of_death") - 1);
         }

         if (data.getInt("more_mod_tetra:fake_kinetic_time") > 0) {
            data.putInt("more_mod_tetra:fake_kinetic_time", data.getInt("more_mod_tetra:fake_kinetic_time") - 1);
         } else {
            data.putInt("more_mod_tetra:fake_kinetic_number", 0);
         }

         if (data.getInt("more_mod_tetra:erase") > 0) {
            data.putInt("more_mod_tetra:erase", data.getInt("more_mod_tetra:erase") - 1);
         } else if (data.getInt("more_mod_tetra:erase") == 1) {
            Optional.of((LivingEntity)event.getEntity())
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.ARMOR))
               .map(manager -> manager.getInstance(Attributes.ARMOR))
               .ifPresent(instance -> instance.removeModifier(HurtAndDamage.eraseUuid));
            Optional.of((LivingEntity)event.getEntity())
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.ATTACK_DAMAGE))
               .map(manager -> manager.getInstance(Attributes.ATTACK_DAMAGE))
               .ifPresent(instance -> instance.removeModifier(HurtAndDamage.eraseUuid));
         }

         if (data.getInt("more_mod_tetra:bokuka_and_bokushuu") > 0) {
            data.putInt("more_mod_tetra:bokuka_and_bokushuu", data.getInt("more_mod_tetra:bokuka_and_bokushuu") - 1);
         }

         if (data.getInt("more_mod_tetra:concept_of_life") > 0) {
            data.putInt("more_mod_tetra:concept_of_life", data.getInt("more_mod_tetra:concept_of_life") - 1);
         }

         if (data.getInt("more_mod_tetra:concept_of_element") > 0) {
            data.putInt("more_mod_tetra:concept_of_element", data.getInt("more_mod_tetra:concept_of_element") - 1);
         }

         if (data.getInt("more_mod_tetra:pure") <= 200) {
            data.putInt("more_mod_tetra:pure", data.getInt("more_mod_tetra:pure") + 1);
         }

         if (MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.pure_Effect) <= 0
            || !(MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(livingEntity, EffectGuiStats.pure_Effect) > 0.0F)) {
            data.putInt("more_mod_tetra:pure", 0);
         }

         if (MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.killaura_Effect) > 0
            && (float)livingEntity.level().getGameTime()
                  % Math.max(1.0F, 20.0F - MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(livingEntity, EffectGuiStats.killaura_Effect))
               == 0.0F) {
            for (Mob mobs : MMTUtil.mobList(11.0, livingEntity)) {
               if (mobs != null) {
                  if (mobs instanceof OwnableEntity) {
                     OwnableEntity ownableEntity = (OwnableEntity)mobs;
                     if (ownableEntity.getOwner() instanceof Player) {
                        continue;
                     }
                  }

                  mobs.invulnerableTime = 0;
                  float atk = (float)livingEntity.getAttributeValue(Attributes.ATTACK_DAMAGE);
                  mobs.hurt(
                     MMTTickZero.hasSource(livingEntity.level(), DamageTypes.MOB_ATTACK, livingEntity),
                     atk * (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.killaura_Effect) / 100.0F
                  );
               }
            }
         }
      }
   }
}
