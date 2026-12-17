package com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.Metal;

import com.inolia_zaicek.more_mod_tetra.Damage.MMTTickZero;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTDamageSourceHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class ProtectionArcaneEdgeEffect {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.protectionArcaneEdgeEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(0, 0, 59, "more_mod_tetra.effect.protection_arcane_edge.name", 0.0, 100.0, false, false, false,
         statGetter, LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.protection_arcane_edge.tooltip", statGetter));
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(LivingIncomingDamageEvent event) {
      Entity attackingEntity = event.getSource().getEntity();
      LivingEntity target = (LivingEntity)event.getEntity();
      if (attackingEntity instanceof LivingEntity attacker && attacker.getPersistentData().getInt("more_mod_tetra:attack_combo2") == 0) {
         ItemStack heldStack = attacker.getMainHandItem();
         if (heldStack.getItem() instanceof IModularItem) {
            float level = (float)MMTEffectHelper.getInstance().getMainHandEffectLevel(attacker, EffectGuiStats.protectionArcaneEdgeEffect);
            if (level > 0.0F && MMTDamageSourceHelper.isMeleeAttack(event.getSource())) {
               attacker.getPersistentData().putInt("more_mod_tetra:attack_combo2", 6);
               float baseAmount = event.getAmount();
               float all = (float)attacker.getAttributeValue(AttributeRegistry.SPELL_RESIST);
               float a = (float)attacker.getAttributeValue(AttributeRegistry.FIRE_MAGIC_RESIST);
               float b = (float)attacker.getAttributeValue(AttributeRegistry.ICE_MAGIC_RESIST);
               float c = (float)attacker.getAttributeValue(AttributeRegistry.LIGHTNING_MAGIC_RESIST);
               float d = (float)attacker.getAttributeValue(AttributeRegistry.EVOCATION_MAGIC_RESIST);
               float e = (float)attacker.getAttributeValue(AttributeRegistry.HOLY_MAGIC_RESIST);
               float f = (float)attacker.getAttributeValue(AttributeRegistry.BLOOD_MAGIC_RESIST);
               float g = (float)attacker.getAttributeValue(AttributeRegistry.ENDER_MAGIC_RESIST);
               float h = (float)attacker.getAttributeValue(AttributeRegistry.NATURE_MAGIC_RESIST);
               float i = (float)attacker.getAttributeValue(AttributeRegistry.ELDRITCH_MAGIC_RESIST);
               float resist = all + a + b + c + d + e + f + g + h + i - 10.0F;
               float power = (float)attacker.getAttributeValue(AttributeRegistry.SPELL_POWER);
               float finish = (resist * level / 100.0F + 1.0F) * power * baseAmount;
               int time = target.invulnerableTime;
               target.invulnerableTime = 0;
               DamageSource FIRE_MAGIC_DAMAGE = MMTTickZero.hasSource(attacker.level(), ISSDamageTypes.ELDRITCH_MAGIC, attacker);
               target.hurt(FIRE_MAGIC_DAMAGE, finish);
               if (attacker instanceof Player player) {
                  target.setLastHurtByPlayer(player);
               } else {
                  target.setLastHurtByMob(target);
               }

               event.setAmount(0.0F);
               target.invulnerableTime = time;
            }
         }
      }
   }
}
