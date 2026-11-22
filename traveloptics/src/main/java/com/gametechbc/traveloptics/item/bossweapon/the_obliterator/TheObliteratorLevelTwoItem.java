package com.gametechbc.traveloptics.item.bossweapon.the_obliterator;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.entity.item.the_obliterator.evo_two.TheObliteratorLevelTwoRenderer;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.Abyss_Blast_Portal_Entity;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class TheObliteratorLevelTwoItem extends TheObliteratorLevelOneItem {
   public TheObliteratorLevelTwoItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected void spawnAbyssBlastPortals(Level level, LivingEntity caster) {
      double radius = 5.0;
      int portalCount = 4;
      double angleStep = 360.0 / (double)portalCount;

      for (int i = 0; i < portalCount; i++) {
         double angle = Math.toRadians((double)i * angleStep);
         double offsetX = radius * Math.cos(angle);
         double offsetZ = radius * Math.sin(angle);
         Vec3 portalPos = caster.position().add(offsetX, 0.0, offsetZ);
         if (!level.isClientSide) {
            Abyss_Blast_Portal_Entity portal = new Abyss_Blast_Portal_Entity(
               level, portalPos.x, caster.getY(), portalPos.z, caster.getYRot(), 0, this.getPortalDamage(caster), 0.0F, caster
            );
            level.addFreshEntity(portal);
         }
      }
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.the_obliterator.tooltip").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.the_obliterator.tooltip0"));
      tooltip.add(Component.translatable("item.traveloptics.the_obliterator.tooltip3"));
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.the_obliterator.evo_one.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.the_obliterator.evo_two.active.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.the_obliterator.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_two.tooltip"));
         tooltip.add(Component.literal("§8[Hold Shift for more info]"));
      }

      tooltip.add(Component.literal(""));
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new TheObliteratorLevelTwoRenderer();
   }
}
