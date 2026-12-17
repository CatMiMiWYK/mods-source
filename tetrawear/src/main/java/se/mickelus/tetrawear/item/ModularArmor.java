/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.cache.Cache
 *  com.google.common.cache.CacheBuilder
 *  com.google.common.collect.ArrayListMultimap
 *  com.google.common.collect.ImmutableList
 *  com.google.common.collect.Multimap
 *  com.google.common.collect.Multimaps
 *  javax.annotation.Nonnull
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.HumanoidModel
 *  net.minecraft.core.RegistryAccess
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ArmorItem
 *  net.minecraft.world.item.ArmorItem$Type
 *  net.minecraft.world.item.ArmorMaterial
 *  net.minecraft.world.item.ArmorMaterials
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.TooltipFlag
 *  net.minecraft.world.item.enchantment.Enchantment
 *  net.minecraft.world.level.Level
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.api.distmarker.OnlyIn
 *  net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.jetbrains.annotations.NotNull
 *  se.mickelus.tetra.ConfigHandler
 *  se.mickelus.tetra.data.DataManager
 *  se.mickelus.tetra.items.modular.IModularItem
 *  se.mickelus.tetra.module.data.EffectData
 *  se.mickelus.tetra.module.data.ItemProperties
 *  se.mickelus.tetra.module.data.SynergyData
 *  se.mickelus.tetra.module.model.IModuleModel
 *  se.mickelus.tetra.properties.AttributeHelper
 */
package se.mickelus.tetrawear.item;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Multimap;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import se.mickelus.tetra.ConfigHandler;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.ModularItemComponentHelper;
import se.mickelus.tetra.module.data.EffectData;
import se.mickelus.tetra.module.data.ItemProperties;
import se.mickelus.tetra.module.data.SynergyData;
import se.mickelus.tetra.module.model.IModuleModel;
import se.mickelus.tetra.properties.AttributeHelper;
import se.mickelus.tetrawear.ArmorItemEffect;
import se.mickelus.tetrawear.attributes.AgilityAttribute;
import se.mickelus.tetrawear.model.VoidArmorModel;
import se.mickelus.tetrawear.model.data.TrimItemModelData;
import se.mickelus.tetrawear.trim.TrimHelper;

public abstract class ModularArmor
extends ArmorItem
implements IModularItem {
    private static final Logger logger = LogManager.getLogger();
    public static final String trimImprovementKey = "trim";
    protected int honeBase = 256;
    protected int honeIntegrityMultiplier = 128;
    protected boolean canHone = true;
    protected String[] majorModuleKeys;
    protected String[] minorModuleKeys;
    protected String[] requiredModules = new String[0];
    protected int baseDurability = 0;
    protected int baseIntegrity = 0;
    protected SynergyData[] synergies = new SynergyData[0];
    private Cache<String, Multimap<Attribute, AttributeModifier>> attributeCache = CacheBuilder.newBuilder().maximumSize(1000L).expireAfterWrite(5L, TimeUnit.MINUTES).build();
    private Cache<String, EffectData> effectCache = CacheBuilder.newBuilder().maximumSize(1000L).expireAfterWrite(5L, TimeUnit.MINUTES).build();
    private Cache<String, ItemProperties> propertyCache = CacheBuilder.newBuilder().maximumSize(1000L).expireAfterWrite(5L, TimeUnit.MINUTES).build();

    public ModularArmor(ArmorItem.Type type, Item.Properties properties) {
        super(ArmorMaterials.CHAIN, type, properties.durability(1));
        DataManager.instance.moduleData.onReload(this::clearCaches);
    }

    public boolean makesPiglinsNeutral(ItemStack stack, LivingEntity wearer) {
        return this.getEffectLevel(stack, ArmorItemEffect.dazzling) > 0;
    }

    @OnlyIn(value=Dist.CLIENT)
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        super.initializeClient(consumer);
        consumer.accept(new IClientItemExtensions(){

            @NotNull
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                return new VoidArmorModel();
            }
        });
    }

    public void clearCaches() {
        logger.debug("Clearing item data caches for {}...", (Object)this);
        this.attributeCache.invalidateAll();
        this.effectCache.invalidateAll();
        this.propertyCache.invalidateAll();
    }

    public String[] getMajorModuleKeys(ItemStack itemStack) {
        return this.majorModuleKeys;
    }

    public String[] getMinorModuleKeys(ItemStack itemStack) {
        return this.minorModuleKeys;
    }

    public String[] getRequiredModules(ItemStack itemStack) {
        return this.requiredModules;
    }

    public SynergyData[] getAllSynergyData(ItemStack itemStack) {
        return this.synergies;
    }

    public int getHoneBase(ItemStack itemStack) {
        return this.honeBase;
    }

    public int getHoneIntegrityMultiplier(ItemStack itemStack) {
        return this.honeIntegrityMultiplier;
    }

    public boolean canGainHoneProgress(ItemStack itemStack) {
        return this.canHone;
    }

    public Cache<String, Multimap<Attribute, AttributeModifier>> getAttributeModifierCache() {
        return this.attributeCache;
    }

    public Cache<String, EffectData> getEffectDataCache() {
        return this.effectCache;
    }

    public Cache<String, ItemProperties> getPropertyCache() {
        return this.propertyCache;
    }

    public Item getItem() {
        return this;
    }

    public Component getName(ItemStack stack) {
        return Component.literal((String)this.getItemName(stack));
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.addAll(this.getTooltip(stack, context.level(), flag));
    }

    protected ResourceLocation getAttributeId(Attribute attribute, AttributeModifier.Operation operation) {
        if (operation == AttributeModifier.Operation.ADD_VALUE
                && (attribute == Attributes.ARMOR.value() || attribute == Attributes.ARMOR_TOUGHNESS.value()
                || attribute == Attributes.KNOCKBACK_RESISTANCE.value())) {
            return ResourceLocation.withDefaultNamespace("armor." + this.type.getName());
        }
        return ResourceLocation.fromNamespaceAndPath("tetrawear", "armor/" + this.type.getName() + "/"
                + attribute.getDescriptionId().replace(':', '_').replace('.', '_') + "/" + operation.getSerializedName());
    }

    public AttributeModifier fixIdentifier(Attribute attribute, AttributeModifier modifier) {
        return new AttributeModifier(this.getAttributeId(attribute, modifier.operation()), modifier.amount(), modifier.operation());
    }

    public Multimap<Attribute, AttributeModifier> fixIdentifiers(Multimap<Attribute, AttributeModifier> modifiers) {
        if (modifiers == null) {
            return null;
        }
        Multimap<Attribute, AttributeModifier> result = ArrayListMultimap.create();
        modifiers.forEach((attribute, modifier) -> result.put(attribute, this.fixIdentifier(attribute, modifier)));
        return result;
    }

    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(ItemStack itemStack) {
        Multimap<Attribute, AttributeModifier> attributes = AttributeHelper.merge(this.getModuleAttributes(itemStack), this.getEffectAttributes(itemStack));
        return Arrays.stream(this.getSynergyData(itemStack)).map(synergy -> synergy.attributes).filter(Objects::nonNull).reduce(attributes, AttributeHelper::merge);
    }

    public Multimap<Attribute, AttributeModifier> getEffectAttributes(ItemStack itemStack) {
        Multimap<Attribute, AttributeModifier> attributes = ArrayListMultimap.create(1, 1);
        attributes.put(AgilityAttribute.attribute.get(), new AttributeModifier(ResourceLocation.fromNamespaceAndPath("tetrawear", "base_armor_agi"), 5.0, AttributeModifier.Operation.ADD_VALUE));
        return attributes;
    }

    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack itemStack) {
        if (this.isBroken(itemStack)) {
            return AttributeHelper.emptyMap;
        }
        if (slot == this.type.getSlot()) {
            return this.getAttributeModifiersCached(itemStack);
        }
        return AttributeHelper.emptyMap;
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack itemStack) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        if (!this.isBroken(itemStack)) {
            this.getAttributeModifiersCached(itemStack).forEach((attribute, modifier) ->
                    builder.add(AttributeHelper.getHolder(attribute), modifier, EquipmentSlotGroup.bySlot(this.type.getSlot())));
        }
        return builder.build();
    }

    public int getMaxDamage(ItemStack itemStack) {
        return Optional.of(this.getPropertiesCached(itemStack)).map(properties -> Float.valueOf((float)(properties.durability + this.baseDurability) * properties.durabilityMultiplier)).map(Math::round).orElse(0);
    }

    public void setDamage(ItemStack itemStack, int damage) {
        super.setDamage(itemStack, Math.min(itemStack.getMaxDamage() - 1, damage));
    }

    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<Item> onBroken) {
        return Math.max(0, Math.min(stack.getMaxDamage() - stack.getDamageValue() - 1, amount));
    }

    public void onCraftedBy(ItemStack itemStack, Level world, Player player) {
        IModularItem.updateIdentifier(itemStack);
        ModularItemComponentHelper.sync(itemStack);
    }

    @Override
    public void verifyComponentsAfterLoad(ItemStack itemStack) {
        super.verifyComponentsAfterLoad(itemStack);
        ModularItemComponentHelper.sync(itemStack);
    }

    @Override
    public void inventoryTick(ItemStack itemStack, Level world, Entity entity, int slot, boolean selected) {
        if (!world.isClientSide) {
            ModularItemComponentHelper.sync(itemStack);
        }
        super.inventoryTick(itemStack, world, entity, slot, selected);
    }

    public void assemble(ItemStack itemStack, @Nullable Level world, float severity) {
        boolean hasTrimImprovement;
        IModularItem.super.assemble(itemStack, world, severity);
        ModularItemComponentHelper.sync(itemStack);
        if (TrimHelper.hasTrim(itemStack) && !(hasTrimImprovement = Arrays.stream(this.getMajorModules(itemStack)).filter(Objects::nonNull).map(module -> module.getImprovements(itemStack)).flatMap(Arrays::stream).anyMatch(improvement -> improvement.key.equals(trimImprovementKey)))) {
            TrimHelper.removeTrim(itemStack);
        }
    }

    public boolean isFoil(@Nonnull ItemStack itemStack) {
        return (Boolean)ConfigHandler.enableGlint.get() != false && super.isFoil(itemStack);
    }

    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged;
    }

    public boolean isBookEnchantable(ItemStack itemStack, ItemStack bookStack) {
        return false;
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack itemStack, Holder<Enchantment> enchantment) {
        return this.acceptsEnchantment(itemStack, enchantment, true);
    }

    @Override
    public boolean supportsEnchantment(ItemStack itemStack, Holder<Enchantment> enchantment) {
        return this.acceptsEnchantment(itemStack, enchantment, false);
    }

    public int getEnchantmentValue(ItemStack itemStack) {
        return this.getEnchantability(itemStack);
    }

    @OnlyIn(value=Dist.CLIENT)
    public ImmutableList<IModuleModel> getModels(ItemStack itemStack, @Nullable LivingEntity entity) {
        RegistryAccess registry;
        RegistryAccess registryAccess = registry = entity != null ? entity.level().registryAccess() : (RegistryAccess)Optional.ofNullable(Minecraft.getInstance().level).map(Level::registryAccess).orElse(null);
        if (registry != null) {
            return IModularItem.super.getModels(itemStack, entity).stream().map(model -> TrimItemModelData.TYPE.equals((Object)model.getType()) ? ((TrimItemModelData)model).resolveModel(itemStack, registry) : model).collect(Collectors.collectingAndThen(Collectors.toList(), ImmutableList::copyOf));
        }
        return IModularItem.super.getModels(itemStack, entity);
    }
}

