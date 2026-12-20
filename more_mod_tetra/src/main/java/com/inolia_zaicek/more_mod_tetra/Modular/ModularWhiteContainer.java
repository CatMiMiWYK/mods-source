package com.inolia_zaicek.more_mod_tetra.Modular;
import net.minecraft.core.Holder;
import com.inolia_zaicek.more_mod_tetra.Util.MMTItemTagHelper;
import net.minecraft.core.registries.BuiltInRegistries;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Register.MoreModTetraItemRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriousHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCompat;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import com.inolia_zaicek.more_mod_tetra.config.MMTConfig;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.ModList;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.GuiModuleOffsets;
import se.mickelus.tetra.items.modular.ModularItem;
import se.mickelus.tetra.module.ItemModule;
import se.mickelus.tetra.module.ItemUpgradeRegistry;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public class ModularWhiteContainer extends ModularItem implements ICurioItem {
   public static final String mmt_white_container_white = "mmt_white_container/white";
   public static final String mmt_white_container_red = "mmt_white_container/red";
   public static final String mmt_white_container_orange = "mmt_white_container/orange";
   public static final String mmt_white_container_yellow = "mmt_white_container/yellow";
   public static final String mmt_white_container_green = "mmt_white_container/green";
   public static final String mmt_white_container_cyan = "mmt_white_container/cyan";
   public static final String mmt_white_container_blue = "mmt_white_container/blue";
   public static final String mmt_white_container_purple = "mmt_white_container/purple";
   public static final String identifier = "modular_mmt_white_container";
   private static final GuiModuleOffsets majorOffsets = new GuiModuleOffsets(new int[]{90, 18, -100, 0, -14, 0, -100, 18, -14, 18, 4, 0, 90, 0, 4, 18, -32, 27});
   private static final GuiModuleOffsets minorOffsets = new GuiModuleOffsets(new int[]{-12, -3, -12, 27});
   public static ModularWhiteContainer instance;

   public boolean canEquip(SlotContext slotContext, ItemStack stack) {
      return MMTUtil.noSameCurio(slotContext.entity(), (Item)MoreModTetraItemRegister.MODULAR_WhiteContainer.get());
   }

   public ModularWhiteContainer() {
      super(new Properties().stacksTo(1).fireResistant());
      this.canHone = false;
      this.majorModuleKeys = new String[]{
         "mmt_white_container/white",
         "mmt_white_container/red",
         "mmt_white_container/orange",
         "mmt_white_container/yellow",
         "mmt_white_container/green",
         "mmt_white_container/cyan",
         "mmt_white_container/blue",
         "mmt_white_container/purple"
      };
      this.minorModuleKeys = new String[0];
      this.requiredModules = new String[]{"mmt_white_container/white"};
   }

   public Collection<ItemModule> getAllModules(ItemStack stack) {
      CompoundTag stackTag = MMTItemTagHelper.getTag(stack);
      return stackTag != null
         ? Stream.concat(Arrays.stream(this.getMajorModuleKeys(stack)), Arrays.stream(this.getMinorModuleKeys(stack)))
            .map(stackTag::getString)
            .<ItemModule>map(ItemUpgradeRegistry.instance::getModule)
            .filter(Objects::nonNull)
            .collect(Collectors.toList())
         : Collections.emptyList();
   }

   @OnlyIn(Dist.CLIENT)
   public GuiModuleOffsets getMajorGuiOffsets(ItemStack itemStack) {
      return majorOffsets;
   }

   @OnlyIn(Dist.CLIENT)
   public GuiModuleOffsets getMinorGuiOffsets(ItemStack itemStack) {
      return minorOffsets;
   }

   public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
      Multimap<Attribute, AttributeModifier> result = ArrayListMultimap.create();
      if (!this.isBroken(stack)) {
         result.putAll(this.getAttributeModifiersCached(stack));
      }

      return MMTCuriousHelper.Curios$toHolders(MMTCuriousHelper.Curios$fixIdentifiers(slotContext, result));
   }

   public void curioTick(SlotContext slotContext, ItemStack stack) {
      if (!slotContext.entity().level().isClientSide()) {
         LivingEntity livingEntity = slotContext.entity();
         Set<ItemEffect> effects = MMTCuriosHelper.getEffectsFromStack(stack);
         if (!(Boolean)MMTConfig.buff.get()) {
            if (livingEntity.level().getGameTime() % 40L == 0L) {
               if (effects.contains(EffectGuiStats.curiosStrengthEffect)) {
                  livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 0));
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

               if (ModList.get().isLoaded("goety")
                  && !ModList.get().isLoaded("goety_revelation")
                  && effects.contains(EffectGuiStats.curios_goety_radiance_Effect)) {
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

               if (ModList.get().isLoaded("goety")
                  && !ModList.get().isLoaded("goety_revelation")
                  && effects.contains(EffectGuiStats.curios_goety_radiance_Effect)) {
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
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "blessing_of_amethyst")).orElseThrow(),
                        400,
                        0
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
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexsmobs", "mosquito_repellent")).orElseThrow(),
                        400,
                        0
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
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexsmobs", "knockback_resistance")).orElseThrow(),
                        400,
                        0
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

               Holder<MobEffect> alexscavesDeepsight = MMTCompat.alexscavesEffect("deepsight");
               if (MMTCompat.isAlexscaves() && alexscavesDeepsight != null && effects.contains(EffectGuiStats.curios_alexscaves_deepsight_Effect)) {
                  livingEntity.addEffect(
                     new MobEffectInstance(
                        alexscavesDeepsight, 400, 0
                     )
                  );
               }

               if (ModList.get().isLoaded("youkaishomecoming") && effects.contains(EffectGuiStats.curios_youkaishomecoming_caffeinated_Effect)) {
                  livingEntity.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("youkaishomecoming", "caffeinated")).orElseThrow(),
                        400,
                        0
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
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("youkaishomecoming", "unconscious")).orElseThrow(),
                        220,
                        0
                     )
                  );
               }

               if (ModList.get().isLoaded("youkaishomecoming") && effects.contains(EffectGuiStats.curios_youkaishomecoming_youkaified_Effect)) {
                  livingEntity.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("youkaishomecoming", "youkaified")).orElseThrow(),
                        220,
                        0
                     )
                  );
               }

               if (ModList.get().isLoaded("youkaishomecoming") && effects.contains(EffectGuiStats.curios_youkaishomecoming_youkaifying_Effect)) {
                  livingEntity.addEffect(
                     new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("youkaishomecoming", "youkaifying")).orElseThrow(),
                        220,
                        0
                     )
                  );
               }
            }
         }
      }
   }
}
