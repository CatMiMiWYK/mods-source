package com.inolia_zaicek.more_mod_tetra.Register;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;

import com.inolia_zaicek.more_mod_tetra.Register.Effect.BanHeal;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.BeneficialReverDuel;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.BokushuuSDesireBuff;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.ConstantFlux;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.DamageBufferingBuff;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.DragonIce;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.Eclipse;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.EclipseStarBurstStream;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.Enderference;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.HideBlade;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.HideBladeMax;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.IndustrialProtection;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.L2Repelling;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.L2Speedy;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.L2Tanky;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.LetThePeopleRejoice;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.MarchingTime;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.NeutralReverDuel;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.NitenIchiryuKatana;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.NitenIchiryuWakizashi;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.PatriotRenascenceCoolingTime;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.Powerless;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.PureBuff;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.RuinationTime;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.SanctuaryOfMooncocoon;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.SanctuaryOfMooncocoonCooldown;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.SoulBreakBuff;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.StarBurstStream;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.StormEye;
import com.inolia_zaicek.more_mod_tetra.Register.Effect.Unstun;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class MMTEffectsRegister {
   public static final DeferredRegister<MobEffect> INOEFFECT = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, "more_mod_tetra");
   public static final DeferredHolder<MobEffect, MobEffect> BeneficialReverDuel = INOEFFECT.register("beneficial_rever_duel", BeneficialReverDuel::new);
   public static final DeferredHolder<MobEffect, MobEffect> NeutralReverDuel = INOEFFECT.register("neutral_rever_duel", NeutralReverDuel::new);
   public static final DeferredHolder<MobEffect, MobEffect> NitenIchiryuKatana = INOEFFECT.register("niten_ichiryu_katana", NitenIchiryuKatana::new);
   public static final DeferredHolder<MobEffect, MobEffect> NitenIchiryuWakizashi = INOEFFECT.register("niten_ichiryu_wakizashi", NitenIchiryuWakizashi::new);
   public static final DeferredHolder<MobEffect, MobEffect> Powerless = INOEFFECT.register("powerless", Powerless::new);
   public static final DeferredHolder<MobEffect, MobEffect> StormEye = INOEFFECT.register("storm_eye", StormEye::new);
   public static final DeferredHolder<MobEffect, MobEffect> BanHeal = INOEFFECT.register("ban_heal", BanHeal::new);
   public static final DeferredHolder<MobEffect, MobEffect> ConstantFlux = INOEFFECT.register("constant_flux", ConstantFlux::new);
   public static final DeferredHolder<MobEffect, MobEffect> Unstun = INOEFFECT.register("unstun", Unstun::new);
   public static final DeferredHolder<MobEffect, MobEffect> DragonIce = INOEFFECT.register("dragon_ice", DragonIce::new);
   public static final DeferredHolder<MobEffect, MobEffect> HideBlade = INOEFFECT.register("hide_blade", HideBlade::new);
   public static final DeferredHolder<MobEffect, MobEffect> HideBladeMax = INOEFFECT.register("hide_blade_max", HideBladeMax::new);
   public static final DeferredHolder<MobEffect, MobEffect> IndustrialProtection = INOEFFECT.register("industrial_protection", IndustrialProtection::new);
   public static final DeferredHolder<MobEffect, MobEffect> UnIndustrialProtection = INOEFFECT.register("unindustrial_protection", IndustrialProtection::new);
   public static final DeferredHolder<MobEffect, MobEffect> L2Speedy = INOEFFECT.register("l2_speedy", L2Speedy::new);
   public static final DeferredHolder<MobEffect, MobEffect> L2Tanky = INOEFFECT.register("l2_tanky", L2Tanky::new);
   public static final DeferredHolder<MobEffect, MobEffect> L2Repelling = INOEFFECT.register("l2_repelling", L2Repelling::new);
   public static final DeferredHolder<MobEffect, MobEffect> RuinationTime = INOEFFECT.register("ruination_time", RuinationTime::new);
   public static final DeferredHolder<MobEffect, MobEffect> MarchingTime = INOEFFECT.register("marching_time", MarchingTime::new);
   public static final DeferredHolder<MobEffect, MobEffect> PatriotRenascenceCoolingTime = INOEFFECT.register(
      "patriot_renascence_cooling_time", PatriotRenascenceCoolingTime::new
   );
   public static final DeferredHolder<MobEffect, MobEffect> ThrowingTheHalberd = INOEFFECT.register("throwing_the_halberd", HideBlade::new);
   public static final DeferredHolder<MobEffect, MobEffect> ThrowingTheHalberdMax = INOEFFECT.register("throwing_the_halberd_max", HideBladeMax::new);
   public static final DeferredHolder<MobEffect, MobEffect> LetThePeopleRejoice = INOEFFECT.register("let_the_people_rejoice", LetThePeopleRejoice::new);
   public static final DeferredHolder<MobEffect, MobEffect> StarBurstStream = INOEFFECT.register("star_burst_stream", StarBurstStream::new);
   public static final DeferredHolder<MobEffect, MobEffect> Eclipse = INOEFFECT.register("eclipse", Eclipse::new);
   public static final DeferredHolder<MobEffect, MobEffect> EclipseStarBurstStream = INOEFFECT.register("eclipse_star_burst_stream", EclipseStarBurstStream::new);
   public static final DeferredHolder<MobEffect, MobEffect> SanctuaryOfMooncocoon = INOEFFECT.register("sanctuary_of_mooncocoon", SanctuaryOfMooncocoon::new);
   public static final DeferredHolder<MobEffect, MobEffect> SanctuaryOfMooncocoonCooldown = INOEFFECT.register(
      "sanctuary_of_mooncocoon_cooldown", SanctuaryOfMooncocoonCooldown::new
   );
   public static final DeferredHolder<MobEffect, MobEffect> Enderference = INOEFFECT.register("enderference", Enderference::new);
   public static final DeferredHolder<MobEffect, MobEffect> BokushuuSDesire = INOEFFECT.register("bokushuu_s_desire", BokushuuSDesireBuff::new);
   public static final DeferredHolder<MobEffect, MobEffect> DamageBuffering = INOEFFECT.register("damage_buffering", DamageBufferingBuff::new);
   public static final DeferredHolder<MobEffect, MobEffect> SoulBreak = INOEFFECT.register("soul_break", SoulBreakBuff::new);
   public static final DeferredHolder<MobEffect, MobEffect> Pure = INOEFFECT.register("pure", PureBuff::new);
}
