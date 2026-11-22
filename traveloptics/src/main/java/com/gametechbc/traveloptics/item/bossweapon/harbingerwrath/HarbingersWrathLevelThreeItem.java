package com.gametechbc.traveloptics.item.bossweapon.harbingerwrath;

import net.minecraft.core.Holder;

import net.minecraft.world.item.Item.TooltipContext;

import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.Team;

public class HarbingersWrathLevelThreeItem extends HarbingersWrathLevelTwoItem {
   public HarbingersWrathLevelThreeItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(imbuedSpells);
   }

   @Override
   protected float getProcChance() {
      return 0.2F;
   }

   @Override
   protected int getStunDuration() {
      return 60;
   }

   @Override
   protected void applyStunEffect(ItemStack stack, LivingEntity target, LivingEntity attacker, Holder<MobEffect> stunEffect) {
      double radius = 3.0;

      for (LivingEntity entity : target.level()
         .getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(radius), entityx -> entityx != attacker && !this.isAllyOrTamed(entityx, attacker))) {
         MobEffectInstance currentEffect = entity.getEffect(stunEffect);
         if (currentEffect == null) {
            entity.addEffect(new MobEffectInstance(stunEffect, this.getStunDuration(), 0));
         }
      }
   }

   private boolean isAllyOrTamed(LivingEntity entity, LivingEntity attacker) {
      Team attackerTeam = attacker.getTeam();
      Team entityTeam = entity.getTeam();
      boolean isAlly = attackerTeam != null && attackerTeam.isAlliedTo(entityTeam);
      boolean isTamed = entity instanceof TamableAnimal && ((TamableAnimal)entity).isOwnedBy(attacker);
      return isAlly || isTamed;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal("§ePassive Ability: Mini EM-Pulse"));
      tooltip.add(Component.translatable("ui.traveloptics.weapon.evolution_three").withStyle(ChatFormatting.YELLOW));
      if (Screen.hasShiftDown()) {
         tooltip.add(
            Component.literal("§fSuccessful hits on enemies has §b20% §fchance to stun everyone in a §b3 §fblock radius with a mini EM-Pulse, for §b3 sec.")
         );
         tooltip.add(Component.literal("§fAdditional procs refresh the duration."));
         tooltip.add(Component.literal(""));
         tooltip.add(Component.literal("§eEvolution Benefits:"));
         tooltip.add(Component.literal("§e★ §f[Evo 1] Increases effect duration §b+1.5 sec."));
         tooltip.add(Component.literal("§e★ §f[Evo 2] Increases proc chance §b+10%."));
         tooltip.add(Component.literal("§e★ §f[Evo 3] EM-Pulse is now AoE, But its proc chance & duration is reduced §c-5% §f| §c-0.5 sec."));
      } else {
         tooltip.add(Component.literal("§e★★★"));
         tooltip.add(Component.literal("§8[Hold Shift for more info]"));
      }
   }
}
