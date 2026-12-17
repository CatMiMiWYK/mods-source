/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.advancements.critereon.EntityTypePredicate
 *  se.mickelus.tetra.effect.ItemEffect
 */
package se.mickelus.tetrawear.systems.stealth;

import javax.annotation.Nullable;
import net.minecraft.advancements.critereon.EntityTypePredicate;
import se.mickelus.tetra.effect.ItemEffect;

public record StealthEffectData(ItemEffect effect, EntityTypePredicate entity, @Nullable EntityTypePredicate exclude, float amount) {
}

