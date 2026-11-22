package com.gametechbc.traveloptics.item.bossweapon.trident_of_the_eternal_maelstrom;

import net.minecraft.world.item.Item.TooltipContext;

import net.minecraft.resources.ResourceLocation;

import com.gametechbc.traveloptics.api.item.GeoMagicSpearItem;
import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.config.ConfigDefaults;
import com.gametechbc.traveloptics.entity.item.trident_of_the_eternal_maelstrom.EternalMaelstromTridentItemRenderer;
import com.gametechbc.traveloptics.entity.projectiles.aqua_trident.EternalMaelstromTridentEntity;
import com.gametechbc.traveloptics.init.TravelopticsAttributes;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSpear;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.ImmutableMultimap.Builder;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.item.UniqueItem;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class TridentOfTheEternalMaelstromItem extends UnbreakableGeoMagicSpear implements UniqueItem {
   private static ItemDisplayContext transformType;

   public TridentOfTheEternalMaelstromItem(Properties properties) {
      super(properties, 14.0 * ConfigDefaults.get(WeaponConfig.WEAPON, WeaponConfig.eternalMaelstromDamageMultiplier));
   }

   @Override
   public ItemAttributeModifiers getDefaultAttributeModifiers() {
      ItemAttributeModifiers modifiers = super.getDefaultAttributeModifiers();
      modifiers = modifiers.withModifierAdded(
         TravelopticsAttributes.AQUA_SPELL_POWER,
         new AttributeModifier(
            ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_fa2337fdb8884c1c8a4e3b7d4b74b2d9"),
            0.2 * (Double)WeaponConfig.eternalMaelstromAquaSpellPowerMultiplier.get(),
            Operation.ADD_MULTIPLIED_BASE
         ),
         EquipmentSlotGroup.MAINHAND
      );
      modifiers = modifiers.withModifierAdded(
         AttributeRegistry.MANA_REGEN,
         new AttributeModifier(
            ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_maelstrom_mana_regen"),
            0.1 * (Double)WeaponConfig.eternalMaelstromManaRegenMultiplier.get(),
            Operation.ADD_MULTIPLIED_BASE
         ),
         EquipmentSlotGroup.MAINHAND
      );
      return modifiers;
   }

   @Override
   protected int getMaxSpellSlots() {
      return 1;
   }

   @Override
   protected Map<AbstractSpell, GeoMagicSpearItem.SpellData> getSpellsToAdd() {
      return Map.of((AbstractSpell)TravelopticsSpells.SKYPIERCER_SPELL.get(), new GeoMagicSpearItem.SpellData(1, true));
   }

   public void releaseUsing(ItemStack itemStack, Level level, LivingEntity livingEntity, int i1) {
      if (livingEntity instanceof Player player) {
         int i = this.getUseDuration(itemStack) - i1;
         float f = this.getPowerForTime(i);
         if ((double)f > 0.1) {
            itemStack.hurtAndBreak(1, livingEntity, EquipmentSlot.MAINHAND);
            if (!level.isClientSide) {
               EternalMaelstromTridentEntity spearEntity = new EternalMaelstromTridentEntity(level, player, itemStack);
               spearEntity.setOriginalSlot(player.getInventory().selected);
               spearEntity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, f * 3.5F, 1.0F);
               if (player.getAbilities().instabuild) {
                  spearEntity.pickup = Pickup.CREATIVE_ONLY;
               }

               spearEntity.setTridentDamage(14.0F + ((Double)WeaponConfig.eternalMaelstromDamageMultiplier.get()).floatValue() + 4.0F);
               spearEntity.setAoeDamageMultiplier(this.getAoeDamageMultiplier());
               spearEntity.setBoltstrikeDamage(this.calculateBoltstrikeDamage(player));
               level.addFreshEntity(spearEntity);
               if (!player.getAbilities().instabuild) {
                  player.getInventory().removeItem(itemStack);
               }
            }

            level.playSound(null, player, (SoundEvent)TravelopticsSounds.MAELSTROM_TRIDENT_THROW.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            player.awardStat(Stats.ITEM_USED.get(this));
         }
      }
   }

   protected float getAoeDamageMultiplier() {
      return 0.5F;
   }

   protected float calculateBoltstrikeDamage(Player player) {
      return 8.0F * ((Double)WeaponConfig.eternalMaelstromBoltstrikeDamageMultiplier.get()).floatValue();
   }

   public int getEnchantmentValue() {
      return 15;
   }

   public boolean isEnchantable(ItemStack stack) {
      return stack.getCount() == 1;
   }

   public boolean isValidRepairItem(ItemStack item, ItemStack repairItem) {
      return repairItem.is((Item)TravelopticsItems.HULLBREAKER_STEEL.get()) || super.isValidRepairItem(item, repairItem);
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.tooltip1"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.evo_one.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.trident_of_the_eternal_maelstrom.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_zero.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
      super.appendHoverText(stack, world, tooltip, flag);
   }

   public void getTransformType(ItemDisplayContext type) {
      transformType = type;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new EternalMaelstromTridentItemRenderer();
   }
}
