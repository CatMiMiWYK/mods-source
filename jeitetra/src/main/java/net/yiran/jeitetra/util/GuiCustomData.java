package net.yiran.jeitetra.util;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.joml.Vector4f;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiString;
import se.mickelus.tetra.aspect.ItemAspect;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.module.data.EffectData;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.data.VariantData;

public class GuiCustomData extends GuiElement {
   public int offsetY = 0;

   public GuiCustomData(int x, int y, int width, int height, MaterialData materialData) {
      super(x, y, width, height);
      this.addChild(new GuiBaseInfo(5, "durability", materialData.durability));
      this.addChild(new GuiBaseInfo(5, "primary", materialData.primary));
      this.addChild(new GuiBaseInfo(5, "secondary", materialData.secondary));
      this.addChild(new GuiBaseInfo(5, "tertiary", materialData.tertiary));
      this.addChild(new GuiBaseInfo(5, "toolLevel", materialData.toolLevel));
      this.addChild(new GuiBaseInfo(5, "toolEfficiency", materialData.toolEfficiency));
      this.addChild(new GuiBaseInfo(5, "experienceCost", materialData.experienceCost));
      this.addChild(new GuiBaseInfo(5, "integrityGain", materialData.integrityGain));
      this.addChild(new GuiBaseInfo(5, "integrityCost", materialData.integrityCost));
      if (materialData.requiredTools != null) {
         this.addChild(
            new GuiMultiInfo(
               5,
               "requiredTools",
               materialData.requiredTools
                  .levelMap
                  .entrySet()
                  .stream()
                  .collect(Collectors.toMap(e -> I18nWrapper.get("tetra.tool." + e.getKey().name()), e -> e.getValue().toString()))
            )
         );
      }

      if (materialData.attributes != null) {
         Multimap<String, String> multimap = HashMultimap.create();
         materialData.attributes
            .entries()
            .stream()
            .forEach(e -> multimap.put(I18nWrapper.get(e.getKey().getDescriptionId()), this.getAttributeModifierValue(e.getValue())));
         this.addChild(new GuiMultiInfo(5, "attributes", multimap));
      }

      EffectData effects = materialData.effects;
      Set<ItemEffect> effectSet = effects.getValues();
      if (!effectSet.isEmpty()) {
         this.addChild(new GuiString(5, 0, I18nWrapper.get("tetra.holo.craft.materials.stat.effects")));
         effectSet.forEach(
            itemEffect -> this.addChild(
                  new GuiEffectRecipe(10, this.getNumChildren() * 10, itemEffect, (float)effects.getLevel(itemEffect), effects.getEfficiency(itemEffect))
               )
         );
      }

      if (!materialData.aspects.levelMap.isEmpty()) {
         this.addChild(
            new GuiMultiInfo(
               5,
               "aspects",
               materialData.aspects
                  .levelMap
                  .entrySet()
                  .stream()
                  .collect(
                     Collectors.toMap(
                        e -> I18nWrapper.get("tetra.aspect." + e.getKey().getKey()), e -> String.valueOf(e.getValue().intValue())
                     )
                  )
            )
         );
      }

      if (!materialData.improvements.isEmpty()) {
         this.addChild(
            new GuiMultiInfo(
               5,
               "improvements",
               materialData.improvements
                  .entrySet()
                  .stream()
                  .collect(Collectors.toMap(e -> I18nWrapper.get("tetra.improvement." + e.getKey() + ".name"), e -> e.getValue().toString()))
            )
         );
      }
   }

   public GuiCustomData(int x, int y, int width, int height, VariantData variantData) {
      super(x, y, width, height);
      this.addChild(new GuiBaseInfo(5, "durability", variantData.durability));
      this.addChild(new GuiBaseInfo(5, "magicCapacity", variantData.magicCapacity));
      this.addChild(new GuiBaseInfo(5, "integrity", variantData.integrity));
      if (variantData.tools != null) {
         this.addChild(
            new GuiMultiInfo(
               5,
               "hasTools",
               variantData.tools
                  .getValues()
                  .stream()
                  .collect(
                     Collectors.toMap(
                        t -> I18nWrapper.get("tetra.tool." + t.name()),
                        t -> " [ " + variantData.tools.getLevel(t) + " , " + variantData.tools.getEfficiency(t) + " ]"
                     )
                  )
            )
         );
      }

      if (variantData.attributes != null) {
         Multimap<String, String> multimap = HashMultimap.create();
         variantData.attributes
            .entries()
            .stream()
            .forEach(e -> multimap.put(I18nWrapper.get(e.getKey().getDescriptionId()), this.getAttributeModifierValue(e.getValue())));
         this.addChild(new GuiMultiInfo(5, "attributesT", multimap));
      }

      EffectData effects = variantData.effects;
      if (effects != null) {
         Set<ItemEffect> effectSet = effects.getValues();
         if (!effectSet.isEmpty()) {
            this.addChild(new GuiString(5, 0, I18nWrapper.get("tetra.holo.craft.materials.stat.effectsT")));
            effectSet.forEach(
               itemEffect -> this.addChild(
                     new GuiEffectRecipe(10, this.getNumChildren() * 10, itemEffect, (float)effects.getLevel(itemEffect), effects.getEfficiency(itemEffect))
                  )
            );
         }
      }

      if (variantData.aspects != null && !variantData.aspects.levelMap.isEmpty()) {
         this.addChild(
            new GuiMultiInfo(
               5,
               "aspectsT",
               variantData.aspects
                  .levelMap
                  .entrySet()
                  .stream()
                  .collect(
                     Collectors.toMap(
                        e -> I18nWrapper.get("tetra.aspect." + e.getKey().getKey()), e -> String.valueOf(e.getValue().intValue())
                     )
                  )
            )
         );
      }
   }

   public String getAttributeModifierValue(AttributeModifier modifier) {
      String color = modifier.amount() > 0.0 ? "§a" : "§4";
      return modifier.operation().id() == 0 ? color + modifier.amount() : color + modifier.amount() * 100.0 + "%";
   }

   public int getChildButton() {
      if (this.getNumChildren() != 0) {
         GuiElement lastChild = this.getChild(this.getNumChildren() - 1);
         return lastChild.getHeight() + lastChild.getY();
      } else {
         return 0;
      }
   }

   public void addChild(GuiElement child) {
      if (!child.shouldRemove()) {
         child.setY(this.getChildButton());
         super.addChild(child);
      }
   }

   public void draw(GuiGraphics graphics, int refX, int refY, int screenWidth, int screenHeight, int mouseX, int mouseY, float opacity) {
      Vector4f pos = graphics.pose().last().pose().transform(new Vector4f(0.0F, 0.0F, 0.0F, 1.0F));
      graphics.enableScissor((int)pos.x + this.x, (int)pos.y + this.y, (int)pos.x + this.x + this.width, (int)pos.y + this.y + this.height);
      super.draw(graphics, refX, refY + Mth.clamp(this.offsetY, -this.getChildButton(), 0), screenWidth, screenHeight, mouseX, mouseY, opacity);
      graphics.disableScissor();
   }

   public void updateFocusState(int refX, int refY, int mouseX, int mouseY) {
      if (this.mouseOutScreen(refX + mouseX, refY + mouseY)) {
         super.updateFocusState(-9999, -9999, -9999, -9999);
      } else {
         super.updateFocusState(refX, refY + this.offsetY, mouseX, mouseY);
      }
   }

   public boolean onMouseScroll(double mouseX, double mouseY, double distance) {
      if (this.mouseOutScreen((int)mouseX, (int)mouseY)) {
         return false;
      } else if (!((double)this.offsetY + distance * 3.0 < (double)(-this.getChildButton() + this.height)) && !((double)this.offsetY + distance * 3.0 > 0.0)) {
         this.offsetY += (int)distance * 6;
         return true;
      } else {
         return false;
      }
   }

   public boolean mouseOutScreen(int mouseX, int mouseY) {
      return mouseX < this.x || mouseX > this.x + this.width || mouseY < this.y || mouseY > this.y + this.height;
   }
}
