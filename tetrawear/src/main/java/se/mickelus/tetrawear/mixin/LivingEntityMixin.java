/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.LivingEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package se.mickelus.tetrawear.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.tetrawear.effects.InsulatedEffect;

@Mixin(value={LivingEntity.class})
public class LivingEntityMixin {
    @Inject(at={@At(value="RETURN")}, method={"canFreeze"}, cancellable=true)
    public void canFreeze(CallbackInfoReturnable<Boolean> callback) {
        if (((Boolean)callback.getReturnValue()).booleanValue() && InsulatedEffect.isInsulated(this.getInstance())) {
            callback.setReturnValue(false);
        }
    }

    private LivingEntity getInstance() {
        return (LivingEntity)(Object)this;
    }
}

