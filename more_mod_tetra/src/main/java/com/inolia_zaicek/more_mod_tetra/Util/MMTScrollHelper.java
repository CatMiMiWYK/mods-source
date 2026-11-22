package com.inolia_zaicek.more_mod_tetra.Util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@ParametersAreNonnullByDefault
public class MMTScrollHelper {
   private static final Codec<MMTScrollHelper> codec = RecordCodecBuilder.create(
      instance -> instance.group(
               Codec.STRING.fieldOf("key").forGetter(i -> i.key),
               Codec.STRING.optionalFieldOf("details").forGetter(i -> Optional.ofNullable(i.details)),
               Codec.BOOL.fieldOf("intricate").forGetter(i -> i.isIntricate),
               Codec.INT.fieldOf("material").forGetter(i -> i.material),
               MMTCustomHexCodec.instance.fieldOf("ribbon").forGetter(i -> i.ribbon),
               Codec.INT.listOf().optionalFieldOf("glyphs", Collections.emptyList()).forGetter(i -> i.glyphs),
               ResourceLocation.CODEC.listOf().optionalFieldOf("schematics", Collections.emptyList()).forGetter(i -> i.schematics),
               ResourceLocation.CODEC.listOf().optionalFieldOf("effects", Collections.emptyList()).forGetter(i -> i.craftingEffects)
            )
            .apply(instance, MMTScrollHelper::new)
   );
   public String key;
   public String details;
   public boolean isIntricate;
   public int material = 0;
   public int ribbon = 16777215;
   public List<Integer> glyphs = Collections.emptyList();
   public List<ResourceLocation> schematics = Collections.emptyList();
   public List<ResourceLocation> craftingEffects = Collections.emptyList();

   public MMTScrollHelper() {
      this.key = "unknown";
   }

   public MMTScrollHelper(
      String name,
      Optional<String> details,
      boolean isIntricate,
      int material,
      int ribbon,
      List<Integer> glyphs,
      List<ResourceLocation> schematics,
      List<ResourceLocation> craftingEffects
   ) {
      this.key = name;
      this.details = details.orElse(null);
      this.isIntricate = isIntricate;
      this.material = material;
      this.ribbon = ribbon;
      this.glyphs = glyphs;
      if (!schematics.isEmpty()) {
         this.schematics = schematics;
      }

      if (!craftingEffects.isEmpty()) {
         this.craftingEffects = craftingEffects;
      }
   }

   public static CompoundTag write(MMTScrollHelper[] data, CompoundTag tag) {
      ListTag list = new ListTag();
      for (MMTScrollHelper scroll : data) {
         codec.encodeStart(NbtOps.INSTANCE, scroll).result().ifPresent(list::add);
      }
      tag.put("data", list);
      return tag;
   }

   public void write(ItemStack itemStack) {
      MMTItemTagHelper.getOrCreateTag(itemStack).put("BlockEntityTag", write(new MMTScrollHelper[]{this}, new CompoundTag()));
   }
}
