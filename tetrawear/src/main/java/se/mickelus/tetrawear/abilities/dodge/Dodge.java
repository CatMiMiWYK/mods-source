package se.mickelus.tetrawear.abilities.dodge;

import java.util.Optional;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import se.mickelus.mutil.network.PacketHandler;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.TetrawearSounds;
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
        return !player.isSpectator() && ConfigHandler.server.dodgeEnabled.get() && (!ConfigHandler.server.optInFeatures.get() || ArmorHelper.hasModularArmor(player));
    }

    public static void dodgePlayer(Player player, DodgeDirection direction) {
        if (!isEnabled(player) || !checkEnergy(player)) {
            return;
        }
        Vec3 lookVector = direction.rotateVector(player.getLookAngle()).multiply(1.0, 0.0, 1.0).normalize();
        player.setDeltaMovement(lookVector.scale(player.getDeltaMovement().dot(lookVector) / lookVector.dot(lookVector)));
        if (DodgeDirection.front.equals(direction)) {
            player.setSprinting(true);
        }
        double dodgeStrength = getDodgeStrength(player);
        player.push(lookVector.x * dodgeStrength, ConfigHandler.server.dodgeVerticalStrength.get(), lookVector.z * dodgeStrength);
        player.hurtMarked = true;
        player.move(MoverType.SELF, new Vec3(0.0, 0.1, 0.0));
        triggerDodgeEffects(player, direction);
        player.causeFoodExhaustion(ConfigHandler.server.dodgeSaturationCost.get().floatValue());
        drainEnergy(player);
        player.level().playSound(player, player.blockPosition(), TetrawearSounds.dodge, SoundSource.PLAYERS, 0.25f, 1.0f);
    }

    public static boolean checkEnergy(Player entity) {
        return Optional.ofNullable(EnergySystem.get(entity)).map(energy -> energy.current >= getEnergyCost(entity) && !energy.exhausted).orElse(true);
    }

    public static void drainEnergy(Player entity) {
        EnergySystem.getOrCreate(entity).drain(getEnergyCost(entity));
    }

    private static double getEnergyCost(Player entity) {
        return entity.getAttributeValue(DodgeAttributes.dodgeEnergyCost) * ConfigHandler.server.dodgeEnergyCost.get();
    }

    private static double getDodgeStrength(Player entity) {
        return entity.getAttributeValue(DodgeAttributes.dodgeStrength) * ConfigHandler.server.dodgeHorizontalStrength.get();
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
