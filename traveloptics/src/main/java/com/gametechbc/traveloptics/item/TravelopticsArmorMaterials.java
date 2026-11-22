package com.gametechbc.traveloptics.item;

import net.minecraft.resources.ResourceLocation;

import com.gametechbc.spelllib.init.GSLAttributeRegistry;
import com.gametechbc.traveloptics.api.item.armor.ArmorAttributeEntry;
import com.gametechbc.traveloptics.api.item.armor.TravelopticsArmorMaterial;
import com.gametechbc.traveloptics.config.ArmorConfig;
import com.gametechbc.traveloptics.config.ConfigDefaults;
import com.gametechbc.traveloptics.init.TravelopticsAttributes;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.LazyLoadedValue;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public enum TravelopticsArmorMaterials implements TravelopticsArmorMaterial {
   ABYSSAL_HIDE(
      "abyssal_hide",
      80,
      abyssalHideArmorMap(),
      15,
      SoundEvents.ARMOR_EQUIP_LEATHER,
      ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.abyssalHideArmorToughness).floatValue(),
      0.05F,
      () -> Ingredient.of(new ItemLike[]{(ItemLike)TravelopticsItems.ABYSSAL_SPELLWEAVE_INGOT.get()}),
      List.of(
         ArmorAttributeEntry.addToAll(AttributeRegistry.MAX_MANA, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "max_mana"), 150.0, Operation.ADD_VALUE)),
         ArmorAttributeEntry.addToAll(
            AttributeRegistry.ELDRITCH_SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "eldritch_power"), 0.1, Operation.ADD_MULTIPLIED_BASE)
         ),
         ArmorAttributeEntry.addToAll(AttributeRegistry.ENDER_SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "ender_power"), 0.05, Operation.ADD_MULTIPLIED_BASE)),
         ArmorAttributeEntry.addToAll(AttributeRegistry.SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "spell_power"), 0.05, Operation.ADD_MULTIPLIED_BASE)),
         ArmorAttributeEntry.addToPiece(
            GSLAttributeRegistry.SPELL_CRIT_CHANCE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "spell_crit_rate"), 0.05, Operation.ADD_MULTIPLIED_BASE), 1, 4
         ),
         ArmorAttributeEntry.addToPiece(
            GSLAttributeRegistry.SPELL_CRIT_DAMAGE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "spell_crit_damage"), 0.1, Operation.ADD_MULTIPLIED_BASE), 2, 3
         )
      )
   ),
   PRIMORDIAL_CREST(
      "primordial_crest",
      40,
      primordialCrestArmorMap(),
      15,
      SoundEvents.ARMOR_EQUIP_NETHERITE,
      ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.primordialCrestArmorToughness).floatValue(),
      0.0F,
      () -> Ingredient.of(new ItemLike[]{(ItemLike)ACItemRegistry.HEAVY_BONE.get()}),
      List.of(
         ArmorAttributeEntry.addToAll(AttributeRegistry.MAX_MANA, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "max_mana"), 125.0, Operation.ADD_VALUE)),
         ArmorAttributeEntry.addToAll(
            AttributeRegistry.NATURE_SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "nature_power"), 0.1, Operation.ADD_MULTIPLIED_BASE)
         ),
         ArmorAttributeEntry.addToAll(AttributeRegistry.SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "spell_power_power"), 0.05, Operation.ADD_MULTIPLIED_BASE))
      )
   ),
   TECTONIC_CREST(
      "tectonic_crest",
      80,
      tectonicCrestArmorMap(),
      15,
      SoundEvents.ARMOR_EQUIP_NETHERITE,
      ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.tectonicCrestArmorToughness).floatValue(),
      0.15F,
      () -> Ingredient.of(new ItemLike[]{(ItemLike)TravelopticsItems.TECTONIC_INGOT.get()}),
      List.of(
         ArmorAttributeEntry.addToAll(AttributeRegistry.MAX_MANA, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "max_mana"), 150.0, Operation.ADD_VALUE)),
         ArmorAttributeEntry.addToAll(AttributeRegistry.FIRE_SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "fire_power"), 0.1, Operation.ADD_MULTIPLIED_BASE)),
         ArmorAttributeEntry.addToAll(
            AttributeRegistry.NATURE_SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "nature_power"), 0.05, Operation.ADD_MULTIPLIED_BASE)
         ),
         ArmorAttributeEntry.addToAll(AttributeRegistry.SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "spell_power"), 0.05, Operation.ADD_MULTIPLIED_BASE)),
         ArmorAttributeEntry.addToAll(GSLAttributeRegistry.SPELL_DAMAGE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "spell_damage"), 0.025, Operation.ADD_MULTIPLIED_BASE))
      )
   ),
   CURSED_WRAITHGUARD(
      "cursed_wraithguard",
      80,
      cursedWraithguardArmorMap(),
      15,
      SoundEvents.ARMOR_EQUIP_NETHERITE,
      ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.cursedWraithguardArmorToughness).floatValue(),
      0.05F,
      () -> Ingredient.of(new ItemLike[]{(ItemLike)ModItems.CURSIUM_INGOT.get()}),
      List.of(
         ArmorAttributeEntry.addToAll(AttributeRegistry.MAX_MANA, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "max_mana"), 150.0, Operation.ADD_VALUE)),
         ArmorAttributeEntry.addToAll(AttributeRegistry.ICE_SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "ice_power"), 0.1, Operation.ADD_MULTIPLIED_BASE)),
         ArmorAttributeEntry.addToAll(
            AttributeRegistry.ELDRITCH_SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "eldritch_power"), 0.05, Operation.ADD_MULTIPLIED_BASE)
         ),
         ArmorAttributeEntry.addToAll(AttributeRegistry.SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "spell_power"), 0.05, Operation.ADD_MULTIPLIED_BASE)),
         ArmorAttributeEntry.addToAll(
            GSLAttributeRegistry.MAGIC_PROJECTILE_DAMAGE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "magic_projectile_damage"), 0.025, Operation.ADD_MULTIPLIED_BASE)
         )
      )
   ),
   DEEPLING_MAGE(
      "deepling_mage",
      38,
      deeplingMageArmorMap(),
      15,
      SoundEvents.ARMOR_EQUIP_LEATHER,
      ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.deeplingMageArmorToughness).floatValue(),
      0.0F,
      () -> Ingredient.of(new ItemLike[]{(ItemLike)ItemRegistry.MAGIC_CLOTH.get()}),
      List.of(
         ArmorAttributeEntry.addToAll(AttributeRegistry.MAX_MANA, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "max_mana"), 125.0, Operation.ADD_VALUE)),
         ArmorAttributeEntry.addToAll(
            TravelopticsAttributes.AQUA_SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua_power"), 0.1, Operation.ADD_MULTIPLIED_BASE)
         ),
         ArmorAttributeEntry.addToAll(AttributeRegistry.SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "base_power"), 0.05, Operation.ADD_MULTIPLIED_BASE)),
         ArmorAttributeEntry.addToAll(
            GSLAttributeRegistry.ELEMENTAL_PERMEABILITY, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "elemental_permeability"), 0.025, Operation.ADD_MULTIPLIED_BASE)
         )
      )
   ),
   MECHANIZED_EXOSKELETON(
      "mechanized_exoskeleton",
      80,
      mechanizedExoskeletonArmorMap(),
      15,
      SoundEvents.ARMOR_EQUIP_NETHERITE,
      ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.mechanizedExoskeletonArmorToughness).floatValue(),
      0.1F,
      () -> Ingredient.of(new ItemLike[]{(ItemLike)ModItems.WITHERITE_INGOT.get()}),
      List.of(
         ArmorAttributeEntry.addToAll(AttributeRegistry.MAX_MANA, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "max_mana"), 150.0, Operation.ADD_VALUE)),
         ArmorAttributeEntry.addToAll(
            AttributeRegistry.LIGHTNING_SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "lightning_power"), 0.15, Operation.ADD_MULTIPLIED_BASE)
         ),
         ArmorAttributeEntry.addToAll(AttributeRegistry.SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "spell_power"), 0.05, Operation.ADD_MULTIPLIED_BASE)),
         ArmorAttributeEntry.addToAll(Attributes.MOVEMENT_SPEED, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "movement_speed"), 0.05, Operation.ADD_MULTIPLIED_BASE))
      )
   ),
   FORLORN_HARBINGER(
      "forlorn_harbinger",
      80,
      forlornHarbingerArmorMap(),
      15,
      SoundEvents.ARMOR_EQUIP_LEATHER,
      ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.forlornHarbingerArmorToughness).floatValue(),
      0.05F,
      () -> Ingredient.of(new ItemLike[]{(ItemLike)TravelopticsItems.DARKNESS_CLOTH.get()}),
      List.of(
         ArmorAttributeEntry.addToAll(AttributeRegistry.MAX_MANA, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "max_mana"), 150.0, Operation.ADD_VALUE)),
         ArmorAttributeEntry.addToAll(AttributeRegistry.BLOOD_SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "blood_power"), 0.1, Operation.ADD_MULTIPLIED_BASE)),
         ArmorAttributeEntry.addToAll(
            AttributeRegistry.ELDRITCH_SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "eldritch_power"), 0.05, Operation.ADD_MULTIPLIED_BASE)
         ),
         ArmorAttributeEntry.addToPiece(
            GSLAttributeRegistry.SPELL_CRIT_CHANCE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "spell_crit_rate"), 0.025, Operation.ADD_MULTIPLIED_BASE), 1, 4
         ),
         ArmorAttributeEntry.addToPiece(
            GSLAttributeRegistry.SPELL_CRIT_DAMAGE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "spell_crit_damage"), 0.2, Operation.ADD_MULTIPLIED_BASE), 2, 3
         )
      )
   ),
   RIPTIDE_SOVEREIGN(
      "riptide_sovereign",
      80,
      riptideSovereignArmorMap(),
      15,
      SoundEvents.ARMOR_EQUIP_IRON,
      ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.riptideSovereignArmorToughness).floatValue(),
      0.05F,
      () -> Ingredient.of(new ItemLike[]{(ItemLike)ModItems.LACRIMA.get()}),
      List.of(
         ArmorAttributeEntry.addToAll(AttributeRegistry.MAX_MANA, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "max_mana"), 150.0, Operation.ADD_VALUE)),
         ArmorAttributeEntry.addToAll(
            TravelopticsAttributes.AQUA_SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua_power"), 0.1, Operation.ADD_MULTIPLIED_BASE)
         ),
         ArmorAttributeEntry.addToAll(
            AttributeRegistry.LIGHTNING_SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "lightning_power"), 0.05, Operation.ADD_MULTIPLIED_BASE)
         ),
         ArmorAttributeEntry.addToAll(AttributeRegistry.SPELL_POWER, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "spell_power"), 0.05, Operation.ADD_MULTIPLIED_BASE)),
         ArmorAttributeEntry.addToAll(
            GSLAttributeRegistry.ELEMENTAL_PERMEABILITY, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("traveloptics", "elemental_permeability"), 0.05, Operation.ADD_MULTIPLIED_BASE)
         )
      )
   );

   private static final int[] HEALTH_PER_SLOT = new int[]{13, 15, 16, 11};
   private final String name;
   private final int durabilityMultiplier;
   private final EnumMap<Type, Integer> protectionFunctionForType;
   private final int enchantmentValue;
   private final Holder<SoundEvent> sound;
   private final float toughness;
   private final float knockbackResistance;
   private final LazyLoadedValue<Ingredient> repairIngredient;
   private final List<ArmorAttributeEntry> additionalAttributes;
   private static final EnumMap<Type, Integer> HEALTH_FUNCTION_FOR_TYPE = (EnumMap<Type, Integer>)Util.make(new EnumMap(Type.class), p_266653_ -> {
      p_266653_.put(Type.BOOTS, 13);
      p_266653_.put(Type.LEGGINGS, 15);
      p_266653_.put(Type.CHESTPLATE, 16);
      p_266653_.put(Type.HELMET, 11);
   });

   private TravelopticsArmorMaterials(
      String pName,
      int pDurabilityMultiplier,
      EnumMap<Type, Integer> protectionMap,
      int pEnchantmentValue,
      Holder<SoundEvent> pSound,
      float pToughness,
      float pKnockbackResistance,
      Supplier<Ingredient> pRepairIngredient,
      List<ArmorAttributeEntry> additionalAttributes
   ) {
      this.name = pName;
      this.durabilityMultiplier = pDurabilityMultiplier;
      this.protectionFunctionForType = protectionMap;
      this.enchantmentValue = pEnchantmentValue;
      this.sound = pSound;
      this.toughness = pToughness;
      this.knockbackResistance = pKnockbackResistance;
      this.repairIngredient = new LazyLoadedValue(pRepairIngredient);
      this.additionalAttributes = additionalAttributes;
   }

   public static EnumMap<Type, Integer> createArmorMap(int helmet, int chestplate, int leggings, int boots) {
      return (EnumMap<Type, Integer>)Util.make(new EnumMap(Type.class), p_266655_ -> {
         p_266655_.put(Type.BOOTS, boots);
         p_266655_.put(Type.LEGGINGS, leggings);
         p_266655_.put(Type.CHESTPLATE, chestplate);
         p_266655_.put(Type.HELMET, helmet);
      });
   }

   public static EnumMap<Type, Integer> abyssalHideArmorMap() {
      return createArmorMap(
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.abyssalHideHelmetArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.abyssalHideChestplateArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.abyssalHideLeggingsArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.abyssalHideBootsArmorValue)
      );
   }

   public static EnumMap<Type, Integer> primordialCrestArmorMap() {
      return createArmorMap(
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.primordialCrestHelmetArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.primordialCrestChestplateArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.primordialCrestLeggingsArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.primordialCrestBootsArmorValue)
      );
   }

   public static EnumMap<Type, Integer> tectonicCrestArmorMap() {
      return createArmorMap(
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.tectonicCrestHelmetArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.tectonicCrestChestplateArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.tectonicCrestLeggingsArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.tectonicCrestBootsArmorValue)
      );
   }

   public static EnumMap<Type, Integer> cursedWraithguardArmorMap() {
      return createArmorMap(
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.cursedWraithguardHelmetArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.cursedWraithguardChestplateArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.cursedWraithguardLeggingsArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.cursedWraithguardBootsArmorValue)
      );
   }

   public static EnumMap<Type, Integer> mechanizedExoskeletonArmorMap() {
      return createArmorMap(
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.mechanizedExoskeletonHelmetArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.mechanizedExoskeletonChestplateArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.mechanizedExoskeletonLeggingsArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.mechanizedExoskeletonBootsArmorValue)
      );
   }

   public static EnumMap<Type, Integer> deeplingMageArmorMap() {
      return createArmorMap(
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.deeplingMageHelmetArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.deeplingMageChestplateArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.deeplingMageLeggingsArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.deeplingMageBootsArmorValue)
      );
   }

   public static EnumMap<Type, Integer> forlornHarbingerArmorMap() {
      return createArmorMap(
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.forlornHarbingerHelmetArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.forlornHarbingerChestplateArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.forlornHarbingerLeggingsArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.forlornHarbingerBootsArmorValue)
      );
   }

   public static EnumMap<Type, Integer> riptideSovereignArmorMap() {
      return createArmorMap(
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.riptideSovereignHelmetArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.riptideSovereignChestplateArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.riptideSovereignLeggingsArmorValue),
         ConfigDefaults.get(ArmorConfig.ARMOR_SPEC, ArmorConfig.riptideSovereignBootsArmorValue)
      );
   }

   public int getDurabilityForSlot(EquipmentSlot pSlot) {
      return HEALTH_PER_SLOT[pSlot.getIndex()] * this.durabilityMultiplier;
   }

   public int getDurabilityForType(Type p_266745_) {
      return HEALTH_FUNCTION_FOR_TYPE.get(p_266745_) * this.durabilityMultiplier;
   }

   public int getDefenseForType(Type p_266752_) {
      return this.protectionFunctionForType.get(p_266752_);
   }

   public int getEnchantmentValue() {
      return this.enchantmentValue;
   }

   public Holder<SoundEvent> getEquipSound() {
      return this.sound;
   }

   public Ingredient getRepairIngredient() {
      return (Ingredient)this.repairIngredient.get();
   }

   public String getName() {
      return this.name;
   }

   public float getToughness() {
      return this.toughness;
   }

   @Override
   public List<ArmorAttributeEntry> getAdditionalAttributes() {
      return this.additionalAttributes;
   }

   public float getKnockbackResistance() {
      return this.knockbackResistance;
   }

   private Holder<ArmorMaterial> holder;

   @Override
   public Holder<ArmorMaterial> asHolder() {
      if (this.holder == null) {
         this.holder = Holder.direct(
            new ArmorMaterial(
               new EnumMap<>(this.protectionFunctionForType),
               this.enchantmentValue,
               this.sound,
               this::getRepairIngredient,
               List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("traveloptics", this.name))),
               this.toughness,
               this.knockbackResistance
            )
         );
      }

      return this.holder;
   }
}
