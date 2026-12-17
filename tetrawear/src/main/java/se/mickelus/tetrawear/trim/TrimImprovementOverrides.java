/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.language.I18n
 *  net.minecraft.core.RegistryAccess
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.armortrim.ArmorTrim
 *  net.minecraft.world.item.armortrim.TrimMaterial
 *  net.minecraft.world.item.armortrim.TrimPattern
 *  org.apache.commons.lang3.StringUtils
 *  se.mickelus.tetra.client.override.ImprovementOverride
 */
package se.mickelus.tetrawear.trim;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimPattern;
import org.apache.commons.lang3.StringUtils;
import se.mickelus.tetra.client.override.ImprovementOverride;
import se.mickelus.tetrawear.trim.TrimHelper;

public class TrimImprovementOverrides {
    public static void init() {
        ImprovementOverride.names.register("trim", TrimImprovementOverrides::getName);
        ImprovementOverride.descriptions.register("trim", TrimImprovementOverrides::getDescription);
    }

    static String getName(String key, int level, @Nullable ItemStack itemStack) {
        RegistryAccess registry;
        ArmorTrim trim;
        if (itemStack != null && Minecraft.getInstance().level != null && (trim = TrimHelper.getTrim(registry = Minecraft.getInstance().level.registryAccess(), itemStack)) != null) {
            String name = ((TrimMaterial)trim.material().value()).description().getString() + " " + ((TrimPattern)trim.pattern().value()).description().getString();
            return StringUtils.capitalize((String)name.toLowerCase());
        }
        return I18n.get((String)"tetra.improvement.trim.name", (Object[])new Object[0]);
    }

    static String getDescription(String key, int level, @Nullable ItemStack itemStack) {
        RegistryAccess registry;
        ArmorTrim trim;
        if (itemStack != null && Minecraft.getInstance().level != null && (trim = TrimHelper.getTrim(registry = Minecraft.getInstance().level.registryAccess(), itemStack)) != null) {
            return "Embellished with %s, made from %s".formatted(((TrimPattern)trim.pattern().value()).description().getString(), ((TrimMaterial)trim.material().value()).description().getString());
        }
        return I18n.get((String)"tetra.improvement.trim.description", (Object[])new Object[0]);
    }
}

