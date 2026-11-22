package com.inolia_zaicek.more_mod_tetra.ArmorEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTDamageSourceHelper;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;

public class WhiteAttack {
   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.getAttacker() != null && event.getAttacked() != null) {
         LivingEntity mob = event.getAttacked();
         Map<Holder<MobEffect>, MobEffectInstance> map = mob.getActiveEffectsMap();
         LivingEntity attacker = event.getAttacker();
         int chance = 0;
         float time = 20.0F;
         if (MMTDamageSourceHelper.isMeleeAttack(event.hurtEvent.getSource())) {
            chance += MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(attacker, EffectGuiStats.white_scabbard_Effect);
            time += MMTCuriosHelper.getInstance().getCuriosEffectMaxEfficiency(attacker, EffectGuiStats.white_scabbard_Effect) * 20.0F;
         } else if (!event.hurtEvent.getSource().is(DamageTypes.ARROW) && !event.hurtEvent.getSource().is(DamageTypeTags.IS_PROJECTILE)) {
            chance += MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(attacker, EffectGuiStats.white_bag_Effect);
            time += MMTCuriosHelper.getInstance().getCuriosEffectMaxEfficiency(attacker, EffectGuiStats.white_bag_Effect) * 20.0F;
         } else {
            chance += MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(attacker, EffectGuiStats.white_quiver_Effect);
            time += MMTCuriosHelper.getInstance().getCuriosEffectMaxEfficiency(attacker, EffectGuiStats.white_quiver_Effect) * 20.0F;
         }

         Random random = new Random();
         if (chance > 0 && (float)random.nextInt(101) <= (float)chance * 1.1F) {
            if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_minecraft_weakness_attack_Effect)) {
               mob.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "weakness")).orElseThrow(), (int)time, 0
                  )
               );
               if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "weakness")).orElseThrow())) {
                  map.put(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "weakness")).orElseThrow(),
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "weakness")).orElseThrow(), (int)time, 0
                     )
                  );
               }
            }

            if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_minecraft_poison_attack_Effect)) {
               mob.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "poison")).orElseThrow(), (int)time, 0
                  )
               );
               if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "poison")).orElseThrow())) {
                  map.put(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "poison")).orElseThrow(),
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "poison")).orElseThrow(), (int)time, 0
                     )
                  );
               }
            }

            if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_minecraft_levitation_attack_Effect)) {
               mob.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "levitation")).orElseThrow(), (int)time, 0
                  )
               );
               if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "levitation")).orElseThrow())) {
                  map.put(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "levitation")).orElseThrow(),
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "levitation")).orElseThrow(), (int)time, 0
                     )
                  );
               }
            }

            if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_minecraft_slowness_attack_Effect)) {
               mob.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "slowness")).orElseThrow(), (int)time, 0
                  )
               );
               if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "slowness")).orElseThrow())) {
                  map.put(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "slowness")).orElseThrow(),
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "slowness")).orElseThrow(), (int)time, 0
                     )
                  );
               }
            }

            if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_minecraft_wither_attack_Effect)) {
               mob.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "wither")).orElseThrow(), (int)time, 0
                  )
               );
               if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "wither")).orElseThrow())) {
                  map.put(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "wither")).orElseThrow(),
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "wither")).orElseThrow(), (int)time, 0
                     )
                  );
               }
            }

            if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_minecraft_glowing_attack_Effect)) {
               mob.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "glowing")).orElseThrow(), (int)time, 0
                  )
               );
               if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "glowing")).orElseThrow())) {
                  map.put(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "glowing")).orElseThrow(),
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "glowing")).orElseThrow(), (int)time, 0
                     )
                  );
               }
            }

            if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_minecraft_blindness_attack_Effect)) {
               mob.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "blindness")).orElseThrow(), (int)time, 0
                  )
               );
               if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "blindness")).orElseThrow())) {
                  map.put(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "blindness")).orElseThrow(),
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("minecraft", "blindness")).orElseThrow(), (int)time, 0
                     )
                  );
               }
            }

            if (ModList.get().isLoaded("goety")) {
               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_goety_cursed_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "cursed")).orElseThrow(), (int)time, 0
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "cursed")).orElseThrow())) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "cursed")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "cursed")).orElseThrow(), (int)time, 0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_goety_freezing_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "freezing")).orElseThrow(), (int)time, 0
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "freezing")).orElseThrow())) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "freezing")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "freezing")).orElseThrow(), (int)time, 0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_goety_sapped_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "sapped")).orElseThrow(), (int)time, 0
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "sapped")).orElseThrow())) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "sapped")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "sapped")).orElseThrow(), (int)time, 0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_goety_wane_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "wane")).orElseThrow(), (int)time, 0
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "wane")).orElseThrow())) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "wane")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "wane")).orElseThrow(), (int)time, 0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_goety_busted_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "busted")).orElseThrow(), (int)time, 0
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "busted")).orElseThrow())) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "busted")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "busted")).orElseThrow(), (int)time, 0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_goety_ender_ground_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "ender_ground")).orElseThrow(), (int)time, 0
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "ender_ground")).orElseThrow())) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "ender_ground")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "ender_ground")).orElseThrow(), (int)time, 0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_goety_plunge_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "plunge")).orElseThrow(), (int)time, 0
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "plunge")).orElseThrow())) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "plunge")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "plunge")).orElseThrow(), (int)time, 0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_goety_flammable_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "flammable")).orElseThrow(), (int)time, 0
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "flammable")).orElseThrow())) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "flammable")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "flammable")).orElseThrow(), (int)time, 0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_goety_wild_rage_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "wild_rage")).orElseThrow(), (int)time, 0
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "wild_rage")).orElseThrow())) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "wild_rage")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "wild_rage")).orElseThrow(), (int)time, 0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_goety_acid_venom_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "acid_venom")).orElseThrow(), (int)time, 0
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "acid_venom")).orElseThrow())) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "acid_venom")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "acid_venom")).orElseThrow(), (int)time, 0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_goety_tangled_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "tangled")).orElseThrow(), (int)time, 0
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "tangled")).orElseThrow())) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "tangled")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "tangled")).orElseThrow(), (int)time, 0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_goety_void_touched_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "void_touched")).orElseThrow(), (int)time, 0
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "void_touched")).orElseThrow())) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "void_touched")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "void_touched")).orElseThrow(), (int)time, 0
                        )
                     );
                  }
               }
            }

            if (ModList.get().isLoaded("irons_spellbooks")) {
               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_rend_3_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(), (int)time, 2
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow())
                     )
                   {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                           (int)time,
                           2
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_rend_4_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(), (int)time, 3
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow())
                     )
                   {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                           (int)time,
                           3
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_rend_5_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(), (int)time, 4
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow())
                     )
                   {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                           (int)time,
                           4
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_rend_6_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(), (int)time, 5
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow())
                     )
                   {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                           (int)time,
                           5
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_rend_7_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(), (int)time, 6
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow())
                     )
                   {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                           (int)time,
                           6
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_rend_8_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(), (int)time, 7
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow())
                     )
                   {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                           (int)time,
                           7
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_rend_9_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(), (int)time, 8
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow())
                     )
                   {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                           (int)time,
                           8
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_rend_10_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(), (int)time, 9
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow())
                     )
                   {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                           (int)time,
                           9
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_rend_11_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                        (int)time,
                        10
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow())
                     )
                   {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                           (int)time,
                           10
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_rend_12_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                        (int)time,
                        11
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow())
                     )
                   {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                           (int)time,
                           11
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_rend_13_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                        (int)time,
                        12
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow())
                     )
                   {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "rend")).orElseThrow(),
                           (int)time,
                           12
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_blight_1_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        (int)time,
                        0
                     )
                  );
                  if (!mob.hasEffect(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow()
                  )) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                           (int)time,
                           0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_blight_2_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        (int)time,
                        1
                     )
                  );
                  if (!mob.hasEffect(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow()
                  )) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                           (int)time,
                           1
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_blight_3_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        (int)time,
                        2
                     )
                  );
                  if (!mob.hasEffect(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow()
                  )) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                           (int)time,
                           2
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_blight_4_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        (int)time,
                        3
                     )
                  );
                  if (!mob.hasEffect(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow()
                  )) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                           (int)time,
                           3
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_blight_5_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        (int)time,
                        4
                     )
                  );
                  if (!mob.hasEffect(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow()
                  )) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                           (int)time,
                           4
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_blight_6_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        (int)time,
                        5
                     )
                  );
                  if (!mob.hasEffect(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow()
                  )) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                           (int)time,
                           5
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_blight_7_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        (int)time,
                        6
                     )
                  );
                  if (!mob.hasEffect(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow()
                  )) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                           (int)time,
                           6
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_irons_spellbooks_blight_8_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        (int)time,
                        7
                     )
                  );
                  if (!mob.hasEffect(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow()
                  )) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blight")).orElseThrow(),
                           (int)time,
                           7
                        )
                     );
                  }
               }
            }

            if (ModList.get().isLoaded("apothic_attributes")) {
               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_attributeslib_bleeding_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "bleeding")).orElseThrow(),
                        (int)time,
                        0
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "bleeding")).orElseThrow())
                     )
                   {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "bleeding")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "bleeding")).orElseThrow(),
                           (int)time,
                           0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_attributeslib_sundering_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "sundering")).orElseThrow(),
                        (int)time,
                        0
                     )
                  );
                  if (!mob.hasEffect(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "sundering")).orElseThrow()
                  )) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "sundering")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "sundering")).orElseThrow(),
                           (int)time,
                           0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_attributeslib_grievous_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "grievous")).orElseThrow(),
                        (int)time,
                        0
                     )
                  );
                  if (!mob.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "grievous")).orElseThrow())
                     )
                   {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "grievous")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "grievous")).orElseThrow(),
                           (int)time,
                           0
                        )
                     );
                  }
               }
            }

            if (ModList.get().isLoaded("cataclysm")) {
               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_cataclysm_blazing_brand_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "blazing_brand")).orElseThrow(),
                        (int)time,
                        0
                     )
                  );
                  if (!mob.hasEffect(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "blazing_brand")).orElseThrow()
                  )) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "blazing_brand")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "blazing_brand")).orElseThrow(),
                           (int)time,
                           0
                        )
                     );
                  }
               }

               if (MMTCuriosHelper.getInstance().hasCuriosEffectLevel(attacker, EffectGuiStats.white_cataclysm_abyssal_curse_attack_Effect)) {
                  mob.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "abyssal_curse")).orElseThrow(),
                        (int)time,
                        0
                     )
                  );
                  if (!mob.hasEffect(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "abyssal_curse")).orElseThrow()
                  )) {
                     map.put(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "abyssal_curse")).orElseThrow(),
                        new MobEffectInstance(
                           BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "abyssal_curse")).orElseThrow(),
                           (int)time,
                           0
                        )
                     );
                  }
               }
            }
         }
      }
   }
}
