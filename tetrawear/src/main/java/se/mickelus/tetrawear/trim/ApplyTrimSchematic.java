/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.language.I18n
 *  net.minecraft.core.Holder
 *  net.minecraft.core.Holder$Reference
 *  net.minecraft.core.RegistryAccess
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.armortrim.ArmorTrim
 *  net.minecraft.world.item.armortrim.TrimMaterial
 *  net.minecraft.world.item.armortrim.TrimMaterials
 *  net.minecraft.world.item.armortrim.TrimPattern
 *  net.minecraft.world.item.armortrim.TrimPatterns
 *  net.neoforged.neoforge.common.ItemAbility
 *  net.neoforged.fml.loading.FMLEnvironment
 *  se.mickelus.mutil.util.CastOptional
 *  se.mickelus.tetra.advancements.ImprovementCraftCriterion
 *  se.mickelus.tetra.items.modular.IModularItem
 *  se.mickelus.tetra.module.ItemModuleMajor
 *  se.mickelus.tetra.module.data.GlyphData
 *  se.mickelus.tetra.module.schematic.OutcomePreview
 *  se.mickelus.tetra.module.schematic.SchematicType
 *  se.mickelus.tetra.module.schematic.UpgradeSchematic
 */
package se.mickelus.tetrawear.trim;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimMaterials;
import net.minecraft.world.item.armortrim.TrimPattern;
import net.minecraft.world.item.armortrim.TrimPatterns;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.fml.loading.FMLEnvironment;
import se.mickelus.mutil.util.CastOptional;
import se.mickelus.tetra.advancements.ImprovementCraftCriterion;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.ItemModuleMajor;
import se.mickelus.tetra.module.data.GlyphData;
import se.mickelus.tetra.module.schematic.OutcomePreview;
import se.mickelus.tetra.module.schematic.SchematicType;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;
import se.mickelus.tetrawear.gui.TetraWearTextures;
import se.mickelus.tetrawear.trim.TrimHelper;

public class ApplyTrimSchematic
implements UpgradeSchematic {
    private static final String localizationPrefix = "tetra/schematic/";
    private static final String key = "armor/trim";
    private static final String nameSuffix = ".name";
    private static final String descriptionSuffix = ".description";
    private static final String slotSuffix = ".slot";
    private final GlyphData glyph = new GlyphData(TetraWearTextures.glyphs, 32, 16);
    private final IModularItem item;
    private final String identifier;
    private final String slot;

    public ApplyTrimSchematic(IModularItem item, String identifier, String slot) {
        this.item = item;
        this.identifier = identifier;
        this.slot = slot;
    }

    public String getKey() {
        return "armor/trim/" + this.identifier;
    }

    public String getName() {
        return I18n.get((String)"tetra/schematic/armor/trim.name", (Object[])new Object[0]);
    }

    public String[] getSources() {
        return new String[]{"tetrawear"};
    }

    public String getDescription(ItemStack itemStack) {
        return I18n.get((String)"tetra/schematic/armor/trim.description", (Object[])new Object[0]);
    }

    public int getNumMaterialSlots() {
        return 2;
    }

    public String getSlotName(ItemStack itemStack, int index) {
        return I18n.get((String)("tetra/schematic/armor/trim.slot" + (index + 1)), (Object[])new Object[0]);
    }

    public ItemStack[] getSlotPlaceholders(ItemStack itemStack, int index) {
        if (FMLEnvironment.dist.isClient() && Minecraft.getInstance().level != null) {
            if (index == 0) {
                return (ItemStack[])Minecraft.getInstance().level.registryAccess().registryOrThrow(Registries.TRIM_PATTERN).holders().map(Holder.Reference::value).map(TrimPattern::templateItem).map(Holder::value).map(Item::getDefaultInstance).toArray(ItemStack[]::new);
            }
            if (index == 1) {
                return (ItemStack[])Minecraft.getInstance().level.registryAccess().registryOrThrow(Registries.TRIM_MATERIAL).holders().map(Holder.Reference::value).map(TrimMaterial::ingredient).map(Holder::value).map(Item::getDefaultInstance).toArray(ItemStack[]::new);
            }
        }
        return new ItemStack[0];
    }

    public int getRequiredQuantity(ItemStack itemStack, int index, ItemStack materialStack) {
        return 1;
    }

    public boolean acceptsMaterial(ItemStack itemStack, String itemSlot, int index, ItemStack materialStack) {
        RegistryAccess registry = null;
        if (FMLEnvironment.dist.isClient() && Minecraft.getInstance().level != null) {
            registry = Minecraft.getInstance().level.registryAccess();
        } else if (net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer() != null) {
            registry = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer().registryAccess();
        }
        if (registry != null) {
            if (index == 0) {
                return TrimPatterns.getFromTemplate(registry, materialStack).isPresent();
            }
            if (index == 1) {
                return TrimMaterials.getFromIngredient(registry, materialStack).isPresent();
            }
        }
        return false;
    }

    public boolean isMaterialsValid(ItemStack itemStack, String itemSlot, ItemStack[] materials) {
        if (materials.length < this.getNumMaterialSlots()) {
            return false;
        }
        for (int i = 0; i < this.getNumMaterialSlots(); ++i) {
            if (this.acceptsMaterial(itemStack, itemSlot, i, materials[i])) continue;
            return false;
        }
        return true;
    }

    public boolean isRelevant(ItemStack itemStack) {
        return this.item.getClass().isInstance(itemStack.getItem());
    }

    public boolean isApplicableForSlot(String slot, ItemStack targetStack) {
        return this.slot.equals(slot) && CastOptional.cast((Object)targetStack.getItem(), IModularItem.class).map(item -> item.getModuleFromSlot(targetStack, slot)).flatMap(module -> CastOptional.cast((Object)module, ItemModuleMajor.class)).map(module -> module.acceptsImprovementLevel("trim", 0)).orElse(false) != false;
    }

    public boolean canApplyUpgrade(Player player, ItemStack itemStack, ItemStack[] materials, String slot, Map<ItemAbility, Integer> availableTools) {
        return this.isRelevant(itemStack) && this.isApplicableForSlot(slot, itemStack)
                && materials.length >= this.getNumMaterialSlots() && !materials[0].isEmpty() && !materials[1].isEmpty()
                && TrimPatterns.getFromTemplate(player.level().registryAccess(), materials[0]).isPresent()
                && TrimMaterials.getFromIngredient(player.level().registryAccess(), materials[1]).isPresent();
    }

    public boolean isIntegrityViolation(Player player, ItemStack itemStack, ItemStack[] materials, String slot) {
        return false;
    }

    public ItemStack applyUpgrade(ItemStack itemStack, ItemStack[] materials, boolean consumeMaterials, String slot, Player player) {
        ItemStack upgradedStack = itemStack.copy();
        if (player != null && this.canApplyUpgrade(player, itemStack, materials, slot, Collections.emptyMap())) {
            CastOptional.cast((Object)itemStack.getItem(), IModularItem.class).map(item -> item.getModuleFromSlot(itemStack, slot)).flatMap(module -> CastOptional.cast((Object)module, ItemModuleMajor.class)).filter(module -> module.acceptsImprovementLevel("trim", 0)).ifPresent(module -> {
                RegistryAccess registry = player.level().registryAccess();
                Optional<Holder.Reference<TrimPattern>> trimPatternOptional = TrimPatterns.getFromTemplate(registry, materials[0]);
                Optional<Holder.Reference<TrimMaterial>> trimMaterialOptional = TrimMaterials.getFromIngredient(registry, materials[1]);
                if (trimPatternOptional.isPresent() && trimMaterialOptional.isPresent()) {
                    ArmorTrim armorTrim = new ArmorTrim(trimMaterialOptional.get(), trimPatternOptional.get());
                    TrimHelper.setTrim(registry, upgradedStack, armorTrim);
                    module.addImprovement(upgradedStack, "trim", 0);
                    if (consumeMaterials) {
                        materials[0].shrink(1);
                        materials[1].shrink(1);
                        if (player instanceof ServerPlayer) {
                            ServerPlayer serverPlayer = (ServerPlayer)player;
                            ImprovementCraftCriterion.trigger((ServerPlayer)serverPlayer, (ItemStack)itemStack, (ItemStack)upgradedStack, (String)this.getKey(), (String)slot, (String)"trim", (int)0, null, (int)-1);
                        }
                    }
                }
            });
        }
        return upgradedStack;
    }

    public boolean checkTools(ItemStack targetStack, ItemStack[] materials, Map<ItemAbility, Integer> availableTools) {
        return true;
    }

    public Map<ItemAbility, Integer> getRequiredToolLevels(ItemStack targetStack, ItemStack[] materials) {
        return Collections.emptyMap();
    }

    public SchematicType getType() {
        return SchematicType.improvement;
    }

    public GlyphData getGlyph() {
        return this.glyph;
    }

    public OutcomePreview[] getPreviews(ItemStack targetStack, String slot) {
        return new OutcomePreview[0];
    }
}

