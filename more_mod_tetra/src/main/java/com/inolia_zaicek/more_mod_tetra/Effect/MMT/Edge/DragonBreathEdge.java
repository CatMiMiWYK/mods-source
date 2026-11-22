package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Damage.MMTTickZero;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class DragonBreathEdge {
   public static final String attack_edge = "more_mod_tetra:attack_edge";
   public static final String attack_combo = "more_mod_tetra:attack_combo";
   public static final String attack_combo1 = "more_mod_tetra:attack_combo1";
   public static final String attack_combo2 = "more_mod_tetra:attack_combo2";

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.dragonBreathEdgeEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.dragon_breath_edge.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.dragon_breath_edge.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(LivingIncomingDamageEvent event) {
      if (event.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity mob = (LivingEntity)event.getEntity();
         float damage = event.getAmount();
         float dragonBreathEdgeEffectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.dragonBreathEdgeEffect);
         float freezeEdgeEffectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.freezeEdgeEffect);
         float fireEdgeEffectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.fireEdgeEffect);
         float lightningEdgeEffectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.lightningEdgeEffect);
         float magicEdgeEffectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.magicEdgeEffect);
         float witherEdgeEffectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.witherEdgeEffect);
         float number = dragonBreathEdgeEffectLevel
            + freezeEdgeEffectLevel
            + fireEdgeEffectLevel
            + lightningEdgeEffectLevel
            + magicEdgeEffectLevel
            + witherEdgeEffectLevel;
         if (number > 0.0F && player.getPersistentData().getInt("more_mod_tetra:attack_edge") == 0) {
            player.getPersistentData().putInt("more_mod_tetra:attack_edge", 4);
            event.setAmount(Math.max(0.0F, damage * (1.0F - number / 100.0F)));
            if (dragonBreathEdgeEffectLevel > 0.0F) {
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.DRAGON_BREATH, player), damage * dragonBreathEdgeEffectLevel / 100.0F);
            }

            if (freezeEdgeEffectLevel > 0.0F) {
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.FREEZE, player), damage * freezeEdgeEffectLevel / 100.0F);
            }

            if (fireEdgeEffectLevel > 0.0F) {
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.LAVA, player), damage * fireEdgeEffectLevel / 100.0F);
            }

            if (lightningEdgeEffectLevel > 0.0F) {
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.LIGHTNING_BOLT, player), damage * lightningEdgeEffectLevel / 100.0F);
            }

            if (witherEdgeEffectLevel > 0.0F) {
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.WITHER, player), damage * witherEdgeEffectLevel / 100.0F);
            }

            if (magicEdgeEffectLevel > 0.0F) {
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.MAGIC, player), damage * magicEdgeEffectLevel / 100.0F);
            }
         }
      }
   }

   @SubscribeEvent
   public static void tick(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LivingEntity)) {
         return;
      }
      if (event.getEntity().isAlive()) {
         LivingEntity livingEntity = (LivingEntity)event.getEntity();
         CompoundTag data = livingEntity.getPersistentData();
         if (data.getInt("more_mod_tetra:attack_edge") > 0) {
            data.putInt("more_mod_tetra:attack_edge", data.getInt("more_mod_tetra:attack_edge") - 1);
         }

         if (data.getInt("more_mod_tetra:attack_combo") > 0) {
            data.putInt("more_mod_tetra:attack_combo", data.getInt("more_mod_tetra:attack_combo") - 1);
         }

         if (data.getInt("more_mod_tetra:attack_combo1") > 0) {
            data.putInt("more_mod_tetra:attack_combo1", data.getInt("more_mod_tetra:attack_combo1") - 1);
         }

         if (data.getInt("more_mod_tetra:attack_combo2") > 0) {
            data.putInt("more_mod_tetra:attack_combo2", data.getInt("more_mod_tetra:attack_combo2") - 1);
         }
      }
   }
}
