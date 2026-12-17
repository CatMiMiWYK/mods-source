/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.Vec3
 */
package se.mickelus.tetrawear.abilities.dodge;

import net.minecraft.world.phys.Vec3;

public enum DodgeDirection {
    front,
    left,
    right,
    back;


    public Vec3 rotateVector(Vec3 vec) {
        switch (this) {
            case left: {
                return new Vec3(vec.f_82481_, vec.f_82480_, -vec.f_82479_);
            }
            case right: {
                return new Vec3(-vec.f_82481_, vec.f_82480_, vec.f_82479_);
            }
            case back: {
                return new Vec3(-vec.f_82479_, vec.f_82480_, -vec.f_82481_);
            }
        }
        return vec;
    }
}

