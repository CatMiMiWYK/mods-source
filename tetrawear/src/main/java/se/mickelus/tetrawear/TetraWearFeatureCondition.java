package se.mickelus.tetrawear;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * NeoForge 1.21.1 replaced the IConditionSerializer/JsonObject based condition API with MapCodec based
 * condition serializers registered in NeoForgeRegistries.CONDITION_SERIALIZERS.
 */
public record TetraWearFeatureCondition(Feature feature) implements ICondition {
    public static final MapCodec<TetraWearFeatureCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.xmap(Feature::valueOf, Feature::name).fieldOf("feature").forGetter(TetraWearFeatureCondition::feature)
    ).apply(instance, TetraWearFeatureCondition::new));

    @Override
    public boolean test(IContext context) {
        if (feature == Feature.facingStealth) {
            return ConfigHandler.server.facingBasedStealth.get();
        }
        return true;
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }

    public enum Feature {
        facingStealth
    }
}
