package com.inolia_zaicek.more_mod_tetra.Effect.Iceandfire.IceDragonSteel;
import net.minecraft.core.Holder;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import java.util.Map;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class IceDragonPower {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.iceDragonPowerEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.ice_dragon_power.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.ice_dragon_power.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (ModList.get().isLoaded("iceandfire") && event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity) {
         LivingEntity mob = event.getAttacked();
         float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.iceDragonPowerEffect);
         if (effectLevel > 0.0F) {
            Map<Holder<MobEffect>, MobEffectInstance> map = mob.getActiveEffectsMap();
            if (mob.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
               event.addNormalMulti(effectLevel / 100.0F);
            }

            if (mob.hasEffect(MMTEffectsRegister.DragonIce)) {
               int buffLevel = mob.getEffect(MMTEffectsRegister.DragonIce).getAmplifier();
               if (buffLevel < 4) {
                  map.put(
                     MMTEffectsRegister.DragonIce, new MobEffectInstance(MMTEffectsRegister.DragonIce, 200, buffLevel + 1)
                  );
               } else {
                  for (Mob mobs : MMTUtil.mobList(3.0, mob)) {
                     if (mobs != null) {
                        if (mobs instanceof OwnableEntity) {
                           OwnableEntity ownableEntity = (OwnableEntity)mobs;
                           if (ownableEntity.getOwner() instanceof Player) {
                              continue;
                           }
                        }

                        Map<Holder<MobEffect>, MobEffectInstance> maps = mob.getActiveEffectsMap();
                        mobs.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2));
                        maps.put(MobEffects.MOVEMENT_SLOWDOWN, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2));
                        mobs.invulnerableTime = 0;
                        if (livingEntity instanceof Player player) {
                           mobs.setLastHurtByPlayer(player);
                        }

                        float atk = (float)livingEntity.getAttributeValue(Attributes.ATTACK_DAMAGE);
                        mobs.hurt(mobs.damageSources().freeze(), atk * 1.5F);
                        if (livingEntity instanceof Player player) {
                           mobs.setLastHurtByPlayer(player);
                        }
                     }
                  }

                  mob.removeEffect(MMTEffectsRegister.DragonIce);
               }
            } else {
               map.put(MMTEffectsRegister.DragonIce, new MobEffectInstance(MMTEffectsRegister.DragonIce, 200, 0));
            }
         }
      }
   }
}
