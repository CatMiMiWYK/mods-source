package se.mickelus.tetra.craftingeffect.outcome;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import se.mickelus.tetra.aspect.TetraEnchantmentHelper;
import se.mickelus.tetra.craftingeffect.StackMode;
import se.mickelus.tetra.data.deserializer.LazyEnchantment;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.ItemModuleMajor;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@ParametersAreNonnullByDefault
public class ApplyEnchantmentOutcome implements CraftingEffectOutcome {
    private static final Logger logger = LogManager.getLogger();

    // Enchantments are data driven in 1.21 and cannot be resolved while data files are parsed, so only ids are kept here.
    Map<LazyEnchantment, Integer> enchantments = new HashMap<>();
    boolean force = false;
    StackMode stacking = StackMode.max;

    @Override
    public boolean apply(ResourceLocation[] unlockedEffects, ItemStack upgradedStack, String slot, boolean isReplacing, Player player,
            ItemStack[] preMaterials,
            Map<ItemAbility, Integer> tools, Level world, UpgradeSchematic schematic, BlockPos pos, BlockState blockState, boolean consumeResources,
            ItemStack[] postMaterials, float severity) {
        if (upgradedStack.getItem() instanceof IModularItem item && item.getModuleFromSlot(upgradedStack, slot) instanceof ItemModuleMajor module) {
            HolderLookup.RegistryLookup<Enchantment> lookup = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            Map<Holder<Enchantment>, Integer> resolvedEnchantments = new LinkedHashMap<>();
            enchantments.forEach((lazyEnchantment, level) -> lazyEnchantment.resolve(lookup)
                    .ifPresentOrElse(
                            enchantment -> resolvedEnchantments.put(enchantment, level),
                            () -> logger.error("Unable to apply unknown enchantment '{}' from {}; skipping this enchantment",
                                    lazyEnchantment.id(), sourceFiles())));

            AtomicBoolean success = new AtomicBoolean(false);
            resolvedEnchantments.entrySet().stream()
                    .filter(entry -> acceptsEnchantment(upgradedStack, module,
                            EnchantmentHelper.getEnchantmentsForCrafting(upgradedStack).keySet(),
                            entry.getKey(), entry.getValue()))
                    .forEach(entry -> {
                        int level = entry.getValue();
                        Holder<Enchantment> enchantmentHolder = entry.getKey();
                        if (stacksEnchantment(upgradedStack, module, enchantmentHolder.value(), level)) {
                            int currentLevel = getModuleEnchantmentLevel(upgradedStack, module, enchantmentHolder.value());
                            TetraEnchantmentHelper.applyEnchantment(upgradedStack, slot, enchantmentHolder, stacking.evaluate(currentLevel, level));
                        } else {
                            TetraEnchantmentHelper.applyEnchantment(upgradedStack, slot, enchantmentHolder, level);
                        }
                        success.set(true);
                    });
            return success.get();
        }
        return false;
    }

    private String sourceFiles() {
        return se.mickelus.tetra.data.DataManager.instance.craftingEffectData.getData().entrySet().stream()
                .filter(entry -> java.util.Arrays.stream(entry.getValue().getOutcomes()).anyMatch(outcome -> outcome == this))
                .map(entry -> "data/" + entry.getKey().getNamespace() + "/crafting_effects/" + entry.getKey().getPath() + ".json")
                .collect(java.util.stream.Collectors.joining(", "));
    }

    protected boolean stacksEnchantment(ItemStack itemStack, ItemModuleMajor module, Enchantment enchantment, int level) {
        int currentLevel = getModuleEnchantmentLevel(itemStack, module, enchantment);
        return currentLevel > 0 && level >= currentLevel && currentLevel < enchantment.getMaxLevel();
    }

    protected boolean acceptsEnchantment(ItemStack itemStack, ItemModuleMajor module, Collection<Holder<Enchantment>> currentEnchantments, Holder<Enchantment> enchantment,
            int level) {
        return (module.acceptsEnchantment(itemStack, enchantment, false) || force)
                && (stacksEnchantment(itemStack, module, enchantment.value(), level)
                || EnchantmentHelper.isEnchantmentCompatible(currentEnchantments, enchantment));
    }

    private int getModuleEnchantmentLevel(ItemStack itemStack, ItemModuleMajor module, Enchantment enchantment) {
        return TetraEnchantmentHelper.getEnchantmentKey(enchantment)
                .map(ResourceLocation::toString)
                .map(module.getEnchantmentsPrimitive(itemStack)::get)
                .orElse(0);
    }

}
