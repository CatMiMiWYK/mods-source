/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.MoverType
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.phys.Vec3
 *  se.mickelus.mutil.network.PacketHandler
 */
package se.mickelus.tetrawear.abilities.dodge;

import java.util.Optional;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import se.mickelus.mutil.network.PacketHandler;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.TetrawearSounds;
import se.mickelus.tetrawear.abilities.dodge.DodgeAttributes;
import se.mickelus.tetrawear.abilities.dodge.DodgeDirection;
import se.mickelus.tetrawear.abilities.dodge.DodgePacket;
import se.mickelus.tetrawear.effects.SkitterEffect;
import se.mickelus.tetrawear.effects.charge.ChargeEffect;
import se.mickelus.tetrawear.effects.evade.EvadeEffect;
import se.mickelus.tetrawear.effects.inertia.InertiaEffect;
import se.mickelus.tetrawear.effects.retreatingshot.RetreatingShotEffect;
import se.mickelus.tetrawear.effects.shadowstep.ShadowstepEffect;
import se.mickelus.tetrawear.systems.energy.EnergySystem;
import se.mickelus.tetrawear.util.ArmorHelper;

public class Dodge {
    public static void init(PacketHandler packetHandler) {
        packetHandler.registerPacket(DodgePacket.class, DodgePacket::new);
    }

    public static boolean isEnabled(Player player) {
        return !player.m_5833_() && (Boolean)ConfigHandler.server.dodgeEnabled.get() != false && ((Boolean)ConfigHandler.server.optInFeatures.get() == false || ArmorHelper.hasModularArmor(player));
    }

    public static void dodgePlayer(Player player, DodgeDirection direction) {
        if (!Dodge.isEnabled(player) || !Dodge.checkEnergy(player)) {
            return;
        }
        Vec3 lookVector = direction.rotateVector(player.m_20154_()).m_82542_(1.0, 0.0, 1.0).m_82541_();
        player.m_20256_(lookVector.m_82490_(player.m_20184_().m_82526_(lookVector) / lookVector.m_82526_(lookVector)));
        if (DodgeDirection.front.equals((Object)direction)) {
            player.m_6858_(true);
        }
        double dodgeStrength = Dodge.getDodgeStrength(player);
        player.m_5997_(lookVector.f_82479_ * dodgeStrength, ((Double)ConfigHandler.server.dodgeVerticalStrength.get()).doubleValue(), lookVector.f_82481_ * dodgeStrength);
        player.f_19864_ = true;
        player.m_6478_(MoverType.SELF, new Vec3(0.0, 0.1, 0.0));
        Dodge.triggerDodgeEffects(player, direction);
        player.m_36399_(((Double)ConfigHandler.server.dodgeSaturationCost.get()).floatValue());
        Dodge.drainEnergy(player);
        player.m_9236_().m_5594_(player, player.m_20183_(), TetrawearSounds.dodge, SoundSource.PLAYERS, 0.25f, 1.0f);
    }

    public static boolean checkEnergy(Player entity) {
        return Optional.ofNullable(EnergySystem.get(entity)).map(energy -> energy.current >= Dodge.getEnergyCost(entity) && !energy.exhausted).orElse(true);
    }

    public static void drainEnergy(Player entity) {
        EnergySystem.getOrCreate(entity).drain(Dodge.getEnergyCost(entity));
    }

    private static double getEnergyCost(Player entity) {
        return entity.m_21133_((Attribute)DodgeAttributes.dodgeEnergyCost.get()) * (Double)ConfigHandler.server.dodgeEnergyCost.get();
    }

    private static double getDodgeStrength(Player entity) {
        return entity.m_21133_((Attribute)DodgeAttributes.dodgeStrength.get()) * (Double)ConfigHandler.server.dodgeHorizontalStrength.get();
    }

    private static void triggerDodgeEffects(Player entity, DodgeDirection direction) {
        ShadowstepEffect.onDodge(entity);
        SkitterEffect.onDodge(entity);
        ChargeEffect.onDodge(entity, direction);
        EvadeEffect.onDodge(entity);
        InertiaEffect.onDodge(entity);
        RetreatingShotEffect.onDodge(entity, direction);
    }
}

