package se.mickelus.tetrawear.trim;

import java.util.Arrays;
import java.util.Objects;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import se.mickelus.tetrawear.item.ModularArmor;

public class TrimHelper {
    public static void setTrim(RegistryAccess registry, ItemStack itemStack, ArmorTrim trim) {
        itemStack.set(DataComponents.TRIM, trim);
    }

    public static ArmorTrim getTrim(RegistryAccess registry, ItemStack itemStack) {
        return itemStack.get(DataComponents.TRIM);
    }

    public static boolean hasTrim(ItemStack itemStack) {
        return itemStack.has(DataComponents.TRIM);
    }

    public static void removeTrim(ItemStack itemStack) {
        itemStack.remove(DataComponents.TRIM);
    }

    public static ItemStack copyTrim(ItemStack original, ItemStack replacement) {
        if (replacement.getItem() instanceof ModularArmor item) {
            ArmorTrim trim = original.get(DataComponents.TRIM);
            if (trim != null) {
                replacement.set(DataComponents.TRIM, trim);
                Arrays.stream(item.getMajorModules(replacement))
                        .filter(Objects::nonNull)
                        .filter(module -> module.acceptsImprovement("trim"))
                        .findFirst()
                        .ifPresent(module -> module.addImprovement(replacement, "trim", 0));
            }
        }
        return replacement;
    }
}
