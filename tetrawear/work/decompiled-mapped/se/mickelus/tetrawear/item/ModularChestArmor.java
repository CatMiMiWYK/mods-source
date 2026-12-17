/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.item.ArmorItem$Type
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.registries.RegistryObject
 *  org.jetbrains.annotations.Nullable
 *  se.mickelus.tetra.items.modular.IModularItem
 *  se.mickelus.tetra.module.SchematicRegistry
 *  se.mickelus.tetra.module.schematic.RepairSchematic
 *  se.mickelus.tetra.module.schematic.UpgradeSchematic
 *  se.mickelus.tetra.properties.AttributeHelper
 */
package se.mickelus.tetrawear.item;

import java.util.Map;
import java.util.UUID;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.SchematicRegistry;
import se.mickelus.tetra.module.schematic.RepairSchematic;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;
import se.mickelus.tetra.properties.AttributeHelper;
import se.mickelus.tetrawear.ArmorItemEffect;
import se.mickelus.tetrawear.item.ModularArmor;
import se.mickelus.tetrawear.trim.ApplyTrimSchematic;

public class ModularChestArmor
extends ModularArmor {
    public static final String identifier = "modular_chest";
    public static final String innerKey = "chest/inner";
    public static final String outerKey = "chest/outer";
    public static final String armsKey = "chest/arms";
    private static final Map<String, UUID> attributeIdMap = ModularArmor.initAttributeMap("9F3D476D-C118-4544-8365-64846904B48E");
    public static RegistryObject<ModularChestArmor> instance;

    public ModularChestArmor() {
        super(ArmorItem.Type.CHESTPLATE, new Item.Properties().stacksTo(1).fireResistant());
        this.majorModuleKeys = new String[]{innerKey, outerKey, armsKey};
        this.minorModuleKeys = new String[0];
        this.requiredModules = new String[]{innerKey};
        SchematicRegistry.instance.registerSchematic((UpgradeSchematic)new RepairSchematic((IModularItem)this, identifier));
        SchematicRegistry.instance.registerSchematic((UpgradeSchematic)new ApplyTrimSchematic(this, identifier, outerKey));
    }

    public void updateConfig(int honeBase, int honeIntegrityMultiplier) {
        this.honeBase = honeBase;
        this.honeIntegrityMultiplier = honeIntegrityMultiplier;
    }

    @Nullable
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return null;
    }

    public boolean canElytraFly(ItemStack itemStack, LivingEntity entity) {
        return this.getEffectLevel(itemStack, ArmorItemEffect.elytra) > 0;
    }

    public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
        if (!entity.level().isClientSide && (flightTicks + 1) % 20 == 0) {
            stack.hurtAndBreak(1, entity, e -> e.broadcastBreakEvent(EquipmentSlot.CHEST));
        }
        return true;
    }

    @Override
    protected UUID getAttributeId(Attribute attribute, AttributeModifier.Operation operation) {
        return attributeIdMap.computeIfAbsent(AttributeHelper.getAttributeKey((Attribute)attribute, (AttributeModifier.Operation)operation), k -> Mth.createInsecureUUID());
    }
}

