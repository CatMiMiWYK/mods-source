package com.inolia_zaicek.more_mod_tetra.Effect.Azure;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.neoforged.bus.api.SubscribeEvent;

public class WardenKiller {
    @SubscribeEvent
    public static void hurt(EffectLevelEvent event) {
        if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity
                && event.getAttacked() instanceof Warden) {
            float effectLevel = (float) MMTEffectHelper.getInstance()
                    .getAllEffectLevel(livingEntity, EffectGuiStats.warden_killer_Effect);
            if (effectLevel > 0.0F) {
                event.addNormalMulti(effectLevel / 100.0F);
            }
        }
    }
}
