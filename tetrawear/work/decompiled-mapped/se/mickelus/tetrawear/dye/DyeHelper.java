/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.item.DyeableLeatherItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  se.mickelus.tetra.data.DataManager
 *  se.mickelus.tetra.module.data.MaterialData
 */
package se.mickelus.tetrawear.dye;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetrawear.item.ModularArmor;

public class DyeHelper {
    private static final ResourceLocation dyeMaterialCategory = new ResourceLocation("tetra", "dye/");
    private static final String dyeImprovementPrefix = "dye/";

    public static ItemStack copyDye(ItemStack original, ItemStack replacement) {
        Item item = replacement.getItem();
        if (item instanceof ModularArmor) {
            MaterialData dye;
            DyeableLeatherItem leather;
            ModularArmor item2 = (ModularArmor)item;
            item = original.getItem();
            if (item instanceof DyeableLeatherItem && (leather = (DyeableLeatherItem)item).hasCustomColor(original) && (dye = DyeHelper.findClosestDye(leather.getColor(original))) != null) {
                String improvementKey = dyeImprovementPrefix + dye.key;
                Arrays.stream(item2.getMajorModules(replacement)).filter(Objects::nonNull).filter(module -> module.acceptsImprovementLevel(improvementKey, 0)).findFirst().ifPresent(module -> module.addImprovement(replacement, improvementKey, 0));
            }
        }
        return replacement;
    }

    private static MaterialData findClosestDye(int color) {
        Collection dyes = DataManager.instance.materialData.getDataIn(dyeMaterialCategory);
        return dyes.stream().filter(dye -> dye.key != null && dye.tints != null).min(Comparator.comparingInt(dye -> DyeHelper.colorDistanceSquared(color, dye.tints.texture))).orElse(null);
    }

    private static int colorDistanceSquared(int a, int b) {
        int dr = (a >> 16 & 0xFF) - (b >> 16 & 0xFF);
        int dg = (a >> 8 & 0xFF) - (b >> 8 & 0xFF);
        int db = (a & 0xFF) - (b & 0xFF);
        return dr * dr + dg * dg + db * db;
    }
}

