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
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetrawear.item.ModularArmor;

public class DyeHelper {
    private static final ResourceLocation dyeMaterialCategory = ResourceLocation.fromNamespaceAndPath("tetra", "dye/");
    private static final String dyeImprovementPrefix = "dye/";

    public static ItemStack copyDye(ItemStack original, ItemStack replacement) {
        if (replacement.getItem() instanceof ModularArmor item) {
            DyedItemColor color = original.get(DataComponents.DYED_COLOR);
            MaterialData dye = color != null ? DyeHelper.findClosestDye(color.rgb()) : null;
            if (dye != null) {
                String improvementKey = dyeImprovementPrefix + dye.key;
                Arrays.stream(item.getMajorModules(replacement)).filter(Objects::nonNull).filter(module -> module.acceptsImprovementLevel(improvementKey, 0)).findFirst().ifPresent(module -> module.addImprovement(replacement, improvementKey, 0));
            }
        }
        return replacement;
    }

    private static MaterialData findClosestDye(int color) {
        Collection<MaterialData> dyes = DataManager.instance.materialData.getDataIn(dyeMaterialCategory);
        return dyes.stream().filter(dye -> dye.key != null && dye.tints != null).min(Comparator.comparingInt(dye -> DyeHelper.colorDistanceSquared(color, dye.tints.texture))).orElse(null);
    }

    private static int colorDistanceSquared(int a, int b) {
        int dr = (a >> 16 & 0xFF) - (b >> 16 & 0xFF);
        int dg = (a >> 8 & 0xFF) - (b >> 8 & 0xFF);
        int db = (a & 0xFF) - (b & 0xFF);
        return dr * dr + dg * dg + db * db;
    }
}

