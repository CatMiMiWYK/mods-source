/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.cache.Cache
 *  com.google.common.cache.CacheBuilder
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  se.mickelus.tetra.module.data.EffectData
 */
package se.mickelus.tetrawear.util;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.StreamSupport;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.module.data.EffectData;
import se.mickelus.tetrawear.item.ModularArmor;

public class ArmorHelper {
    private static final Cache<Integer, EffectData> itemEffectCache = CacheBuilder.newBuilder().maximumSize(4096L).expireAfterWrite(5L, TimeUnit.SECONDS).build();

    public static boolean hasModularArmor(Player player) {
        for (ItemStack armorStack : player.getArmorSlots()) {
            if (!(armorStack.getItem() instanceof ModularArmor)) continue;
            return true;
        }
        return false;
    }

    public static EffectData getArmorEffects(LivingEntity entity) {
        try {
            return (EffectData)itemEffectCache.get((Object)entity.getId(), () -> StreamSupport.stream(entity.getArmorSlots().spliterator(), false).filter(itemStack -> itemStack.getItem() instanceof ModularArmor).map(itemStack -> ((ModularArmor)itemStack.getItem()).getEffectDataCached((ItemStack)itemStack)).reduce(new EffectData(), EffectData::merge));
        }
        catch (ExecutionException e) {
            e.printStackTrace();
            return new EffectData();
        }
    }
}

