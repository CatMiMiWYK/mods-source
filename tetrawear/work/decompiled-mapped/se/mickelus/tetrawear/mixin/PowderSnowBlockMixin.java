/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.block.PowderSnowBlock
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 *  se.mickelus.mutil.util.CastOptional
 */
package se.mickelus.tetrawear.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.PowderSnowBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.mutil.util.CastOptional;
import se.mickelus.tetrawear.ArmorItemEffect;
import se.mickelus.tetrawear.item.ModularArmor;

@Mixin(value={PowderSnowBlock.class})
public class PowderSnowBlockMixin {
    @Inject(at={@At(value="RETURN")}, method={"canEntityWalkOnPowderSnow"}, cancellable=true)
    private static void canEntityWalkOnPowderSnow(Entity entity, CallbackInfoReturnable<Boolean> callback) {
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)entity;
            ItemStack feetStack = livingEntity.getItemBySlot(EquipmentSlot.FEET);
            CastOptional.cast((Object)feetStack.getItem(), ModularArmor.class).filter(item -> item.getEffectLevel(feetStack, ArmorItemEffect.snowWalker) > 0).ifPresent(item -> callback.setReturnValue((Object)true));
        }
    }
}

