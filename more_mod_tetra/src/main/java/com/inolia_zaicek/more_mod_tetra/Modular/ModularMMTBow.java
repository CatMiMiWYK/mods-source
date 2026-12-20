package com.inolia_zaicek.more_mod_tetra.Modular;

import se.mickelus.mutil.network.PacketHandler;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.gui.GuiModuleOffsets;
import se.mickelus.tetra.items.modular.impl.bow.ModularBowItem;
import se.mickelus.tetra.module.SchematicRegistry;
import se.mickelus.tetra.module.schematic.RepairSchematic;

import net.minecraft.world.item.ItemStack;

/**
 * MMT 模块化弓（modular_mmt_bow）。
 *
 * <p>七期补充 S12-M1：不再手写一份 1.20 时代的 {@code BowItem + IModularItem} 旧实现，
 * 改为继承 Tetra 7.0.0 的 {@link ModularBowItem}，复用其模型链（{@code filtered_grid_texture} 按
 * {@code undrawn/draw_0/draw_1/draw_2} filter 过滤）、拉弓/发射/属性/耐久等全部实现，
 * 仅把模块槽位、GUI 偏移、初始研磨数值与初始化回调改回 MMT 自己的命名空间。</p>
 */
public class ModularMMTBow extends ModularBowItem {
    public static final String identifier = "modular_mmt_bow";

    /**
     * Tetra 本体的 {@code ModularBowItem} 构造时会把静态 {@link ModularBowItem#instance} 指向自己并在
     * {@code SchematicRegistry} 注册 {@code repair/modular_bow}；本类构造在 {@code super()} 之前（类初始化时）
     * 先抓住 Tetra 本体弓实例，构造完再把静态引用与 repair/modular_bow 还回去，避免 MMT 弓顶掉 Tetra 弓。
     * （MMT 依赖 tetra，物品注册时 Tetra 物品必然已构造。）
     */
    private static final ModularBowItem TETRA_BOW_INSTANCE = ModularBowItem.instance;

    private static final GuiModuleOffsets majorOffsets = new GuiModuleOffsets(new int[]{5, -1, 5, 18});
    private static final GuiModuleOffsets minorOffsets = new GuiModuleOffsets(new int[]{-13, -2, -22, 12, -13, 26});

    public ModularMMTBow() {
        super();
        // 槽位改回 MMT 自己的命名空间（顺序与旧实现一致：主槽 stave、string；副槽 riser）
        majorModuleKeys = new String[]{"modular_mmt_bow/stave", "modular_mmt_bow/string"};
        minorModuleKeys = new String[]{"modular_mmt_bow/riser"};
        requiredModules = new String[]{"modular_mmt_bow/string", "modular_mmt_bow/stave"};
        // 旧 MMT 弓的研磨基准（Tetra 父类构造里会按 Tetra 弓配置写成 48/32，这里改回 MMT 原值）
        updateConfig(450, 200);

        // super() 把静态 instance 与 repair/modular_bow 指到了 MMT 弓上：恢复 Tetra 本体弓
        if (TETRA_BOW_INSTANCE != null) {
            ModularBowItem.instance = TETRA_BOW_INSTANCE;
            SchematicRegistry.instance.registerSchematic(new RepairSchematic(TETRA_BOW_INSTANCE, ModularBowItem.identifier));
        }
        // MMT 弓自己的修理图（旧实现的 key）
        SchematicRegistry.instance.registerSchematic(new RepairSchematic(this, identifier));
    }

    @Override
    public void commonInit(PacketHandler packetHandler) {
        DataManager.instance.synergyData.onReload(() -> synergies = DataManager.instance.synergyData.getOrdered("modular_mmt_bow/"));
    }

    @Override
    public GuiModuleOffsets getMajorGuiOffsets(ItemStack itemStack) {
        return majorOffsets;
    }

    @Override
    public GuiModuleOffsets getMinorGuiOffsets(ItemStack itemStack) {
        return minorOffsets;
    }
}