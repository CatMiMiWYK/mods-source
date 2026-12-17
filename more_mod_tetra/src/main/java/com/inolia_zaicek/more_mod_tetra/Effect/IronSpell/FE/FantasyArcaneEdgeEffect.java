package com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.FE;

import com.inolia_zaicek.more_mod_tetra.Damage.MMTTickZero;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTDamageSourceHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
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

public class FantasyArcaneEdgeEffect {
   private static final ResourceLocation FANTASY_SPELL_POWER = ResourceLocation.fromNamespaceAndPath("fantasy_ending", "fantasy_spell_power");

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.fantasy_arcane_edgeEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(0, 0, 59, "more_mod_tetra.effect.fantasy_arcane_edge.name", 0.0, 100.0, false, false, false,
         statGetter, LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.fantasy_arcane_edge.tooltip", statGetter));
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(LivingIncomingDamageEvent event) {
      Entity attackingEntity = event.getSource().getEntity();
      LivingEntity target = event.getEntity();
      if (attackingEntity instanceof LivingEntity attacker && attacker.getPersistentData().getInt("more_mod_tetra:attack_combo2") == 0) {
         ItemStack heldStack = attacker.getMainHandItem();
         if (heldStack.getItem() instanceof IModularItem) {
            float level = (float)itemLevel(attacker, heldStack);
            if (level > 0.0F && MMTDamageSourceHelper.isMeleeAttack(event.getSource())) {
               attacker.getPersistentData().putInt("more_mod_tetra:attack_combo2", 6);
               float baseAmount = event.getAmount();
               Holder<Attribute> fantasy = BuiltInRegistries.ATTRIBUTE.getHolder(FANTASY_SPELL_POWER).orElse(null);
               float fire = fantasy == null
                  ? 1.0F
                  : (float)(attacker.getAttributeValue(fantasy) - 1.0) * (level / 100.0F) + 1.0F;
               float power = (float)(attacker.getAttributeValue(AttributeRegistry.SPELL_POWER) - 1.0) * (level / 100.0F) + 1.0F;
               float finish = fire * power * baseAmount;
               int time = target.invulnerableTime;
               target.invulnerableTime = 0;
               DamageSource FIRE_MAGIC_DAMAGE = MMTTickZero.hasSource(attacker.level(), fantasyDamageType(), attacker);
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

   private static float itemLevel(LivingEntity attacker, ItemStack heldStack) {
      return (float)MMTEffectHelper.getInstance().getMainHandEffectLevel(attacker, EffectGuiStats.fantasy_arcane_edgeEffect);
   }

   @SuppressWarnings("unchecked")
   private static ResourceKey<DamageType> fantasyDamageType() {
      try {
         Class<?> clazz = Class.forName("com.mega.uom.common.damagesource.ModDamageSources");
         return (ResourceKey<DamageType>)clazz.getField("FE_SOURCE").get(null);
      } catch (ReflectiveOperationException e) {
         return ISSDamageTypes.ELDRITCH_MAGIC;
      }
   }
}
