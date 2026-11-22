package com.gametechbc.traveloptics.spells.nature;

import com.gametechbc.traveloptics.api.particle.CylinderParticleManager;
import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.api.spells.AbstractUniqueSpell;
import com.gametechbc.traveloptics.api.utils.SummonCheckHelper;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.config.SpellsConfig;
import com.gametechbc.traveloptics.entity.summons.SummonedTremorsaurus;
import com.gametechbc.traveloptics.entity.summons.SummonedVallumraptor;
import com.gametechbc.traveloptics.util.SummonTypes;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.ICastDataSerializable;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.CameraShakeData;
import io.redspace.ironsspellbooks.api.util.CameraShakeManager;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.capabilities.magic.PlayerRecasts;
import io.redspace.ironsspellbooks.capabilities.magic.RecastInstance;
import io.redspace.ironsspellbooks.capabilities.magic.RecastResult;
import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.ironsspellbooks.capabilities.magic.SummonedEntitiesCastData;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@AutoSpellConfig
public class PrimalPackSpell extends AbstractUniqueSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "primal_pack");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.RARE)
      .setSchoolResource(SchoolRegistry.NATURE_RESOURCE)
      .setMaxLevel(5)
      .setCooldownSeconds(480.0)
      .build();

   public PrimalPackSpell() {
      this.manaCostPerLevel = 75;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 80;
      this.baseManaCost = 150;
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

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)ACSoundRegistry.TREMORSAURUS_ROAR.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)ACSoundRegistry.TREMORSAURUS_HURT.get());
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
      if (entity instanceof Player player) {
         if (playerMagicData.getPlayerRecasts().hasRecastForSpell(this.getSpellId())) {
            return true;
         }

         if ((Boolean)SpellsConfig.limitGroupSummons.get() && SummonCheckHelper.hasActiveSummons(player, 128.0, SummonTypes.getGroupSummons())) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.summon_group.warning").withStyle(ChatFormatting.RED), true);
            return false;
         }
      }

      return true;
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      CylinderParticleManager.spawnParticles(
         level, entity, 2, (ParticleOptions)ACParticleRegistry.AMBER_EXPLOSION.get(), ParticleDirection.UPWARD, 2.0, 1.0, 0.1
      );
      super.onServerCastTick(level, spellLevel, entity, playerMagicData);
   }

   public int getRecastCount(int spellLevel, @Nullable LivingEntity entity) {
      return 2;
   }

   public void onRecastFinished(ServerPlayer serverPlayer, RecastInstance recastInstance, RecastResult recastResult, ICastDataSerializable castDataSerializable) {
      if (SummonManager.recastFinishedHelper(serverPlayer, recastInstance, recastResult, castDataSerializable)) {
         super.onRecastFinished(serverPlayer, recastInstance, recastResult, castDataSerializable);
      }
   }

   public ICastDataSerializable getEmptyCastData() {
      return new SummonedEntitiesCastData();
   }

   public void onCast(Level world, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      PlayerRecasts recasts = playerMagicData.getPlayerRecasts();
      if (!recasts.hasRecastForSpell(this.getSpellId())) {
         SummonedEntitiesCastData summonedEntitiesCastData = new SummonedEntitiesCastData();
         int summonTime = 12000;
         int vallumraptorCount = this.getVallumraptorCount(spellLevel);
         double radius = 3.5;
         double angleIncrement = (Math.PI * 2) / (double)vallumraptorCount;

         for (int i = 0; i < vallumraptorCount; i++) {
            double angle = (double)i * angleIncrement;
            double xOffset = radius * Math.cos(angle);
            double zOffset = radius * Math.sin(angle);
            SummonedVallumraptor vallumraptor = new SummonedVallumraptor(world, entity);
            vallumraptor.setPos(entity.getX() + xOffset, entity.getY(), entity.getZ() + zOffset);
            vallumraptor.getAttributes().getInstance(Attributes.ATTACK_DAMAGE).setBaseValue((double)this.getVallumraptorDamage(spellLevel, entity));
            vallumraptor.getAttributes().getInstance(Attributes.MAX_HEALTH).setBaseValue((double)this.getVallumraptorHealth(spellLevel));
            vallumraptor.setHealth(vallumraptor.getMaxHealth());
            world.addFreshEntity(vallumraptor);
            SummonManager.initSummon(entity, vallumraptor, summonTime, summonedEntitiesCastData);
            MagicManager.spawnParticles(
               world,
               (ParticleOptions)ACParticleRegistry.AMBER_EXPLOSION.get(),
               entity.getX() + xOffset,
               entity.getY(),
               entity.getZ() + zOffset,
               8,
               0.0,
               0.0,
               0.0,
               0.03,
               false
            );
         }

         SummonedTremorsaurus tremorsaurus = new SummonedTremorsaurus(world, entity);
         tremorsaurus.setPos(entity.position());
         tremorsaurus.getAttributes().getInstance(Attributes.ATTACK_DAMAGE).setBaseValue((double)this.getTremorsaurusDamage(spellLevel, entity));
         tremorsaurus.getAttributes().getInstance(Attributes.MAX_HEALTH).setBaseValue((double)this.getTremorsaurusHealth(spellLevel));
         tremorsaurus.setHealth(tremorsaurus.getMaxHealth());
         world.addFreshEntity(tremorsaurus);
         SummonManager.initSummon(entity, tremorsaurus, summonTime, summonedEntitiesCastData);
         MagicManager.spawnParticles(
            world,
            (ParticleOptions)ACParticleRegistry.AMBER_EXPLOSION.get(),
            entity.getX(),
            entity.getY(),
            entity.getZ(),
            15,
            0.0,
            0.0,
            0.0,
            0.03,
            false
         );
         RecastInstance recastInstance = new RecastInstance(
            this.getSpellId(), spellLevel, this.getRecastCount(spellLevel, entity), summonTime, castSource, summonedEntitiesCastData
         );
         recasts.addRecast(recastInstance, playerMagicData);
         CameraShakeManager.addCameraShake(new CameraShakeData(35, entity.position(), 25.0F));
      }

      super.onCast(world, spellLevel, entity, castSource, playerMagicData);
   }

   private int getVallumraptorCount(int spellLevel) {
      return spellLevel;
   }

   private float getVallumraptorHealth(int spellLevel) {
      return 5.0F + (float)spellLevel * 5.0F;
   }

   private float getVallumraptorDamage(int spellLevel, LivingEntity caster) {
      float baseDamage = this.getSpellPower(spellLevel, caster);
      double summonedDamageMultiplier = 1.0;
      if (caster.getAttributes().hasAttribute(AttributeRegistry.SUMMON_DAMAGE)) {
         summonedDamageMultiplier = caster.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE);
      }

      return (float)((double)baseDamage * summonedDamageMultiplier);
   }

   private String getVallumraptorDamageText(int spellLevel, LivingEntity caster) {
      if (caster != null) {
         float baseDamage = this.getSpellPower(spellLevel, caster);
         double summonedDamageMultiplier = caster.getAttributes().hasAttribute(AttributeRegistry.SUMMON_DAMAGE)
            ? caster.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE)
            : 1.0;
         float finalDamage = (float)((double)baseDamage * summonedDamageMultiplier);
         String baseDamageText = Utils.stringTruncation((double)baseDamage, 1);
         String finalDamageText = Utils.stringTruncation((double)finalDamage, 1);
         return summonedDamageMultiplier > 1.0 ? String.format("%s -> %s", baseDamageText, finalDamageText) : baseDamageText;
      } else {
         return this.getSpellPower(spellLevel, caster) + "";
      }
   }

   private float getTremorsaurusHealth(int spellLevel) {
      return 50.0F + (float)spellLevel * 20.0F;
   }

   private float getTremorsaurusDamage(int spellLevel, LivingEntity caster) {
      float baseDamage = 4.0F + this.getSpellPower(spellLevel, caster) * 2.0F;
      double summonedDamageMultiplier = 1.0;
      if (caster.getAttributes().hasAttribute(AttributeRegistry.SUMMON_DAMAGE)) {
         summonedDamageMultiplier = caster.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE);
      }

      return (float)((double)baseDamage * summonedDamageMultiplier);
   }

   private String getTremorsaurusDamageText(int spellLevel, LivingEntity caster) {
      if (caster != null) {
         float baseDamage = 4.0F + this.getSpellPower(spellLevel, caster) * 2.0F;
         double summonedDamageMultiplier = caster.getAttributes().hasAttribute(AttributeRegistry.SUMMON_DAMAGE)
            ? caster.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE)
            : 1.0;
         float finalDamage = (float)((double)baseDamage * summonedDamageMultiplier);
         String baseDamageText = Utils.stringTruncation((double)baseDamage, 1);
         String finalDamageText = Utils.stringTruncation((double)finalDamage, 1);
         return summonedDamageMultiplier > 1.0 ? String.format("%s -> %s", baseDamageText, finalDamageText) : baseDamageText;
      } else {
         return this.getSpellPower(spellLevel, caster) + "";
      }
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return TOGeneralUtils.buildSummonInfo(
         List.of((EntityType<?>)ACEntityRegistry.VALLUMRAPTOR.get(), (EntityType<?>)ACEntityRegistry.TREMORSAURUS.get()),
         false,
         this.getVallumraptorCount(spellLevel) + 1,
         Component.translatable("ui.traveloptics.vallumraptor_hp", new Object[]{this.getVallumraptorHealth(spellLevel)}),
         Component.translatable("ui.traveloptics.vallumraptor_damage", new Object[]{this.getVallumraptorDamageText(spellLevel, caster)}),
         Component.translatable("ui.traveloptics.tremorsaurus_hp", new Object[]{this.getTremorsaurusHealth(spellLevel)}),
         Component.translatable("ui.traveloptics.tremorsaurus_damage", new Object[]{this.getTremorsaurusDamageText(spellLevel, caster)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }
}
