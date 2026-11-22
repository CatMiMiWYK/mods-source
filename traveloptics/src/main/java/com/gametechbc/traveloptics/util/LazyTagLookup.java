package com.gametechbc.traveloptics.util;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;

/**
 * Minimal replacement for cataclysm's LazyTagLookup, which was removed in the 1.21 builds.
 * Tag membership is resolved through the holder itself, so no cached tag set is needed.
 */
public final class LazyTagLookup<T> {
   private final TagKey<T> tag;

   private LazyTagLookup(Registry<T> registry, TagKey<T> tag) {
      this.tag = tag;
   }

   public static <T> LazyTagLookup<T> create(Registry<T> registry, TagKey<T> tag) {
      return new LazyTagLookup<>(registry, tag);
   }

   public boolean contains(Holder<T> holder) {
      return holder.is(this.tag);
   }
}
