package com.inolia_zaicek.more_mod_tetra.Util;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.fml.ModList;

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * 1.21.1 兼容工具：Alex's Caves 在本包里以 alexscavesup（modId alexscavesup）的形式安装，
 * 原版 modId alexscaves 并不存在。
 * 这里把「模组是否加载」与「状态效果查找」统一成同时兼容两个 modId，查找失败返回 null 而不是 orElseThrow。
 */
public final class MMTCompat {
    private MMTCompat() {
    }

    /** alexscavesup 或 alexscaves 任一在即视为 Alex's Caves 存在。 */
    public static boolean isAlexscaves() {
        return ModList.get().isLoaded("alexscavesup") || ModList.get().isLoaded("alexscaves");
    }

    /**
     * 按 alexscavesup -> alexscaves 的顺序查找状态效果，都查不到返回 null（不抛异常）。
     */
    @Nullable
    public static Holder<MobEffect> alexscavesEffect(String id) {
        Optional<Holder.Reference<MobEffect>> holder = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexscavesup", id));
        if (holder.isEmpty()) {
            holder = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("alexscaves", id));
        }
        return holder.map(h -> (Holder<MobEffect>) h).orElse(null);
    }
}