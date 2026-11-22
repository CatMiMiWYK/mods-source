package com.inolia_zaicek.more_mod_tetra.Event;
import net.neoforged.neoforge.common.NeoForge;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

public class MMTFluidCollisionEvent extends LivingEvent implements ICancellableEvent {
   private final FluidState fluid;

   public MMTFluidCollisionEvent(LivingEntity entity, FluidState fluid) {
      super(entity);
      this.fluid = fluid;
   }

   public FluidState getFluid() {
      return this.fluid;
   }
}
