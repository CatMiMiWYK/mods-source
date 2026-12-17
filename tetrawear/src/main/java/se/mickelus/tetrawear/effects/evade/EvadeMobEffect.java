/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.resources.language.I18n
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectCategory
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.api.distmarker.OnlyIn
 *  net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions
 *  se.mickelus.mutil.effect.EffectTooltipRenderer
 */
package se.mickelus.tetrawear.effects.evade;

import java.util.function.Consumer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import se.mickelus.mutil.effect.EffectTooltipRenderer;

public class EvadeMobEffect
extends MobEffect {
    public static final String identifier = "evade";
    public static EvadeMobEffect instance;

    public EvadeMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0);
        instance = this;
    }

    public static Holder<MobEffect> holder() {
        return BuiltInRegistries.MOB_EFFECT.getHolder(ResourceKey.create(Registries.MOB_EFFECT, ResourceLocation.fromNamespaceAndPath("tetrawear", identifier))).orElseThrow();
    }

    public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
        super.initializeClient(consumer);
        consumer.accept((IClientMobEffectExtensions)new EffectTooltipRenderer(effect -> I18n.get((String)"effect.tetrawear.retreating_shot.tooltip", (Object[])new Object[]{(effect.getAmplifier() + 1) * 10})));
    }
}

