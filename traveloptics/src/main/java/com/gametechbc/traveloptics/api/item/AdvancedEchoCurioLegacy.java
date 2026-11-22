package com.gametechbc.traveloptics.api.item;

import com.gametechbc.traveloptics.util.TOItemData;

import net.minecraft.world.item.Item.TooltipContext;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.api.item.curio.CurioBaseItem;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.ImmutableMultimap.Builder;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.ISpellContainerMutable;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;

public abstract class AdvancedEchoCurioLegacy extends CurioBaseItem {
   private final Multimap<Holder<Attribute>, AttributeModifier> attributeMap = HashMultimap.create();
   private static final int EXPERIENCE_COST = 180;

   public AdvancedEchoCurioLegacy(Properties properties, Map<Holder<Attribute>, AttributeModifier> attributes) {
      super(properties.stacksTo(1).rarity(Rarity.EPIC));

      for (Entry<Holder<Attribute>, AttributeModifier> entry : attributes.entrySet()) {
         this.attributeMap.put(entry.getKey(), entry.getValue());
      }
   }

   protected abstract Map<AbstractSpell, AdvancedEchoCurioLegacy.SpellAttributes> getSpellAttributes();

   protected abstract Component getAssignedHoverText();

   protected abstract Component getUnassignedHoverText();

   protected SoundEvent getAssignSound() {
      return SoundEvents.ENCHANTMENT_TABLE_USE;
   }

   protected int selectLevel(AbstractSpell spell, float quality, boolean prioritizeLowerLevel) {
      int maxLevel = spell.getMaxLevel();
      if (!prioritizeLowerLevel) {
         return 1 + Math.round(quality * (float)(maxLevel - 1));
      } else {
         double adjustedQuality = Math.pow((double)quality, 0.5);
         int calculatedLevel = 1 + Math.round((float)(adjustedQuality * (double)(maxLevel - 1)));
         return Math.min(calculatedLevel, maxLevel + Math.round((quality - 1.0F) * (float)maxLevel));
      }
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      CompoundTag tag = TOItemData.get(stack);
      if (tag.contains("spellAssigned")) {
         player.displayClientMessage(Component.translatable("item.traveloptics.spell_imbuing_curio.already_assigned.message").withStyle(ChatFormatting.RED), true);
         return InteractionResultHolder.pass(stack);
      } else if (player.totalExperience < 180) {
         player.displayClientMessage(Component.translatable("item.traveloptics.spell_imbuing_curio.not_enough_xp.message").withStyle(ChatFormatting.RED), true);
         return InteractionResultHolder.fail(stack);
      } else {
         Map<AbstractSpell, AdvancedEchoCurioLegacy.SpellAttributes> possibleSpells = this.getSpellAttributes();
         if (!possibleSpells.isEmpty()) {
            AbstractSpell selectedSpell = this.selectWeightedRandomSpell(possibleSpells);
            if (selectedSpell != null) {
               AdvancedEchoCurioLegacy.SpellAttributes attributes = possibleSpells.get(selectedSpell);
               float quality = attributes.qualityMin + new Random().nextFloat() * (attributes.qualityMax - attributes.qualityMin);
               int levelOfSpell = this.selectLevel(selectedSpell, quality, attributes.prioritizeLowerLevel);
               ISpellContainerMutable mutableContainer = ISpellContainer.create(1, true, true).mutableCopy();
               mutableContainer.addSpellAtIndex(selectedSpell, levelOfSpell, 0, true);
               ISpellContainer immutableContainer = mutableContainer.toImmutable();
               ISpellContainer.set(stack, immutableContainer);
               tag.putBoolean("spellAssigned", true);
               player.giveExperiencePoints(-180);
               level.playSound(null, player.blockPosition(), this.getAssignSound(), player.getSoundSource(), 1.0F, 1.0F);
               if (!level.isClientSide) {
                  player.displayClientMessage(
                     Component.translatable("item.traveloptics.spell_imbuing_curio.success", new Object[]{selectedSpell.getDisplayName(null)})
                        .withStyle(ChatFormatting.GREEN),
                     true
                  );
               }

               return InteractionResultHolder.success(stack);
            }
         }

         return InteractionResultHolder.fail(stack);
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext level, List<Component> tooltip, TooltipFlag flag) {
      CompoundTag tag = TOItemData.get(stack);
      if (tag.contains("spellAssigned")) {
         tooltip.add(this.getAssignedHoverText());
      } else {
         tooltip.add(this.getUnassignedHoverText());
         tooltip.add(Component.translatable("item.traveloptics.random_imbue_curio.ex_required.tooltip").withStyle(ChatFormatting.AQUA));
      }
   }

   private AbstractSpell selectWeightedRandomSpell(Map<AbstractSpell, AdvancedEchoCurioLegacy.SpellAttributes> possibleSpells) {
      List<Entry<AbstractSpell, AdvancedEchoCurioLegacy.SpellAttributes>> enabledSpells = possibleSpells.entrySet()
         .stream()
         .filter(entryx -> ((AbstractSpell)entryx.getKey()).isEnabled())
         .toList();
      int totalWeight = enabledSpells.stream().mapToInt(entryx -> ((AdvancedEchoCurioLegacy.SpellAttributes)entryx.getValue()).weight).sum();
      if (totalWeight <= 0) {
         return null;
      } else {
         int randomWeight = new Random().nextInt(totalWeight);

         for (Entry<AbstractSpell, AdvancedEchoCurioLegacy.SpellAttributes> entry : enabledSpells) {
            randomWeight -= entry.getValue().weight;
            if (randomWeight < 0) {
               return entry.getKey();
            }
         }

         return null;
      }
   }

   public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
      Builder<Holder<Attribute>, AttributeModifier> attributeBuilder = new Builder();

      for (Holder<Attribute> attribute : this.attributeMap.keySet()) {
         for (AttributeModifier modifier : this.attributeMap.get(attribute)) {
            attributeBuilder.put(attribute, modifier);
         }
      }

      return attributeBuilder.build();
   }

   public static class SpellAttributes {
      public final int weight;
      public final boolean prioritizeLowerLevel;
      public final float qualityMin;
      public final float qualityMax;

      public SpellAttributes(int weight, boolean prioritizeLowerLevel, float qualityMin, float qualityMax) {
         this.weight = weight;
         this.prioritizeLowerLevel = prioritizeLowerLevel;
         this.qualityMin = qualityMin;
         this.qualityMax = qualityMax;
      }
   }
}
