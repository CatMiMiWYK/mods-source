/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.resources.language.I18n
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectCategory
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.client.extensions.common.IClientMobEffectExtensions
 *  se.mickelus.mutil.effect.EffectTooltipRenderer
 *  se.mickelus.tetra.properties.TetraAttributes
 */
package se.mickelus.tetrawear.effects.retreatingshot;

import java.util.function.Consumer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import se.mickelus.mutil.effect.EffectTooltipRenderer;
import se.mickelus.tetra.properties.TetraAttributes;

public class RetreatingShotMobEffect
extends MobEffect {
    public static final String identifier = "retreating_shot";
    public static RetreatingShotMobEffect instance;

    public RetreatingShotMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0);
        this.addAttributeModifier((Attribute)TetraAttributes.drawSpeed.get(), "df6b65c1-8b59-46ab-8601-5346c9a7779d", -0.05, AttributeModifier.Operation.MULTIPLY_TOTAL);
        instance = this;
    }

    @OnlyIn(value=Dist.CLIENT)
    public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
        super.initializeClient(consumer);
        consumer.accept((IClientMobEffectExtensions)new EffectTooltipRenderer(effect -> I18n.get((String)"effect.tetrawear.retreating_shot.tooltip", (Object[])new Object[]{(effect.getAmplifier() + 1) * 5})));
    }
}

