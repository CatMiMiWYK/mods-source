package com.gametechbc.traveloptics.api.entity.mobs;

import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;

public interface MagicMagneticSummon extends IMagicSummon {
   default void onRemovedHelper(Entity entity) {
      if (!entity.level().isClientSide()) {
         RemovalReason reason = entity.getRemovalReason();
         if (reason != null) {
            if (reason.equals(RemovalReason.DISCARDED) && this.getSummoner() instanceof ServerPlayer player) {
               player.sendSystemMessage(Component.translatable("ui.traveloptics.magnetic_summon_despawn_message", new Object[]{entity.getDisplayName()}));
            }

            if (reason.shouldDestroy()) {
               SummonManager.removeSummon(entity);
               SummonManager.stopTrackingExpiration(entity);
            }
         }
      }
   }
}
