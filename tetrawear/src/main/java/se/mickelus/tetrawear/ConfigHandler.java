package se.mickelus.tetrawear;

import javax.annotation.ParametersAreNonnullByDefault;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;
import se.mickelus.mutil.gui.GuiAttachment;
import se.mickelus.tetrawear.item.ModularBootsArmor;
import se.mickelus.tetrawear.item.ModularChestArmor;
import se.mickelus.tetrawear.item.ModularHelmetArmor;
import se.mickelus.tetrawear.item.ModularLeggingsArmor;
import se.mickelus.tetrawear.systems.energy.EnergyConfigMode;
import se.mickelus.tetrawear.systems.energy.EnergySystem;
import se.mickelus.tetrawear.systems.energy.gui.EnergyOverlay;
import se.mickelus.tetrawear.systems.temperature.gui.TemperatureOverlay;

@ParametersAreNonnullByDefault
public class ConfigHandler {
    public static final Server server;
    static final ModConfigSpec serverSpec;
    public static Client client;
    static ModConfigSpec clientSpec;

    public static void setup(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, serverSpec);
        modContainer.getEventBus().addListener(server::onLoad);
        modContainer.getEventBus().addListener(server::onReload);
        if (FMLEnvironment.dist.isClient()) {
            setupClient();
            modContainer.registerConfig(ModConfig.Type.CLIENT, clientSpec);
            modContainer.getEventBus().addListener(client::onLoad);
            modContainer.getEventBus().addListener(client::onReload);
        }
    }

    @OnlyIn(value = Dist.CLIENT)
    private static void setupClient() {
        Pair<Client, ModConfigSpec> specPair = new ModConfigSpec.Builder().configure(Client::new);
        clientSpec = specPair.getRight();
        client = specPair.getLeft();
    }

    static {
        Pair<Server, ModConfigSpec> specPair = new ModConfigSpec.Builder().configure(Server::new);
        serverSpec = specPair.getRight();
        server = specPair.getLeft();
    }

    public static class Server {
        public ModConfigSpec.BooleanValue optInFeatures;
        public ModConfigSpec.BooleanValue energyEnabled;
        public ModConfigSpec.IntValue energyTickRate;
        public ModConfigSpec.IntValue energyPurgeDelay;
        public ModConfigSpec.IntValue energySyncRate;
        public ModConfigSpec.DoubleValue energyMaxAgilityBonus;
        public ModConfigSpec.DoubleValue energyMaxHotMultiplier;
        public ModConfigSpec.DoubleValue energyMaxSearingMultiplier;
        public ModConfigSpec.IntValue energyRegenDelay;
        public ModConfigSpec.DoubleValue energyRegenAgilityBonus;
        public ModConfigSpec.DoubleValue energyRegenBase;
        public ModConfigSpec.DoubleValue energyRegenColdMultiplier;
        public ModConfigSpec.DoubleValue energyRegenFreezingMultiplier;
        public ModConfigSpec.BooleanValue energyRegenSprintCooldown;
        public ModConfigSpec.EnumValue<EnergyConfigMode> energyRegenCrouchCooldown;
        public ModConfigSpec.DoubleValue clearExhaustMin;
        public ModConfigSpec.DoubleValue clearExhaustFactor;
        public ModConfigSpec.DoubleValue clearExhaustMax;
        public ModConfigSpec.DoubleValue exhaustRegenFactor;
        public ModConfigSpec.DoubleValue exhaustAttackMultiplier;
        public ModConfigSpec.DoubleValue exhaustMiningMultiplier;
        public ModConfigSpec.DoubleValue energyMiningMultiplier;
        public ModConfigSpec.DoubleValue energyMiningCost;
        public ModConfigSpec.EnumValue<EnergyConfigMode> energyMiningEnabled;
        public ModConfigSpec.BooleanValue energyMiningAlwaysPreventRegen;
        public ModConfigSpec.DoubleValue energyAttackMultiplier;
        public ModConfigSpec.DoubleValue energyAttackCost;
        public ModConfigSpec.EnumValue<EnergyConfigMode> energyAttackEnabled;
        public ModConfigSpec.EnumValue<EnergyConfigMode> energyAttackMissCostEnabled;
        public ModConfigSpec.BooleanValue energyAttackAlwaysPreventRegen;
        public ModConfigSpec.DoubleValue energyAttackSpeedCostMultiplier;
        public ModConfigSpec.DoubleValue energyDefenceMinCost;
        public ModConfigSpec.DoubleValue energyDefenceMaxCost;
        public ModConfigSpec.DoubleValue energyDefenceCostFactor;
        public ModConfigSpec.EnumValue<EnergyConfigMode> energyDefenceEnabled;
        public ModConfigSpec.BooleanValue energyDefenceAlwaysPreventRegen;
        public ModConfigSpec.EnumValue<EnergyConfigMode> energyInstantUseBlockEnabled;
        public ModConfigSpec.EnumValue<EnergyConfigMode> energyInstantUseEntityEnabled;
        public ModConfigSpec.EnumValue<EnergyConfigMode> energyInstantUseUntargetedEnabled;
        public ModConfigSpec.BooleanValue energyInstantUseIncludeAllItems;
        public ModConfigSpec.DoubleValue energyInstantUseCost;
        public ModConfigSpec.BooleanValue energyInstantUseAlwaysPreventRegen;
        public ModConfigSpec.EnumValue<EnergyConfigMode> energyContinuousUseEnabled;
        public ModConfigSpec.BooleanValue energyContinuousUseIncludeAllItems;
        public ModConfigSpec.DoubleValue energyContinuousUseTickCost;
        public ModConfigSpec.BooleanValue energyContinuousUseAlwaysPreventRegen;
        public ModConfigSpec.EnumValue<EnergyConfigMode> energyBowEnabled;
        public ModConfigSpec.BooleanValue energyBowIncludeAllRangedWeapons;
        public ModConfigSpec.DoubleValue energyBowDrawTickCost;
        public ModConfigSpec.BooleanValue energyBowAlwaysPreventRegen;
        public ModConfigSpec.BooleanValue energyShieldIncludeAllItems;
        public ModConfigSpec.DoubleValue energyShieldTickCost;
        public ModConfigSpec.DoubleValue energyShieldBlockCostFactor;
        public ModConfigSpec.DoubleValue energyShieldBlockCostFlat;
        public ModConfigSpec.BooleanValue energyShieldAlwaysPreventRegen;
        public ModConfigSpec.BooleanValue temperatureEnabled;
        public ModConfigSpec.BooleanValue dodgeEnabled;
        public ModConfigSpec.DoubleValue dodgeHorizontalStrength;
        public ModConfigSpec.DoubleValue dodgeVerticalStrength;
        public ModConfigSpec.DoubleValue dodgeEnergyCost;
        public ModConfigSpec.DoubleValue dodgeSaturationCost;
        public ModConfigSpec.BooleanValue facingBasedStealth;
        public ModConfigSpec.IntValue honeHelmetBase;
        public ModConfigSpec.IntValue honeHelmetIntegrityMultiplier;
        public ModConfigSpec.IntValue honeChestBase;
        public ModConfigSpec.IntValue honeChestIntegrityMultiplier;
        public ModConfigSpec.IntValue honeLeggingsBase;
        public ModConfigSpec.IntValue honeLeggingsIntegrityMultiplier;
        public ModConfigSpec.IntValue honeBootsBase;
        public ModConfigSpec.IntValue honeBootsIntegrityMultiplier;
        public ModConfigSpec.IntValue honeWearKillEntityAmount;
        public ModConfigSpec.IntValue honeWearBreakBlockAmount;
        public ModConfigSpec.DoubleValue honeWearBreakBlockChance;

        Server(ModConfigSpec.Builder builder) {
            builder.push("systems");
            this.optInFeatures = builder.comment("Causes enabled systems to only become active for players that are wearing modular armor").define("opt_in_features", false);
            builder.push("energy");
            this.energyEnabled = builder.comment("Enable/disable the energy system").define("enable", true);
            this.energyTickRate = builder.comment("The number of ticks between updates for the energy system").defineInRange("tick_rate", 4, 1, Integer.MAX_VALUE);
            this.energyPurgeDelay = builder.comment("The amount of ticks before a players energy instance gets purged").defineInRange("purge_delay", 1200, 1, Integer.MAX_VALUE);
            this.energySyncRate = builder.comment("The number of ticks between energy syncs to the client").defineInRange("sync_rate", 10, 1, Integer.MAX_VALUE);
            this.energyMaxAgilityBonus = builder.comment("The amount of max energy gained per point of agility").defineInRange("max_agility_bonus", 0.1, 0.0, Double.MAX_VALUE);
            this.energyRegenDelay = builder.comment("The amount of energy system ticks of not using energy a player needs to start regenerating energy, multiply this by tick_rate to get the actual delay").defineInRange("regen_delay", 15, 0, Integer.MAX_VALUE);
            this.energyRegenBase = builder.comment("The base amount of energy regenerated per tick").defineInRange("regen_base", 0.05, 0.0, Double.MAX_VALUE);
            this.energyRegenAgilityBonus = builder.comment("The amount of energy regeneration gained per point of agility").defineInRange("regen_agility_bonus", 0.0025, 0.0, Double.MAX_VALUE);
            this.energyRegenSprintCooldown = builder.comment("Trigger energy regeneration cooldown while the player is sprinting").define("regen_sprint_cooldown", false);
            this.energyRegenCrouchCooldown = builder.comment("Whether crouching triggers the energy regeneration cooldown: ON (always), OFF (never), REQUIRES_ATTRIBUTE (only when the stealth attribute is present, which gets a bit weird as crouching always stealth the player regardless of the attribute being present)").defineEnum("regen_crouch_cooldown", EnergyConfigMode.ON);
            builder.push("temperature_modifiers").comment("Configure how player temperature affects the player's energy");
            this.energyMaxHotMultiplier = builder.comment("Energy multiplier for players in hot conditions").defineInRange("max_hot_multiplier", 0.7, 0.0, Double.MAX_VALUE);
            this.energyMaxSearingMultiplier = builder.comment("Energy multiplier for players in searing conditions").defineInRange("max_searing_multiplier", 0.4, 0.0, Double.MAX_VALUE);
            this.energyRegenColdMultiplier = builder.comment("Energy regeneration multiplier for players in cold conditions").defineInRange("regen_cold_multiplier", 0.5, 0.0, Double.MAX_VALUE);
            this.energyRegenFreezingMultiplier = builder.comment("Energy regeneration multiplier for players in freezing conditions").defineInRange("regen_freezing_multiplier", 0.25, 0.0, Double.MAX_VALUE);
            builder.pop();
            builder.push("exhaust").comment("Configure values for how exhaustion affects energy");
            this.clearExhaustFactor = builder.comment("Exhaustion is removed when energy reaches this percentage of max energy, e.g. a value of 0.5 would cause exhaustion to be removed when energy is at 50%").defineInRange("exhaust_clear_factor", 0.6666, 0.0, 1.0);
            this.clearExhaustMin = builder.comment("Acts as a minimum bound for the clear threshold, if factor * maxEnergy < min, then exhaust will clear when energy reaches min. Exhaustion clears at 100% energy if min value is higher than max energy. Set to 0 to disable.").defineInRange("min", 1.0, 0.0, Double.MAX_VALUE);
            this.clearExhaustMax = builder.comment("Acts as a maximum bound for the clear threshold, if factor * maxEnergy > max, then exhaust will clear when energy reaches max. Set to -1 to disable.").defineInRange("max", -1.0, -1.0, Double.MAX_VALUE);
            this.exhaustRegenFactor = builder.comment("Energy regeneration is multiplied by this factor while the player is exhausted").defineInRange("regen_factor", 0.5, 0.001, Double.MAX_VALUE);
            builder.pop();
            builder.push("energy_mining_effects").comment("Configure mining bonuses gained from using energy");
            this.energyMiningMultiplier = builder.comment("Mining speed multiplier applied while the player has energy").defineInRange("energy_mining_multiplier", 2.0, 0.0, Double.MAX_VALUE);
            this.energyMiningCost = builder.comment("Energy drained per tick while mining").defineInRange("energy_mining_cost", 0.08, 0.0, Double.MAX_VALUE);
            this.energyMiningEnabled = builder.comment("Whether the mining energy effect is active: ON (always), OFF (never), REQUIRES_ATTRIBUTE (only when the energy harvest speed attribute is present)").defineEnum("energy_mining_enabled", EnergyConfigMode.REQUIRES_ATTRIBUTE);
            this.energyMiningAlwaysPreventRegen = builder.comment("Trigger energy regeneration cooldown when mining regardless of the effect being active. Only relevant when energy_mining_enabled is REQUIRES_ATTRIBUTE.").define("energy_mining_always_prevent_regen", true);
            this.exhaustMiningMultiplier = builder.comment("Harvest speed multiplier while the player is exhausted, a value of 1 would result in no penalty, and a value of 0 would make the player unable to harvest blocks while exhausted..").defineInRange("exhaust_mining_multiplier", 1.0, 0.0, Double.MAX_VALUE);
            builder.pop();
            builder.push("energy_attack_effects").comment("Configure attack bonuses gained from using energy");
            this.energyAttackMultiplier = builder.comment("Attack damage multiplier applied while the player has energy").defineInRange("energy_attack_multiplier", 1.2, 0.0, Double.MAX_VALUE);
            this.energyAttackCost = builder.comment("Energy drained per attack (hitting an entity or swinging in the air, drain from clicking blocks is determined by mining energy cost)").defineInRange("energy_attack_cost", 0.1, 0.0, Double.MAX_VALUE);
            this.energyAttackEnabled = builder.comment("Whether the attack energy effect is active: ON (always), OFF (never), REQUIRES_ATTRIBUTE (only when the energy attack damage attribute is present)").defineEnum("energy_attack_enabled", EnergyConfigMode.REQUIRES_ATTRIBUTE);
            this.energyAttackMissCostEnabled = builder.comment("Whether swinging in the air costs energy: ON (always), OFF (never), REQUIRES_ATTRIBUTE (only when the attack energy effect is active)").defineEnum("energy_attack_miss_cost_enabled", EnergyConfigMode.REQUIRES_ATTRIBUTE);
            this.energyAttackAlwaysPreventRegen = builder.comment("Trigger energy regeneration cooldown when attacking regardless of the effect being active. Only relevant when energy_attack_enabled is REQUIRES_ATTRIBUTE.").define("energy_attack_always_prevent_regen", true);
            this.energyAttackSpeedCostMultiplier = builder.comment("Energy cost multiplier for items with slower attack speed. The multiplier scales inversely with attack speed, the full multiplier is applied at 0 attack speed, and no multiplier is applied at 4 attack speed (default unarmed speed).").defineInRange("energy_attack_speed_cost_multiplier", 4.0, 0.0, Double.MAX_VALUE);
            this.exhaustAttackMultiplier = builder.comment("Attack damage multiplier while the player is exhausted, a value of 1 would result in no penalty, and a value of 0 would cause the player to deal no damage while exhausted.").defineInRange("attack_multiplier", 1.0, 0.0, Double.MAX_VALUE);
            builder.pop();
            builder.push("energy_defence_effects").comment("Configure defence bonuses gained from using energy");
            this.energyDefenceCostFactor = builder.comment("Determines energy drained when taking damage, calculated as: damageTaken * factor").defineInRange("energy_defence_cost_factor", 0.04, 0.0, Double.MAX_VALUE);
            this.energyDefenceMinCost = builder.comment("Minimum energy drained when taking damage").defineInRange("energy_defence_min_cost", 0.04, 0.0, Double.MAX_VALUE);
            this.energyDefenceMaxCost = builder.comment("Maximum energy drained when taking damage").defineInRange("energy_defence_max_cost", 1.0, 0.0, Double.MAX_VALUE);
            this.energyDefenceEnabled = builder.comment("Whether the defence energy effect is active: ON (always), OFF (never), REQUIRES_ATTRIBUTE (only when the energy defence attribute is present)").defineEnum("energy_defence_enabled", EnergyConfigMode.REQUIRES_ATTRIBUTE);
            this.energyDefenceAlwaysPreventRegen = builder.comment("Trigger energy regeneration cooldown when taking damage regardless of the effect being active. Only relevant when energy_defence_enabled is REQUIRES_ATTRIBUTE.").define("energy_defence_always_prevent_regen", true);
            builder.pop();
            builder.push("energy_bow_effects").comment("Configure how energy behaves when drawing bows and crossbows");
            this.energyBowEnabled = builder.comment("Whether the bow energy effect is active: ON (always), OFF (never), REQUIRES_ATTRIBUTE (only when the tetra draw strength or draw speed attribute is present, e.g. granted by armor)").defineEnum("energy_bow_enabled", EnergyConfigMode.REQUIRES_ATTRIBUTE);
            this.energyBowIncludeAllRangedWeapons = builder.comment("Include bows and crossbows that extend the vanilla classes in addition to tetra modular bows/crossbows. The energy_bow_exclude tag excludes specific items, the energy_bow_include tag includes specific items regardless of this setting.").define("energy_bow_include_all_ranged_weapons", false);
            this.energyBowDrawTickCost = builder.comment("Energy drained per tick while drawing a bow or crossbow").defineInRange("energy_bow_draw_tick_cost", 0.01, 0.0, Double.MAX_VALUE);
            this.energyBowAlwaysPreventRegen = builder.comment("Trigger energy regeneration cooldown while drawing a bow or crossbow regardless of the effect being active. Only relevant when energy_bow_enabled is REQUIRES_ATTRIBUTE.").define("energy_bow_always_prevent_regen", true);
            builder.pop();
            builder.push("energy_shield_effects").comment("Configure how energy behaves when blocking with a shield. Applies to items that can perform the shield block action.");
            this.energyShieldIncludeAllItems = builder.comment("Include all blockable items by default. The energy_shield_exclude tag excludes items when this is true, the energy_shield_include tag includes items when this is false.").define("energy_shield_include_all_items", true);
            this.energyShieldTickCost = builder.comment("Energy drained per tick while actively raising a shield, set to 0 to disable").defineInRange("energy_shield_tick_cost", 0.01, 0.0, Double.MAX_VALUE);
            this.energyShieldBlockCostFactor = builder.comment("Energy drained per point of damage blocked when blocking an attack with a shield, set to 0 to disable").defineInRange("energy_shield_block_cost_factor", 0.05, 0.0, Double.MAX_VALUE);
            this.energyShieldBlockCostFlat = builder.comment("Flat energy drained each time an attack is blocked with a shield, in addition to the per-damage cost").defineInRange("energy_shield_block_cost_flat", 0.0, 0.0, Double.MAX_VALUE);
            this.energyShieldAlwaysPreventRegen = builder.comment("Trigger energy regeneration cooldown while raising a shield regardless of whether it drains energy").define("energy_shield_always_prevent_regen", true);
            builder.pop();
            builder.push("energy_instant_use_effects").comment("Configure how energy behaves when instant-using items (e.g. jab, scraping, tilling). Bows/crossbows are handled by the bow effects, shields by the shield effects.");
            this.energyInstantUseBlockEnabled = builder.comment("Whether the instant use energy effect is active when using an item on a block (e.g. scraping copper, tilling): ON (always), OFF (never), REQUIRES_ATTRIBUTE (only when the player has the energy attack damage attribute and the used item has the attack damage attribute)").defineEnum("energy_instant_use_block_enabled", EnergyConfigMode.OFF);
            this.energyInstantUseEntityEnabled = builder.comment("Whether the instant use energy effect is active when using an item on an entity: ON (always), OFF (never), REQUIRES_ATTRIBUTE (only when the player has the energy attack damage attribute and the used item has the attack damage attribute)").defineEnum("energy_instant_use_entity_enabled", EnergyConfigMode.REQUIRES_ATTRIBUTE);
            this.energyInstantUseUntargetedEnabled = builder.comment("Whether the instant use energy effect is active when using an item without a target (e.g. throwing an ender pearl): ON (always), OFF (never), REQUIRES_ATTRIBUTE (only when the player has the energy attack damage attribute and the used item has the attack damage attribute)").defineEnum("energy_instant_use_untargeted_enabled", EnergyConfigMode.REQUIRES_ATTRIBUTE);
            this.energyInstantUseIncludeAllItems = builder.comment("Include all items by default. The energy_instant_use_exclude tag excludes items when this is true, the energy_instant_use_include tag includes items when this is false.").define("energy_instant_use_include_all_items", false);
            this.energyInstantUseCost = builder.comment("Energy drained when completing an instant use item action (e.g., scraping copper, throwing ender pearl)").defineInRange("energy_instant_use_cost", 0.1, 0.0, Double.MAX_VALUE);
            this.energyInstantUseAlwaysPreventRegen = builder.comment("Trigger energy regeneration cooldown when completing an instant use item action regardless of whether it drains energy").define("energy_instant_use_always_prevent_regen", true);
            builder.pop();
            builder.push("energy_continuous_use_effects").comment("Configure how energy behaves when continuously using/channeling an item (e.g. a charged ability). Bows/crossbows are handled by the bow effects, shields by the shield effects.");
            this.energyContinuousUseEnabled = builder.comment("Whether the continuous use energy effect is active: ON (always), OFF (never), REQUIRES_ATTRIBUTE (only when the player has the energy attack damage attribute and the used item has the attack damage attribute)").defineEnum("energy_continuous_use_enabled", EnergyConfigMode.ON);
            this.energyContinuousUseIncludeAllItems = builder.comment("Include all items by default. The energy_continuous_use_exclude tag excludes items when this is true, the energy_continuous_use_include tag includes items when this is false.").define("energy_continuous_use_include_all_items", false);
            this.energyContinuousUseTickCost = builder.comment("Energy drained per tick while continuously using/channeling an item").defineInRange("energy_continuous_use_tick_cost", 0.01, 0.0, Double.MAX_VALUE);
            this.energyContinuousUseAlwaysPreventRegen = builder.comment("Trigger energy regeneration cooldown while continuously using an item regardless of whether it drains energy").define("energy_continuous_use_always_prevent_regen", true);
            builder.pop();
            builder.pop();
            builder.push("temperature");
            this.temperatureEnabled = builder.comment("Enable/disable the temperature system").define("enable", true);
            builder.pop();
            builder.push("stealth");
            this.facingBasedStealth = builder.comment("Makes the stealth system based on entity facing, very unpredictable in practice as AI entities constantly spin around").define("facing_based", false);
            builder.pop();
            builder.push("dodge");
            this.dodgeEnabled = builder.comment("Enable/disable the dodge system").define("enable", true);
            this.dodgeHorizontalStrength = builder.comment("Horizontal strength of a dodge").defineInRange("horizontal_strength", 0.5, 0.0, Double.MAX_VALUE);
            this.dodgeVerticalStrength = builder.comment("Vertical strength of a dodge").defineInRange("vertical_strength", 0.3, 0.0, Double.MAX_VALUE);
            this.dodgeEnergyCost = builder.comment("The amount of energy drained per dodge").defineInRange("energy_cost", 1.0, 0.0, Double.MAX_VALUE);
            this.dodgeSaturationCost = builder.comment("The amount of saturation drained per dodge").defineInRange("saturation_cost", 2.0, 0.0, Double.MAX_VALUE);
            builder.pop();
            builder.pop();
            builder.comment("Control honing progression values for modular armor, see base tetra config for better descriptions").push("module_progression");
            this.honeHelmetBase = builder.comment("Base value for helmet honing").defineInRange("hone_helmet_base", 256, Integer.MIN_VALUE, Integer.MAX_VALUE);
            this.honeHelmetIntegrityMultiplier = builder.comment("Integrity multiplier for helmet honing").defineInRange("hone_helmet_integrity_multiplier", 128, Integer.MIN_VALUE, Integer.MAX_VALUE);
            this.honeChestBase = builder.comment("Base value for chest honing").defineInRange("hone_chest_base", 256, Integer.MIN_VALUE, Integer.MAX_VALUE);
            this.honeChestIntegrityMultiplier = builder.comment("Integrity multiplier for chest honing").defineInRange("hone_chest_integrity_multiplier", 128, Integer.MIN_VALUE, Integer.MAX_VALUE);
            this.honeLeggingsBase = builder.comment("Base value for leggings honing").defineInRange("hone_leggings_base", 256, Integer.MIN_VALUE, Integer.MAX_VALUE);
            this.honeLeggingsIntegrityMultiplier = builder.comment("Integrity multiplier for leggings honing").defineInRange("hone_leggings_integrity_multiplier", 128, Integer.MIN_VALUE, Integer.MAX_VALUE);
            this.honeBootsBase = builder.comment("Base value for boots honing").defineInRange("hone_boots_base", 256, Integer.MIN_VALUE, Integer.MAX_VALUE);
            this.honeBootsIntegrityMultiplier = builder.comment("Integrity multiplier for boots honing").defineInRange("hone_boots_integrity_multiplier", 128, Integer.MIN_VALUE, Integer.MAX_VALUE);
            this.honeWearKillEntityAmount = builder.comment("A random piece of worn armor will gain this much honing progress when the wearer kills an entity, set to 0 to disable").defineInRange("hone_wear_kill_entity_amount", 2, 0, Integer.MAX_VALUE);
            this.honeWearBreakBlockChance = builder.comment("Probability for a random piece of worn armor to gain honing progress when the wearer breaks a block, set to 0 to disable").defineInRange("hone_wear_break_block_chance", 0.25, 0.0, 1.0);
            this.honeWearBreakBlockAmount = builder.comment("A random piece of worn armor will gain this much honing progress when the wearer breaks a block").defineInRange("hone_wear_break_block_amount", 1, 0, Integer.MAX_VALUE);
            builder.pop();
        }

        public void onLoad(ModConfigEvent.Loading event) {
            if (event.getConfig().getSpec() == serverSpec && serverSpec.isLoaded()) {
                this.propagate();
            }
        }

        public void onReload(ModConfigEvent.Reloading event) {
            if (event.getConfig().getSpec() == serverSpec && serverSpec.isLoaded()) {
                this.propagate();
            }
        }

        private void propagate() {
            if (ModularHelmetArmor.instance.isBound()) ModularHelmetArmor.instance.get().updateConfig(this.honeHelmetBase.get(), this.honeHelmetIntegrityMultiplier.get());
            if (ModularChestArmor.instance.isBound()) ModularChestArmor.instance.get().updateConfig(this.honeChestBase.get(), this.honeChestIntegrityMultiplier.get());
            if (ModularLeggingsArmor.instance.isBound()) ModularLeggingsArmor.instance.get().updateConfig(this.honeLeggingsBase.get(), this.honeLeggingsIntegrityMultiplier.get());
            if (ModularBootsArmor.instance.isBound()) ModularBootsArmor.instance.get().updateConfig(this.honeBootsBase.get(), this.honeBootsIntegrityMultiplier.get());
            EnergySystem.onConfigUpdate(this.energyTickRate.get(), this.energyPurgeDelay.get(), this.energyMaxAgilityBonus.get(), this.energyMaxHotMultiplier.get(), this.energyMaxSearingMultiplier.get(), this.energyRegenDelay.get(), this.energyRegenBase.get(), this.energyRegenAgilityBonus.get(), this.energyRegenColdMultiplier.get(), this.energyRegenFreezingMultiplier.get(), this.clearExhaustMin.get(), this.clearExhaustMax.get(), this.clearExhaustFactor.get(), this.exhaustRegenFactor.get());
        }
    }

    public static class Client {
        public ModConfigSpec.EnumValue<GuiAttachment> energyBarAnchor;
        public ModConfigSpec.IntValue energyBarX;
        public ModConfigSpec.IntValue energyBarY;
        public ModConfigSpec.EnumValue<GuiAttachment> temperatureBarAnchor;
        public ModConfigSpec.BooleanValue temperatureBarBreathShift;
        public ModConfigSpec.IntValue temperatureBarX;
        public ModConfigSpec.IntValue temperatureBarY;
        public ModConfigSpec.IntValue dodgeTapDelay;

        Client(ModConfigSpec.Builder builder) {
            builder.push("energy");
            this.energyBarAnchor = builder.defineEnum("attachment", GuiAttachment.middleCenter);
            this.energyBarX = builder.comment("X-axis offset for the energy bar, positive values moves it to the right").defineInRange("x", -1, Integer.MIN_VALUE, Integer.MAX_VALUE);
            this.energyBarY = builder.comment("Y-axis offset for the energy bar, positive values moves it upwards").defineInRange("y", 24, Integer.MIN_VALUE, Integer.MAX_VALUE);
            builder.pop();
            builder.push("temperature");
            this.temperatureBarAnchor = builder.defineEnum("attachment", GuiAttachment.bottomCenter);
            this.temperatureBarBreathShift = builder.comment("Shift the position upwards when the breath meter is visible").define("breath_shift", true);
            this.temperatureBarX = builder.comment("X-axis offset for the temperature bar, positive values moves it to the right").defineInRange("x", 50, Integer.MIN_VALUE, Integer.MAX_VALUE);
            this.temperatureBarY = builder.comment("Y-axis offset for the temperature bar, positive values moves it upwards").defineInRange("y", -42, Integer.MIN_VALUE, Integer.MAX_VALUE);
            builder.pop();
            builder.push("dodge");
            this.dodgeTapDelay = builder.comment("Doubletap delay (milliseconds) to trigger any of the dodge keys, set to 0 to disable double tap").defineInRange("tap_delay", 180, 0, Integer.MAX_VALUE);
            builder.pop();
        }

        public void onLoad(ModConfigEvent.Loading configEvent) {
            this.propagate();
        }

        public void onReload(ModConfigEvent.Reloading configEvent) {
            this.propagate();
        }

        private void propagate() {
            EnergyOverlay.onConfigUpdate();
            TemperatureOverlay.onConfigUpdate();
        }
    }
}
