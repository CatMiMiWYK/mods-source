package com.gametechbc.traveloptics.item.music_disc;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.EitherHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class MusicDiscNightwardenItem extends Item {
   public MusicDiscNightwardenItem() {
      super(
         new Properties()
            .stacksTo(1)
            .rarity(Rarity.EPIC)
            .fireResistant()
            .component(
               DataComponents.JUKEBOX_PLAYABLE,
               new JukeboxPlayable(
                  new EitherHolder<>(
                     ResourceKey.create(
                        Registries.JUKEBOX_SONG, ResourceLocation.fromNamespaceAndPath("traveloptics", "nightwarden_full")
                     )
                  ),
                  true
               )
            )
      );
   }
}
