package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.core.Holder;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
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
public class CuriosJump {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.curiosJumpEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.curios_jump.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.curios_jump.tooltip", statGetter)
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
      if (player.level().getGameTime() % 20L == 0L) {
         int reverseMirrorEffectLevel = MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(player, EffectGuiStats.reverseMirrorEffect);
         if (reverseMirrorEffectLevel > 0 && player.hasEffect(MobEffects.DIG_SLOWDOWN)) {
            int buffLevel = player.getEffect(MobEffects.DIG_SLOWDOWN).getAmplifier();
            int buffTime = player.getEffect(MobEffects.DIG_SLOWDOWN).getDuration();
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, buffTime, buffLevel * 2, true, true, true));
            player.removeEffect(MobEffects.DIG_SLOWDOWN);
         }

         int minerLanternEffectLevel = MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(player, EffectGuiStats.minerLanternEffect);
         if (minerLanternEffectLevel > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 400, 0, true, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, true, true));
            if (minerLanternEffectLevel > 1) {
               player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 100, minerLanternEffectLevel - 1, true, true, true));
            }
         }

         int underwaterOperationsEffectLevel = MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(player, EffectGuiStats.underwaterOperationsEffect);
         if (underwaterOperationsEffectLevel > 0 && (player.isInWaterOrRain() || player.isInWater() || player.isUnderWater())) {
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 100, underwaterOperationsEffectLevel - 1, true, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 100, underwaterOperationsEffectLevel - 1, true, true, true));
         }

         int hideBladeEffectLevel = MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(player, EffectGuiStats.hideBladeEffect);
         if (hideBladeEffectLevel > 0) {
            if (player.hasEffect(MMTEffectsRegister.HideBlade)) {
               int buffLevel = player.getEffect(MMTEffectsRegister.HideBlade).getAmplifier();
               if (buffLevel < 5) {
                  player.addEffect(new MobEffectInstance(MMTEffectsRegister.HideBlade, 200, buffLevel + 1, true, true, true));
               } else {
                  player.addEffect(new MobEffectInstance(MMTEffectsRegister.HideBlade, 200, 5, true, true, true));
                  player.addEffect(new MobEffectInstance(MMTEffectsRegister.HideBladeMax, 1200, 0, true, true, true));
               }
            } else {
               player.addEffect(new MobEffectInstance(MMTEffectsRegister.HideBlade, 200, 0, true, true, true));
            }
         }
      }

      int smallShulkerEffectLevel = MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(player, EffectGuiStats.smallShulkerEffect);
      if (smallShulkerEffectLevel > 0 && player.isShiftKeyDown()) {
         player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, smallShulkerEffectLevel - 1, true, true, true));
      }

      int entityResonanceEffectLevel = MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(player, EffectGuiStats.entityResonanceEffect);
      if (entityResonanceEffectLevel > 0) {
         for (Mob mobs : MMTUtil.mobList(21.0, player)) {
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
               if (entityResonanceEffectLevel > 1) {
                  mobs.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, entityResonanceEffectLevel - 1));
                  map.put(MobEffects.MOVEMENT_SLOWDOWN, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, entityResonanceEffectLevel - 1));
                  mobs.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, entityResonanceEffectLevel - 1));
               }
            }
         }
      }

      int curiosJumpEffectLevel = MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(player, EffectGuiStats.curiosJumpEffect);
      if (curiosJumpEffectLevel > 0 && player.level().getGameTime() % 10L == 0L) {
         player.addEffect(new MobEffectInstance(MobEffects.JUMP, 200, curiosJumpEffectLevel - 1));
      }

      int curiosJankEffectLevel = MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(player, EffectGuiStats.curiosJankEffect);
      if (curiosJankEffectLevel > 0 && player.level() instanceof ServerLevel level) {
         BlockPos target = player.getOnPos();
         List<ItemEntity> items = level.getEntities(EntityType.ITEM, new AABB(target).inflate((double)curiosJankEffectLevel * 0.5), Entity::isAlive);
         items.forEach(
            item -> {
               level.sendParticles(
                  ParticleTypes.REVERSE_PORTAL,
                  item.getX() + (double)(item.getBbWidth() / 2.0F),
                  item.getY() + (double)(item.getBbHeight() / 2.0F),
                  item.getZ() + (double)(item.getBbWidth() / 2.0F),
                  1,
                  0.0,
                  0.0,
                  0.0,
                  0.0
               );
               item.moveTo(player.getPosition(0.0F));
               item.setPickUpDelay(0);
            }
         );
         level.getEntities(EntityType.EXPERIENCE_ORB, new AABB(target).inflate((double)curiosJankEffectLevel * 0.5), Entity::isAlive)
            .forEach(orb -> orb.moveTo(player.getPosition(0.0F)));
      }
   }
}
