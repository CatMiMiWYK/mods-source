package com.gametechbc.traveloptics.item.bossweapon.thornsofoblivion;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.entity.item.thorns_of_oblivion.evo_one.ThornsOfOblivionLevelOneRenderer;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ThornsOfOblivionLevelOneItem extends ThornsOfOblivionItem {
   public ThornsOfOblivionLevelOneItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected int getSwingThreshold() {
      return 5;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal("§ePassive Ability: Thorn Cascade"));
      tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_one").withStyle(ChatFormatting.YELLOW));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal("§fEvery §b5th §fhit guarantees §b12 §fAmethyst Cluster Projectiles, launching in every direction."));
         tooltip.add(Component.literal(""));
         tooltip.add(Component.literal("§eEvolution Benefits:"));
         tooltip.add(Component.literal("§e★ §f[Evo 1] Decreases swing counter to activate the ability §b-2."));
         tooltip.add(Component.literal("§7☆ [Evo 2] Now has §32 Manifestations, §7Circular & Conical."));
         tooltip.add(Component.literal("§7☆ [Evo 3] Increases projectile count by §3+50% §7to both Manifestations."));
      } else {
         tooltip.add(Component.literal("§e★§7☆☆"));
         tooltip.add(Component.literal("§8[Hold Shift for more info]"));
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new ThornsOfOblivionLevelOneRenderer();
   }
}
