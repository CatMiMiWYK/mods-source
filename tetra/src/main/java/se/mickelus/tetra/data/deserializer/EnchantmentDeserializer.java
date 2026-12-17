package se.mickelus.tetra.data.deserializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.lang.reflect.Type;

/**
 * Parses an enchantment id into a lazy reference. Enchantments are a data driven registry in 1.21 and the registry
 * lookup is not available during data parsing, so resolving to {@code Enchantment} is deferred until the value is used.
 */
@ParametersAreNonnullByDefault
public class EnchantmentDeserializer implements JsonDeserializer<LazyEnchantment> {
    @Override
    @Nullable
    public LazyEnchantment deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        if (json == null || json.isJsonNull()) {
            return null;
        }

        return new LazyEnchantment(ResourceLocation.parse(json.getAsString()));
    }
}
