package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios.DamageUp.Iron;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;

public class IronCuriosMagicDamageUp {
    @SubscribeEvent
    public static void hurt(EffectLevelEvent event) {
        if (!ModList.get().isLoaded("irons_spellbooks")) {
            return;
        }
        DamageSource source = event.hurtEvent.getSource();
        if (source.getEntity() instanceof LivingEntity player) {
            apply(event, player, source);
        } else if (source.getDirectEntity() instanceof LivingEntity player) {
            apply(event, player, source);
        }
    }

    private static void apply(EffectLevelEvent event, LivingEntity player, DamageSource source) {
        float effectLevel = (float) MMTCuriosHelper.getInstance().getCuriosEffectLevel(player, EffectGuiStats.curiosMagicDamageUpEffect);
        if (effectLevel > 0.0F && isMagic(source)) {
            event.addIndependentMulti(1.0F + effectLevel / 100.0F);
        }
    }

    private static boolean isMagic(DamageSource source) {
        return source.is(ISSDamageTypes.FIRE_MAGIC)
                || source.is(ISSDamageTypes.ICE_MAGIC)
                || source.is(ISSDamageTypes.LIGHTNING_MAGIC)
                || source.is(ISSDamageTypes.EVOCATION_MAGIC)
                || source.is(ISSDamageTypes.BLOOD_MAGIC)
                || source.is(ISSDamageTypes.HOLY_MAGIC)
                || source.is(ISSDamageTypes.ELDRITCH_MAGIC)
                || source.is(ISSDamageTypes.ENDER_MAGIC)
                || source.is(ISSDamageTypes.NATURE_MAGIC);
    }
}
