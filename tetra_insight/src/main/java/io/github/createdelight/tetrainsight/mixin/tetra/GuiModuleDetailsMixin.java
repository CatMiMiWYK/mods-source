package io.github.createdelight.tetrainsight.mixin.tetra;

import io.github.createdelight.tetrainsight.client.WorkbenchModuleMetadataButtonGui;
import io.github.createdelight.tetrainsight.client.WorkbenchModuleMetadataPanelGui;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiTexture;
import se.mickelus.tetra.aspect.ItemAspect;
import se.mickelus.tetra.blocks.workbench.gui.GuiModuleDetails;
import se.mickelus.tetra.blocks.workbench.gui.RepairInfoGui;
import se.mickelus.tetra.gui.AspectIconGui;
import se.mickelus.tetra.gui.GuiSynergyIndicator;
import se.mickelus.tetra.module.ItemModule;
import se.mickelus.tetra.module.data.AspectData;

@Mixin(
   value = {GuiModuleDetails.class},
   remap = false
)
public abstract class GuiModuleDetailsMixin {
   @Unique
   private static final int tetraInsight$metadataX = 128;
   @Unique
   private static final int tetraInsight$metadataWidth = 44;
   @Shadow
   @Final
   private GuiElement wrapper;
   @Shadow
   @Final
   private GuiSynergyIndicator synergyIndicator;
   @Shadow
   @Final
   private AspectIconGui aspectIcon;
   @Shadow
   @Final
   private RepairInfoGui repairInfo;
   @Unique
   private WorkbenchModuleMetadataButtonGui tetraInsight$synergyButton;
   @Unique
   private WorkbenchModuleMetadataButtonGui tetraInsight$aspectButton;
   @Unique
   private WorkbenchModuleMetadataPanelGui tetraInsight$metadataPanel;
   @Unique
   private List<Component> tetraInsight$synergyLines = List.of();
   @Unique
   private List<Component> tetraInsight$aspectLines = List.of();
   @Unique
   private String tetraInsight$contextKey = "";
   @Unique
   private int tetraInsight$activePanel;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$addDiscoverableMetadata(CallbackInfo ci) {
      this.synergyIndicator.setX(128);
      this.synergyIndicator.setY(6);
      this.aspectIcon.setX(128);
      this.aspectIcon.setY(20);
      this.tetraInsight$metadataPanel = new WorkbenchModuleMetadataPanelGui(4, 2, () -> {
         this.tetraInsight$activePanel = 0;
         this.tetraInsight$synergyButton.setActive(false);
         this.tetraInsight$aspectButton.setActive(false);
      });
      this.wrapper.addChild(this.tetraInsight$metadataPanel);
      this.tetraInsight$synergyButton = new WorkbenchModuleMetadataButtonGui(
         128,
         6,
         44,
         this::tetraInsight$toggleSynergyPanel,
         color -> ((GuiSynergyIndicatorAccessor)this.synergyIndicator).tetraInsight$getIndicator().setColor(color)
      );
      this.wrapper.addChild(this.tetraInsight$synergyButton);
      this.tetraInsight$aspectButton = new WorkbenchModuleMetadataButtonGui(
         128, 20, 44, this::tetraInsight$toggleAspectPanel, this::tetraInsight$setAspectIconColor
      );
      this.wrapper.addChild(this.tetraInsight$aspectButton);
   }

   @Inject(
      method = {"update"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$updateDiscoverableMetadata(ItemModule module, ItemStack stack, CallbackInfo ci) {
      boolean visible = module != null;
      this.tetraInsight$synergyButton.setVisible(visible);
      this.tetraInsight$aspectButton.setVisible(visible);
      if (!visible) {
         this.tetraInsight$contextKey = "";
         this.tetraInsight$metadataPanel.close();
      } else {
         String variantKey = module.getVariantData(stack).key;
         String nextContextKey = module.getKey() + "|" + variantKey;
         if (!nextContextKey.equals(this.tetraInsight$contextKey)) {
            this.tetraInsight$contextKey = nextContextKey;
            this.tetraInsight$metadataPanel.close();
         }

         GuiTexture indicator = ((GuiSynergyIndicatorAccessor)this.synergyIndicator).tetraInsight$getIndicator();
         int synergyTextureX = ((GuiTextureAccessor)indicator).tetraInsight$getTextureX();

         int synergyColor = switch (synergyTextureX) {
            case 176 -> 16777215;
            case 186 -> 11184810;
            default -> 4210752;
         };
         this.tetraInsight$synergyLines = List.copyOf(((GuiSynergyIndicatorAccessor)this.synergyIndicator).tetraInsight$getTooltip());
         this.tetraInsight$synergyButton
            .update(
               I18n.get("tetra_insight.workbench.module_metadata.synergy", new Object[0]), synergyColor, withOpenHint(this.tetraInsight$synergyLines)
            );
         AspectData aspects = module.getAspects(stack);
         int aspectCount = aspects == null ? 0 : aspects.getValues().size();
         this.tetraInsight$aspectLines = buildAspectLines(aspects);
         this.tetraInsight$aspectButton
            .update(
               I18n.get("tetra_insight.workbench.module_metadata.aspects", new Object[0]),
               aspectCount > 0 ? 16777215 : 4210752,
               withOpenHint(this.tetraInsight$aspectLines)
            );
      }
   }

   @Unique
   private void tetraInsight$toggleSynergyPanel() {
      if (this.tetraInsight$metadataPanel.isVisible() && this.tetraInsight$activePanel == 1) {
         this.tetraInsight$metadataPanel.close();
      } else {
         this.tetraInsight$activePanel = 1;
         this.tetraInsight$synergyButton.setActive(true);
         this.tetraInsight$aspectButton.setActive(false);
         this.tetraInsight$metadataPanel
            .open(I18n.get("tetra_insight.workbench.module_metadata.synergy_title", new Object[0]), this.tetraInsight$synergyLines);
      }
   }

   @Unique
   private void tetraInsight$toggleAspectPanel() {
      if (this.tetraInsight$metadataPanel.isVisible() && this.tetraInsight$activePanel == 2) {
         this.tetraInsight$metadataPanel.close();
      } else {
         this.tetraInsight$activePanel = 2;
         this.tetraInsight$synergyButton.setActive(false);
         this.tetraInsight$aspectButton.setActive(true);
         this.tetraInsight$metadataPanel
            .open(I18n.get("tetra_insight.workbench.module_metadata.aspects_title", new Object[0]), this.tetraInsight$aspectLines);
      }
   }

   @Unique
   private void tetraInsight$setAspectIconColor(int color) {
      this.aspectIcon.getChildren(GuiTexture.class).stream().findFirst().ifPresent(texture -> texture.setColor(color));
   }

   @Unique
   private static List<Component> buildAspectLines(AspectData aspects) {
      if (aspects != null && !aspects.getValues().isEmpty()) {
         List<Component> result = new ArrayList<>();
         aspects.getLevelMap()
            .entrySet()
            .stream()
            .sorted(Comparator.comparing(entry -> ((ItemAspect)entry.getKey()).getKey()))
            .forEach(
               entry -> {
                  ItemAspect aspect = (ItemAspect)entry.getKey();
                  result.add(
                     Component.empty()
                        .append(ItemAspect.getAspectLabel(aspect).withStyle(ChatFormatting.YELLOW))
                        .append(Component.literal(" " + entry.getValue()).withStyle(ChatFormatting.WHITE))
                  );
                  result.add(ItemAspect.getAspectDescription(aspect.getKey()).withStyle(ChatFormatting.GRAY));
                  result.add(Component.empty());
               }
            );
         return List.copyOf(result);
      } else {
         return List.of(Component.translatable("tetra.modular.aspects.empty").withStyle(ChatFormatting.DARK_GRAY));
      }
   }

   @Unique
   private static List<Component> withOpenHint(List<Component> original) {
      List<Component> result = new ArrayList<>(original);
      if (!result.isEmpty()) {
         result.add(Component.empty());
      }

      result.add(
         Component.translatable("tetra_insight.workbench.module_metadata.click").withStyle(new ChatFormatting[]{ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC})
      );
      return List.copyOf(result);
   }
}
