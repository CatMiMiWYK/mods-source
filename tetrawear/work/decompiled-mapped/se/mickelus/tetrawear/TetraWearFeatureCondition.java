/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.GsonHelper
 *  net.minecraftforge.common.crafting.conditions.ICondition
 *  net.minecraftforge.common.crafting.conditions.ICondition$IContext
 *  net.minecraftforge.common.crafting.conditions.IConditionSerializer
 *  org.apache.commons.lang3.EnumUtils
 */
package se.mickelus.tetrawear;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;
import org.apache.commons.lang3.EnumUtils;
import se.mickelus.tetrawear.ConfigHandler;

public class TetraWearFeatureCondition
implements ICondition {
    Feature feature;
    public static final ResourceLocation identifier = new ResourceLocation("tetrawear", "feature");

    public TetraWearFeatureCondition(Feature feature) {
        this.feature = feature;
    }

    public ResourceLocation getID() {
        return identifier;
    }

    public boolean test(ICondition.IContext context) {
        switch (this.feature) {
            case facingStealth: {
                return (Boolean)ConfigHandler.server.facingBasedStealth.get();
            }
        }
        return true;
    }

    static enum Feature {
        facingStealth;

    }

    public static class Serializer
    implements IConditionSerializer<TetraWearFeatureCondition> {
        public static final Serializer instance = new Serializer();

        public void write(JsonObject json, TetraWearFeatureCondition value) {
            json.addProperty("feature", value.feature.name());
        }

        public TetraWearFeatureCondition read(JsonObject json) {
            return new TetraWearFeatureCondition((Feature)EnumUtils.getEnum(Feature.class, (String)GsonHelper.getAsString((JsonObject)json, (String)"feature"), null));
        }

        public ResourceLocation getID() {
            return identifier;
        }
    }
}

