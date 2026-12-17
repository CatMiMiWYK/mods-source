/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package se.mickelus.tetrawear.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.tetrawear.effects.WebWalkerEffect;

@Mixin(value={Entity.class})
public class EntityMixin {
    @Inject(at={@At(value="RETURN")}, method={"makeStuckInBlock"}, cancellable=true)
    public void makeStuckInBlock(BlockState blockState, Vec3 motionMultiplier, CallbackInfo ci) {
        WebWalkerEffect.perform(this.getInstance(), blockState, motionMultiplier);
    }

    private Entity getInstance() {
        return (Entity)(Object)this;
    }
}

