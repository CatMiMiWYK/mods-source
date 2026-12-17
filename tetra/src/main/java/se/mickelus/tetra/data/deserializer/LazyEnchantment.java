package se.mickelus.tetra.data.deserializer;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.Optional;

/**
 * Lazy reference to an enchantment. Enchantments are a data driven registry in 1.21, so the registry lookup is not
 * available while data files are parsed. Only the id is kept at that point and resolved when the outcome is applied.
 */
@ParametersAreNonnullByDefault
public record LazyEnchantment(ResourceLocation id) {
    public LazyEnchantment {
        Objects.requireNonNull(id, "enchantment id");
    }

    public Optional<Holder.Reference<Enchantment>> resolve(HolderLookup.RegistryLookup<Enchantment> lookup) {
        return lookup.get(ResourceKey.create(Registries.ENCHANTMENT, id));
    }
}
