package com.gametechbc.traveloptics.entity.item.staff_of_the_storm_empress;

import com.gametechbc.traveloptics.api.render.TORenderEmissiveLayer;
import com.gametechbc.traveloptics.item.staff.StaffOfTheStormEmpressItem;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class StaffOfTheStormEmpressRenderer extends GeoItemRenderer<StaffOfTheStormEmpressItem> {
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/models/item/staff_of_the_storm_empress/staff_of_the_storm_empress_layer.png"
   );
   private static final ResourceLocation SNAKE = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/models/item/staff_of_the_storm_empress/staff_of_the_storm_empress_snake.png"
   );
   private static final float SCALE_RECIPROCAL = 0.0625F;
   protected boolean renderArms = false;
   protected MultiBufferSource currentBuffer;
   protected RenderType renderType;
   public ItemDisplayContext transformType;
   protected StaffOfTheStormEmpressItem animatable;
   private final Set<String> hiddenBones = new HashSet<>();
   private final Set<String> suppressedBones = new HashSet<>();

   public StaffOfTheStormEmpressRenderer() {
      super(new StaffOfTheStormEmpressModel());
      this.addRenderLayer(new TORenderEmissiveLayer(this, RenderType.eyes(EMISSIVE), 1.0F, 0.9F, 0.9F, 0.9F));
      this.addRenderLayer(new TORenderEmissiveLayer(this, RenderType.eyes(SNAKE), 1.0F, 0.5F, 0.5F, 0.5F));
   }
}
