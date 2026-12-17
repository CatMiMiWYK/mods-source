/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.item.ArmorItem$Type
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.api.distmarker.OnlyIn
 *  net.neoforged.neoforge.registries.DeferredHolder
 *  org.jetbrains.annotations.Nullable
 *  se.mickelus.tetra.gui.GuiModuleOffsets
 *  se.mickelus.tetra.items.modular.IModularItem
 *  se.mickelus.tetra.module.SchematicRegistry
 *  se.mickelus.tetra.module.schematic.RepairSchematic
 *  se.mickelus.tetra.module.schematic.UpgradeSchematic
 *  se.mickelus.tetra.properties.AttributeHelper
 */
package se.mickelus.tetrawear.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;
import se.mickelus.tetra.gui.GuiModuleOffsets;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.SchematicRegistry;
import se.mickelus.tetra.module.schematic.RepairSchematic;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;
import se.mickelus.tetra.properties.AttributeHelper;
import se.mickelus.tetrawear.item.ModularArmor;
import se.mickelus.tetrawear.trim.ApplyTrimSchematic;

public class ModularHelmetArmor
extends ModularArmor {
    public static final String identifier = "modular_helmet";
    public static final String liningKey = "helmet/lining";
    public static final String coverKey = "helmet/cover";
    public static final String attachmentKey = "helmet/attachment";
    public static DeferredHolder<Item, ModularHelmetArmor> instance;
    private static final GuiModuleOffsets moduleOffsets;

    public ModularHelmetArmor() {
        super(ArmorItem.Type.HELMET, new Item.Properties().stacksTo(1).fireResistant());
        this.majorModuleKeys = new String[]{liningKey, coverKey, attachmentKey};
        this.minorModuleKeys = new String[0];
        this.requiredModules = new String[]{liningKey};
        SchematicRegistry.instance.registerSchematic((UpgradeSchematic)new RepairSchematic((IModularItem)this, identifier));
        SchematicRegistry.instance.registerSchematic((UpgradeSchematic)new ApplyTrimSchematic(this, identifier, coverKey));
    }

    public void updateConfig(int honeBase, int honeIntegrityMultiplier) {
        this.honeBase = honeBase;
        this.honeIntegrityMultiplier = honeIntegrityMultiplier;
    }

    @Nullable
    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        return null;
    }

    @OnlyIn(value=Dist.CLIENT)
    public GuiModuleOffsets getMajorGuiOffsets(ItemStack itemStack) {
        return moduleOffsets;
    }

    static {
        moduleOffsets = new GuiModuleOffsets(new int[]{4, 0, 4, 18, -14, 0});
    }
}

