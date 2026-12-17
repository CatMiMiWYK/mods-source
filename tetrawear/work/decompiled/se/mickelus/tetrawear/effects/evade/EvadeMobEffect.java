/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.resources.language.I18n
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectCategory
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.client.extensions.common.IClientMobEffectExtensions
 *  se.mickelus.mutil.effect.EffectTooltipRenderer
 */
package se.mickelus.tetrawear.effects.evade;

import java.util.function.Consumer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import se.mickelus.mutil.effect.EffectTooltipRenderer;

public class EvadeMobEffect
extends MobEffect {
    public static final String identifier = "evade";
    public static EvadeMobEffect instance;

    public EvadeMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0);
        instance = this;
    }

    @OnlyIn(value=Dist.CLIENT)
    public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
        super.initializeClient(consumer);
        consumer.accept((IClientMobEffectExtensions)new EffectTooltipRenderer(effect -> I18n.m_118938_((String)"effect.tetrawear.retreating_shot.tooltip", (Object[])new Object[]{(effect.m_19564_() + 1) * 10})));
    }
}

