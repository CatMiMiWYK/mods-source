package com.gametechbc.traveloptics.api.capability;

import com.mojang.serialization.Codec;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Player story progression storage. The old Forge capability stack no longer exists in NeoForge 1.21,
 * so the data lives in a data attachment instead. Call sites use {@link #of(Entity)} which keeps the
 * small map/ifPresent/orElse surface the mod already relied on.
 */
public final class PlayerStoryProgressionProvider {
   private static final Codec<PlayerStoryProgressionData> CODEC = CompoundTag.CODEC.xmap(
      tag -> {
         PlayerStoryProgressionData data = new PlayerStoryProgressionData();
         data.loadNBTData(tag);
         return data;
      },
      data -> {
         CompoundTag tag = new CompoundTag();
         data.saveNBTData(tag);
         return tag;
      }
   );

   public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(
      NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "traveloptics"
   );
   public static final DeferredHolder<AttachmentType<?>, AttachmentType<PlayerStoryProgressionData>> STORY_PROGRESSION = ATTACHMENT_TYPES.register(
      "story_progression",
      () -> AttachmentType.builder(() -> new PlayerStoryProgressionData()).serialize(CODEC).copyOnDeath().build()
   );

   private PlayerStoryProgressionProvider() {
   }

   public static void register(IEventBus modEventBus) {
      ATTACHMENT_TYPES.register(modEventBus);
   }

   public static View of(Entity entity) {
      return new View(entity.getData(STORY_PROGRESSION));
   }

   public static final class View {
      private final PlayerStoryProgressionData data;

      private View(PlayerStoryProgressionData data) {
         this.data = data;
      }

      public <U> Optional<U> map(Function<PlayerStoryProgressionData, U> mapper) {
         return Optional.ofNullable(mapper.apply(this.data));
      }

      public void ifPresent(Consumer<PlayerStoryProgressionData> consumer) {
         consumer.accept(this.data);
      }

      public boolean isPresent() {
         return true;
      }
   }
}
