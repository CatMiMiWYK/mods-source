package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone;

import java.util.Collections;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class NightwardenCloneBase extends LivingEntity {
   private UUID summonerUUID;
   private LivingEntity cachedSummoner;

   public NightwardenCloneBase(EntityType<NightwardenCloneBase> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.setCustomNameVisible(false);
   }

   public void setSummoner(@Nullable LivingEntity owner) {
      if (owner != null) {
         this.summonerUUID = owner.getUUID();
         this.cachedSummoner = owner;
      }
   }

   public LivingEntity getSummoner() {
      if (this.cachedSummoner != null && this.cachedSummoner.isAlive()) {
         return this.cachedSummoner;
      } else if (this.summonerUUID != null && this.level() instanceof ServerLevel) {
         if (((ServerLevel)this.level()).getEntity(this.summonerUUID) instanceof LivingEntity livingEntity) {
            this.cachedSummoner = livingEntity;
         }

         return this.cachedSummoner;
      } else {
         return null;
      }
   }

   public Iterable<ItemStack> getArmorSlots() {
      return Collections.singleton(ItemStack.EMPTY);
   }

   public ItemStack getItemBySlot(EquipmentSlot pSlot) {
      return ItemStack.EMPTY;
   }

   public void setItemSlot(EquipmentSlot pSlot, ItemStack pStack) {
   }

   public HumanoidArm getMainArm() {
      return HumanoidArm.RIGHT;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public boolean isPickable() {
      return true;
   }

   public boolean canBeAffected(MobEffectInstance effect) {
      return false;
   }

   public boolean shouldShowName() {
      return false;
   }

   protected boolean isAlly(LivingEntity owner, LivingEntity target) {
      return owner.getTeam() != null && owner.getTeam().isAlliedTo(target.getTeam());
   }

   protected boolean isTamed(LivingEntity target) {
      return target instanceof TamableAnimal tamableAnimal ? tamableAnimal.isTame() : false;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      if (this.summonerUUID != null) {
         tag.putUUID("Summoner", this.summonerUUID);
      }
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.hasUUID("Summoner")) {
         this.summonerUUID = tag.getUUID("Summoner");
      }
   }

   public static Builder prepareAttributes() {
      return LivingEntity.createLivingAttributes()
         .add(Attributes.ATTACK_DAMAGE, 0.0)
         .add(Attributes.MAX_HEALTH, 1.0)
         .add(Attributes.FOLLOW_RANGE, 0.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 100.0)
         .add(Attributes.MOVEMENT_SPEED, 0.0);
   }
}
