package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.core.Holder;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import java.util.Map;
import net.minecraft.world.effect.MobEffect;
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
public class EntityResonance {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.entityResonanceEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.entity_resonance.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.entity_resonance.tooltip", statGetter)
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
      int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.entityResonanceEffect);
      if (effectLevel > 0 && player.level().getGameTime() % 10L == 0L) {
         for (Mob mobs : MMTUtil.mobList(20.0, player)) {
            if (mobs != null) {
               if (mobs instanceof OwnableEntity) {
                  OwnableEntity ownableEntity = (OwnableEntity)mobs;
                  if (ownableEntity.getOwner() instanceof Player) {
                     continue;
                  }
               }

               mobs.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
               Map<Holder<MobEffect>, MobEffectInstance> map = mobs.getActiveEffectsMap();
               map.put(MobEffects.GLOWING, new MobEffectInstance(MobEffects.GLOWING, 200, 0));
               mobs.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
               if (effectLevel > 1) {
                  mobs.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, effectLevel - 1));
                  map.put(MobEffects.MOVEMENT_SLOWDOWN, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, effectLevel - 1));
                  mobs.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, effectLevel - 1));
               }
            }
         }
      }
   }
}
