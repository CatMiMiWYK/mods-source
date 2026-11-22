package com.gametechbc.traveloptics.api.boss_screen;

import com.gametechbc.traveloptics.api.client.ScreenBackdrop;
import com.gametechbc.traveloptics.api.utils.GUIColorThemeBuilder;
import com.gametechbc.traveloptics.init.TravelopticsGUIColorThemes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BossScreenData {
   private final Component bossName;
   private final Component bossTitle;
   private final ResourceLocation bossImageLocation;
   private final int bossImageWidth;
   private final int bossImageHeight;
   private final float bossImageScale;
   private final int bossImageOffsetX;
   private final int bossImageOffsetY;
   private final Component loreText;
   private final List<Component> battleSuggestions;
   private final GUIColorThemeBuilder colorTheme;
   private final String bossRegistryKey;
   private final List<BossScreenData.AdvancedInfo> advancedInfoSections;
   private final List<BossScreenData.AdvancedInfo> spoilerInfoSections;
   private final List<BossScreenData.RequiredItem> requiredItems;
   private final List<BossScreenData.RewardItem> rewards;
   private final List<BossScreenData.DifficultyOption> difficultyOptions;
   private final List<Component> personalSuggestions;
   private final ScreenBackdrop backdrop;

   private BossScreenData(BossScreenData.Builder builder) {
      this.bossName = builder.bossName;
      this.bossTitle = builder.bossTitle;
      this.bossImageLocation = builder.bossImageLocation;
      this.bossImageWidth = builder.bossImageWidth;
      this.bossImageHeight = builder.bossImageHeight;
      this.bossImageScale = builder.bossImageScale;
      this.bossImageOffsetX = builder.bossImageOffsetX;
      this.bossImageOffsetY = builder.bossImageOffsetY;
      this.loreText = builder.loreText;
      this.battleSuggestions = builder.battleSuggestions;
      this.personalSuggestions = new ArrayList<>(builder.personalSuggestions);
      this.colorTheme = builder.colorTheme;
      this.bossRegistryKey = builder.bossRegistryKey;
      this.advancedInfoSections = builder.advancedInfoSections;
      this.spoilerInfoSections = builder.spoilerInfoSections;
      this.requiredItems = new ArrayList<>(builder.requiredItems);
      this.rewards = new ArrayList<>(builder.rewards);
      this.difficultyOptions = new ArrayList<>(builder.difficultyOptions);
      this.backdrop = builder.backdrop;
   }

   public Component getBossName() {
      return this.bossName;
   }

   public Component getBossTitle() {
      return this.bossTitle;
   }

   public ResourceLocation getBossImageLocation() {
      return this.bossImageLocation;
   }

   public int getBossImageWidth() {
      return this.bossImageWidth;
   }

   public int getBossImageHeight() {
      return this.bossImageHeight;
   }

   public float getBossImageScale() {
      return this.bossImageScale;
   }

   public int getBossImageOffsetX() {
      return this.bossImageOffsetX;
   }

   public int getBossImageOffsetY() {
      return this.bossImageOffsetY;
   }

   public Component getLoreText() {
      return this.loreText;
   }

   public List<Component> getBattleSuggestions() {
      return this.battleSuggestions;
   }

   public GUIColorThemeBuilder getColorTheme() {
      return this.colorTheme;
   }

   public String getBossRegistryKey() {
      return this.bossRegistryKey;
   }

   public List<BossScreenData.AdvancedInfo> getAdvancedInfoSections() {
      return this.advancedInfoSections;
   }

   public List<BossScreenData.AdvancedInfo> getSpoilerInfoSections() {
      return this.spoilerInfoSections;
   }

   public List<BossScreenData.RequiredItem> getRequiredItems() {
      return this.requiredItems;
   }

   public List<BossScreenData.RewardItem> getRewards() {
      return this.rewards;
   }

   public List<BossScreenData.DifficultyOption> getDifficultyOptions() {
      return this.difficultyOptions;
   }

   public boolean hasDifficulties() {
      return !this.difficultyOptions.isEmpty();
   }

   public List<Component> getPersonalSuggestions() {
      return this.personalSuggestions;
   }

   public boolean hasPersonalSuggestions() {
      return !this.personalSuggestions.isEmpty();
   }

   public ScreenBackdrop getBackdrop() {
      return this.backdrop;
   }

   public boolean hasBackdrop() {
      return this.backdrop != null;
   }

   public static BossScreenData.Builder builder(String registryKey) {
      return new BossScreenData.Builder(registryKey);
   }

   public static class AdvancedInfo {
      private final Component title;
      private final Component description;

      public AdvancedInfo(Component title, Component description) {
         this.title = title;
         this.description = description;
      }

      public Component getTitle() {
         return this.title;
      }

      public Component getDescription() {
         return this.description;
      }
   }

   public static class Builder {
      private final String bossRegistryKey;
      private Component bossName = Component.translatable("gui.traveloptics.boss_screen.unknown.name");
      private Component bossTitle = Component.translatable("gui.traveloptics.boss_screen.unknown.title");
      private ResourceLocation bossImageLocation = null;
      private int bossImageWidth = -1;
      private int bossImageHeight = -1;
      private float bossImageScale = -1.0F;
      private int bossImageOffsetX = 0;
      private int bossImageOffsetY = 0;
      private Component loreText = Component.translatable("gui.traveloptics.boss_screen.unknown.lore");
      private List<Component> battleSuggestions = List.of();
      private List<Component> personalSuggestions = new ArrayList<>();
      private GUIColorThemeBuilder colorTheme;
      private List<BossScreenData.AdvancedInfo> advancedInfoSections = new ArrayList<>();
      private List<BossScreenData.AdvancedInfo> spoilerInfoSections = new ArrayList<>();
      private final List<BossScreenData.RequiredItem> requiredItems = new ArrayList<>();
      private final List<BossScreenData.RewardItem> rewards = new ArrayList<>();
      private final List<BossScreenData.DifficultyOption> difficultyOptions = new ArrayList<>();
      private ScreenBackdrop backdrop = null;

      private Builder(String registryKey) {
         this.bossRegistryKey = registryKey;
         this.colorTheme = TravelopticsGUIColorThemes.ENDER;
      }

      public BossScreenData.Builder bossName(Component name) {
         this.bossName = name;
         return this;
      }

      public BossScreenData.Builder bossTitle(Component title) {
         this.bossTitle = title;
         return this;
      }

      public BossScreenData.Builder bossImage(ResourceLocation location, int width, int height, float scale, int offsetX, int offsetY) {
         this.bossImageLocation = location;
         this.bossImageWidth = width;
         this.bossImageHeight = height;
         this.bossImageScale = scale;
         this.bossImageOffsetX = offsetX;
         this.bossImageOffsetY = offsetY;
         return this;
      }

      public BossScreenData.Builder lore(Component lore) {
         this.loreText = lore;
         return this;
      }

      public BossScreenData.Builder suggestions(List<Component> suggestions) {
         this.battleSuggestions = suggestions;
         return this;
      }

      public BossScreenData.Builder suggestions(Component... suggestions) {
         this.battleSuggestions = List.of(suggestions);
         return this;
      }

      public BossScreenData.Builder addPersonalSuggestion(Component suggestion) {
         this.personalSuggestions.add(suggestion);
         return this;
      }

      public BossScreenData.Builder personalSuggestions(Component... suggestions) {
         this.personalSuggestions = new ArrayList<>(List.of(suggestions));
         return this;
      }

      public BossScreenData.Builder personalSuggestions(List<Component> suggestions) {
         this.personalSuggestions = new ArrayList<>(suggestions);
         return this;
      }

      public BossScreenData.Builder backdrop(ScreenBackdrop backdrop) {
         this.backdrop = backdrop;
         return this;
      }

      public BossScreenData.Builder colorTheme(GUIColorThemeBuilder theme) {
         this.colorTheme = theme;
         return this;
      }

      public BossScreenData.Builder addAdvancedInfo(Component title, Component description) {
         this.advancedInfoSections.add(new BossScreenData.AdvancedInfo(title, description));
         return this;
      }

      public BossScreenData.Builder addSpoilerAdvancedInfo(Component title, Component description) {
         this.spoilerInfoSections.add(new BossScreenData.AdvancedInfo(title, description));
         return this;
      }

      public BossScreenData.Builder advancedInfo(List<BossScreenData.AdvancedInfo> sections) {
         this.advancedInfoSections = new ArrayList<>(sections);
         return this;
      }

      public BossScreenData build() {
         if (this.bossImageLocation == null || this.bossImageWidth > 0 && this.bossImageHeight > 0 && !(this.bossImageScale <= 0.0F)) {
            return new BossScreenData(this);
         } else {
            throw new IllegalStateException("Boss image requires width, height, and scale to be set via bossImage() method");
         }
      }

      public BossScreenData.Builder requiredItem(ItemStack item, int quantity) {
         this.requiredItems.add(new BossScreenData.RequiredItem(item, quantity));
         return this;
      }

      public BossScreenData.Builder requiredItem(ItemStack item) {
         return this.requiredItem(item, 1);
      }

      public BossScreenData.Builder requiredItems(List<BossScreenData.RequiredItem> items) {
         this.requiredItems.addAll(items);
         return this;
      }

      public BossScreenData.Builder reward(ItemStack item, BossScreenData.RewardRarity rarity) {
         this.rewards.add(new BossScreenData.RewardItem(item, rarity));
         return this;
      }

      public BossScreenData.Builder difficultyOption(Component name, int difficultyIndex, List<Component> bonuses) {
         this.difficultyOptions.add(new BossScreenData.DifficultyOption(name, difficultyIndex, bonuses));
         return this;
      }

      public BossScreenData.Builder difficultyOptions(List<BossScreenData.DifficultyOption> options) {
         this.difficultyOptions.addAll(options);
         return this;
      }
   }

   public static class DifficultyOption {
      private final Component name;
      private final int difficultyIndex;
      private final List<Component> bonuses;

      public DifficultyOption(Component name, int difficultyIndex, List<Component> bonuses) {
         this.name = name;
         this.difficultyIndex = difficultyIndex;
         this.bonuses = new ArrayList<>(bonuses);
      }

      public Component getName() {
         return this.name;
      }

      public int getDifficultyIndex() {
         return this.difficultyIndex;
      }

      public List<Component> getBonuses() {
         return this.bonuses;
      }
   }

   public static class RequiredItem {
      private final ItemStack item;
      private final int quantity;

      public RequiredItem(ItemStack item, int quantity) {
         this.item = item;
         this.quantity = quantity;
      }

      public ItemStack getItem() {
         return this.item;
      }

      public int getQuantity() {
         return this.quantity;
      }
   }

   public static class RewardItem {
      private final ItemStack item;
      private final BossScreenData.RewardRarity rarity;

      public RewardItem(ItemStack item, BossScreenData.RewardRarity rarity) {
         this.item = item;
         this.rarity = rarity;
      }

      public ItemStack getItem() {
         return this.item;
      }

      public BossScreenData.RewardRarity getRarity() {
         return this.rarity;
      }
   }

   public static enum RewardRarity {
      NORMAL(-1996488705, 1157627903),
      UNCOMMON(-11141291, 1714661939),
      RARE(-16733441, 1711311069),
      EPIC(-4504321, 1720202188),
      LEGENDARY(-2838729, 1723833136);

      private final int glowColor;
      private final int frameColor;

      private RewardRarity(int glowColor, int frameColor) {
         this.glowColor = glowColor;
         this.frameColor = frameColor;
      }

      public int getGlowColor() {
         return this.glowColor;
      }

      public int getFrameColor() {
         return this.frameColor;
      }
   }
}
