package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import java.util.List;
import java.util.Random;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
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
public class FieryPalpitation {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.fieryPalpitationEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.fiery_palpitation.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.fiery_palpitation.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void tick(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LivingEntity)) {
         return;
      }
      LivingEntity player = (LivingEntity)event.getEntity();
      int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.fieryPalpitationEffect);
      if (effectLevel > 0 && player.level().getGameTime() % 40L == 0L) {
         List<Mob> mobList = MMTUtil.mobList(6.0, player);
         float number = (float)effectLevel / 100.0F;

         for (LivingEntity mobs : mobList) {
            if (mobs instanceof OwnableEntity) {
               OwnableEntity ownableEntity = (OwnableEntity)mobs;
               if (ownableEntity.getOwnerUUID() != null) {
                  mobs.heal(mobs.getMaxHealth() * number);
               }
            }
         }

         for (Player players : MMTUtil.PlayerList(6.0, player)) {
            players.heal(players.getMaxHealth() * number);
         }
      }
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof Player player) {
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.fieryPalpitationEffect);
         if (effectLevel > 0) {
            List<Mob> mobList = MMTUtil.mobList(6.0, player);
            Random random = new Random();
            if (random.nextInt(100) < effectLevel) {
               for (LivingEntity mobs : mobList) {
                  if (mobs instanceof OwnableEntity) {
                     OwnableEntity ownableEntity = (OwnableEntity)mobs;
                     if (ownableEntity.getOwnerUUID() != null) {
                        mobs.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0));
                     }
                  }
               }

               for (Player players : MMTUtil.PlayerList(6.0, player)) {
                  if (players != player) {
                     players.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0));
                  }
               }
            }
         }
      }
   }
}
