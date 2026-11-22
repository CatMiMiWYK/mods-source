package com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Storm;

import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class UnceasingStormTick {
   @SubscribeEvent
   public static void tick(PlayerTickEvent.Post event) {
      if (ModList.get().isLoaded("cataclysm")) {
         Player player = event.getEntity();
         if (player.hasEffect(MMTEffectsRegister.StormEye) && player.tickCount % 20 == 0) {
            int buffLevel = Math.max(1, player.getEffect(MMTEffectsRegister.StormEye).getAmplifier());

            for (Mob mobs : MMTUtil.mobList(5.0, player)) {
               if (mobs != null) {
                  if (mobs instanceof OwnableEntity) {
                     OwnableEntity ownableEntity = (OwnableEntity)mobs;
                     if (ownableEntity.getOwner() instanceof Player) {
                        continue;
                     }
                  }

                  mobs.invulnerableTime = 0;
                  mobs.setLastHurtByPlayer(player);
                  float atk = (float)player.getAttributeValue(Attributes.ATTACK_DAMAGE);
                  mobs.hurt(mobs.damageSources().lightningBolt(), atk * (float)buffLevel * 0.3F);
                  mobs.setLastHurtByPlayer(player);
               }
            }
         }
      }
   }
}
