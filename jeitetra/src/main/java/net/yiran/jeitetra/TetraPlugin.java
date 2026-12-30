package net.yiran.jeitetra;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.IExtraIngredientRegistration;
import mezz.jei.api.registration.IIngredientAliasRegistration;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.CreativeModeTabRegistry;
import net.yiran.jeitetra.ingredient.ImprovementDataIngredient;
import net.yiran.jeitetra.ingredient.ItemEffectIngredient;
import net.yiran.jeitetra.ingredient.MaterialDataIngredient;
import net.yiran.jeitetra.itemsubtype.ModularSubtypeInterpreter;
import net.yiran.jeitetra.itemsubtype.ScrollSubtypeInterpreter;
import net.yiran.jeitetra.recipe.ActionRecipeCategory;
import net.yiran.jeitetra.recipe.AliActionRecipeCategory;
import net.yiran.jeitetra.recipe.EffectRecipeCategory;
import net.yiran.jeitetra.recipe.ImprovementDataRecipeCategory;
import net.yiran.jeitetra.recipe.MaterialRecipeCategory;
import net.yiran.jeitetra.recipe.ModuleRecipeCategory;
import net.yiran.jeitetra.recipe.ReplacementRecipeCategory;
import net.yiran.jeitetra.recipemanager.ImprovementSimpleRecipeManagerPlugin;
import net.yiran.jeitetra.recipemanager.ItemEffectSimpleRecipeManagerPlugin;
import net.yiran.jeitetra.recipemanager.MaterialSimpleRecipeManagerPlugin;
import net.yiran.jeitetra.recipemanager.ModuleSimpleRecipeManagerPlugin;
import net.yiran.jeitetra.util.ItemUtil;
import net.yiran.jeitetra.util.ModuleData;
import net.yiran.jeitetra.util.TetraReflection;
import net.yiran.jeitetra.util.helper.ImprovementDataHelper;
import se.mickelus.mutil.data.DataStore;
import se.mickelus.tetra.ClientScheduler;
import se.mickelus.tetra.ServerScheduler;
import se.mickelus.tetra.blocks.scroll.ScrollItem;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.module.ModuleRegistry;

@JeiPlugin
public class TetraPlugin implements IModPlugin {
   public ResourceLocation getPluginUid() {
      return ResourceLocation.fromNamespaceAndPath("jeitetra", "common");
   }

   public void registerAdvanced(IAdvancedRegistration registration) {
      registration.addTypedRecipeManagerPlugin(EffectRecipeCategory.recipeType, ItemEffectSimpleRecipeManagerPlugin.INSTANCE);
      registration.addTypedRecipeManagerPlugin(MaterialRecipeCategory.recipeType, MaterialSimpleRecipeManagerPlugin.INSTANCE);
      registration.addTypedRecipeManagerPlugin(ModuleRecipeCategory.recipeType, ModuleSimpleRecipeManagerPlugin.INSTANCE);
      registration.addTypedRecipeManagerPlugin(ImprovementDataRecipeCategory.recipeType, ImprovementSimpleRecipeManagerPlugin.INSTANCE);
   }

   public void registerItemSubtypes(ISubtypeRegistration registration) {
      if ((Boolean)Config.JeiSubtypeScrollItem.get()) {
         registration.registerSubtypeInterpreter(ScrollItem.instance, ScrollSubtypeInterpreter.INSTANCE);
      }

      for (String itemKey : Config.JeiSubtypeModularItem.get()) {
         Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemKey));
         if (item != null) {
            registration.registerSubtypeInterpreter(item, ModularSubtypeInterpreter.INSTANCE);
         }
      }
   }

   public void registerIngredientAliases(IIngredientAliasRegistration registration) {
      List<ItemStack> list = CreativeModeTabRegistry.getSortedCreativeModeTabs()
         .stream()
         .map(CreativeModeTab::getDisplayItems)
         .flatMap(Collection::stream)
         .filter(stack -> stack.is(ScrollItem.instance))
         .toList();
      registration.addAliases(VanillaTypes.ITEM_STACK, list, "scroll");
      DataManager.instance.materialData.getData().values().forEach(materialData -> {
         List<ItemStack> items = materialData.material != null ? List.of(materialData.material.getApplicableItemStacks()) : null;
         if (items != null && !items.isEmpty()) {
            registration.addAliases(VanillaTypes.ITEM_STACK, items, materialData.category);
            registration.addAliases(VanillaTypes.ITEM_STACK, items, "material");
         }
      });
   }

   public void registerIngredients(IModIngredientRegistration registration) {
      ImprovementDataHelper.ClearCache();
      registration.register(
         ItemEffectIngredient.INSTANCE, (Boolean)Config.ShowAllEffects.get() ? getAllEffects() : List.of(), ItemEffectIngredient.INSTANCE, ItemEffectIngredient.INSTANCE
      );
      registration.register(
         MaterialDataIngredient.INSTANCE,
         (Boolean)Config.ShowAllMaterials.get() ? DataManager.instance.materialData.getData().values().stream().toList() : List.of(),
         MaterialDataIngredient.INSTANCE,
         MaterialDataIngredient.INSTANCE
      );
      registration.register(
         ImprovementDataIngredient.INSTANCE,
         (Boolean)Config.ShowAllImprovements.get() ? this.flatData(DataManager.instance.improvementData) : List.of(),
         ImprovementDataIngredient.INSTANCE,
         ImprovementDataIngredient.INSTANCE
      );
   }

   public void registerCategories(IRecipeCategoryRegistration registration) {
      IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
      registration.addRecipeCategories(
         new IRecipeCategory[]{
            (IRecipeCategory)(this.isAliLoaded() ? new AliActionRecipeCategory(guiHelper) : new ActionRecipeCategory(guiHelper)),
            new ReplacementRecipeCategory(guiHelper),
            new EffectRecipeCategory(guiHelper),
            new MaterialRecipeCategory(guiHelper),
            new ModuleRecipeCategory(guiHelper),
            new ImprovementDataRecipeCategory(guiHelper)
         }
      );
   }

   public void registerRecipes(IRecipeRegistration registration) {
      this.currentSchedule(
         () -> {
            if (this.isAliLoaded()) {
               AliActionRecipeCategory.registerLootData(registration);
            }

            registration.addRecipes(EffectRecipeCategory.recipeType, getAllEffects());
            registration.addRecipes(ActionRecipeCategory.recipeType, this.flatData(DataManager.instance.actionData));
            registration.addRecipes(
               ReplacementRecipeCategory.recipeType,
               DataManager.instance.replacementData.getData().values().stream().flatMap(Arrays::stream).filter(replacementDefinition -> {
                  if (!(Boolean)Config.FilterEmptyReplacement.get()) {
                     return true;
                  } else {
                     List<ItemStack> items = ItemUtil.getItemsFromItemPredicate(replacementDefinition.predicate);
                     return items != null && !items.isEmpty();
                  }
               }).toList()
            );
            registration.addRecipes(ImprovementDataRecipeCategory.recipeType, this.flatData(DataManager.instance.improvementData));
            registration.addRecipes(MaterialRecipeCategory.recipeType, DataManager.instance.materialData.getData().values().stream().toList());
            registration.addRecipes(
               ModuleRecipeCategory.recipeType,
               ModuleRegistry.instance
                  .getAllModules()
                  .stream()
                  .flatMap(module -> Arrays.stream(module.getVariantData()).map(variantData -> new ModuleData(module, variantData)))
                  .toList()
            );
         }
      );
   }

   public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
      Item basicWorkbench = BuiltInRegistries.ITEM.get(ResourceLocation.parse("tetra:basic_workbench"));
      Item forgedWorkbench = BuiltInRegistries.ITEM.get(ResourceLocation.parse("tetra:forged_workbench"));
      registration.addRecipeCatalysts(ActionRecipeCategory.recipeType, new ItemLike[]{basicWorkbench, forgedWorkbench});
      registration.addRecipeCatalysts(ReplacementRecipeCategory.recipeType, new ItemLike[]{basicWorkbench, forgedWorkbench});
   }

   public void registerExtraIngredients(IExtraIngredientRegistration registration) {
      if ((Boolean)Config.OutputReplacementItem.get()) {
         registration.addExtraItemStacks(
            DataManager.instance.replacementData.getData().values().stream().flatMap(Arrays::stream).map(r -> r.itemStack).toList()
         );
      }
   }

   public <T> List<T> flatData(DataStore<T[]> store) {
      return store.getData().values().stream().flatMap(Arrays::stream).toList();
   }

   public void currentSchedule(Runnable run) {
      if (JEITetra.TMRVLOAD) {
         run.run();
      } else if (FMLEnvironment.dist == Dist.CLIENT) {
         ClientScheduler.schedule(1, run);
      } else {
         ServerScheduler.schedule(1, run);
      }
   }

   public static List<ItemEffect> getAllEffects() {
      return TetraReflection.getAllEffects().stream()
         .filter(effect -> effect != null && effect.getKey() != null && !effect.getKey().startsWith("**"))
         .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
   }

   private boolean isAliLoaded() {
      return ModList.get().isLoaded("ali");
   }
}
