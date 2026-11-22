package com.gametechbc.traveloptics.item.bossweapon.voidstrikereaper;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.entity.item.voidstrike_reaper.evo_three.VoidstrikeReaperLevelThreeRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class VoidstrikeReaperLevelThreeItem extends VoidstrikeReaperLevelTwoItem {
   public VoidstrikeReaperLevelThreeItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected int getBaseEntitiesPerRing() {
      return 10;
   }

   @Override
   protected double getBonusDamage(LivingEntity entity) {
      return entity.getAttributeValue(AttributeRegistry.ENDER_SPELL_POWER) * 2.0;
   }

   @Override
   protected void applyCrossLevelCooldown(Player player, int cooldownTime) {
      List<Item> itemsToCooldown = List.of(
         (Item)TravelopticsItems.VOIDSTRIKE_REAPER_LEVEL_ONE.get(),
         (Item)TravelopticsItems.VOIDSTRIKE_REAPER_LEVEL_TWO.get(),
         (Item)TravelopticsItems.VOIDSTRIKE_REAPER.get()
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
      tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_three").withStyle(ChatFormatting.YELLOW));
      if (Screen.hasShiftDown()) {
         tooltip.add(
            Component.literal(
               "§fRight-click to summon Void Runes in a circular pattern around you. The runes spawn in §b8 waves §fin §b5 ticks §fof delay between each wave ring, damaging all entities caught in their path."
            )
         );
         tooltip.add(Component.literal("§fAdditionally, swing damage receives an additive bonus scaled by §bx2.0 §fof §bEnder §fspell power."));
         tooltip.add(Component.literal(""));
         tooltip.add(Component.literal("§eEvolution Benefits:"));
         tooltip.add(Component.literal("§e★ §f[Evo 1] Decreases delay between each wave ring by §b-10 ticks."));
         tooltip.add(Component.literal("§e★ §f[Evo 2] Gain additional bonus damage scaled by §bEnder §fspell power."));
         tooltip.add(Component.literal("§e★ §f[Evo 3] Increases bonus damage scaling by §bx2.0 §fand adds §b2 §fadditional base runes to each wave."));
      } else {
         tooltip.add(Component.literal("§e★★★"));
         tooltip.add(Component.literal("§8[Hold Shift for more info]"));
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new VoidstrikeReaperLevelThreeRenderer();
   }
}
