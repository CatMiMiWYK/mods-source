/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.LivingEntity
 */
package se.mickelus.tetrawear.effects;

import net.minecraft.world.entity.LivingEntity;
import se.mickelus.tetrawear.ArmorItemEffect;
import se.mickelus.tetrawear.util.ArmorHelper;

public class InsulatedEffect {
    public static boolean isInsulated(LivingEntity entity) {
        return ArmorHelper.getArmorEffects(entity).getLevel((Object)ArmorItemEffect.insulating) > 0;
    }
}

