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
        if (itemStack != null && (trim = TrimHelper.getTrim(registry = Minecraft.m_91087_().f_91073_.m_9598_(), itemStack)) != null) {
            String name = ((TrimMaterial)trim.m_266210_().m_203334_()).f_266021_().getString() + " " + ((TrimPattern)trim.m_266429_().m_203334_()).f_265850_().getString();
            return StringUtils.capitalize((String)name.toLowerCase());
        }
        return I18n.m_118938_((String)"tetra.improvement.trim.name", (Object[])new Object[0]);
    }

    static String getDescription(String key, int level, @Nullable ItemStack itemStack) {
        RegistryAccess registry;
        ArmorTrim trim;
        if (itemStack != null && (trim = TrimHelper.getTrim(registry = Minecraft.m_91087_().f_91073_.m_9598_(), itemStack)) != null) {
            return "Embellished with %s, made from %s".formatted(((TrimPattern)trim.m_266429_().m_203334_()).f_265850_().getString(), ((TrimMaterial)trim.m_266210_().m_203334_()).f_266021_().getString());
        }
        return I18n.m_118938_((String)"tetra.improvement.trim.description", (Object[])new Object[0]);
    }
}

