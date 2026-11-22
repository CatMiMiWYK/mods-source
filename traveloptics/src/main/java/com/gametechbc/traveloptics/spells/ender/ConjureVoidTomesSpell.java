package com.gametechbc.traveloptics.spells.ender;

import com.gametechbc.traveloptics.api.particle.OrbitingParticleManager;
import com.gametechbc.traveloptics.api.spells.AbstractUniqueSpell;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.summons.SummonedVoidTome;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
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
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

@AutoSpellConfig
public class ConjureVoidTomesSpell extends AbstractUniqueSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "conjure_void_tomes");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.UNCOMMON)
      .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
      .setMaxLevel(5)
      .setCooldownSeconds(150.0)
      .build();

   public ConjureVoidTomesSpell() {
      this.manaCostPerLevel = 30;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 50;
      this.baseManaCost = 30;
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
      return Optional.of((SoundEvent)TravelopticsSounds.FLYING_BOOK_HURT.get());
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      OrbitingParticleManager.spawnOrbitingParticle(
         entity, TravelopticsParticleHelper.LIGHT_PURPLE_GLOWING_ENCHANT, 8.0F, 1.5, 1.5, OrbitingParticleManager.OrbitDirection.CLOCKWISE, false, true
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
         int tomeCount = this.getTomeCount();
         double radius = 5.0;
         double angleIncrement = (Math.PI * 2) / (double)tomeCount;

         for (int i = 0; i < tomeCount; i++) {
            double angle = (double)i * angleIncrement;
            double xOffset = radius * Math.cos(angle);
            double zOffset = radius * Math.sin(angle);
            SummonedVoidTome voidTome = new SummonedVoidTome(world, entity);
            voidTome.setPos(entity.getX() + xOffset, entity.getY() + 10.0, entity.getZ() + zOffset);
            voidTome.getAttributes().getInstance(AttributeRegistry.SPELL_POWER).setBaseValue((double)this.getTomeDamage(spellLevel, entity));
            voidTome.getAttributes().getInstance(Attributes.MAX_HEALTH).setBaseValue((double)this.getTomeHealth(spellLevel));
            voidTome.setHealth(voidTome.getMaxHealth());
            world.addFreshEntity(voidTome);
            SummonManager.initSummon(entity, voidTome, summonTime, summonedEntitiesCastData);
            MagicManager.spawnParticles(
               world,
               TravelopticsParticleHelper.LIGHT_PURPLE_GLOWING_ENCHANT,
               entity.getX() + xOffset,
               entity.getY() + 10.0,
               entity.getZ() + zOffset,
               30,
               0.0,
               0.0,
               0.0,
               0.03,
               false
            );
         }

         RecastInstance recastInstance = new RecastInstance(
            this.getSpellId(), spellLevel, this.getRecastCount(spellLevel, entity), summonTime, castSource, summonedEntitiesCastData
         );
         recasts.addRecast(recastInstance, playerMagicData);
         CameraShakeManager.addCameraShake(new CameraShakeData(entity.level(), 15, entity.position(), 25.0F));
      }

      super.onCast(world, spellLevel, entity, castSource, playerMagicData);
   }

   private int getTomeCount() {
      return 3;
   }

   private float getTomeHealth(int spellLevel) {
      return (float)(15 + spellLevel * 5);
   }

   private float getTomeDamage(int spellLevel, LivingEntity caster) {
      float baseSpellPower = this.getSpellPower(spellLevel, caster) * 0.2F;
      double summonDamageMultiplier = caster.getAttributes().hasAttribute(AttributeRegistry.SUMMON_DAMAGE)
         ? caster.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE)
         : 1.0;
      return (float)((double)baseSpellPower * summonDamageMultiplier);
   }

   private String getTomeDamageText(int spellLevel, @Nullable LivingEntity caster) {
      float spellPower = 0.0F;
      double summonDamageMultiplier = 1.0;
      if (caster != null) {
         spellPower += this.getSpellPower(spellLevel, caster) * 0.2F;
         if (caster.getAttributes().hasAttribute(AttributeRegistry.SUMMON_DAMAGE)) {
            summonDamageMultiplier = caster.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE);
         }
      }

      float totalScaling = spellPower * (float)summonDamageMultiplier;
      String percent = Utils.stringTruncation((double)(totalScaling * 100.0F), 1);
      return percent + "%";
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return TOGeneralUtils.buildSummonInfo(
         List.of((EntityType<?>)TravelopticsEntities.VOID_TOME_ENTITY.get()),
         false,
         this.getTomeCount(),
         Component.translatable("ui.traveloptics.hp", new Object[]{this.getTomeHealth(spellLevel)}),
         Component.translatable("ui.traveloptics.spell_power", new Object[]{this.getTomeDamageText(spellLevel, caster)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }
}
