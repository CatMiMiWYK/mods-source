package com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class TearsOfThunder {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.tearsOfThunderEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.tears_of_thunder.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.tears_of_thunder.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity) {
         LivingEntity mob = event.getAttacked();
         float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.tearsOfThunderEffect);
         if (effectLevel > 0.0F) {
            List<Mob> mobList = MMTUtil.mobList(3.0, mob);
            float number = effectLevel / 100.0F;

            for (Mob mobs : mobList) {
               if (mobs != null) {
                  if (mobs instanceof OwnableEntity) {
                     OwnableEntity ownableEntity = (OwnableEntity)mobs;
                     if (ownableEntity.getOwner() instanceof Player) {
                        continue;
                     }
                  }

                  mobs.invulnerableTime = 0;
                  if (livingEntity instanceof Player player) {
                     mobs.setLastHurtByPlayer(player);
                  }

                  float atk = (float)livingEntity.getAttributeValue(Attributes.ATTACK_DAMAGE);
                  mobs.hurt(mobs.damageSources().lightningBolt(), atk * number);
                  if (livingEntity instanceof Player player) {
                     mobs.setLastHurtByPlayer(player);
                  }
               }
            }
         }
      } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity livingEntityx) {
         LivingEntity mob = event.getAttacked();
         float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntityx, EffectGuiStats.tearsOfThunderEffect);
         if (effectLevel > 0.0F) {
            List<Mob> mobList = MMTUtil.mobList(3.0, mob);
            float number = effectLevel / 100.0F;

            for (Mob mobsx : mobList) {
               if (mobsx != null) {
                  if (mobsx instanceof OwnableEntity) {
                     OwnableEntity ownableEntity = (OwnableEntity)mobsx;
                     if (ownableEntity.getOwner() instanceof Player) {
                        continue;
                     }
                  }

                  mobsx.invulnerableTime = 0;
                  if (livingEntityx instanceof Player player) {
                     mobsx.setLastHurtByPlayer(player);
                  }

                  float atk = (float)livingEntityx.getAttributeValue(Attributes.ATTACK_DAMAGE);
                  mobsx.hurt(mobsx.damageSources().lightningBolt(), atk * number);
                  if (livingEntityx instanceof Player player) {
                     mobsx.setLastHurtByPlayer(player);
                  }
               }
            }
         }
      }
   }
}
