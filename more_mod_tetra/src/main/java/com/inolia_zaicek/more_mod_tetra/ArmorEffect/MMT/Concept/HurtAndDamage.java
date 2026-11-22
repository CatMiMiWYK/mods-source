package com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Concept;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Damage.MMTTickZero;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTDamageSourceHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class HurtAndDamage {
   public static final ResourceLocation fixedUuid = ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "7469fd8d-1a3d-eae5-e671-52de94982cc3");
   public static final ResourceLocation overUuid = ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "ddaa400a-3985-613f-344b-a904a834ae0d");
   public static final ResourceLocation infiniteUuid = ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "5bac9c84-e9d0-c140-b54d-37c0e8dc69d9");
   public static final ResourceLocation substanceUuid = ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "a76b61cc-ba09-9755-4b24-381b0dfcf6ad");
   public static final ResourceLocation eraseUuid = ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "e5ffa9b8-6586-d2c2-a2f7-6f3fbcbc8aab");

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void hurt(LivingIncomingDamageEvent event) {
      if (event.getSource().getEntity() instanceof LivingEntity attacker) {
         LivingEntity attacked = event.getEntity();
         float elementLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.concept_of_element_Effect);
         float elementEfficiency = MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.concept_of_element_Effect);
         float damage = event.getAmount();
         DamageSource lava = MMTTickZero.hasSource(attacker.level(), DamageTypes.LAVA, attacker);
         DamageSource freeze = MMTTickZero.hasSource(attacker.level(), DamageTypes.FREEZE, attacker);
         DamageSource lightningBolt = MMTTickZero.hasSource(attacker.level(), DamageTypes.LIGHTNING_BOLT, attacker);
         DamageSource wither = MMTTickZero.hasSource(attacker.level(), DamageTypes.WITHER, attacker);
         DamageSource magic = MMTTickZero.hasSource(attacker.level(), DamageTypes.MAGIC, attacker);
         DamageSource dragonBreath = MMTTickZero.hasSource(attacker.level(), DamageTypes.DRAGON_BREATH, attacker);
         DamageSource projectile = MMTTickZero.hasSource(attacker.level(), DamageTypes.MOB_PROJECTILE, attacker);
         DamageSource sonicBoom = MMTTickZero.hasSource(attacker.level(), DamageTypes.SONIC_BOOM, attacker);
         CompoundTag data = attacker.getPersistentData();
         if (elementLevel > 0.0F && elementEfficiency > 0.0F && data.getInt("more_mod_tetra:concept_of_element") == 0) {
            data.putInt("more_mod_tetra:concept_of_element", (int)Math.max(1.0F, 40.0F - elementEfficiency * 2.0F));
            attacked.invulnerableTime = 0;
            attacked.hurt(lava, damage * elementLevel / 100.0F);
            attacked.invulnerableTime = 0;
            attacked.hurt(freeze, damage * elementLevel / 100.0F);
            attacked.invulnerableTime = 0;
            attacked.hurt(lightningBolt, damage * elementLevel / 100.0F);
            attacked.invulnerableTime = 0;
            attacked.hurt(wither, damage * elementLevel / 100.0F);
            attacked.invulnerableTime = 0;
            attacked.hurt(magic, damage * elementLevel / 100.0F);
            attacked.invulnerableTime = 0;
            attacked.hurt(dragonBreath, damage * elementLevel / 100.0F);
            attacked.invulnerableTime = 0;
            attacked.hurt(projectile, damage * elementLevel / 100.0F);
            attacked.invulnerableTime = 0;
            attacked.hurt(sonicBoom, damage * elementLevel / 100.0F);
            attacked.invulnerableTime = 0;
         }

         float deathLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.concept_of_death_Effect);
         if (deathLevel > 0.0F) {
            float dhp = attacked.getHealth() / attacked.getMaxHealth();
            if (dhp <= deathLevel / 100.0F && !attacked.isDeadOrDying() && attacked.getPersistentData().getInt("more_mod_tetra:concept_of_death") == 0) {
               attacked.getPersistentData().putInt("more_mod_tetra:concept_of_death", 2);
               attacked.hurt(MMTTickZero.hasSource(attacker.level(), MMTTickZero.TRUEDAMAGE, attacker), Float.MAX_VALUE);
            }
         }

         float waveMax = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.wave_blade_Effect);
         float waveMin = MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.wave_blade_Effect);
         if (waveMax > 0.0F && waveMin > 0.0F) {
            RandomSource random = attacker.getRandom();
            float multiplier = Mth.nextFloat(random, waveMin / 100.0F, waveMax / 100.0F);
            event.setAmount(event.getAmount() * multiplier);
         }

         float gatheringPowerDown = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.gathering_power_Effect);
         if (gatheringPowerDown > 0.0F) {
            data.putFloat("more_mod_tetra:gathering_power_number", data.getFloat("more_mod_tetra:gathering_power_number") + 1.0F);
            data.putFloat(
               "more_mod_tetra:gathering_power",
               data.getFloat("more_mod_tetra:gathering_power")
                  + event.getAmount() * Math.min(event.getAmount(), event.getAmount() * gatheringPowerDown / 100.0F)
            );
            event.setAmount(event.getAmount() * (1.0F - gatheringPowerDown / 100.0F));
         }

         float tempHp = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.temp_hp_Effect);
         float tempHpTime = MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.temp_hp_Effect);
         if (tempHp > 0.0F && tempHpTime > 0.0F) {
            data.putFloat("more_mod_tetra:temp_hp_time", tempHpTime * 20.0F + 1.0F);
            Optional.of(attacker)
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.MAX_HEALTH))
               .map(manager -> manager.getInstance(Attributes.ARMOR))
               .filter(instance -> instance.getModifier(eraseUuid) == null)
               .ifPresent(instance -> instance.addTransientModifier(new AttributeModifier(eraseUuid, (double)tempHp, Operation.ADD_VALUE)));
         }
      }
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.getAttacked() != null) {
         LivingEntity attacked = event.getAttacked();
         LivingEntity attacker = event.getAttacker();
         float fixedArmorPenetration = 0.0F;
         float fixedArmorToughnessPenetration = 0.0F;
         float overArmorPenetration = 0.0F;
         float overArmorToughnessPenetration = 0.0F;
         float overHpDown = 0.0F;
         Random random = new Random();
         Map<Holder<MobEffect>, MobEffectInstance> map = attacked.getActiveEffectsMap();
         CompoundTag data = attacker.getPersistentData();
         float attackProficiency = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.attack_proficiency_Effect);
         float attackProficiencyMax = MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.attack_proficiency_Effect);
         if (attackProficiency > 0.0F && attackProficiencyMax > 0.0F) {
            if (data.getFloat("more_mod_tetra:attack_proficiency_number") > 0.0F) {
               event.addNormalMulti(
                  Math.min(attackProficiencyMax / 100.0F, data.getFloat("more_mod_tetra:attack_proficiency_number") * attackProficiency / 100.0F)
               );
            }

            data.putFloat("more_mod_tetra:attack_proficiency_number", data.getFloat("more_mod_tetra:attack_proficiency_number") + 1.0F);
            data.putFloat("more_mod_tetra:attack_proficiency", 200.0F);
         }

         float gatheringPowerUp = MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.gathering_power_Effect);
         if (gatheringPowerUp > 0.0F && data.getFloat("more_mod_tetra:gathering_power_number") > 9.0F) {
            data.putFloat("more_mod_tetra:gathering_power_number", 0.0F);
            data.putFloat("more_mod_tetra:gathering_power", 0.0F);
            event.addFixedDamage(data.getFloat("more_mod_tetra:gathering_power"));
         }

         int fakeKineticLevel = MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(attacked, EffectGuiStats.fake_kinetic_Effect);
         if (fakeKineticLevel > 0) {
            attacked.getPersistentData().putInt("more_mod_tetra:fake_kinetic_time", 400);
            attacked.getPersistentData()
               .putInt(
                  "more_mod_tetra:fake_kinetic_number", Math.min(fakeKineticLevel, attacked.getPersistentData().getInt("more_mod_tetra:fake_kinetic_time") + 1)
               );
            event.addFixedDamage((float)attacked.getPersistentData().getInt("more_mod_tetra:fake_kinetic_time") * 0.6F);
         }

         int damageAdaptationLevel = MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(attacked, EffectGuiStats.damage_adaptation_Effect);
         if (damageAdaptationLevel > 0) {
            attacked.getPersistentData().putInt("more_mod_tetra:damage_adaptation_time", 400);
            attacked.getPersistentData()
               .putInt("more_mod_tetra:damage_adaptation_number", attacked.getPersistentData().getInt("more_mod_tetra:damage_adaptation_time") + 1);
            event.addFixedDamage(
               1.0F - Math.min(0.4F, (float)(attacked.getPersistentData().getInt("more_mod_tetra:damage_adaptation_time") * damageAdaptationLevel) / 100.0F)
            );
         }

         float lifeLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.concept_of_life_Effect);
         if (lifeLevel > 0.0F && data.getInt("more_mod_tetra:concept_of_life") > 0) {
            data.putInt(
               "more_mod_tetra:concept_of_life", (int)Math.max(0.0F, (float)data.getInt("more_mod_tetra:concept_of_life") * (1.0F - lifeLevel / 100.0F))
            );
         }

         float orderLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.concept_of_order_Effect);
         float orderEfficiency = MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.concept_of_order_Effect);
         float maxHealthAttacker = attacker.getMaxHealth();
         float maxHealthTarget = attacked.getMaxHealth();
         float healthDiffPercent = (maxHealthTarget - maxHealthAttacker) / maxHealthAttacker * 100.0F;
         if (healthDiffPercent > 0.0F && maxHealthTarget > maxHealthAttacker) {
            float damageIncreasePercent = Math.min(healthDiffPercent * orderEfficiency, orderLevel);
            event.addNormalMulti(damageIncreasePercent / 100.0F);
         }

         if ((float)random.nextInt(100) <= MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.concept_of_soul_Effect)
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.concept_of_soul_Effect) > 0.0F) {
            int time = (int)(MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.concept_of_soul_Effect) * 20.0F);
            attacked.addEffect(new MobEffectInstance(MMTEffectsRegister.SoulBreak, time, 0));
            if (!attacked.hasEffect(MMTEffectsRegister.SoulBreak)) {
               map.put(MMTEffectsRegister.SoulBreak, new MobEffectInstance(MMTEffectsRegister.SoulBreak, time, 0));
            }
         }

         if (MMTDamageSourceHelper.isMeleeAttack(event.hurtEvent.getSource())) {
            if (MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.concept_of_sword_Effect) > 0.0F) {
               fixedArmorPenetration += MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.concept_of_sword_Effect)
                  / 100.0F;
            }

            if (MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.concept_of_sword_Effect) > 0.0F) {
               fixedArmorToughnessPenetration += MMTEffectHelper.getInstance()
                     .getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.concept_of_sword_Effect)
                  / 100.0F;
            }
         }

         if (MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.concept_of_substance_Effect) > 0) {
            overHpDown += (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.concept_of_substance_Effect) / 100.0F;
         }

         if (fixedArmorPenetration > 0.0F) {
            float finalFixedArmorPenetration = fixedArmorPenetration;
            Optional.of(event.getAttacked())
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.ARMOR))
               .map(manager -> manager.getInstance(Attributes.ARMOR))
               .filter(instance -> instance.getModifier(fixedUuid) == null)
               .ifPresent(
                  instance -> instance.addTransientModifier(
                        new AttributeModifier(fixedUuid, (double)(finalFixedArmorPenetration * -1.0F), Operation.ADD_VALUE)
                     )
               );
         }

         if (fixedArmorToughnessPenetration > 0.0F) {
            float finalFixedArmorToughnessPenetration = fixedArmorToughnessPenetration;
            Optional.of(event.getAttacked())
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.ARMOR_TOUGHNESS))
               .map(manager -> manager.getInstance(Attributes.ARMOR_TOUGHNESS))
               .filter(instance -> instance.getModifier(fixedUuid) == null)
               .ifPresent(
                  instance -> instance.addTransientModifier(
                        new AttributeModifier(fixedUuid, (double)(finalFixedArmorToughnessPenetration * -1.0F), Operation.ADD_VALUE)
                     )
               );
         }

         if (overHpDown > 0.0F) {
            float finalOverHpDown = overHpDown;
            Optional.of(event.getAttacked())
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.MAX_HEALTH))
               .map(manager -> manager.getInstance(Attributes.MAX_HEALTH))
               .filter(instance -> instance.getModifier(substanceUuid) == null)
               .ifPresent(
                  instance -> instance.addTransientModifier(
                        new AttributeModifier(substanceUuid, (double)(finalOverHpDown * -1.0F), Operation.ADD_MULTIPLIED_TOTAL)
                     )
               );
         }

         float reverse = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.concept_of_reverse_Effect) / 100.0F;
         if (reverse > 0.0F) {
            Optional.of(event.getAttacked())
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.ARMOR))
               .map(manager -> manager.getInstance(Attributes.ARMOR))
               .filter(instance -> instance.getModifier(infiniteUuid) == null)
               .ifPresent(
                  instance -> instance.addTransientModifier(
                        new AttributeModifier(infiniteUuid, (double)(reverse * -1.0F), Operation.ADD_MULTIPLIED_TOTAL)
                     )
               );
            Optional.of(event.getAttacked())
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.ARMOR_TOUGHNESS))
               .map(manager -> manager.getInstance(Attributes.ARMOR_TOUGHNESS))
               .filter(instance -> instance.getModifier(infiniteUuid) == null)
               .ifPresent(
                  instance -> instance.addTransientModifier(
                        new AttributeModifier(infiniteUuid, (double)(reverse * -1.0F), Operation.ADD_MULTIPLIED_TOTAL)
                     )
               );
            Optional.of(event.getAttacked())
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.MOVEMENT_SPEED))
               .map(manager -> manager.getInstance(Attributes.MOVEMENT_SPEED))
               .filter(instance -> instance.getModifier(infiniteUuid) == null)
               .ifPresent(
                  instance -> instance.addTransientModifier(
                        new AttributeModifier(infiniteUuid, (double)(reverse * -1.0F), Operation.ADD_MULTIPLIED_TOTAL)
                     )
               );
            Optional.of(event.getAttacked())
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.ATTACK_SPEED))
               .map(manager -> manager.getInstance(Attributes.ATTACK_SPEED))
               .filter(instance -> instance.getModifier(infiniteUuid) == null)
               .ifPresent(
                  instance -> instance.addTransientModifier(
                        new AttributeModifier(infiniteUuid, (double)(reverse * -1.0F), Operation.ADD_MULTIPLIED_TOTAL)
                     )
               );
            Optional.of(event.getAttacked())
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.ATTACK_DAMAGE))
               .map(manager -> manager.getInstance(Attributes.ATTACK_DAMAGE))
               .filter(instance -> instance.getModifier(infiniteUuid) == null)
               .ifPresent(
                  instance -> instance.addTransientModifier(
                        new AttributeModifier(infiniteUuid, (double)(reverse * -1.0F), Operation.ADD_MULTIPLIED_TOTAL)
                     )
               );
         }

         if ((float)random.nextInt(100) <= MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.erase_Effect)) {
            Optional.of(event.getAttacked())
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.ARMOR))
               .map(manager -> manager.getInstance(Attributes.ARMOR))
               .filter(instance -> instance.getModifier(eraseUuid) == null)
               .ifPresent(
                  instance -> instance.addTransientModifier(new AttributeModifier(eraseUuid, (double)(reverse * -1.0F), Operation.ADD_MULTIPLIED_TOTAL))
               );
            Optional.of(event.getAttacked())
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.ATTACK_DAMAGE))
               .map(manager -> manager.getInstance(Attributes.ATTACK_DAMAGE))
               .filter(instance -> instance.getModifier(eraseUuid) == null)
               .ifPresent(
                  instance -> instance.addTransientModifier(new AttributeModifier(eraseUuid, (double)(reverse * -1.0F), Operation.ADD_MULTIPLIED_TOTAL))
               );
            attacked.getPersistentData().putInt("more_mod_tetra:erase", 120);
         }
      }
   }

   @SubscribeEvent
   public static void onLivingDamage(LivingDamageEvent.Pre event) {
      Optional.of(event.getEntity())
         .<AttributeMap>map(LivingEntity::getAttributes)
         .filter(manager -> manager.hasAttribute(Attributes.ARMOR))
         .map(manager -> manager.getInstance(Attributes.ARMOR))
         .ifPresent(instance -> instance.removeModifier(fixedUuid));
      Optional.of(event.getEntity())
         .<AttributeMap>map(LivingEntity::getAttributes)
         .filter(manager -> manager.hasAttribute(Attributes.ARMOR_TOUGHNESS))
         .map(manager -> manager.getInstance(Attributes.ARMOR_TOUGHNESS))
         .ifPresent(instance -> instance.removeModifier(fixedUuid));
   }
}
