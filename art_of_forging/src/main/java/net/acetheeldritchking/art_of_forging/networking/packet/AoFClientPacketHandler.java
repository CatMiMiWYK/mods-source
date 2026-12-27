package net.acetheeldritchking.art_of_forging.networking.packet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.joml.Vector3f;

/**
 * Client-only particle handling for art_of_forging S2C payloads.
 * Kept separate from the payload classes so dedicated servers never load {@code net.minecraft.client.*}.
 */
public final class AoFClientPacketHandler {
    private AoFClientPacketHandler() {
    }

    public static void doLifestealParticles(double xPos, double yPos, double zPos) {
        ClientLevel world = Minecraft.getInstance().level;
        if (world != null) {
            double radius = 0.7;
            double angleIncrement = 2.0 * Math.toRadians(0.5 / radius);
            int speedFactor = 10;
            for (double angle = 0.0; angle < Math.PI * 2; angle += angleIncrement) {
                double offsetX = radius * Math.sin(angle);
                double offsetZ = radius * Math.cos(angle);
                double targetX = xPos + offsetX;
                double targetY = yPos;
                double targetZ = zPos + offsetZ;
                world.addParticle(new DustColorTransitionOptions(new Vector3f(0.78f, 0.18f, 0.18f), new Vector3f(0.0f, 0.0f, 0.0f), 1.0f), targetX, targetY, targetZ, offsetX * (double) speedFactor, 0.15, offsetZ * (double) speedFactor);
            }
        }
    }

    public static void doSoulParticles(double xPos, double yPos, double zPos) {
        ClientLevel world = Minecraft.getInstance().level;
        if (world != null) {
            double radius = 2.0;
            double angleIncrement = 2.0 * Math.toRadians(0.5 / radius);
            int speedFactor = -10;
            for (double angle = 0.0; angle < Math.PI * 2; angle += angleIncrement) {
                double offsetX = radius * Math.sin(angle);
                double offsetZ = radius * Math.cos(angle);
                double targetX = xPos + offsetX;
                double targetY = yPos;
                double targetZ = zPos + offsetZ;
                world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, targetX, targetY, targetZ, offsetX * (double) speedFactor, 0.15, offsetZ * (double) speedFactor);
            }
        }
    }
}
