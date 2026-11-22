package com.gametechbc.traveloptics.api.capability;

import com.gametechbc.traveloptics.effects.flames_reborn.FlamesRebornHandler;
import com.gametechbc.traveloptics.effects.reversal.ReversalComboManager;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.network.SyncStoryProgressionPacket;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class PlayerStoryProgressionData {
   private final Set<ResourceLocation> killedEntityTypes = new HashSet<>();
   private int echoPullPityCount = 0;
   private int echoBonusSpellPityCount = 0;
   private boolean echoLostFiftyFifty = false;
   private int reversalComboStacks = 0;
   private boolean fallImmunity = false;
   private FlamesRebornHandler.RecordedPosition flamesRebornAnchor = null;
   private float lingeringStrainDamage = 0.0F;
   private int lingeringStrainInstalments = 0;
   private int lingeringStrainTicks = 0;
   private static final int LINGERING_STRAIN_INTERVAL = 30;
   private final Map<String, Integer> cooldowns = new HashMap<>();

   public void markEntityKilled(ResourceLocation entityTypeKey) {
      this.killedEntityTypes.add(entityTypeKey);
   }

   public boolean hasKilledEntity(ResourceLocation entityTypeKey) {
      return this.killedEntityTypes.contains(entityTypeKey);
   }

   public Set<ResourceLocation> getKilledEntityTypes() {
      return Collections.unmodifiableSet(this.killedEntityTypes);
   }

   public int getEchoPullPityCount() {
      return this.echoPullPityCount;
   }

   public void setEchoPullPityCount(int count) {
      this.echoPullPityCount = count;
   }

   public void incrementEchoPullPityCount() {
      this.echoPullPityCount++;
   }

   public int getEchoBonusSpellPityCount() {
      return this.echoBonusSpellPityCount;
   }

   public void setEchoBonusSpellPityCount(int count) {
      this.echoBonusSpellPityCount = count;
   }

   public void incrementEchoBonusSpellPityCount() {
      this.echoBonusSpellPityCount++;
   }

   public boolean hasEchoLostFiftyFifty() {
      return this.echoLostFiftyFifty;
   }

   public void setEchoLostFiftyFifty(boolean lost) {
      this.echoLostFiftyFifty = lost;
   }

   public int getReversalComboStacks() {
      return this.reversalComboStacks;
   }

   public void setReversalComboStacks(int stacks) {
      this.reversalComboStacks = Math.max(0, stacks);
   }

   public int addReversalComboStack() {
      this.reversalComboStacks = ReversalComboManager.incrementStacks(this.reversalComboStacks);
      return this.reversalComboStacks;
   }

   public void clearReversalComboStacks() {
      this.reversalComboStacks = 0;
   }

   public void setCooldown(String key, int ticks) {
      if (ticks <= 0) {
         this.cooldowns.remove(key);
      } else {
         this.cooldowns.put(key, ticks);
      }
   }

   public int getCooldown(String key) {
      return this.cooldowns.getOrDefault(key, 0);
   }

   public boolean isOnCooldown(String key) {
      return this.cooldowns.containsKey(key);
   }

   public void clearCooldown(String key) {
      this.cooldowns.remove(key);
   }

   public Map<String, Integer> getCooldowns() {
      return Collections.unmodifiableMap(this.cooldowns);
   }

   public void tickCooldowns() {
      if (!this.cooldowns.isEmpty()) {
         Iterator<Entry<String, Integer>> iterator = this.cooldowns.entrySet().iterator();

         while (iterator.hasNext()) {
            Entry<String, Integer> entry = iterator.next();
            int remaining = entry.getValue() - 1;
            if (remaining <= 0) {
               iterator.remove();
            } else {
               entry.setValue(remaining);
            }
         }
      }
   }

   public void grantFallImmunity() {
      this.fallImmunity = true;
   }

   public boolean consumeFallImmunity() {
      if (this.fallImmunity) {
         this.fallImmunity = false;
         return true;
      } else {
         return false;
      }
   }

   public FlamesRebornHandler.RecordedPosition getFlamesRebornAnchor() {
      return this.flamesRebornAnchor;
   }

   public void setFlamesRebornAnchor(FlamesRebornHandler.RecordedPosition anchor) {
      this.flamesRebornAnchor = anchor;
   }

   public void addLingeringStrain(float damage) {
      this.lingeringStrainDamage += damage;
      if (this.lingeringStrainInstalments <= 0) {
         this.lingeringStrainTicks = 30;
      }

      this.lingeringStrainInstalments = 4;
   }

   public float getLingeringStrainDamage() {
      return this.lingeringStrainDamage;
   }

   public int getLingeringStrainInstalments() {
      return this.lingeringStrainInstalments;
   }

   public boolean hasLingeringStrain() {
      return this.lingeringStrainInstalments > 0;
   }

   public void clearLingeringStrain() {
      this.lingeringStrainDamage = 0.0F;
      this.lingeringStrainInstalments = 0;
      this.lingeringStrainTicks = 0;
   }

   public float takeLingeringStrainInstalment() {
      float instalment = 0.0F;
      if (this.lingeringStrainInstalments > 0) {
         this.lingeringStrainTicks--;
         if (this.lingeringStrainTicks <= 0) {
            instalment = this.lingeringStrainDamage / (float)this.lingeringStrainInstalments;
            this.lingeringStrainDamage -= instalment;
            this.lingeringStrainInstalments--;
            this.lingeringStrainTicks = 30;
            if (this.lingeringStrainInstalments <= 0) {
               this.clearLingeringStrain();
            }
         }
      }

      return instalment;
   }

   public void copyFrom(PlayerStoryProgressionData source) {
      this.killedEntityTypes.clear();
      this.killedEntityTypes.addAll(source.killedEntityTypes);
      this.echoPullPityCount = source.echoPullPityCount;
      this.echoBonusSpellPityCount = source.echoBonusSpellPityCount;
      this.echoLostFiftyFifty = source.echoLostFiftyFifty;
      this.reversalComboStacks = source.reversalComboStacks;
      this.cooldowns.clear();
      this.cooldowns.putAll(source.cooldowns);
      this.flamesRebornAnchor = source.flamesRebornAnchor;
      this.lingeringStrainDamage = source.lingeringStrainDamage;
      this.lingeringStrainInstalments = source.lingeringStrainInstalments;
      this.lingeringStrainTicks = source.lingeringStrainTicks;
   }

   public void saveNBTData(CompoundTag nbt) {
      ListTag list = new ListTag();

      for (ResourceLocation key : this.killedEntityTypes) {
         list.add(StringTag.valueOf(key.toString()));
      }

      nbt.put("killedEntityTypes", list);
      nbt.putInt("echoPullPityCount", this.echoPullPityCount);
      nbt.putInt("echoBonusSpellPityCount", this.echoBonusSpellPityCount);
      nbt.putBoolean("echoLostFiftyFifty", this.echoLostFiftyFifty);
      nbt.putInt("reversalComboStacks", this.reversalComboStacks);
      CompoundTag storedCooldowns = new CompoundTag();
      this.cooldowns.forEach(storedCooldowns::putInt);
      nbt.put("cooldowns", storedCooldowns);
      if (this.flamesRebornAnchor != null) {
         CompoundTag anchor = new CompoundTag();
         anchor.putDouble("x", this.flamesRebornAnchor.position().x);
         anchor.putDouble("y", this.flamesRebornAnchor.position().y);
         anchor.putDouble("z", this.flamesRebornAnchor.position().z);
         anchor.putString("dimension", this.flamesRebornAnchor.dimension().location().toString());
         anchor.putFloat("health", this.flamesRebornAnchor.health());
         nbt.put("flamesRebornAnchor", anchor);
      }

      if (this.lingeringStrainInstalments > 0) {
         nbt.putFloat("lingeringStrainDamage", this.lingeringStrainDamage);
         nbt.putInt("lingeringStrainInstalments", this.lingeringStrainInstalments);
         nbt.putInt("lingeringStrainTicks", this.lingeringStrainTicks);
      }
   }

   public void loadNBTData(CompoundTag nbt) {
      this.killedEntityTypes.clear();
      if (nbt.contains("killedEntityTypes", 9)) {
         ListTag list = nbt.getList("killedEntityTypes", 8);

         for (int i = 0; i < list.size(); i++) {
            String raw = list.getString(i);
            String[] parts = raw.split(":", 2);
            this.killedEntityTypes
               .add(parts.length == 2 ? ResourceLocation.fromNamespaceAndPath(parts[0], parts[1]) : ResourceLocation.withDefaultNamespace(raw));
         }
      }

      this.echoPullPityCount = nbt.getInt("echoPullPityCount");
      this.echoBonusSpellPityCount = nbt.getInt("echoBonusSpellPityCount");
      this.echoLostFiftyFifty = nbt.getBoolean("echoLostFiftyFifty");
      this.reversalComboStacks = nbt.getInt("reversalComboStacks");
      this.cooldowns.clear();
      CompoundTag storedCooldowns = nbt.getCompound("cooldowns");

      for (String key : storedCooldowns.getAllKeys()) {
         this.cooldowns.put(key, storedCooldowns.getInt(key));
      }

      this.flamesRebornAnchor = null;
      if (nbt.contains("flamesRebornAnchor", 10)) {
         CompoundTag anchor = nbt.getCompound("flamesRebornAnchor");
         Vec3 position = new Vec3(anchor.getDouble("x"), anchor.getDouble("y"), anchor.getDouble("z"));
         ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(anchor.getString("dimension")));
         this.flamesRebornAnchor = new FlamesRebornHandler.RecordedPosition(position, dimension, anchor.getFloat("health"));
      }

      this.lingeringStrainDamage = nbt.getFloat("lingeringStrainDamage");
      this.lingeringStrainInstalments = nbt.getInt("lingeringStrainInstalments");
      this.lingeringStrainTicks = nbt.getInt("lingeringStrainTicks");
   }

   public void syncToPlayer(ServerPlayer player) {
      TravelopticsMessages.sendToPlayer(
         new SyncStoryProgressionPacket(
            new HashSet<>(this.killedEntityTypes),
            this.echoPullPityCount,
            this.echoBonusSpellPityCount,
            this.echoLostFiftyFifty,
            new HashMap<>(this.cooldowns),
            this.reversalComboStacks,
            this.fallImmunity,
            this.flamesRebornAnchor,
            this.lingeringStrainDamage,
            this.lingeringStrainInstalments
         ),
         player
      );
   }
}
