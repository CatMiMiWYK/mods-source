package com.gametechbc.traveloptics.item.bossweapon.thornsofoblivion;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.data_manager.WeaponFormManager;
import com.gametechbc.traveloptics.entity.item.thorns_of_oblivion.evo_three.ThornsOfOblivionLevelThreeRenderer;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ThornsOfOblivionLevelThreeItem extends ThornsOfOblivionLevelTwoItem {
   private static final int FORM_BASE = 0;
   private static final int FORM_TARGETED = 1;

   public ThornsOfOblivionLevelThreeItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected int getCircularProjectileCount() {
      return 18;
   }

   @Override
   protected int getConicalProjectileCount() {
      return 12;
   }

   @Override
   protected void applyCrossLevelCooldown(Player player, ItemStack stack) {
      List<Item> itemsToCooldown = List.of((Item)TravelopticsItems.THORNS_OF_OBLIVION_LEVEL_TWO.get());

      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         ItemStack invStack = player.getInventory().getItem(i);
         if (!invStack.isEmpty() && itemsToCooldown.contains(invStack.getItem())) {
            player.getCooldowns().addCooldown(invStack.getItem(), 160);
         }
      }
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal("§ePassive Ability: Thorn Cascade"));
      tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_three").withStyle(ChatFormatting.YELLOW));
      int currentForm = WeaponFormManager.getForm(stack);
      if (currentForm == 1) {
         tooltip.add(Component.literal("§dManifestation: Conical [CD: 8s]"));
      } else {
         tooltip.add(Component.literal("§dManifestation: Circular [CD: 8s]"));
      }

      if (Screen.hasShiftDown()) {
         if (currentForm == 1) {
            tooltip.add(
               Component.literal(
                  "§fEvery §b5th §fhit guarantees the launch of §b12 §fAmethyst Cluster Projectiles in a 120-degree arc in front of the player."
               )
            );
         } else {
            tooltip.add(Component.literal("§fEvery §b5th §fhit guarantees §b18 §fAmethyst Cluster Projectiles, launching in all direction."));
         }

         tooltip.add(Component.literal(""));
         tooltip.add(Component.literal("§eEvolution Benefits:"));
         tooltip.add(Component.literal("§e★ §f[Evo 1] Decreases swing counter to activate the ability §b-2."));
         tooltip.add(Component.literal("§e★ §f[Evo 2] Now has §b2 Manifestations, §fCircular & Conical."));
         tooltip.add(Component.literal("§e★ §f[Evo 3] Increases projectile count by §b+50% §fto both Manifestations."));
         tooltip.add(Component.literal("§8[Crouch right-click to change Manifestations]"));
      } else {
         tooltip.add(Component.literal("§e★★★"));
         tooltip.add(Component.literal("§8[Hold Shift for more info]"));
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new ThornsOfOblivionLevelThreeRenderer();
   }
}
