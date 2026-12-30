package com.sswltzz.tetracompat.mixin;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Restores the 1.20.1 conditional-application behaviour: compat mixins are only applied when
 * the corresponding optional mod is present. NeoForge 21.1 replaces the old Forge
 * {@code FMLLoader}/{@code LoadingModList} entry point with {@code ModList.get()}; if the mod
 * list is not ready yet we fail open so behaviour matches the previous unconditional setup.
 */
public final class TetraCompatMixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.contains(".alexscaves.")) {
            return isLoaded("alexscaves") || isLoaded("alexscavesup");
        }
        if (mixinClassName.contains(".ftbultimine.")) {
            return isLoaded("ftbultimine");
        }
        if (mixinClassName.endsWith(".tetra.ToolActionHelperMixin")) {
            return isLoaded("exdeorum");
        }
        return true;
    }

    private static boolean isLoaded(String modId) {
        try {
            net.neoforged.fml.ModList modList = net.neoforged.fml.ModList.get();
            if (modList == null) {
                return true;
            }
            return modList.isLoaded(modId);
        } catch (Throwable ignored) {
            return true;
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
