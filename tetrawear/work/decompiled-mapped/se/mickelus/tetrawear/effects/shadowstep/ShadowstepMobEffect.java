/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.resources.language.I18n
 *  net.minecraft.core.particles.DustParticleOptions
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.core.particles.SimpleParticleType
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectCategory
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.client.extensions.common.IClientMobEffectExtensions
 *  se.mickelus.mutil.effect.EffectTooltipRenderer
 */
package se.mickelus.tetrawear.effects.shadowstep;

import java.util.function.Consumer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import se.mickelus.mutil.effect.EffectTooltipRenderer;
import se.mickelus.tetrawear.effects.shadowstep.ShadowstepEffect;
import se.mickelus.tetrawear.systems.stealth.StealthAttribute;

public class ShadowstepMobEffect
extends MobEffect {
    public static final String identifier = "shadowstep";
    public static ShadowstepMobEffect instance;

    public ShadowstepMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 7621375);
        this.addAttributeModifier((Attribute)StealthAttribute.attribute.get(), "f1d55a4b-be77-463a-876c-8d72284b84bc", 0.1, AttributeModifier.Operation.MULTIPLY_TOTAL);
        instance = this;
    }

    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 4 == 0;
    }

    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide()) {
            SimpleParticleType particle = switch (entity.getRandom().nextInt(3)) {
                case 0 -> new DustParticleOptions(ShadowstepEffect.particleColor, 1.0f);
                case 1 -> ParticleTypes.LARGE_SMOKE;
                default -> ParticleTypes.SMOKE;
            };
            ((ServerLevel)entity.level()).sendParticles((ParticleOptions)particle, entity.getX(), entity.getY() + (double)(entity.getBbHeight() * entity.getRandom().nextFloat()), entity.getZ(), 1, (double)0.1f, 0.0, (double)0.1f, (double)0.01f);
        }
    }

    @OnlyIn(value=Dist.CLIENT)
    public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
        super.initializeClient(consumer);
        consumer.accept((IClientMobEffectExtensions)new EffectTooltipRenderer(effect -> I18n.get((String)"effect.tetrawear.shadowstep.tooltip", (Object[])new Object[]{(effect.getAmplifier() + 1) * 10})));
    }
}

