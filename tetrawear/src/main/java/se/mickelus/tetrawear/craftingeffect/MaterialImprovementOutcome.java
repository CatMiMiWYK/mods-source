package se.mickelus.tetrawear.craftingeffect;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;
import se.mickelus.mutil.util.CastOptional;
import se.mickelus.tetra.craftingeffect.outcome.CraftingEffectOutcome;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.ItemModuleMajor;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;

import java.util.Map;

/**
 * 1.20 tetra 的 outcome 类型，7.0.0 中已移除。语义为：取目标槽位模块当前材料变体 key 的最后一段，
 * 拼到 prefix 后面得到改进 key，再按等级应用，用于按材料前缀批量生成的改进（如 lacing/fit_charge/ 下的
 * 每种纤维材料都会生成一条 lacing/fit_charge/&lt;material&gt;）。
 */
public class MaterialImprovementOutcome implements CraftingEffectOutcome {
    String prefix;
    int level;

    @Override
    public boolean apply(ResourceLocation[] unlockedEffects, ItemStack upgradedStack, String slot, boolean isReplacing, Player player,
            ItemStack[] preMaterials, Map<ItemAbility, Integer> tools, Level world, UpgradeSchematic schematic, BlockPos pos,
            BlockState blockState, boolean consumeResources, ItemStack[] postMaterials, float severity) {
        return CastOptional.cast(upgradedStack.getItem(), IModularItem.class)
                .map(item -> item.getModuleFromSlot(upgradedStack, slot))
                .flatMap(module -> CastOptional.cast(module, ItemModuleMajor.class))
                .map(module -> {
                    String variantKey = module.getVariantData(upgradedStack).key;
                    String improvementKey = prefix + variantKey.substring(variantKey.lastIndexOf('/') + 1);
                    if (module.acceptsImprovementLevel(improvementKey, level)) {
                        module.addImprovement(upgradedStack, improvementKey, level);
                        return true;
                    }
                    return false;
                })
                .orElse(false);
    }
}
