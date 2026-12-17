package com.inolia_zaicek.more_mod_tetra.Util;

import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import net.minecraft.world.entity.LivingEntity;

public class IronUtil {
    public static boolean canAttack(LivingEntity attacked, LivingEntity attacker) {
        if (!(attacked instanceof IMagicSummon magicSummon)) {
            return true;
        }
        return magicSummon.getSummoner() == null || magicSummon.getSummoner() != attacker;
    }
}
