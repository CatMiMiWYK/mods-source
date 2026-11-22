package com.inolia_zaicek.more_mod_tetra.Event;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTTargetMode;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import java.util.Random;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.bus.api.SubscribeEvent;

public class EntityJoinEvent {
   @SubscribeEvent
   public static void addMode(EntityJoinLevelEvent event) {
      if (event.getEntity() instanceof Projectile projectile
         && projectile.getOwner() instanceof LivingEntity shooter
         && (
            MMTEffectHelper.getInstance().getAllEffectLevel(shooter, EffectGuiStats.projectileTrackingEffect) > 0
               || MMTCuriosHelper.getInstance().getCuriosEffectLevel(shooter, EffectGuiStats.curiosProjectileTrackingEffect) > 0
         )) {
         Random chance = new Random();
         int number = 0;
         number += MMTCuriosHelper.getInstance().getCuriosEffectLevel(shooter, EffectGuiStats.curiosProjectileTrackingEffect);
         number += MMTEffectHelper.getInstance().getAllEffectLevel(shooter, EffectGuiStats.projectileTrackingEffect);
         if (number > 0 && chance.nextInt(100) <= 100 * number) {
            Predicate<Entity> targetPredicate = target -> target instanceof LivingEntity
                  && !(target instanceof Player)
                  && MMTUtil.canAttack((LivingEntity)target, shooter);
            if (projectile instanceof MMTTargetMode modeObj) {
               modeObj.mmt$setMode(targetPredicate);
            }
         }
      }
   }
}
