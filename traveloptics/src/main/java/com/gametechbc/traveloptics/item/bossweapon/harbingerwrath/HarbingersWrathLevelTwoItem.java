package com.gametechbc.traveloptics.item.bossweapon.harbingerwrath;

import net.minecraft.world.item.Item.TooltipContext;

import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class HarbingersWrathLevelTwoItem extends HarbingersWrathLevelOneItem {
   public HarbingersWrathLevelTwoItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected float getProcChance() {
      return 0.25F;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal("§ePassive Ability: Mini EM-Pulse"));
      tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_two").withStyle(ChatFormatting.YELLOW));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal("§fSuccessful hits on enemies has §b25% §fchance to stun them with a mini EM-Pulse, for §b3.5 sec."));
         tooltip.add(Component.literal("§fAdditional procs refresh the duration."));
         tooltip.add(Component.literal(""));
         tooltip.add(Component.literal("§eEvolution Benefits:"));
         tooltip.add(Component.literal("§e★ §f[Evo 1] Increases effect duration §b+1.5 sec."));
         tooltip.add(Component.literal("§e★ §f[Evo 2] Increases proc chance §b+10%."));
         tooltip.add(Component.literal("§7☆ [Evo 3] EM-Pulse is now AoE, But its proc chance & duration is reduced §4-5% §7| §4-0.5 sec."));
      } else {
         tooltip.add(Component.literal("§e★★§7☆"));
         tooltip.add(Component.literal("§8[Hold Shift for more info]"));
      }
   }
}
