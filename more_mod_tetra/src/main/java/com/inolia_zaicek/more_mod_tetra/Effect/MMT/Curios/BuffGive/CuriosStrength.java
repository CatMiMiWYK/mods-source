package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.BuffGive;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.core.registries.BuiltInRegistries;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCompat;
import com.inolia_zaicek.more_mod_tetra.config.MMTConfig;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class CuriosStrength {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.curiosStrengthEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.curios_strength.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.curios_strength.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void tick(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LivingEntity)) {
         return;
      }
      LivingEntity livingEntity = (LivingEntity)event.getEntity();
      Set<ItemEffect> effects = MMTCuriosHelper.getInstance().getCuriosEffects(livingEntity);
      if ((livingEntity.getMainHandItem().getItem() instanceof IModularItem || livingEntity.getOffhandItem().getItem() instanceof IModularItem)
         && livingEntity.level().getGameTime() % 40L == 0L) {
         if (MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.strength_buff_Effect) > 0) {
            int effectLevel2 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.strength_buff_Effect);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400, effectLevel2 - 1));
         }

         if (ModList.get().isLoaded("ars_nouveau")) {
            if (MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.ars_spell_damage_Effect) > 0) {
               int effectLevel3 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.ars_spell_damage_Effect);
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("ars_nouveau", "spell_damage")).orElseThrow(),
                     400,
                     effectLevel3 - 1
                  )
               );
            }

            if (MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.ars_mana_regen_Effect) > 0) {
               int effectLevel4 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.ars_mana_regen_Effect);
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("ars_nouveau", "mana_regen")).orElseThrow(),
                     400,
                     effectLevel4 - 1
                  )
               );
            }
         }

         if (ModList.get().isLoaded("immortalers_delight")) {
            int effectLevel1 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.immortalers_delight_moon_bright_Effect);
            if (effectLevel1 > 0) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("immortalers_delight", "moon_bright")).orElseThrow(),
                     400,
                     effectLevel1 - 1
                  )
               );
            }

            int effectLevel2 = MMTEffectHelper.getInstance()
               .getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.immortalers_delight_incandescence_Effect);
            if (effectLevel2 > 0) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("immortalers_delight", "incandescence")).orElseThrow(),
                     400,
                     effectLevel2 - 1
                  )
               );
            }
         }

         if (effects.contains(EffectGuiStats.fire_resistance_buff_Effect)
            || MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.fire_resistance_buff_Effect) > 0) {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0));
         }

         int effectLevel3 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.invisibility_buff_Effect);
         if (effectLevel3 > 0) {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 400, effectLevel3 - 1));
         }

         int effectLevel4 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.slow_falling_buff_Effect);
         if (effectLevel4 > 0) {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 400, effectLevel4 - 1));
         }

         int effectLevel5 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.dolphins_grace_buff_Effect);
         if (effectLevel5 > 0) {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 400, effectLevel5 - 1));
         }

         if (ModList.get().isLoaded("irons_spellbooks")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.irons_spellbooks_oakskin_Effect) > 0) {
            int effectLevel51 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.irons_spellbooks_oakskin_Effect);
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "oakskin")).orElseThrow(),
                  400,
                  effectLevel51 - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_climbing_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "climbing")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_climbing_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_explosive_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "explosive")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_explosive_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_swift_swim_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "swift_swim")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_swift_swim_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_flame_hands_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "flame_hands")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_flame_hands_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_venomous_hands_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "venomous_hands")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_venomous_hands_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_repulsive_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "repulsive")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_repulsive_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_fiery_aura_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "fiery_aura")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_fiery_aura_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_frosty_aura_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "frosty_aura")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_frosty_aura_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_photosynthesis_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "photosynthesis")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_photosynthesis_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_insight_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "insight")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_insight_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_fortunate_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "fortunate")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_fortunate_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_bottling_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "bottling")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_bottling_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_radiance_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "radiance")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_radiance_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && !ModList.get().isLoaded("goety_revelation")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_deflective_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "deflective")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_deflective_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_leeching_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "leeching")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_leeching_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_swirling_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "swirling")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_swirling_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_shielding_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "shielding")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_shielding_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_rallying_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "rallying")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_rallying_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("goety")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_gravity_pulse_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "gravity_pulse")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.goety_gravity_pulse_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("quark")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.quark_resilience_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("quark", "resilience")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.quark_resilience_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("cataclysm")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.cataclysm_blessing_of_amethyst_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "blessing_of_amethyst")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.cataclysm_blessing_of_amethyst_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("alexsmobs")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.alexsmobs_bug_pheromones_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexsmobs", "bug_pheromones")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.alexsmobs_bug_pheromones_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("alexsmobs")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.alexsmobs_mosquito_repellent_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexsmobs", "mosquito_repellent")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.alexsmobs_mosquito_repellent_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("alexsmobs")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.alexsmobs_clinging_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexsmobs", "clinging")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.alexsmobs_clinging_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("alexsmobs")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.alexsmobs_knockback_resistance_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexsmobs", "knockback_resistance")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.alexsmobs_knockback_resistance_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("alexsmobs")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.alexsmobs_soulsteal_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexsmobs", "soulsteal")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.alexsmobs_soulsteal_Effect) - 1
               )
            );
         }

         Holder<MobEffect> alexscavesDeepsight = MMTCompat.alexscavesEffect("deepsight");
         if (MMTCompat.isAlexscaves()
            && alexscavesDeepsight != null
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.alexscaves_deepsight_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  alexscavesDeepsight,
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.alexscaves_deepsight_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("youkaishomecoming")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.youkaishomecoming_caffeinated_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("youkaishomecoming", "caffeinated")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.youkaishomecoming_caffeinated_Effect) - 1
               )
            );
         }

         if (ModList.get().isLoaded("youkaishomecoming")
            && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.youkaishomecoming_tea_polyphenols_Effect) > 0) {
            livingEntity.addEffect(
               new MobEffectInstance(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("youkaishomecoming", "tea_polyphenols")).orElseThrow(),
                  400,
                  MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.youkaishomecoming_tea_polyphenols_Effect) - 1
               )
            );
         }

         if (livingEntity.level().getGameTime() % 400L == 0L) {
            if (ModList.get().isLoaded("irons_spellbooks")
               && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.irons_spellbooks_true_invisibility_Effect) > 0) {
               int effectLevel6 = MMTEffectHelper.getInstance()
                  .getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.irons_spellbooks_true_invisibility_Effect);
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "true_invisibility")).orElseThrow(),
                     220,
                     effectLevel6 - 1
                  )
               );
            }

            if (ModList.get().isLoaded("youkaishomecoming")
               && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.youkaishomecoming_unconscious_Effect) > 0) {
               int effectLevel7 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.youkaishomecoming_unconscious_Effect);
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("youkaishomecoming", "unconscious")).orElseThrow(),
                     220,
                     effectLevel7 - 1
                  )
               );
            }

            if (ModList.get().isLoaded("youkaishomecoming")
               && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.youkaishomecoming_youkaified_Effect) > 0) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("youkaishomecoming", "youkaified")).orElseThrow(),
                     220,
                     MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.youkaishomecoming_youkaified_Effect) - 1
                  )
               );
            }

            if (ModList.get().isLoaded("youkaishomecoming")
               && MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.youkaishomecoming_youkaifying_Effect) > 0) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("youkaishomecoming", "youkaifying")).orElseThrow(),
                     220,
                     MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.youkaishomecoming_youkaifying_Effect) - 1
                  )
               );
            }
         }
      }

      if ((Boolean)MMTConfig.buff.get()) {
         if (livingEntity.level().getGameTime() % 40L == 0L) {
            if (effects.contains(EffectGuiStats.curiosStrengthEffect)) {
               livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 0));
            }

            if (MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.strength_buff_Effect) > 0) {
               int effectLevel2 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.strength_buff_Effect);
               livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400, effectLevel2 - 1));
            }

            if (effects.contains(EffectGuiStats.curios_ars_spell_damage_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("ars_nouveau", "spell_damage")).orElseThrow(), 400, 0
                  )
               );
            }

            if (effects.contains(EffectGuiStats.curios_ars_mana_regen_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("ars_nouveau", "mana_regen")).orElseThrow(), 400, 0
                  )
               );
            }

            if (effects.contains(EffectGuiStats.curiosFireResistanceEffect)
               || effects.contains(EffectGuiStats.fieryEffectTraitEffect)
               || effects.contains(EffectGuiStats.fire_resistance_buff_Effect)) {
               livingEntity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0));
            }

            if (effects.contains(EffectGuiStats.invisibility_buff_Effect)) {
               livingEntity.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 400, 0));
            }

            if (ModList.get().isLoaded("irons_spellbooks") && effects.contains(EffectGuiStats.curios_irons_spellbooks_oakskin_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "oakskin")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_climbing_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "climbing")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_explosive_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "explosive")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_swift_swim_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "swift_swim")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_flame_hands_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "flame_hands")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_venomous_hands_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "venomous_hands")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_repulsive_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "repulsive")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_fiery_aura_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "fiery_aura")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_frosty_aura_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "frosty_aura")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_photosynthesis_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "photosynthesis")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_insight_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "insight")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_fortunate_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "fortunate")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_bottling_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "bottling")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && !ModList.get().isLoaded("goety_revelation") && effects.contains(EffectGuiStats.curios_goety_radiance_Effect)
               )
             {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "radiance")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety")
               && !ModList.get().isLoaded("goety_revelation")
               && effects.contains(EffectGuiStats.curios_goety_deflective_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "deflective")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && !ModList.get().isLoaded("goety_revelation") && effects.contains(EffectGuiStats.curios_goety_radiance_Effect)
               )
             {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "swirling")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_shielding_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "shielding")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_rallying_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "rallying")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("goety") && effects.contains(EffectGuiStats.curios_goety_gravity_pulse_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "gravity_pulse")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("cataclysm") && effects.contains(EffectGuiStats.curios_cataclysm_blessing_of_amethyst_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "blessing_of_amethyst")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("quark") && effects.contains(EffectGuiStats.curios_quark_resilience_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("quark", "resilience")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("alexsmobs") && effects.contains(EffectGuiStats.curios_alexsmobs_bug_pheromones_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexsmobs", "bug_pheromones")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("alexsmobs") && effects.contains(EffectGuiStats.curios_alexsmobs_mosquito_repellent_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexsmobs", "mosquito_repellent")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("alexsmobs") && effects.contains(EffectGuiStats.curios_alexsmobs_clinging_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexsmobs", "clinging")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("alexsmobs") && effects.contains(EffectGuiStats.curios_alexsmobs_knockback_resistance_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexsmobs", "knockback_resistance")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("alexsmobs") && effects.contains(EffectGuiStats.curios_alexsmobs_soulsteal_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexsmobs", "soulsteal")).orElseThrow(), 400, 0
                  )
               );
            }

            Holder<MobEffect> alexscavesDeepsightCurio = MMTCompat.alexscavesEffect("deepsight");
            if (MMTCompat.isAlexscaves() && alexscavesDeepsightCurio != null && effects.contains(EffectGuiStats.curios_alexscaves_deepsight_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     alexscavesDeepsightCurio, 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("youkaishomecoming") && effects.contains(EffectGuiStats.curios_youkaishomecoming_caffeinated_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("youkaishomecoming", "caffeinated")).orElseThrow(), 400, 0
                  )
               );
            }

            if (ModList.get().isLoaded("youkaishomecoming") && effects.contains(EffectGuiStats.curios_youkaishomecoming_tea_polyphenols_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("youkaishomecoming", "tea_polyphenols")).orElseThrow(),
                     400,
                     0
                  )
               );
            }
         }

         if (livingEntity.level().getGameTime() % 400L == 0L) {
            if (ModList.get().isLoaded("irons_spellbooks") && effects.contains(EffectGuiStats.curios_irons_spellbooks_true_invisibility_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "true_invisibility")).orElseThrow(),
                     220,
                     0
                  )
               );
            }

            if (ModList.get().isLoaded("youkaishomecoming") && effects.contains(EffectGuiStats.curios_youkaishomecoming_unconscious_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("youkaishomecoming", "unconscious")).orElseThrow(), 220, 0
                  )
               );
            }

            if (ModList.get().isLoaded("youkaishomecoming") && effects.contains(EffectGuiStats.curios_youkaishomecoming_youkaified_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("youkaishomecoming", "youkaified")).orElseThrow(), 220, 0
                  )
               );
            }

            if (ModList.get().isLoaded("youkaishomecoming") && effects.contains(EffectGuiStats.curios_youkaishomecoming_youkaifying_Effect)) {
               livingEntity.addEffect(
                  new MobEffectInstance(
                     BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("youkaishomecoming", "youkaifying")).orElseThrow(), 220, 0
                  )
               );
            }
         }
      }
   }
}
