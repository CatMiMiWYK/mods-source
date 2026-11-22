package com.gametechbc.traveloptics.spells.nature;

import com.gametechbc.traveloptics.api.spells.AbstractWeaponSpell;
import com.gametechbc.traveloptics.data_manager.ElementalAspectsManager;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.radioactive_tree.RadioactiveTreeEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.entity.visual.end_portal_visual.EndPortalVisualEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.item.bossweapon.reckoning_of_the_eternal_hunger.ReckoningOfTheEternalHungerItem;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class DescentOfDecaySpell extends AbstractWeaponSpell {
   private static final int LUNA_THRESHOLD = 25;
   private static final float LUNA_DAMAGE_BONUS = 0.75F;
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "descent_of_decay");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(SchoolRegistry.NATURE_RESOURCE)
      .setMaxLevel(1)
      .setCooldownSeconds(60.0)
      .build();

   public DescentOfDecaySpell() {
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.manaCostPerLevel = 0;
      this.castTime = 30;
      this.baseManaCost = 250;
   }

   public CastType getCastType() {
      return CastType.LONG;
   }

   public DefaultConfig getDefaultConfig() {
      return this.defaultConfig;
   }

   public ResourceLocation getSpellResource() {
      return this.spellId;
   }

   public AnimationHolder getCastStartAnimation() {
      return TravelopticsSpellAnimations.DESCENT_OF_DECAY_CHARGE;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.ZAEVORATH_LONG_ROAR_2.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.ZAEVORATH_VERY_SHORT_GROWL.get());
   }

   public int getEffectiveCastTime(int spellLevel, @Nullable LivingEntity entity) {
      return this.getCastTime(spellLevel);
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity caster, MagicData playerMagicData) {
      List<Item> allowedWeapons = List.of(
         (Item)TravelopticsItems.RECKONING_OF_THE_ETERNAL_HUNGER.get(),
         (Item)TravelopticsItems.RECKONING_OF_THE_ETERNAL_HUNGER_LEVEL_ONE.get(),
         (Item)TravelopticsItems.RECKONING_OF_THE_ETERNAL_HUNGER_LEVEL_TWO.get(),
         (Item)TravelopticsItems.RECKONING_OF_THE_ETERNAL_HUNGER_LEVEL_THREE.get()
      );
      if (!allowedWeapons.contains(caster.getMainHandItem().getItem())) {
         if (caster instanceof Player player && !level.isClientSide()) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.descent_of_decay.warning").withStyle(ChatFormatting.RED), true);
         }

         return false;
      } else {
         return Utils.preCastTargetHelper(level, caster, playerMagicData, this, (int)this.getRange(), 0.5F);
      }
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      if (playerMagicData != null) {
         int elapsedTicks = this.getCastTime(spellLevel) - playerMagicData.getCastDurationRemaining();
         if (elapsedTicks == 15) {
            this.spawnPortalEffects(level, entity);
         }
      }
   }

   public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource castSource, MagicData playerMagicData) {
      if (playerMagicData.getAdditionalCastData() instanceof TargetEntityCastData targetData) {
         Entity targetEntity = targetData.getTarget((ServerLevel)level);
         if (targetEntity instanceof LivingEntity target && target.isAlive()) {
            this.spawnTheFuckingTree(level, caster, spellLevel, target);
         }
      }

      super.onCast(level, spellLevel, caster, castSource, playerMagicData);
   }

   private void spawnPortalEffects(Level level, LivingEntity caster) {
      EndPortalVisualEntity portal = new EndPortalVisualEntity(TravelopticsEntities.END_PORTAL_VISUAL.get(), level);
      portal.setPos(caster.getX(), caster.getY() + 21.0, caster.getZ());
      portal.setRadius(26.0F);
      portal.setDuration(100);
      portal.setColor(7591680);
      portal.setOwner(caster);
      level.addFreshEntity(portal);
      TravelopticsMessages.sendChromaticAberrationToRange(caster, caster.position(), 20.0F, 1.0F, 20, 40, 15, false);
      TOScreenShakeEntity.createScreenShake(level, caster.position(), 15.0F, 0.025F, 8, 0, 5, false);
      level.playSound(null, caster.getX(), caster.getY() + 21.0, caster.getZ(), SoundEvents.END_PORTAL_SPAWN, caster.getSoundSource(), 2.0F, 1.0F);
   }

   private void spawnTheFuckingTree(Level level, LivingEntity caster, int spellLevel, LivingEntity target) {
      Vec3 casterPos = caster.position();
      Vec3 targetPos = target.position();
      double x = targetPos.x;
      double y = targetPos.y;
      double z = targetPos.z;
      double dx = x - casterPos.x;
      double dz = z - casterPos.z;
      float yRotOutward = (float)(Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
      float treeRadius = 18.0F;
      float damage = this.getFinalDamage(spellLevel, caster);
      this.consumeLunaAspectIfPresent(caster);
      RadioactiveTreeEntity tree = new RadioactiveTreeEntity(level, caster, x, y, z, yRotOutward, damage, 0.0F, treeRadius);
      level.addFreshEntity(tree);
   }

   private void consumeLunaAspectIfPresent(LivingEntity caster) {
      ItemStack weapon = caster.getMainHandItem();
      if (this.hasLunaThreshold(weapon)) {
         ElementalAspectsManager.removeLuna(weapon, 25);
      }
   }

   private boolean hasLunaThreshold(ItemStack weapon) {
      return weapon.getItem() instanceof ReckoningOfTheEternalHungerItem && ElementalAspectsManager.getLuna(weapon) >= 25;
   }

   public float getRange() {
      return 28.0F;
   }

   private float getImpactDamage(int spellLevel, LivingEntity caster) {
      return 15.0F + this.getSpellPower(spellLevel, caster) * 15.0F;
   }

   private float getFinalDamage(int spellLevel, LivingEntity caster) {
      float baseDamage = this.getImpactDamage(spellLevel, caster);
      return this.hasLunaThreshold(caster.getMainHandItem()) ? baseDamage * 1.75F : baseDamage;
   }

   private String getDescentOfDecayDamageText(int spellLevel, LivingEntity caster) {
      if (caster != null) {
         float baseDamage = this.getImpactDamage(spellLevel, caster);
         float finalDamage = this.getFinalDamage(spellLevel, caster);
         String baseDamageText = Utils.stringTruncation((double)baseDamage, 2);
         String finalDamageText = Utils.stringTruncation((double)finalDamage, 2);
         return finalDamage != baseDamage ? String.format("%s -> %s", baseDamageText, finalDamageText) : baseDamageText;
      } else {
         return this.getSpellPower(spellLevel, caster) + "";
      }
   }

   private String getDissolveTickDamageText(int spellLevel, LivingEntity caster) {
      if (caster != null) {
         float baseTickDamage = this.getImpactDamage(spellLevel, caster) * 0.2F;
         float finalTickDamage = this.getFinalDamage(spellLevel, caster) * 0.2F;
         String baseDamageText = Utils.stringTruncation((double)baseTickDamage, 2);
         String finalDamageText = Utils.stringTruncation((double)finalTickDamage, 2);
         return finalTickDamage != baseTickDamage ? String.format("%s -> %s", baseDamageText, finalDamageText) : baseDamageText;
      } else {
         return this.getSpellPower(spellLevel, caster) + "";
      }
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(
         Component.translatable("ui.traveloptics.damage", new Object[]{this.getDescentOfDecayDamageText(spellLevel, caster)}),
         Component.translatable("ui.traveloptics.dot_damage_interval", new Object[]{this.getDissolveTickDamageText(spellLevel, caster), 0.25}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }

   public boolean stopSoundOnCancel() {
      return true;
   }
}
