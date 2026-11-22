package com.gametechbc.traveloptics.effects;

import com.gametechbc.spelllib.init.GSLAttributeRegistry;
import com.gametechbc.traveloptics.TravelopticsMod;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;

public class LesserIrradiatedEffect extends MobEffect {
   private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath("alexscavesup", "textures/mob_effect/irradiated.png");

   public LesserIrradiatedEffect() {
      super(MobEffectCategory.HARMFUL, 7048739);
      this.addAttributeModifier(GSLAttributeRegistry.HEALING_RECEIVED, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_fe3c61ae10f04429b8c6d3121364c6f0"), -0.1, Operation.ADD_MULTIPLIED_TOTAL);
   }

   public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
      consumer.accept((IClientMobEffectExtensions)TravelopticsMod.PROXY.getMobEffectIconProperties(ICON));
   }
}
