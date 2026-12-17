package se.mickelus.tetra.data.predicate;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import se.mickelus.tetra.util.RegistryHelper;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@ParametersAreNonnullByDefault
public class SimpleItemPredicate implements TetraItemPredicate {
    private static final Logger logger = LogManager.getLogger();

    private final Set<Item> items;
    @Nullable
    private final TagKey<Item> tag;

    public SimpleItemPredicate(Collection<ResourceLocation> itemIds, @Nullable ResourceLocation tagId) {
        this.items = new HashSet<>();
        itemIds.stream()
                .map(itemId -> {
                    Item item = RegistryHelper.get(BuiltInRegistries.ITEM, itemId);
                    // 1.21.1 移植修复：物品 id 解析失败会被静默丢弃，此处输出 WARN 便于定位材料条件失效的来源
                    if (item == null) {
                        logger.warn("SimpleItemPredicate: unknown item id '{}', it will be ignored", itemId);
                    }
                    return item;
                })
                .filter(item -> item != null)
                .forEach(items::add);
        this.tag = tagId != null ? ItemTags.create(tagId) : null;
    }

    @Override
    public boolean matches(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return false;
        }

        // 1.21.1 移植修复（经用户授权）：空条件不再视为“匹配一切”。
        // 原逻辑在 items 为空且 tag 为 null 时返回 true，会让任意物品通过材料判定，
        // 导致工作台图纸合成部件（如刀身）时可用任意物品充数。
        if (items.isEmpty() && tag == null) {
            return false;
        }

        if (!items.isEmpty() && !items.contains(itemStack.getItem())) {
            return false;
        }

        return tag == null || itemStack.is(tag);
    }
}
