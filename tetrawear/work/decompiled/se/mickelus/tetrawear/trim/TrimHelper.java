/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.DynamicOps
 *  net.minecraft.core.HolderLookup$Provider
 *  net.minecraft.core.RegistryAccess
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.NbtOps
 *  net.minecraft.nbt.Tag
 *  net.minecraft.resources.RegistryOps
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.armortrim.ArmorTrim
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package se.mickelus.tetrawear.trim;

import com.mojang.serialization.DynamicOps;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import se.mickelus.tetrawear.item.ModularArmor;

public class TrimHelper {
    private static final Logger logger = LogManager.getLogger();
    private static final String trimNbtKey = "Trim";

    public static void setTrim(RegistryAccess registry, ItemStack itemStack, ArmorTrim trim) {
        itemStack.m_41784_().m_128365_(trimNbtKey, (Tag)ArmorTrim.f_265985_.encodeStart((DynamicOps)RegistryOps.m_255058_((DynamicOps)NbtOps.f_128958_, (HolderLookup.Provider)registry), (Object)trim).result().orElseThrow());
    }

    public static ArmorTrim getTrim(RegistryAccess registry, ItemStack itemStack) {
        if (TrimHelper.hasTrim(itemStack)) {
            CompoundTag compoundtag = itemStack.m_41737_(trimNbtKey);
            return ArmorTrim.f_265985_.parse((DynamicOps)RegistryOps.m_255058_((DynamicOps)NbtOps.f_128958_, (HolderLookup.Provider)registry), (Object)compoundtag).resultOrPartial(arg_0 -> ((Logger)logger).error(arg_0)).orElse(null);
        }
        return null;
    }

    public static boolean hasTrim(ItemStack itemStack) {
        return itemStack.m_41783_() != null && itemStack.m_41783_().m_128441_(trimNbtKey);
    }

    public static void removeTrim(ItemStack itemStack) {
        if (itemStack.m_41783_() != null) {
            itemStack.m_41783_().m_128473_(trimNbtKey);
        }
    }

    public static ItemStack copyTrim(ItemStack original, ItemStack replacement) {
        Item item = replacement.m_41720_();
        if (item instanceof ModularArmor) {
            ModularArmor item2 = (ModularArmor)item;
            Optional.ofNullable(original.m_41737_(trimNbtKey)).ifPresent(tag -> {
                replacement.m_41784_().m_128365_(trimNbtKey, (Tag)tag.m_6426_());
                Arrays.stream(item2.getMajorModules(replacement)).filter(Objects::nonNull).filter(module -> module.acceptsImprovement("trim")).findFirst().ifPresent(module -> module.addImprovement(replacement, "trim", 0));
            });
        }
        return replacement;
    }
}

