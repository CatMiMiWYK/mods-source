package com.gametechbc.traveloptics.util;

import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.particle.colorful_bubble.ColorfulBubbleParticleOptions;
import com.gametechbc.traveloptics.particle.glowing_enchantment.GlowingEnchantmentParticleOptions;
import io.redspace.ironsspellbooks.particle.FogParticleOptions;
import io.redspace.ironsspellbooks.particle.SparkParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import org.joml.Vector3f;

public class TravelopticsParticleHelper {
   public static final ParticleOptions CURSED_BLAST = (ParticleOptions)TravelopticsParticles.CURSED_BLAST.get();
   public static final ParticleOptions ABYSS_SPIKE_PARTICLE = (ParticleOptions)TravelopticsParticles.ABYSS_SPIKE_PARTICLE.get();
   public static final ParticleOptions PURPLE_STAR_OUTWARD_PARTICLE = (ParticleOptions)TravelopticsParticles.PURPLE_STAR_OUTWARD_PARTICLE.get();
   public static final ParticleOptions PURPLE_STAR_INWARD_PARTICLE = (ParticleOptions)TravelopticsParticles.PURPLE_STAR_INWARD_PARTICLE.get();
   public static final ParticleOptions WATER_FOG = new FogParticleOptions(new Vector3f(0.2F, 0.592F, 0.82F), 2.0F);
   public static final ParticleOptions SCYLLA_FOG = new FogParticleOptions(TOGeneralUtils.hexToVector3f(5745885), 2.0F);
   public static final ParticleOptions WATER_SPARKS = new SparkParticleOptions(new Vector3f(0.0F, 0.259F, 0.416F));
   public static final ParticleOptions WATER = (ParticleOptions)TravelopticsParticles.WATER_PARTICLE.get();
   public static final ParticleOptions WATER_BUBBLE = (ParticleOptions)TravelopticsParticles.WATER_BUBBLE_PARTICLE.get();
   public static final ParticleOptions WATER_DROP = (ParticleOptions)TravelopticsParticles.WATER_DROP_PARTICLE.get();
   public static final ParticleOptions ACID_DROP = (ParticleOptions)TravelopticsParticles.ACID_DROP_PARTICLE.get();
   public static final ParticleOptions BLUE_CORAL_BUBBLE = (ParticleOptions)TravelopticsParticles.BLUE_CORAL_BUBBLE_PARTICLE.get();
   public static final ParticleOptions PINK_CORAL_BUBBLE = (ParticleOptions)TravelopticsParticles.PINK_CORAL_BUBBLE_PARTICLE.get();
   public static final ParticleOptions RED_CORAL_BUBBLE = (ParticleOptions)TravelopticsParticles.RED_CORAL_BUBBLE_PARTICLE.get();
   public static final ParticleOptions YELLOW_CORAL_BUBBLE = (ParticleOptions)TravelopticsParticles.YELLOW_CORAL_BUBBLE_PARTICLE.get();
   public static final ParticleOptions BLUE_CORAL_SPARKS = new SparkParticleOptions(new Vector3f(0.2471F, 0.4235F, 0.898F));
   public static final ParticleOptions PINK_CORAL_SPARKS = new SparkParticleOptions(new Vector3f(0.8392F, 0.3294F, 0.6078F));
   public static final ParticleOptions RED_CORAL_SPARKS = new SparkParticleOptions(new Vector3f(0.6431F, 0.1333F, 0.1843F));
   public static final ParticleOptions YELLOW_CORAL_SPARKS = new SparkParticleOptions(new Vector3f(0.9294F, 0.9255F, 0.298F));
   public static final ParticleOptions PSYCHIC_SPARKS = new SparkParticleOptions(new Vector3f(0.1608F, 0.8745F, 0.9216F));
   public static final ParticleOptions LIGHT_PURPLE_GLOWING_ENCHANT = new GlowingEnchantmentParticleOptions(
      new Vector3f(0.631373F, 0.32549F, 0.996078F), 0.06F, false, 30
   );
   public static final ParticleOptions LIGHT_RED_GLOWING_ENCHANT = new GlowingEnchantmentParticleOptions(new Vector3f(0.996F, 0.325F, 0.325F), 0.06F, false, 30);
   public static final ParticleOptions LIGHT_GOLD_GLOWING_ENCHANT = new GlowingEnchantmentParticleOptions(
      new Vector3f(0.996F, 0.843F, 0.325F), 0.06F, false, 30
   );
   public static final ParticleOptions SHORT_LIGHT_PURPLE_GLOWING_ENCHANT = new GlowingEnchantmentParticleOptions(
      new Vector3f(0.631373F, 0.32549F, 0.996078F), 0.06F, false, 10
   );
   public static final ParticleOptions SHORT_LIGHT_RED_GLOWING_ENCHANT = new GlowingEnchantmentParticleOptions(
      new Vector3f(0.996F, 0.325F, 0.325F), 0.06F, false, 10
   );
   public static final ParticleOptions SHORT_LIGHT_GOLD_GLOWING_ENCHANT = new GlowingEnchantmentParticleOptions(
      new Vector3f(0.996F, 0.843F, 0.325F), 0.06F, false, 10
   );
   public static final ParticleOptions VERY_SHORT_LIGHT_PURPLE_GLOWING_ENCHANT = new GlowingEnchantmentParticleOptions(
      new Vector3f(0.631373F, 0.32549F, 0.996078F), 0.06F, false, 4
   );
   public static final ParticleOptions VERY_SHORT_LIGHT_GOLD_GLOWING_ENCHANT = new GlowingEnchantmentParticleOptions(
      new Vector3f(0.996F, 0.843F, 0.325F), 0.06F, false, 4
   );
   public static final ParticleOptions VERY_SHORT_LIGHT_RED_GLOWING_ENCHANT = new GlowingEnchantmentParticleOptions(
      new Vector3f(0.996F, 0.325F, 0.325F), 0.06F, false, 4
   );
   public static final ParticleOptions WARNING_PATH_RED_GLOWING_ENCHANT = new GlowingEnchantmentParticleOptions(
      new Vector3f(0.996F, 0.325F, 0.325F), 0.085F, false, 10
   );
   public static final ParticleOptions DRAGON_SPIRIT_LIGHT_PURPLE_GLOWING_ENCHANT = new GlowingEnchantmentParticleOptions(
      new Vector3f(0.631373F, 0.32549F, 0.996078F), 0.1F, false, 30
   );
   public static final ParticleOptions OVERFLOW_FOG = new FogParticleOptions(new Vector3f(0.2F, 0.592F, 0.82F), 4.0F);
   public static final ParticleOptions OVERFLOW_BRINE_FOG = new FogParticleOptions(new Vector3f(0.24F, 0.35F, 0.42F), 4.0F);
   public static final ParticleOptions OVERFLOW_OCEAN_WATER_SPARKS = new SparkParticleOptions(new Vector3f(0.24F, 0.35F, 0.42F));
   public static final ParticleOptions OVERFLOW_OCEAN_WATER_BUBBLE = new ColorfulBubbleParticleOptions(new Vector3f(0.24F, 0.35F, 0.42F), 1.0F, 15, true);
   public static final ParticleOptions ACIDIC_SPARKS = new SparkParticleOptions(new Vector3f(0.3F, 1.0F, 0.3F));
   public static final ParticleOptions BLOOD_FOG = new FogParticleOptions(new Vector3f(0.54509807F, 0.0F, 0.0F), 0.6F);
}
