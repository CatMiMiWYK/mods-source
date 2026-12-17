/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.resources.language.I18n
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectCategory
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.client.extensions.common.IClientMobEffectExtensions
 *  se.mickelus.mutil.effect.EffectTooltipRenderer
 */
package se.mickelus.tetrawear.effects.charge;

import java.util.function.Consumer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import se.mickelus.mutil.effect.EffectTooltipRenderer;

public class ChargeKnockbackMobEffect
extends MobEffect {
    public static final String identifier = "charge_knockback";
    public static ChargeKnockbackMobEffect instance;

    public ChargeKnockbackMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE, "277f99d3-0ed3-4bb2-8496-89491f0eb8aa", 0.05, AttributeModifier.Operation.MULTIPLY_TOTAL);
        instance = this;
    }

    @OnlyIn(value=Dist.CLIENT)
    public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
        super.initializeClient(consumer);
        consumer.accept((IClientMobEffectExtensions)new EffectTooltipRenderer(effect -> I18n.get((String)"effect.tetrawear.charge_damage.tooltip", (Object[])new Object[]{(effect.getAmplifier() + 1) * 5})));
    }
}

