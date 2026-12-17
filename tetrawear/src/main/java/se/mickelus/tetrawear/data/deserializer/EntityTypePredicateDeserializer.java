package se.mickelus.tetrawear.data.deserializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.serialization.JsonOps;
import java.lang.reflect.Type;
import net.minecraft.advancements.critereon.EntityTypePredicate;

public class EntityTypePredicateDeserializer implements JsonDeserializer<EntityTypePredicate> {
    @Override
    public EntityTypePredicate deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        // 1.21.1 predicates are codec based, the previous JsonObject based factory methods are gone
        return EntityTypePredicate.CODEC.parse(JsonOps.INSTANCE, json).result().orElse(null);
    }
}
