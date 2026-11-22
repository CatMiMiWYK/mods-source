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

public class ModularAmulet extends ModularItem implements ICurioItem {
   public static final String mmt_amuletChain = "mmt_amulet/envelope";
   public static final String mmt_amuletPendant = "mmt_amulet/fill";
   public static final String mmt_amuletDye = "mmt_amulet/dye";
   public static final String identifier = "modular_mmt_amulet";
   private static final GuiModuleOffsets majorOffsets = new GuiModuleOffsets(new int[]{-13, -1, 3, 19});
   private static final GuiModuleOffsets minorOffsets = new GuiModuleOffsets(new int[]{6, 1});
   public static ModularAmulet instance;

   public ModularAmulet() {
      super(new Properties().stacksTo(1).fireResistant());
      this.canHone = false;
      this.majorModuleKeys = new String[]{"mmt_amulet/envelope", "mmt_amulet/fill"};
      this.minorModuleKeys = new String[]{"mmt_amulet/dye"};
      this.requiredModules = new String[]{"mmt_amulet/envelope", "mmt_amulet/fill"};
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

   public boolean canEquip(SlotContext slotContext, ItemStack stack) {
      return MMTUtil.noSameCurio(slotContext.entity(), (Item)MoreModTetraItemRegister.MODULAR_Amulet.get());
   }

   public void curioTick(SlotContext slotContext, ItemStack stack) {
      if (!slotContext.entity().level().isClientSide()) {
         LivingEntity livingEntity = slotContext.entity();
         Set<ItemEffect> effects = MMTCuriosHelper.getEffectsFromStack(stack);
         if (!(Boolean)MMTConfig.buff.get()) {
            if (livingEntity.hasEffect(MobEffects.BLINDNESS) && effects.contains(EffectGuiStats.curiosBlindnessClearEffect)) {
               livingEntity.removeEffect(MobEffects.BLINDNESS);
            }

            if (livingEntity.hasEffect(MobEffects.WITHER) && effects.contains(EffectGuiStats.curiosWitherClearEffect)) {
               livingEntity.removeEffect(MobEffects.WITHER);
            }

            if (livingEntity.hasEffect(MobEffects.DARKNESS) && effects.contains(EffectGuiStats.curiosDarknessClearEffect)) {
               livingEntity.removeEffect(MobEffects.DARKNESS);
            }

            if (livingEntity.getRemainingFireTicks() > 0 && effects.contains(EffectGuiStats.curiosFireClearEffect)) {
               livingEntity.setRemainingFireTicks(0);
            }

            if (livingEntity.hasEffect(MobEffects.HUNGER) && effects.contains(EffectGuiStats.curiosHungerClearEffect)) {
               livingEntity.removeEffect(MobEffects.HUNGER);
            }

            if (livingEntity.hasEffect(MobEffects.LEVITATION) && effects.contains(EffectGuiStats.curiosLevitationClearEffect)) {
               livingEntity.removeEffect(MobEffects.LEVITATION);
            }

            if (livingEntity.hasEffect(MobEffects.DIG_SLOWDOWN) && effects.contains(EffectGuiStats.curiosMiningFatigueClearEffect)) {
               livingEntity.removeEffect(MobEffects.DIG_SLOWDOWN);
            }

            if (livingEntity.hasEffect(MobEffects.POISON) && effects.contains(EffectGuiStats.curiosPoisonClearEffect)) {
               livingEntity.removeEffect(MobEffects.POISON);
            }

            if (livingEntity.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && effects.contains(EffectGuiStats.curiosSlownessClearEffect)) {
               livingEntity.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            }

            if (livingEntity.hasEffect(MobEffects.WEAKNESS) && effects.contains(EffectGuiStats.curiosWeaknessClearEffect)) {
               livingEntity.removeEffect(MobEffects.WEAKNESS);
            }

            if (ModList.get().isLoaded("chapter_of_yuusha_3_core")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("chapter_of_yuusha_3_core", "voidification")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.chapter_of_yuusha_3_core_voidification_clear_Effect)
                     || effects.contains(EffectGuiStats.curios_chapter_of_yuusha_3_core_voidification_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("chapter_of_yuusha_3_core", "voidification")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("l2complements")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("l2complements", "curse")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.l2complements_curse_clear_Effect) || effects.contains(EffectGuiStats.curios_l2complements_curse_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("l2complements", "curse")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("l2complements")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("l2complements", "flame")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.l2complements_flame_clear_Effect) || effects.contains(EffectGuiStats.curios_l2complements_flame_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("l2complements", "flame")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("l2complements")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("l2complements", "frozen")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.l2complements_frozen_clear_Effect)
                     || effects.contains(EffectGuiStats.curios_l2complements_frozen_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("l2complements", "frozen")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("goety")
               && livingEntity.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "cursed")).orElseThrow())
               && (effects.contains(EffectGuiStats.goety_cursed_clear_Effect) || effects.contains(EffectGuiStats.curios_goety_cursed_clear_Effect))) {
               livingEntity.removeEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "cursed")).orElseThrow());
            }

            if (ModList.get().isLoaded("goety")
               && livingEntity.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "plunge")).orElseThrow())
               && (effects.contains(EffectGuiStats.goety_plunge_clear_Effect) || effects.contains(EffectGuiStats.curios_goety_plunge_clear_Effect))) {
               livingEntity.removeEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "plunge")).orElseThrow());
            }

            if (!ModList.get().isLoaded("goety_revelation")
               && ModList.get().isLoaded("goety")
               && livingEntity.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "crippled")).orElseThrow())
               && (effects.contains(EffectGuiStats.goety_crippled_clear_Effect) || effects.contains(EffectGuiStats.curios_goety_crippled_clear_Effect))) {
               livingEntity.removeEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "crippled")).orElseThrow());
            }

            if (ModList.get().isLoaded("goety")
               && livingEntity.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "burn_hex")).orElseThrow())
               && (effects.contains(EffectGuiStats.goety_burn_hex_clear_Effect) || effects.contains(EffectGuiStats.curios_goety_burn_hex_clear_Effect))) {
               livingEntity.removeEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "burn_hex")).orElseThrow());
            }

            if (ModList.get().isLoaded("goety")
               && livingEntity.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "sapped")).orElseThrow())
               && (effects.contains(EffectGuiStats.goety_sapped_clear_Effect) || effects.contains(EffectGuiStats.curios_goety_sapped_clear_Effect))) {
               livingEntity.removeEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "sapped")).orElseThrow());
            }

            if (ModList.get().isLoaded("goety")
               && livingEntity.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "freezing")).orElseThrow())
               && (effects.contains(EffectGuiStats.goety_freezing_clear_Effect) || effects.contains(EffectGuiStats.curios_goety_freezing_clear_Effect))) {
               livingEntity.removeEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "freezing")).orElseThrow());
            }

            if (ModList.get().isLoaded("goety")
               && livingEntity.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "doom")).orElseThrow())
               && (effects.contains(EffectGuiStats.goety_doom_clear_Effect) || effects.contains(EffectGuiStats.curios_goety_doom_clear_Effect))) {
               livingEntity.removeEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("goety", "doom")).orElseThrow());
            }

            if (ModList.get().isLoaded("alexscaves")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexscaves", "magnetizing")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.alexscaves_magnetizing_clear_Effect)
                     || effects.contains(EffectGuiStats.curios_alexscaves_magnetizing_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexscaves", "magnetizing")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("alexscaves")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexscaves", "irradiated")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.alexscaves_irradiated_clear_Effect)
                     || effects.contains(EffectGuiStats.curios_alexscaves_irradiated_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexscaves", "irradiated")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("aether")
               && livingEntity.hasEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("aether", "inebriation")).orElseThrow())
               && (effects.contains(EffectGuiStats.aether_inebriation_clear_Effect) || effects.contains(EffectGuiStats.curios_aether_inebriation_clear_Effect))
               )
             {
               livingEntity.removeEffect(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("aether", "inebriation")).orElseThrow());
            }

            if (ModList.get().isLoaded("cataclysm")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "blazing_brand")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.cataclysm_blazing_brand_clear_Effect)
                     || effects.contains(EffectGuiStats.curios_cataclysm_blazing_brand_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "blazing_brand")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("cataclysm")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "curse_of_desert")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.cataclysm_curse_of_desert_clear_Effect)
                     || effects.contains(EffectGuiStats.curios_cataclysm_curse_of_desert_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("cataclysm", "curse_of_desert")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("born_in_chaos_v1")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("born_in_chaos_v1", "bone_fracture")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.born_in_chaos_v1_bone_fracture_clear_Effect)
                     || effects.contains(EffectGuiStats.curios_born_in_chaos_v1_bone_fracture_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("born_in_chaos_v1", "bone_fracture")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("born_in_chaos_v1")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("born_in_chaos_v1", "intoxication")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.born_in_chaos_v1_intoxicating_decoction_clear_Effect)
                     || effects.contains(EffectGuiStats.curios_born_in_chaos_v1_intoxicating_decoction_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("born_in_chaos_v1", "intoxication")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("born_in_chaos_v1")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("born_in_chaos_v1", "magic_depletion")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.born_in_chaos_v1_magic_depletion_clear_Effect)
                     || effects.contains(EffectGuiStats.curios_born_in_chaos_v1_magic_depletion_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("born_in_chaos_v1", "magic_depletion")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("born_in_chaos_v1")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("born_in_chaos_v1", "myiasis")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.born_in_chaos_v1_myiasis_clear_Effect)
                     || effects.contains(EffectGuiStats.curios_born_in_chaos_v1_myiasis_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("born_in_chaos_v1", "myiasis")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("born_in_chaos_v1")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("born_in_chaos_v1", "rotten_smell")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.born_in_chaos_v1_rotten_smell_clear_Effect)
                     || effects.contains(EffectGuiStats.curios_born_in_chaos_v1_rotten_smell_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("born_in_chaos_v1", "rotten_smell")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("apothic_attributes")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "grievous")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.apotheosis_grievous_clear_Effect) || effects.contains(EffectGuiStats.curios_apotheosis_grievous_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "grievous")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("apothic_attributes")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "bleeding")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.apotheosis_bleeding_clear_Effect) || effects.contains(EffectGuiStats.curios_apotheosis_bleeding_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "bleeding")).orElseThrow()
               );
            }

            if (ModList.get().isLoaded("apothic_attributes")
               && livingEntity.hasEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "sundering")).orElseThrow()
               )
               && (
                  effects.contains(EffectGuiStats.apotheosis_sundering_clear_Effect)
                     || effects.contains(EffectGuiStats.curios_apotheosis_sundering_clear_Effect)
               )) {
               livingEntity.removeEffect(
                  BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("apothic_attributes", "sundering")).orElseThrow()
               );
            }
         }
      }
   }
}
