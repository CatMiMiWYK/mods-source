package com.gametechbc.traveloptics.item.bossweapon.voidstrikereaper;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.config.WeaponConfig;
import com.gametechbc.traveloptics.entity.item.voidstrike_reaper.evo_two.VoidstrikeReaperLevelTwoRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class VoidstrikeReaperLevelTwoItem extends VoidstrikeReaperLevelOneItem {
   public VoidstrikeReaperLevelTwoItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   protected double getBonusDamage(LivingEntity entity) {
      return entity.getAttributeValue(AttributeRegistry.ENDER_SPELL_POWER);
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (!attacker.level().isClientSide()) {
         Holder<DamageType> damageTypeHolder = attacker.level()
            .registryAccess()
            .registryOrThrow(Registries.DAMAGE_TYPE)
            .getHolderOrThrow(TravelopticsDamageTypes.VOIDSTRIKE_REAPER_BONUS_DAMAGE);
         DamageSource damageSource = new DamageSource(damageTypeHolder);
         double bonusDamage = this.getBonusDamage(attacker);
         float totalDamage = 19.0F + ((Double)WeaponConfig.voidstrikeReaperDamageMultiplier.get()).floatValue() + (float)bonusDamage;
         target.hurt(damageSource, totalDamage);
      }

      return true;
   }

   @Override
   protected void applyCrossLevelCooldown(Player player, int cooldownTime) {
      List<Item> itemsToCooldown = List.of(
         (Item)TravelopticsItems.VOIDSTRIKE_REAPER_LEVEL_ONE.get(),
         (Item)TravelopticsItems.VOIDSTRIKE_REAPER.get(),
         (Item)TravelopticsItems.VOIDSTRIKE_REAPER_LEVEL_THREE.get()
      );

      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         ItemStack invStack = player.getInventory().getItem(i);
         if (!invStack.isEmpty() && itemsToCooldown.contains(invStack.getItem())) {
            player.getCooldowns().addCooldown(invStack.getItem(), cooldownTime);
         }
      }
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal("§ePassive Ability: Rune Surge"));
      tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_two").withStyle(ChatFormatting.YELLOW));
      if (Screen.hasShiftDown()) {
         tooltip.add(
            Component.literal(
               "§fRight-click to summon Void Runes in a circular pattern around you. The runes spawn in §b8 waves §fin §b5 ticks §fof delay between each wave ring, damaging all entities caught in their path."
            )
         );
         tooltip.add(Component.literal("§fAdditionally, swing damage receives an additive bonus scaled by §bEnder §fspell power."));
         tooltip.add(Component.literal(""));
         tooltip.add(Component.literal("§eEvolution Benefits:"));
         tooltip.add(Component.literal("§e★ §f[Evo 1] Decreases delay between each wave ring by §b-10 ticks."));
         tooltip.add(Component.literal("§e★ §f[Evo 2] Gain additional bonus damage scaled by §bEnder §fspell power."));
         tooltip.add(Component.literal("§7☆ [Evo 3] Increases bonus damage scaling by §3x2.0 §7and adds §32 §7additional base runes to each wave."));
      } else {
         tooltip.add(Component.literal("§e★★§7☆"));
         tooltip.add(Component.literal("§8[Hold Shift for more info]"));
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new VoidstrikeReaperLevelTwoRenderer();
   }
}
