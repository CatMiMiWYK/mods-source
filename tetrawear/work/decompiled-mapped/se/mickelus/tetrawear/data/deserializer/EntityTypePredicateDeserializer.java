/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonDeserializationContext
 *  com.google.gson.JsonDeserializer
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonParseException
 *  net.minecraft.advancements.critereon.EntityTypePredicate
 */
package se.mickelus.tetrawear.data.deserializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.minecraft.advancements.critereon.EntityTypePredicate;

public class EntityTypePredicateDeserializer
implements JsonDeserializer<EntityTypePredicate> {
    public EntityTypePredicate deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        return EntityTypePredicate.fromJson((JsonElement)json);
    }
}

