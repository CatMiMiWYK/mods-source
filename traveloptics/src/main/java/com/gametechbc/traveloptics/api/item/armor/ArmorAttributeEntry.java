package com.gametechbc.traveloptics.api.item.armor;

import net.minecraft.core.Holder;

import java.util.EnumSet;
import java.util.Set;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ArmorItem.Type;

public record ArmorAttributeEntry(Holder<Attribute> attribute, AttributeModifier modifier, Set<Type> pieces) {
   private static final Type[] PIECE_BY_INDEX = new Type[]{Type.HELMET, Type.CHESTPLATE, Type.LEGGINGS, Type.BOOTS};

   public static ArmorAttributeEntry addToAll(Holder<Attribute> attribute, AttributeModifier modifier) {
      return new ArmorAttributeEntry(attribute, modifier, EnumSet.allOf(Type.class));
   }

   public static ArmorAttributeEntry addToPiece(Holder<Attribute> attribute, AttributeModifier modifier, int... pieces) {
      EnumSet<Type> types = EnumSet.noneOf(Type.class);

      for (int piece : pieces) {
         types.add(PIECE_BY_INDEX[piece - 1]);
      }

      return new ArmorAttributeEntry(attribute, modifier, types);
   }

   public boolean appliesTo(Type type) {
      return this.pieces.contains(type);
   }
}
