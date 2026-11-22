package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatFormat;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatFormat;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectEfficiency;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterMultiValue;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(
   modid = "more_mod_tetra",
   bus = Bus.GAME
)
public class CuriosTotemEvent {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter1 = new StatGetterEffectLevel(EffectGuiStats.curiosTotemEffectEffect, 1.0);
      StatGetterEffectEfficiency statGetter2 = new StatGetterEffectEfficiency(EffectGuiStats.curiosTotemEffectEffect, 1.0);
      IStatGetter[] statGetters = new IStatGetter[]{statGetter1, statGetter2};
      IStatFormat[] statFormats = new IStatFormat[]{StatFormat.noDecimal, StatFormat.noDecimal};
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.curios_totem_effect.name",
         0.0,
         10.0,
         false,
         false,
         false,
         statGetter1,
         LabelGetterBasic.integerLabel,
         new TooltipGetterMultiValue("more_mod_tetra.effect.curios_totem_effect.tooltip", statGetters, statFormats)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.curiosTotemCooldownEffect, 1.0);
      GuiStatBar statBar1 = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.curios_totem_cooldown.name",
         0.0,
         30.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.curios_totem_cooldown.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar1);
      HoloStatsGui.addBar(statBar1);
      StatGetterEffectLevel statGetter4 = new StatGetterEffectLevel(EffectGuiStats.curiosTotemHealthEffect, 1.0);
      GuiStatBar statBar4 = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.curios_totem_health.name",
         0.0,
         10.0,
         false,
         false,
         false,
         statGetter4,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.curios_totem_health.tooltip", statGetter4)
      );
      WorkbenchStatsGui.addBar(statBar4);
      HoloStatsGui.addBar(statBar4);
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void LivingDeathVampire(LivingDeathEvent event) {
      if (event.getEntity() instanceof Player player) {
         ItemStack mainHandItem = player.getMainHandItem();
         ItemStack offhandItem = player.getOffhandItem();
         float effectLevel = 0.0F;
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.curiosTotemHealthEffect);
            if (mainEffectLevel > 0.0F) {
               effectLevel += mainEffectLevel;
            }
         }

         if (offhandItem.getItem() instanceof IModularItem itemx) {
            float offEffectLevel = (float)itemx.getEffectLevel(offhandItem, EffectGuiStats.curiosTotemHealthEffect);
            if (offEffectLevel > 0.0F) {
               effectLevel += offEffectLevel;
            }
         }

         if (effectLevel > 0.0F) {
            if (mainHandItem.getItem() instanceof IModularItem itemxx && itemxx.getEffectLevel(mainHandItem, EffectGuiStats.curiosTotemHealthEffect) > 0) {
               float cooldown = (float)itemxx.getEffectLevel(mainHandItem, EffectGuiStats.curiosTotemCooldownEffect);
               float finalCooldown = Math.max(0.0F, cooldown * 20.0F);
               float health = (float)itemxx.getEffectLevel(mainHandItem, EffectGuiStats.curiosTotemHealthEffect);
               float hp = Math.max(1.0F, player.getHealth() * health / 100.0F);
               int time = itemxx.getEffectLevel(mainHandItem, EffectGuiStats.curiosTotemEffectEffect) * 20;
               int level = (int)itemxx.getEffectEfficiency(mainHandItem, EffectGuiStats.curiosTotemEffectEffect);
               if (!player.getCooldowns().isOnCooldown((Item)itemxx) && health >= 0.0F) {
                  player.setHealth(Math.min(player.getMaxHealth(), hp));
                  player.deathTime = -10;
                  player.isAlive();
                  player.invulnerableTime = 10;
                  event.setCanceled(true);
                  player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800 + time, level));
                  player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900 + time, 1 + level));
                  player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100 + time, 1 + level));
                  player.getCooldowns().addCooldown((Item)itemxx, (int)finalCooldown);
               }

               return;
            }

            if (offhandItem.getItem() instanceof IModularItem itemxx && itemxx.getEffectLevel(offhandItem, EffectGuiStats.curiosTotemHealthEffect) > 0) {
               float cooldown = (float)itemxx.getEffectLevel(offhandItem, EffectGuiStats.curiosTotemCooldownEffect);
               float finalCooldown = Math.max(0.0F, cooldown * 20.0F);
               float health = (float)itemxx.getEffectLevel(offhandItem, EffectGuiStats.curiosTotemHealthEffect);
               float hp = Math.max(1.0F, player.getHealth() * health / 100.0F);
               int time = itemxx.getEffectLevel(offhandItem, EffectGuiStats.curiosTotemEffectEffect) * 20;
               int level = (int)itemxx.getEffectEfficiency(offhandItem, EffectGuiStats.curiosTotemEffectEffect);
               if (!player.getCooldowns().isOnCooldown((Item)itemxx) && health >= 1.0F) {
                  player.setHealth(Math.min(player.getMaxHealth(), hp));
                  player.deathTime = -10;
                  player.isAlive();
                  player.invulnerableTime = 10;
                  event.setCanceled(true);
                  player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800 + time, level));
                  player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900 + time, 1 + level));
                  player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100 + time, 1 + level));
                  player.getCooldowns().addCooldown((Item)itemxx, (int)finalCooldown);
               }
            }
         } else {
            CuriosApi.getCuriosInventory(player)
               .ifPresent(inv -> inv.findCurios(itemStack -> itemStack.getItem() instanceof IModularItem).forEach(slotResult -> {
                     slotResult.stack();
                     ItemStack itemStack = slotResult.stack();
                     IModularItem itemxxx = (IModularItem)itemStack.getItem();
                     float cooldown = (float)itemxxx.getEffectLevel(itemStack, EffectGuiStats.curiosTotemCooldownEffect);
                     float finalCooldownx = Math.max(200.0F, cooldown * 20.0F);
                     float healthx = (float)itemxxx.getEffectLevel(itemStack, EffectGuiStats.curiosTotemHealthEffect);
                     float hpx = Math.max(1.0F, player.getHealth() * healthx / 100.0F);
                     int timex = itemxxx.getEffectLevel(itemStack, EffectGuiStats.curiosTotemEffectEffect) * 20;
                     int levelx = (int)itemxxx.getEffectEfficiency(itemStack, EffectGuiStats.curiosTotemEffectEffect);
                     if (!player.getCooldowns().isOnCooldown((Item)itemxxx) && healthx >= 1.0F) {
                        player.setHealth(Math.min(player.getMaxHealth(), hpx));
                        player.deathTime = -10;
                        player.isAlive();
                        player.invulnerableTime = 10;
                        event.setCanceled(true);
                        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800 + timex, levelx));
                        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900 + timex, 1 + levelx));
                        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100 + timex, 1 + levelx));
                        player.getCooldowns().addCooldown((Item)itemxxx, (int)finalCooldownx);
                     }
                  }));
         }
      }
   }
}
